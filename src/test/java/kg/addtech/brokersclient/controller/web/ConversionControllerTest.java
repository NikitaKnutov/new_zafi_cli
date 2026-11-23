package kg.addtech.brokersclient.controller.web;

import kg.addtech.brokersclient.dto.security.EmployeePrincipalDto;
import kg.addtech.brokersclient.entity.Conversion;
import kg.addtech.brokersclient.entity.Employee;
import kg.addtech.brokersclient.entity.reference.CommonReference;
import kg.addtech.brokersclient.entity.reference.CommonReferenceType;
import kg.addtech.brokersclient.form.ConversionForm;
import kg.addtech.brokersclient.repository.HistoryRepository;
import kg.addtech.brokersclient.service.ConversionsService;
import kg.addtech.brokersclient.service.HistoryService;
import kg.addtech.brokersclient.service.employee.EmployeeService;
import kg.addtech.brokersclient.table.conversion.ConversionTableBuilder;
import kg.addtech.brokersclient.validator.ConversionFormValidator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Errors;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import java.nio.file.Files;
import java.nio.file.Path;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ConversionControllerTest {

    private static final Pattern HIDDEN_COMMISSION_SOURCE_INPUT = Pattern.compile(
            "<input\\b(?=[^>]*\\btype=[\"']hidden[\"'])(?=[^>]*\\bname=[\"']commissionSource[\"'])[^>]*>",
            Pattern.CASE_INSENSITIVE
    );

    private final ConversionsService conversionsService = mock(ConversionsService.class);
    private final HistoryService historyService = mock(HistoryService.class);
    private final EmployeeService employeeService = mock(EmployeeService.class);
    private final ConversionFormValidator conversionFormValidator = mock(ConversionFormValidator.class);
    private final ConversionController controller = new ConversionController(
            conversionsService,
            historyService,
            mock(ConversionTableBuilder.class),
            conversionFormValidator,
            employeeService
    );

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void view_shouldLoadAccessibleConversionById() {
        EmployeePrincipalDto principal = principal();
        Conversion conversion = new Conversion();
        when(conversionsService.findAccessibleById(99L, principal)).thenReturn(conversion);

        ModelAndView modelAndView = controller.view(principal, 99L);

        assertThat(modelAndView.getViewName()).isEqualTo("/conversion/view");
        assertThat(modelAndView.getModel().get("domain")).isInstanceOf(ConversionForm.class);
        verify(conversionsService).findAccessibleById(99L, principal);
    }

    @Test
    void editGet_shouldLoadAdminAccessibleConversionById() {
        EmployeePrincipalDto principal = principal();
        Conversion conversion = new Conversion();
        when(conversionsService.findAdminAccessibleById(42L, principal)).thenReturn(conversion);

        ModelAndView modelAndView = controller.edit(principal, 42L);

        assertThat(modelAndView.getViewName()).isEqualTo("/conversion/edit");
        assertThat(modelAndView.getModel().get("domain")).isInstanceOf(ConversionForm.class);
        verify(conversionsService).findAdminAccessibleById(42L, principal);
    }

    @Test
    void editPost_shouldLoadAdminAccessibleConversionByIdBeforeExecute() {
        EmployeePrincipalDto principal = principal();
        Conversion conversion = new Conversion();
        ConversionForm form = new ConversionForm();
        BindingResult bindingResult = new BeanPropertyBindingResult(form, "domain");
        when(conversionsService.findAdminAccessibleById(42L, principal)).thenReturn(conversion);

        ModelAndView modelAndView = controller.edit(principal, 42L, form, bindingResult);

        assertThat(modelAndView.getView()).isInstanceOf(RedirectView.class);
        assertThat(((RedirectView) modelAndView.getView()).getUrl()).isEqualTo("/conversion/executed");
        verify(conversionsService).findAdminAccessibleById(42L, principal);
        verify(conversionsService).execute(conversion, form);
    }

    @Test
    void editPost_shouldRequireExchangeRateThroughValidator() {
        EmployeePrincipalDto principal = principal();
        Conversion conversion = new Conversion();
        ConversionForm form = new ConversionForm();
        form.setMarketRate(true);
        form.setExchangeRate(null);
        BindingResult bindingResult = new BeanPropertyBindingResult(form, "domain");
        when(conversionsService.findAdminAccessibleById(42L, principal)).thenReturn(conversion);
        doAnswer(invocation -> {
            ConversionForm submittedForm = invocation.getArgument(0);
            Errors errors = invocation.getArgument(1);
            if (Boolean.TRUE.equals(submittedForm.getExchangeRateRequired())) {
                errors.rejectValue("exchangeRate", "incorrect-amount");
            }
            return null;
        }).when(conversionFormValidator).validate(eq(form), any(Errors.class));

        ModelAndView modelAndView = controller.edit(principal, 42L, form, bindingResult);

        assertThat(form.getExchangeRateRequired()).isTrue();
        assertThat(modelAndView.getViewName()).isEqualTo("/conversion/edit");
        assertThat(bindingResult.getFieldError("exchangeRate")).isNotNull();
        verify(conversionsService).findAdminAccessibleById(42L, principal);
        verify(conversionsService, never()).execute(conversion, form);
    }

    @Test
    void cancel_shouldLoadAdminAccessibleConversionByIdBeforeCancel() {
        EmployeePrincipalDto principal = principal();
        Conversion conversion = new Conversion();
        when(conversionsService.findAdminAccessibleById(77L, principal)).thenReturn(conversion);

        ModelAndView modelAndView = controller.cancel(principal, 77L);

        assertThat(modelAndView.getView()).isInstanceOf(RedirectView.class);
        assertThat(((RedirectView) modelAndView.getView()).getUrl()).isEqualTo("/conversion/canceled");
        verify(conversionsService).findAdminAccessibleById(77L, principal);
        verify(conversionsService).cancel(conversion);
    }

    @Test
    void exchangeClient_shouldNotCreateConversionWithoutExplicitConfirmation() {
        EmployeePrincipalDto principal = principal();
        Employee employee = new Employee();
        when(employeeService.findById(7L)).thenReturn(employee);
        ConversionForm form = new ConversionForm();
        BindingResult bindingResult = new BeanPropertyBindingResult(form, "domain");

        ModelAndView modelAndView = controller.exchangeClient(principal, form, bindingResult, false);

        assertThat(modelAndView.getViewName()).isEqualTo("/conversion/conversionClient");
        verify(conversionsService, never()).exchangeClient(form, employee);
    }

    @Test
    void exchangeClient_shouldCreateConversionAfterExplicitConfirmation() {
        EmployeePrincipalDto principal = principal();
        Employee employee = new Employee();
        when(employeeService.findById(7L)).thenReturn(employee);
        ConversionForm form = new ConversionForm();
        BindingResult bindingResult = new BeanPropertyBindingResult(form, "domain");

        ModelAndView modelAndView = controller.exchangeClient(principal, form, bindingResult, true);

        assertThat(modelAndView.getView()).isInstanceOf(RedirectView.class);
        assertThat(((RedirectView) modelAndView.getView()).getUrl()).isEqualTo("/conversion/new");
        verify(conversionsService).exchangeClient(form, employee);
    }

    @Test
    void validator_shouldRejectFiatToFiatWithoutCommissionSource() {
        HistoryRepository historyRepository = mock(HistoryRepository.class);
        ConversionFormValidator validator = new ConversionFormValidator(historyRepository);
        CommonReference currentCurrency = currency(10L, 2L);
        ConversionForm form = validFiatForm(currentCurrency, currency(11L, 2L));
        form.setCommissionSource(null);
        when(historyRepository.getClientBankAvailableSum(7L, currentCurrency.getId()))
                .thenReturn(new BigDecimal("100.00"));
        authenticateEmployee(7L);

        BindingResult bindingResult = new BeanPropertyBindingResult(form, "domain");
        validator.validate(form, bindingResult);

        assertThat(bindingResult.getFieldError("commissionSource")).isNotNull();
        assertThat(bindingResult.getFieldError("commissionSource").getCode()).isEqualTo("incorrect-value");
    }

    @Test
    void validator_shouldRejectInvalidFiatToFiatCommissionSource() {
        HistoryRepository historyRepository = mock(HistoryRepository.class);
        ConversionFormValidator validator = new ConversionFormValidator(historyRepository);
        CommonReference currentCurrency = currency(10L, 2L);
        ConversionForm form = validFiatForm(currentCurrency, currency(11L, 2L));
        form.setCommissionSource("BROKER");
        when(historyRepository.getClientBankAvailableSum(7L, currentCurrency.getId()))
                .thenReturn(new BigDecimal("100.00"));
        authenticateEmployee(7L);

        BindingResult bindingResult = new BeanPropertyBindingResult(form, "domain");
        validator.validate(form, bindingResult);

        assertThat(bindingResult.getFieldError("commissionSource")).isNotNull();
        assertThat(bindingResult.getFieldError("commissionSource").getCode()).isEqualTo("incorrect-value");
    }

    @Test
    void validator_shouldRejectNullCurrentSum() {
        HistoryRepository historyRepository = mock(HistoryRepository.class);
        ConversionFormValidator validator = new ConversionFormValidator(historyRepository);
        ConversionForm form = validFiatForm(currency(10L, 2L), currency(11L, 2L));
        form.setCurrentSum(null);
        authenticateEmployee(7L);

        BindingResult bindingResult = new BeanPropertyBindingResult(form, "domain");
        validator.validate(form, bindingResult);

        assertThat(bindingResult.getFieldError("currentSum")).isNotNull();
        assertThat(bindingResult.getFieldError("currentSum").getCode()).isEqualTo("incorrect-amount");
    }

    @Test
    void validator_shouldRejectNonPositiveCurrentSum() {
        HistoryRepository historyRepository = mock(HistoryRepository.class);
        ConversionFormValidator validator = new ConversionFormValidator(historyRepository);
        CommonReference currentCurrency = currency(10L, 2L);
        ConversionForm form = validFiatForm(currentCurrency, currency(11L, 2L));
        form.setCurrentSum("0");
        when(historyRepository.getClientBankAvailableSum(7L, currentCurrency.getId()))
                .thenReturn(new BigDecimal("100.00"));
        authenticateEmployee(7L);

        BindingResult bindingResult = new BeanPropertyBindingResult(form, "domain");
        validator.validate(form, bindingResult);

        assertThat(bindingResult.getFieldError("currentSum")).isNotNull();
        assertThat(bindingResult.getFieldError("currentSum").getCode()).isEqualTo("incorrect-amount");
    }

    @Test
    void validator_shouldRejectNullExchangeRateOnNonMarketForm() {
        assertExchangeRateRejectedOnNonMarketForm(null);
    }

    @Test
    void validator_shouldRejectNonPositiveExchangeRateOnNonMarketForm() {
        assertExchangeRateRejectedOnNonMarketForm("0");
    }

    @Test
    void validator_marketRateCreateCanOmitExchangeRateWhenExchangeRateNotRequired() {
        HistoryRepository historyRepository = mock(HistoryRepository.class);
        ConversionFormValidator validator = new ConversionFormValidator(historyRepository);
        CommonReference currentCurrency = currency(10L, 2L);
        ConversionForm form = validFiatForm(currentCurrency, currency(11L, 2L));
        form.setMarketRate(true);
        form.setExchangeRate(null);
        form.setExchangeRateRequired(false);
        when(historyRepository.getClientBankAvailableSum(7L, currentCurrency.getId()))
                .thenReturn(new BigDecimal("100.00"));
        authenticateEmployee(7L);

        BindingResult bindingResult = new BeanPropertyBindingResult(form, "domain");
        validator.validate(form, bindingResult);

        assertThat(bindingResult.getFieldError("exchangeRate")).isNull();
    }

    @Test
    void validator_marketRateExecuteRejectsMissingExchangeRateWhenRequired() {
        assertRequiredMarketRateExchangeRateRejected(null);
    }

    @Test
    void validator_marketRateExecuteRejectsBlankExchangeRateWhenRequired() {
        assertRequiredMarketRateExchangeRateRejected("");
    }

    @Test
    void validator_marketRateExecuteRejectsNonPositiveExchangeRateWhenRequired() {
        assertRequiredMarketRateExchangeRateRejected("0");
    }

    @Test
    void validator_shouldRejectCryptoToCryptoAndCurrencyTypeMismatch() {
        HistoryRepository historyRepository = mock(HistoryRepository.class);
        ConversionFormValidator validator = new ConversionFormValidator(historyRepository);
        CommonReference currentCurrency = currency(10L, 2L);
        ConversionForm form = validFiatForm(currentCurrency, currency(11L, 4L));
        form.setCurrentIsCrypto(true);
        form.setTargetIsCrypto(true);
        form.setCommissionSource(null);
        when(historyRepository.getClientCryptoAvailableSum(7L, currentCurrency.getId()))
                .thenReturn(new BigDecimal("100.00"));
        authenticateEmployee(7L);

        BindingResult bindingResult = new BeanPropertyBindingResult(form, "domain");
        validator.validate(form, bindingResult);

        assertThat(bindingResult.getFieldError("currentCurrency")).isNotNull();
        assertThat(bindingResult.getFieldError("currentCurrency").getCode()).isEqualTo("incorrect-currency");
        assertThat(bindingResult.getFieldError("targetCurrency")).isNotNull();
        assertThat(bindingResult.getFieldError("targetCurrency").getCode()).isEqualTo("incorrect-currency");
    }

    @Test
    void conversionTemplates_shouldRenderCommissionSourceRadioGroup() throws Exception {
        for (String template : List.of("conversion.ftl", "conversionClient.ftl", "edit.ftl", "view.ftl")) {
            String content = templateContent(template);

            assertThat(content)
                    .contains("id=\"commissionSourceGroup\"")
                    .contains("<@spring.message \"conversion.commissionSource\"/>")
                    .contains("<@spring.message \"conversion.commissionSource.current\"/>")
                    .contains("<@spring.message \"conversion.commissionSource.target\"/>")
                    .contains("name=\"commissionSource\"")
                    .contains("value=\"CURRENT\"")
                    .contains("value=\"TARGET\"")
                    .contains("domain.commissionSource == \"CURRENT\"")
                    .contains("!domain.commissionSource?? || domain.commissionSource == \"TARGET\"")
                    .contains("<@spring.bind \"domain.commissionSource\"/>")
                    .contains("<@spring.showErrors \"<br>\" \"text-danger\" />");

            assertThat(HIDDEN_COMMISSION_SOURCE_INPUT.matcher(content).find()).isFalse();
        }
    }

    @Test
    void editableConversionTemplates_shouldUseSharedMoneyDecimalPreviewCalculation() throws Exception {
        for (String template : List.of("conversion.ftl", "conversionClient.ftl", "edit.ftl")) {
            String content = templateContent(template);

            assertThat(content)
                    .contains("MoneyDecimal.calculateConversionResult({")
                    .contains("MoneyDecimal.formatDisplay")
                    .contains("function updateCommissionSourceVisibility()")
                    .contains("if (!currentIsCrypto && !targetIsCrypto)")
                    .contains("setCommissionSource(\"CURRENT\")")
                    .contains("setCommissionSource(\"TARGET\")")
                    .contains("$(\"input[name='commissionSource']\").change(calculateResult)")
                    .contains("updateCommissionSourceVisibility();")
                    .contains("commissionSource: getCommissionSource()")
                    .doesNotContain("MoneyFormat.parseDecimal")
                    .doesNotContain("COMMISSION_RATE_PER_MILLE")
                    .doesNotContain("function parseDecimalToScaledInteger")
                    .doesNotContain("subtractRoundedFee")
                    .doesNotContain("roundResultForTarget")
                    .doesNotContain("COMMISSION_RATE = 0.001")
                    .doesNotContain("1 - COMMISSION_RATE")
                    .doesNotContain("Number.EPSILON");
        }
    }

    @Test
    void conversionMessages_shouldIncludeCommissionSourceOptions() throws Exception {
        String content = Files.readString(Path.of("src/main/resources/translation/messages.properties"));

        assertThat(content)
                .contains("conversion.commissionSource=Комиссию удерживать из")
                .contains("conversion.commissionSource.current=Исходной суммы")
                .contains("conversion.commissionSource.target=Полученной суммы");
    }

    @Test
    void conversionClientTemplate_shouldKeepMarketRateCreatePreviewBehavior() throws Exception {
        String content = templateContent("conversionClient.ftl");

        assertThat(content)
                .contains("$(\"#exchangeRate\").attr(\"disabled\", \"disabled\")")
                .contains("$(\"#exchangeRate\").val(\"\")")
                .contains("$(\"#resultSum\").val(\"\")");
    }

    @Test
    void editTemplate_shouldKeepExchangeRateEnabledForMarketRateExecution() throws Exception {
        String content = templateContent("edit.ftl");

        assertThat(content).doesNotContain("$(\"#exchangeRate\").attr(\"disabled\", \"disabled\")");
    }

    private EmployeePrincipalDto principal() {
        return EmployeePrincipalDto.builder()
                .id(7L)
                .email("client@example.com")
                .fullName("Client")
                .phone("000")
                .password("password")
                .enabled(true)
                .authorities(Collections.emptyList())
                .sidebars(Collections.emptyList())
                .build();
    }

    private ConversionForm validFiatForm(CommonReference currentCurrency, CommonReference targetCurrency) {
        ConversionForm form = new ConversionForm();
        form.setCurrentCurrency(currentCurrency);
        form.setTargetCurrency(targetCurrency);
        form.setCurrentSum("10.00");
        form.setExchangeRate("1.20");
        form.setMarketRate(false);
        form.setCurrentIsCrypto(false);
        form.setTargetIsCrypto(false);
        form.setReverseExchangeRate(false);
        form.setCommissionSource("TARGET");
        return form;
    }

    private void assertExchangeRateRejectedOnNonMarketForm(String exchangeRate) {
        HistoryRepository historyRepository = mock(HistoryRepository.class);
        ConversionFormValidator validator = new ConversionFormValidator(historyRepository);
        CommonReference currentCurrency = currency(10L, 2L);
        ConversionForm form = validFiatForm(currentCurrency, currency(11L, 2L));
        form.setExchangeRate(exchangeRate);
        when(historyRepository.getClientBankAvailableSum(7L, currentCurrency.getId()))
                .thenReturn(new BigDecimal("100.00"));
        authenticateEmployee(7L);

        BindingResult bindingResult = new BeanPropertyBindingResult(form, "domain");
        validator.validate(form, bindingResult);

        assertThat(bindingResult.getFieldError("exchangeRate")).isNotNull();
        assertThat(bindingResult.getFieldError("exchangeRate").getCode()).isEqualTo("incorrect-amount");
    }

    private void assertRequiredMarketRateExchangeRateRejected(String exchangeRate) {
        HistoryRepository historyRepository = mock(HistoryRepository.class);
        ConversionFormValidator validator = new ConversionFormValidator(historyRepository);
        CommonReference currentCurrency = currency(10L, 2L);
        ConversionForm form = validFiatForm(currentCurrency, currency(11L, 2L));
        form.setMarketRate(true);
        form.setExchangeRate(exchangeRate);
        form.setExchangeRateRequired(true);
        when(historyRepository.getClientBankAvailableSum(7L, currentCurrency.getId()))
                .thenReturn(new BigDecimal("100.00"));
        authenticateEmployee(7L);

        BindingResult bindingResult = new BeanPropertyBindingResult(form, "domain");
        validator.validate(form, bindingResult);

        assertThat(bindingResult.getFieldError("exchangeRate")).isNotNull();
        assertThat(bindingResult.getFieldError("exchangeRate").getCode()).isEqualTo("incorrect-amount");
    }

    private String templateContent(String fileName) throws Exception {
        return Files.readString(Path.of("src/main/resources/templates/conversion", fileName));
    }

    private CommonReference currency(Long id, Long typeId) {
        CommonReferenceType type = new CommonReferenceType();
        ReflectionTestUtils.setField(type, "id", typeId);
        type.setTitle("Type " + typeId);
        CommonReference currency = new CommonReference();
        ReflectionTestUtils.setField(currency, "id", id);
        currency.setTitle("Currency " + id);
        currency.setCode("CUR" + id);
        currency.setType(type);
        return currency;
    }

    private void authenticateEmployee(Long id) {
        Employee employee = new Employee();
        ReflectionTestUtils.setField(employee, "id", id);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(employee, null, Collections.emptyList()));
    }
}
