<#import "/spring.ftl" as spring/>

<#macro head title>
<head>
<meta charset="utf-8">
<meta http-equiv="X-UA-Compatible" content="IE=edge">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>
    <@spring.message "application.name"/>
    <#list title as k,v>
        | <@spring.message v/>
    </#list>
</title>

<!-- Global stylesheets -->
<link href="https://fonts.googleapis.com/css?family=Roboto:400,300,100,500,700,900" type="text/css">
<link href="/assets/css/icons/icomoon/styles.css" rel="stylesheet" type="text/css">
<link href="/assets/css/icons/fontawesome/styles.min.css" rel="stylesheet" type="text/css">
<link href="/assets/css/bootstrap.css" rel="stylesheet" type="text/css">
<link href="/assets/css/core.css" rel="stylesheet" type="text/css">
<link href="/assets/css/components.css" rel="stylesheet" type="text/css">
<link href="/assets/css/colors.css" rel="stylesheet" type="text/css">
<link href="/assets/css/app.css" rel="stylesheet" type="text/css">
<link href="/assets/css/body.css" rel="stylesheet" type="text/css">
<!-- /global stylesheets -->

<!-- Core JS files -->
<script type="text/javascript" src="/assets/js/core/libraries/jquery.min.js"></script>
<script type="text/javascript" src="/assets/js/core/libraries/bootstrap.min.js"></script>
<script type="text/javascript" src="/assets/js/core/libraries/jquery.mask.min.js"></script>
<script type="text/javascript" src="/assets/js/core/libraries/jquery_ui/core.min.js"></script>
<script type="text/javascript" src="/assets/js/core/libraries/jquery_ui/effects.min.js"></script>
<script type="text/javascript" src="/assets/js/core/libraries/jquery_ui/interactions.min.js"></script>
<!-- /core JS files -->

<!-- plugin JS files -->
<script type="text/javascript" src="/assets/js/plugins/loaders/blockui.min.js"></script>
<script type="text/javascript" src="/assets/js/plugins/loaders/pace.min.js"></script>
<script type="text/javascript" src="/assets/js/plugins/ui/nicescroll.min.js"></script>
<script type="text/javascript" src="/assets/js/plugins/ui/drilldown.js"></script>
<script type="text/javascript" src="/assets/js/plugins/notifications/sweet_alert.min.js"></script>
<!-- plugin JS files -->

<#--Datatable-->
<script type="text/javascript" src="/assets/js/plugins/tables/datatables/datatables.min.js"></script>
<script type="text/javascript" src="/assets/js/plugins/tables/datatables/extensions/select.min.js"></script>
<script type="text/javascript" src="/assets/js/plugins/tables/datatables/extensions/buttons.min.js"></script>
<script type="text/javascript" src="/assets/js/plugins/tables/datatables/extensions/col_reorder.min.js"></script>
<#--Datatable-->

<#--Time and pickers-->
<script type="text/javascript" src="/assets/js/plugins/pickers/anytime.min.js"></script>
<script type="text/javascript" src="/assets/js/plugins/ui/moment/moment.min.js"></script>
<script type="text/javascript" src="/assets/js/plugins/pickers/daterangepicker.js"></script>
<#--Time and pickers-->

<#--Forms-->
<script type="text/javascript" src="/assets/js/plugins/forms/selects/select2.min.js"></script>
<script type="text/javascript" src="/assets/js/plugins/forms/styling/uniform.min.js"></script>
<script type="text/javascript" src="/assets/js/plugins/forms/styling/switch.min.js"></script>
<script type="text/javascript" src="/assets/js/plugins/forms/validation/validate.min.js"></script>
<script type="text/javascript" src="/assets/js/plugins/notifications/pnotify.min.js"></script>
<script type="text/javascript" src="/assets/js/plugins/forms/wizards/stepy.min.js"></script>
<#--Forms-->

<script type="text/javascript" src="/assets/js/core/vue-components/vue.js"></script>
<script type="text/javascript" src="/assets/js/core/vue-components/prisoner/fast-view.js"></script>
<script type="text/javascript" src="/assets/js/core/vue-components/timer.js"></script>

<script type="text/javascript" src="/assets/js/core/money-format.js?v=20260429-2"></script>
<script type="text/javascript" src="/assets/js/core/money-decimal.js?v=20260516-1"></script>
<script type="text/javascript" src="/assets/js/core/app.js?v=20260429-1"></script>

<#--Form validate override-->
<script>
    (function ($) {
        jQuery.extend(jQuery.validator.messages, {
            required: "<@spring.message 'validation.form.required-field' />",
            remote: "Please fix this field.",
            email: "Please enter a valid email address.",
            url: "Please enter a valid URL.",
            date: "Please enter a valid date.",
            dateISO: "Please enter a valid date (ISO).",
            number: "Please enter a valid number.",
            digits: "Please enter only digits.",
            creditcard: "Please enter a valid credit card number.",
            equalTo: "Please enter the same value again.",
            accept: "Please enter a value with a valid extension.",
            maxlength: jQuery.validator.format("Please enter no more than {0} characters."),
            minlength: jQuery.validator.format("Please enter at least {0} characters."),
            rangelength: jQuery.validator.format("Please enter a value between {0} and {1} characters long."),
            range: jQuery.validator.format("Please enter a value between {0} and {1}."),
            max: jQuery.validator.format("Please enter a value less than or equal to {0}."),
            min: jQuery.validator.format("Please enter a value greater than or equal to {0}.")
        });
        $.fn.lasronValidate = function () {
            let rules = {};
            let messages = {};

            $(this).find("input").each(function () {
                let inputRules = {
                    required: $(this).prop('required'),
                    email: (String($(this).attr("type")).indexOf('email') > -1)
                };
                if ($(this).attr("inputmode") === "decimal" && window.MoneyFormat) {
                    inputRules.normalizer = function (value) {
                        return MoneyFormat.formatPlainDecimal(value, 8, 2);
                    };
                }
                rules[$(this).attr("name")] = inputRules;
                messages[$(this).attr("name")] = (($(this).prop('required'))
                        ? "<@spring.message 'validation.form.required-field' />"
                        : "")
                        + ((String($(this).attr("name")).indexOf('email') === -1)
                                ? ""
                                : " <@spring.message 'validation.form.input-valid-email' />")
                        + ((String($(this).attr("name")).indexOf('applicantInn') === -1)
                                ? ""
                                : " <@spring.message 'validation.form.required-field-pin' />")
            });

            $(this).find("textarea").each(function () {
                rules[$(this).attr("name")] = {
                    required: $(this).prop('required'),
                    minlength: 2,
                    maxlength: 60000
                };
                messages[$(this).attr("name")] = (($(this).prop('required'))
                        ? "<@spring.message 'validation.form.required-field' />"
                        : "");
            });

            $(this).find("select").each(function () {
                rules[$(this).attr("name")] = {
                    required: $(this).prop('required')
                };
                messages[$(this).attr("name")] = (($(this).prop('required'))
                        ? "<@spring.message 'validation.form.select' />"
                        : "");
            });

            $(this).find("file").each(function () {
                rules[$(this).attr("name")] = {
                    required: $(this).prop('required')
                };
                messages[$(this).attr("name")] = (($(this).prop('required'))
                        ? "<@spring.message 'validation.form.required-field' />"
                        : "");
            });

            validateOptions = {
                ignore: 'input[type=hidden], .select2-search__field',
                rules: rules,
                messages: messages,
                errorPlacement: function (error, element) {

                    // Styled checkboxes, radios, bootstrap switch
                    if (element.parents('div').hasClass("checker") || element.parents('div').hasClass("choice") || element.parent().hasClass('bootstrap-switch-container')) {
                        if (element.parents('label').hasClass('checkbox-inline') || element.parents('label').hasClass('radio-inline')) {
                            error.appendTo(element.parent().parent().parent().parent());
                        }
                        else {
                            error.appendTo(element.parent().parent().parent().parent().parent());
                        }
                    }

                    // Unstyled checkboxes, radios
                    else if (element.parents('div').hasClass('checkbox') || element.parents('div').hasClass('radio')) {
                        error.appendTo(element.parent().parent().parent());
                    }

                    // Input with icons and Select2
                    else if (element.parents('div').hasClass('has-feedback') || element.hasClass('select2-hidden-accessible')) {
                        error.appendTo(element.parent());
                    }

                    // Inline checkboxes, radios
                    else if (element.parents('label').hasClass('checkbox-inline') || element.parents('label').hasClass('radio-inline')) {
                        error.appendTo(element.parent().parent());
                    }

                    // Input group, styled file input
                    else if (element.parent().hasClass('uploader') || element.parents().hasClass('input-group')) {
                        error.appendTo(element.parent().parent());
                    }

                    // Input group, styled file input
                    else if (element.prop("tagName") === "TEXTAREA") {
                        error.appendTo(element.parent());
                    }

                    else {
                        error.insertAfter(element);
                    }

                },
                submitHandler: function (form) {
                    form.submit();
                }
            }

            this.validate(validateOptions);
        }

    }(jQuery))
    window.onload = function() {
        $.each($('li.nav-item'), function (){
            $(this).removeClass('active')
            $(this).find('.nav-link').removeClass('active')
            if ($(this).find('a').attr('href') === window.location.pathname){
                $(this).addClass('active')
                $(this).find('.nav-link').addClass('active')
            }
        })
        $.each($('.custom-navs li'), function (){
            $(this).removeClass('active')
            if (window.location.pathname.includes($(this).find('a').attr('href'))){
                $(this).addClass('active')
            }
        })
        $.each($('.custom-a'), function (){
            $(this).removeClass('active')
            if (window.location.pathname === $(this).attr('href')){
                $(this).addClass('active')
            }
        })
    };
</script>
<script>
    maxFileSizeInBytes = #{maxFileSizeInBytes};
    $(function() {
        $('input[type=file]').change(function() {
            console.log('change event')
            if ($(this).val().indexOf("..") > 0) {
                swal({
                    title: "<@spring.message "error.title"/>",
                    text: "<@spring.message "error.fileNameContainsDoubleDot"/>",
                    type: "error"
                });
                $(this).val(null).trigger('change');
            } else {
                let sizeOfFiles = 0;
                let inputFiles = $("form input[type=file]");
                for (let key in inputFiles){
                    if (inputFiles[key] && inputFiles[key].files && inputFiles[key].files[0]){
                        sizeOfFiles += inputFiles[key].files[0].size;
                    }
                }
                if (maxFileSizeInBytes && sizeOfFiles > maxFileSizeInBytes) {
                    $(this).val(null).trigger('change');
                    swal({
                        title: "<@spring.message "error.title"/>",
                        text: "<@spring.message "error.fileMaxSizeExceed"/>",
                        type: "error"
                    });
                }
            }
        });
    });
</script>
<#--Form validate override-->

<#setting datetime_format = "iso">

</head>
</#macro>

<#macro userbar title="" arr={}>
<nav class="navbar main-nav navbar-light bg-light custom-shadow">
    <div class="container-fluid">
        <a class="main-title" href="#"><@spring.message title/></a>
        <div class="navbar navbar-nav navbar-right  ms-auto">
           <div class="dropdown dropdown-user ">
                <a class="dropdown-toggle custom-a " data-toggle="dropdown">
                    <img src="/assets/images/placeholder.jpg" alt="">
                    <span>${user.fullName}</span>
                    <i class="caret"></i>
                </a>
                <ul class="dropdown-menu dropdown-menu-right">
                    <li class="divider"></li>
                    <li><a href="/auth/logout"><i class="icon-switch2"></i>Выход</a></li>
                </ul>
            </div>
        </div>
    </div>
</nav>

<div class="page-title">
    <#if arr?has_content >
        <h4 style="padding-left: 25px">
            <i class="icon-arrow-left52 position-left" style="cursor: pointer" onclick="history.back()"></i>
            <span class="back-link breadcrumb-caret position-right">
            <#list arr as k,v>
                <span class="back-links">
                    <a href="${k}" class="back-link" style="text-decoration: none">
                        <@spring.message v/>
                    </a>
                </span>
            </#list>
        </span>
        </h4>
    </#if>
</div>
</#macro>

<#macro navbar>

         <div class="sidebar sidebar-scroll" id="scroll-1" data-background-color="white" data-active-color="danger">
                 <#if user.hasRole("ROLE_ADMIN")>
                    <div class="ribbon">
                        <small>АДМИН</small>
                    </div>
                </#if>
                <div class="sidebar-wrapper">
                    <ul class="navbar-nav">
                        <br/>
                        <#if user.hasRole("ROLE_CLIENT")>
                        <li class="nav-item">
                            <a href="/" class="nav-link">
                                <i class="nav-icon icon-home position-left"></i>
                                Главная
                            </a>
                        </li>
                        </#if>
                        <#if user.hasRole("ROLE_ADMIN")>
                        <li class="nav-item">
                            <a href="/employee" class="nav-link">
                                <i class="nav-icon icon-user position-left"></i>
                                Клиенты
                            </a>
                        </li>
                        </#if>
                         <li class="nav-item">
                            <a href="/expulsion" class="nav-link">
                                <i class="nav-icon icon-user position-left"></i>
                                Выписка
                            </a>
                        </li>
                        <#if user.hasRole("ROLE_ADMIN")>
                        <li class="nav-item">
                            <a href="/common-reference" class="nav-link">
                            <i class="nav-icon icon-list2 position-left"></i>
                                Справочники
                            </a>
                        </li>
                        <li class="nav-item">
                            <a href="/commissions" class="nav-link">
                            <i class="nav-icon icon-sync position-left"></i>
                            Комиссии
                            </a>
                        </li>
                        </#if>
                        <li class="nav-item">
                            <a href="/requisites/bank" class="nav-link">
                            <i class="nav-icon icon-cash3 position-left"></i>
                            Банковские данные
                            </a>
                        </li>
                        <li class="nav-item">
                            <a href="/requisites/crypto" class="nav-link">
                            <i class="nav-icon icon-coin-dollar position-left"></i>
                            Реквизиты криптокошелька
                            </a>
                        </li>
                        <li class="nav-item">
                            <a href="/conversion/new" class="nav-link">
                            <i class="nav-icon icon-sync position-left"></i>
                            Заявки на конвертацию
                            </a>
                            <span class="badge badge-purple sidebar-counter" data-count-href="/api/conversion/new/count">0</span>
                        </li>
                        <li class="nav-item">
                            <a class="nav-link" data-toggle="dropdown">
                            Валюта
                            </a>
                        </li>
                        <li class="nav-item">
                            <a href="/input" class="nav-link">
                            <i class="nav-icon icon-list2 position-left"></i>
                            Ввод
                            </a>
                            <span class="badge badge-purple sidebar-counter" data-count-href="/api/input/count">0</span>
                        </li>

                        <li class="nav-item">
                            <a href="/output" class="nav-link">
                            <i class="nav-icon icon-list2 position-left"></i>
                            Вывод
                            </a>
                            <span class="badge badge-purple sidebar-counter" data-count-href="/api/output/count">0</span>
                        </li>
                        <li class="nav-item">
                            <a class="nav-link" data-toggle="dropdown">
                            Крипта
                            </a>
                        </li>
                        <li class="nav-item">
                            <a href="/crypto/input" class="nav-link">
                            <i class="nav-icon icon-list2 position-left"></i>
                            Ввод
                            </a>
                            <span class="badge badge-purple sidebar-counter" data-count-href="/api/crypto/input/count">0</span>
                        </li>
                        <li class="nav-item">
                            <a href="/crypto/output" class="nav-link">
                            <i class="nav-icon icon-list2 position-left"></i>
                            Вывод
                            </a>
                            <span class="badge badge-purple sidebar-counter" data-count-href="/api/crypto/output/count">0</span>
                        </li>
                    </ul>
                </div>
            </div>
</#macro>

<#macro pageHeader arr>
<div class="page-header">
    <div class="page-header-content">
        <div class="page-title">
            <#list arr as k,v>
                <#assign pageTitle = v/>
            </#list>
            <h4 style="padding-left: 25px">
                <i class="icon-arrow-left52 position-left" style="cursor: pointer" onclick="history.back()"></i>
                <@spring.message pageTitle/>
            </h4>

            <ul class="breadcrumb breadcrumb-caret position-right">
                <#list arr as k,v>
                    <li>
                        <a href="${k}">
                            <@spring.message v/>
                        </a>
                    </li>
                </#list>
            </ul>
        </div>
    </div>
</#macro>

<#macro content>
    <#if error?? && error?has_content>
    <div class="container">
        <div class="row">
            <div class="col-md-12">
                <div class="alert bg-danger text-center">
                    <button type="button" class="close" data-dismiss="alert"><span>×</span><span
                            class="sr-only">Close</span>
                    </button>
                    <span class="text-semibold">Внимание!</span>
                    ${error}
                </div>


            </div>
        </div>
    </div>
    </#if>
    <#if createReasons?has_content>
    <div class="navbar navbar-default navbar-component">
        <div class="navbar-collapse collapse" id="navbar-content">
            <ul class="nav navbar-nav">
                <li>
                    <div class="dropdown" style="padding-top: 5px">
                        <button class="btn btn-primary dropdown-toggle" type="button" data-toggle="dropdown">
                            <i class="icon-user-plus position-left"></i>
                            <@spring.message "action.create"/>
                            <span class="caret"></span>
                        </button>
                        <ul class="dropdown-menu">
                            <#list createReasons as reason>
                                <li><a href="${reason.action}">${reason.title}</a></li>
                            </#list>
                        </ul>
                    </div>
                </li>
            </ul>
        </div>
    </div>
    </#if>

    <div class="page-container">
        <div class="page-content">

            <div class="content-wrapper">
                <div class="row">
                    <#if sidebarItems?has_content>
                    <div class="col-md-9">
                        <#nested />
                    </div>
                    <div class="col-md-3">
                        <@sidebar sidebarItems/>
                    </div>
                        <#else>
                        <div class="col-md-12">
                            <#nested />
                        </div>
                    </#if>
                </div>
            </div>
        </div>
    </div>

</#macro>

<#macro sidebar sidebarItems>
     <div class="sidebar-main sidebar-default">
         <div class="sidebar-content">
             <div class="sidebar-category sidebar-category-visible">
                 <div class="category-title h6">
                     <span>Навигация</span>
                 </div>
                 <div class="category-content no-padding">
                     <ul class="navigation navigation-main navigation-accordion">
                         <#list sidebarItems as item>
                             <li class="custom-li">
                                 <a class="custom-a" href="${item.href!""}">
                                     <i class="${item.icon!"icon-list2"}"></i> ${item.title!""}
                                     <#if item.countHref?has_content>
                                         <span class="badge badge-default sidebar-counter"
                                               data-count-href="${item.countHref}">
                                             0
                                         </span>
                                     </#if>
                                 </a>
                             </li>
                         </#list>
                     </ul>
                 </div>
             </div>
         </div>
     </div>
</#macro>

<#macro render breadcrumb={} title={} pageTitle="">
    <!DOCTYPE html>
    <html lang="en">
    <@head title/>
    <body>
        <div class="wrapper">
            <@navbar/>
            <div class="main-content content">
                <@userbar pageTitle breadcrumb/>
                <@content>
                    <#nested/>

                </@content>

            </div>
        </div>
    </body>
    </html>
</#macro>
