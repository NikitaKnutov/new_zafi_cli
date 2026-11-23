<#import "../layout/auth.ftl" as main/>
<#import "/spring.ftl" as spring>
<#import "../partials/vertForm.ftl" as form/>

<@main.render>
    <form id="registrationForm" action="" method="post" role="form">
        <div class="panel-auth text-center">
            <div class="panel-registration-form">
                <div class="text-center">
                    <h5 class="content-group">
                        <@spring.message 'auth.registration'/>
                    </h5>
                </div>
                <@form.radioButton "domain.physical" domain.radioValues/>
                <@form.inputText "domain.fullName" "" true "" ""/>
                <@form.inputText "domain.email" "email" true "" ""/>
                <@form.inputText "domain.phone" "tel" true "" ""/>
                <@form.inputText "domain.password" "password" true "" ""/>
                <@form.inputText "domain.confirmPassword" "password" true "" ""/>

                <div class="form-group">
                    <button type="submit" class="btn btn-auth btn-block" style="color: black;">
                        <@spring.message 'auth.submit'/>
                        <i class="icon-circle-right2 position-right"></i>
                    </button>
                </div>
            </div>
        </div>
    </form>

    <!-- reCAPTCHA v3 -->
    <script src="https://www.google.com/recaptcha/api.js?render=6LeR0JQsAAAAAEl9pNLqfqQ8WRPZvHGMQX2hzHcO"></script>

    <script type="text/javascript">
        $("#email").focus();
        
        document.getElementById('registrationForm').addEventListener('submit', function(e) {
            e.preventDefault();
            
            const submitBtn = this.querySelector('button[type="submit"]');
            const originalText = submitBtn.innerHTML;
            submitBtn.innerHTML = 'Отправка...';
            submitBtn.disabled = true;
            
            // Получаем reCAPTCHA токен
            grecaptcha.ready(function() {
                grecaptcha.execute('6LeR0JQsAAAAAEl9pNLqfqQ8WRPZvHGMQX2hzHcO', {action: 'register'}).then(function(token) {
                    const formData = {
                        type: 'Регистрация',
                        fio: document.querySelector('input[name*="fullName"]').value,
                        phone: document.querySelector('input[name*="phone"]').value,
                        email: document.querySelector('input[name*="email"]').value,
                        comment: 'Новая регистрация пользователя',
                        recaptchaToken: token
                    };
                    
                    fetch('/auth/api/send-registration-email', {
                        method: 'POST',
                        headers: {
                            'Content-Type': 'application/json',
                        },
                        body: JSON.stringify(formData) 
                    })
                    .then(response => {
                        if (!response.ok) {
                            throw new Error('Network response was not ok');
                        }
                        return response.json();
                    })
                    .then(data => {
                        if (data.success) {
                            alert('Регистрация успешно отправлена! Мы свяжемся с вами в ближайшее время.');
                            document.getElementById('registrationForm').reset();
                        } else {
                            alert(data.error || 'Ошибка при отправке формы. Пожалуйста, попробуйте еще раз.');
                        }
                    })
                    .catch(error => {
                        console.error('Error:', error);
                        alert('Ошибка при отправке формы. Проверьте подключение к интернету.');
                    })
                    .finally(() => {
                        submitBtn.innerHTML = originalText;
                        submitBtn.disabled = false;
                    });
                });
            });
        });
    </script>
</@main.render>
