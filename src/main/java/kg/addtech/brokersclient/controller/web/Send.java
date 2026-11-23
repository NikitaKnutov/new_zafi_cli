package kg.addtech.brokersclient.controller.web;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth/api")
@CrossOrigin(origins = "*")
public class Send {

    private static final Logger log = LoggerFactory.getLogger(Send.class);

    private static final String RECAPTCHA_VERIFY_URL = "https://www.google.com/recaptcha/api/siteverify";
    private static final double RECAPTCHA_SCORE_THRESHOLD = 0.5;

    private final JavaMailSender mailSender;
    private final String fromAddress;
    private final String recipientEmail;
    private final boolean recaptchaEnabled;
    private final String recaptchaSecretKey;
    private final RestClient restClient;

    public Send(
            JavaMailSender mailSender,
            @Value("${spring.mail.username}") String fromAddress,
            @Value("${email.recipient:manager@zafiran.kg}") String recipientEmail,
            @Value("${recaptcha.enabled:true}") boolean recaptchaEnabled,
            @Value("${recaptcha.secret-key:}") String recaptchaSecretKey,
            RestClient.Builder restClientBuilder
    ) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
        this.recipientEmail = recipientEmail;
        this.recaptchaEnabled = recaptchaEnabled;
        this.recaptchaSecretKey = recaptchaSecretKey;
        this.restClient = restClientBuilder.build();
    }

    @PostMapping("/send-registration-email")
    public ResponseEntity<Map<String, Object>> sendRegistrationEmail(@RequestBody Map<String, String> formData) {
        Map<String, Object> response = new HashMap<>();

        if (recaptchaEnabled) {
            String recaptchaToken = formData.get("recaptchaToken");
            if (recaptchaToken == null || recaptchaToken.isEmpty()) {
                response.put("success", false);
                response.put("error", "reCAPTCHA токен не найден");
                return ResponseEntity.status(400).body(response);
            }
            if (!verifyRecaptchaToken(recaptchaToken)) {
                response.put("success", false);
                response.put("error", "Проверка reCAPTCHA не пройдена. Попробуйте еще раз.");
                return ResponseEntity.status(400).body(response);
            }
        }

        try {
            String body = String.format(
                    "Новая заявка на регистрацию\n\n" +
                            "ТИП: %s\n" +
                            "%s\n" +
                            "ФИО: %s\n" +
                            "Телефон: %s\n" +
                            "Email: %s\n" +
                            "Комментарий: %s\n" +
                            "%s\n",
                    formData.getOrDefault("type", "Не указан"),
                    "—".repeat(40),
                    formData.getOrDefault("fio", "—"),
                    formData.getOrDefault("phone", "—"),
                    formData.getOrDefault("email", "—"),
                    formData.getOrDefault("comment", "—"),
                    "—".repeat(40)
            );

            sendMail("Новая заявка на регистрацию", body);
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // Log the full exception server-side; return a generic message to the caller
            // (the raw e.getMessage() can leak SMTP host, usernames, or stack details
            // — this is a public, unauthenticated endpoint).
            log.error("Failed to send registration email", e);
            response.put("success", false);
            response.put("error", "Не удалось отправить заявку. Попробуйте позже.");
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * Универсальный метод для отправки уведомлений из других сервисов.
     * Ошибки логируются, но основной поток не прерывается.
     */
    public void sendNotification(String subject, String body) {
        try {
            sendMail(subject, body);
        } catch (Exception e) {
            log.error("Failed to send notification email: {}", e.getMessage(), e);
        }
    }

    /**
     * Удобный метод для уведомления о новом поручении от клиента.
     */
    public void sendNewActionNotification(String actionType, String userFullName, String userEmail,
                                          String contractNumber, Double sum, String currency, Long entityId) {
        String subject = String.format("Новое поручение: %s", actionType);
        String amount = (sum == null) ? "-" : sum.toString();
        String body = String.format(
                "Поступило новое поручение в кабинет «Админ».\n\n" +
                        "Операция: %s\n" +
                        "Номер договора / контракта: %s\n" +
                        "Сумма: %s %s\n" +
                        "Пользователь: %s <%s>\n" +
                        "№ заявки: %s\n" +
                        "Время: %s\n\n" +
                        "Пожалуйста, обработайте поручение.",
                actionType,
                contractNumber == null ? "-" : contractNumber,
                amount,
                currency == null ? "-" : currency,
                userFullName == null ? "-" : userFullName,
                userEmail == null ? "-" : userEmail,
                entityId == null ? "-" : entityId.toString(),
                LocalDateTime.now().toString()
        );
        sendNotification(subject, body);
    }

    private void sendMail(String subject, String body) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
        helper.setFrom(fromAddress);
        helper.setTo(recipientEmail);
        helper.setSubject(subject);
        helper.setText(body, false);
        mailSender.send(message);
    }

    private boolean verifyRecaptchaToken(String token) {
        try {
            String url = RECAPTCHA_VERIFY_URL + "?secret=" + recaptchaSecretKey + "&response=" + token;

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restClient.post().uri(url).retrieve().body(Map.class);

            if (response == null) {
                return false;
            }

            boolean success = (Boolean) response.getOrDefault("success", false);
            double score = ((Number) response.getOrDefault("score", 0.0)).doubleValue();

            return success && score >= RECAPTCHA_SCORE_THRESHOLD;
        } catch (Exception e) {
            log.error("Error verifying reCAPTCHA token: {}", e.getMessage(), e);
            return false;
        }
    }
}
