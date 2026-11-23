<#import "/spring.ftl" as spring/>
<#import "../layout/main.ftl" as main/>
<#import "../partials/form.ftl" as form/>

<#assign arr = {"/" : 'conversion', "#" : 'action.conversion'} />

<@main.render arr arr "conversion">
    <div class="row">
        <div class="col-md-12">
            <#if user.hasRole("ROLE_CLIENT")>
                <div class="row text-center panel">
                    <div class="panel-body">
                        <h4 class="text-left">Валюта</h4>
                        <table class="table">
                            <thead>
                            <tr>
                                <th>Валюта</th>
                                <th>Доступный баланс</th>
                                <th>Сумма в Блоке</th>
                                <th>Всего</th>
                            </tr>
                            </thead>
                            <tbody>
                            <#if bankAccounts.collection?has_content>
                                <#list bankAccounts.collection as item >
                                    <#if item.sum?? && item.sum?string != "">
                                        <tr>
                                            <th>${item.currency.title}</th>
                                            <th>${item.availableSum}</th>
                                            <th>${item.blockedSum}</th>
                                            <th>${item.sum}</th>
                                        </tr>
                                    </#if>
                                </#list>
                            </#if>
                            </tbody>
                        </table>
                        <hr class="hr-condensed"/>

                        <h4 class="text-left">Криптовалюта</h4>
                        <table class="table">
                            <thead>
                            <tr>
                                <th>Валюта</th>
                                <th>Доступный баланс</th>
                                <th>Сумма в Блоке</th>
                                <th>Всего</th>
                            </tr>
                            </thead>
                            <tbody>
                            <#if purseAccounts.collection?has_content >
                                <#list purseAccounts.collection as item >
                                    <#if item.sum?? && item.sum?string != "">
                                        <tr>
                                            <th>${item.currency.title}</th>
                                            <th>${item.availableSum}</th>
                                            <th>${item.blockedSum}</th>
                                            <th>${item.sum}</th>
                                        </tr>
                                    </#if>
                                </#list>
                            </#if>
                            </tbody>
                        </table>
                    </div>

                </div>
            </#if>
            <@form.print "/conversion/client" "action.conversion">
                <input type="hidden" id="conversion-confirmed" name="confirmed" value="false"/>
                <@spring.formHiddenInput "domain.type" />
                <div class="row">
                    <div class="col-md-5">
                        <@form.checkBox "domain.currentIsCrypto" true/>
                        <@form.checkBox "domain.reverseExchangeRate" true/>
                        <@form.select2 "domain.currentCurrency" "/reference/common-reference?type=2" "" "" true/>
                        <@form.inputText "domain.currentSum" "text" true "" "inputmode=decimal min=0"/>
                        <@form.checkBox "domain.marketRate"  true/>
                        <@form.inputText "domain.exchangeRate" "text" true "" "inputmode=decimal min=0"/>
                    </div>
                    <div class="col-md-1">
                        <i data-arrow class="icon-arrow-right7" style="font-size: 50px!important;"></i>
                    </div>
                    <div class="col-md-5">
                        <@form.checkBox "domain.targetIsCrypto"  true/>
                        <@form.select2 "domain.targetCurrency" "/reference/common-reference?type=2" "" "" true/>
                        <#assign commissionSourceCurrent = domain.commissionSource?? && domain.commissionSource == "CURRENT">
                        <#assign commissionSourceTarget = !domain.commissionSource?? || domain.commissionSource == "TARGET">
                        <div id="commissionSourceGroup" class="form-group">
                            <@spring.bind "domain.commissionSource"/>
                            <label class="control-label col-sm-4"><@spring.message "conversion.commissionSource"/>:</label>
                            <div class="col-sm-8">
                                <label class="radio-inline">
                                    <input type="radio" name="commissionSource" value="CURRENT" class="styled" <#if commissionSourceCurrent>checked="checked"</#if>/>
                                    <@spring.message "conversion.commissionSource.current"/>
                                </label>
                                <label class="radio-inline">
                                    <input type="radio" name="commissionSource" value="TARGET" class="styled" <#if commissionSourceTarget>checked="checked"</#if>/>
                                    <@spring.message "conversion.commissionSource.target"/>
                                </label>
                                <@spring.showErrors "<br>" "text-danger" />
                            </div>
                        </div>
                        <@form.inputText "domain.resultSum" "text" false "" "inputmode=decimal readonly min=0"/>
                    </div>
                </div>
            </@form.print>
        </div>
    </div>
    <script>
        function formatConversionDisplay(value) {
            return MoneyDecimal.formatDisplay(value, 8, 2);
        }

        function formatConversionSubmit(value) {
            return MoneyDecimal.formatPlain(value, 8, 2);
        }

        function setCommissionSource(source) {
            $("input[name='commissionSource'][value='" + source + "']").prop("checked", true);
        }

        function updateCommissionSourceVisibility() {
            const currentIsCrypto = $("#currentIsCrypto").is(":checked");
            const targetIsCrypto = $("#targetIsCrypto").is(":checked");
            const group = $("#commissionSourceGroup");

            if (!currentIsCrypto && !targetIsCrypto) {
                group.show();
                if ($("input[name='commissionSource']:checked").length === 0) {
                    setCommissionSource("TARGET");
                }
                return;
            }

            group.hide();
            if (!currentIsCrypto && targetIsCrypto) {
                setCommissionSource("CURRENT");
            } else if (currentIsCrypto && !targetIsCrypto) {
                setCommissionSource("TARGET");
            }
        }

        function getCommissionSource() {
            const currentIsCrypto = $("#currentIsCrypto").is(":checked");
            const targetIsCrypto = $("#targetIsCrypto").is(":checked");

            if (!currentIsCrypto && targetIsCrypto) {
                return "CURRENT";
            }
            if (currentIsCrypto && !targetIsCrypto) {
                return "TARGET";
            }
            if (!currentIsCrypto && !targetIsCrypto) {
                return $("input[name='commissionSource']:checked").val() || "TARGET";
            }
            return null;
        }

        function calculateResult() {
            var result = MoneyDecimal.calculateConversionResult({
                currentSum: $("#currentSum").val(),
                exchangeRate: $("#exchangeRate").val(),
                currentIsCrypto: $("#currentIsCrypto").is(":checked"),
                targetIsCrypto: $("#targetIsCrypto").is(":checked"),
                reverseExchangeRate: $("#reverseExchangeRate").is(":checked"),
                commissionSource: getCommissionSource()
            });

            if (!result) {
                $("#resultSum").val("");
                return;
            }

            $("#resultSum").val(formatConversionDisplay(result.resultSum));
        }

        function prepareConversionFormData() {
            $("#currentSum").val(formatConversionSubmit($("#currentSum").val()));
            $("#exchangeRate").val(formatConversionSubmit($("#exchangeRate").val()));
            $("#resultSum").val(formatConversionSubmit($("#resultSum").val()));
        }

        function restoreConversionDisplayData(values) {
            $("#currentSum").val(values.currentSum);
            $("#exchangeRate").val(values.exchangeRate);
            $("#resultSum").val(values.resultSum);
        }

        $("#currentSum, #exchangeRate").on("input change", calculateResult);
        $("input[name='commissionSource']").change(calculateResult);

        $("#currentIsCrypto").change(function () {
            $("#select-id-domain-currentCurrency").val("").trigger("change")
            if ($(this).is(":checked")) {
                select2domaincurrentCurrency = "/reference/client-purse";
            } else {
                select2domaincurrentCurrency = "/reference/client-currency";
            }
            updateCommissionSourceVisibility();
            calculateResult();
        })

        $("#targetIsCrypto").change(function () {
            $("#select-id-domain-targetCurrency").val("").trigger("change")
            if ($(this).is(":checked")) {
                select2domaintargetCurrency = "/reference/common-reference?type=4";
            } else {
                select2domaintargetCurrency = "/reference/common-reference?type=2";
            }
            updateCommissionSourceVisibility();
            calculateResult();
        })

        $("#reverseExchangeRate").change(function () {
            if ($(this).is(":checked")) {
                $("[data-arrow]").removeClass("icon-arrow-right7")
                $("[data-arrow]").addClass("icon-arrow-left7")
            } else {
                $("[data-arrow]").addClass("icon-arrow-right7")
                $("[data-arrow]").removeClass("icon-arrow-left7")
            }
            calculateResult();
        })

        $("#marketRate").change(function () {
            if ($(this).is(":checked")) {
                $("#exchangeRate").attr("disabled", "disabled")
                $("#exchangeRate").val("")
                $("#resultSum").val("")
            } else {
                $("#exchangeRate").attr("disabled", false)
                $("#exchangeRate").val("")
                $("#resultSum").val("")
            }
        })

        if ($("#marketRate").is(":checked")) {
            $("#exchangeRate").attr("disabled", "disabled")
            $("#exchangeRate").val("")
        } else {
            $("#exchangeRate").attr("disabled", false)
            $("#exchangeRate").val("")
        }

        if ($("#currentIsCrypto").is(":checked")) {
            select2domaincurrentCurrency = "/reference/common-reference?type=4";
            $("#select-id-domain-currentBankRequisites").attr("disabled", "disabled")
            $("#select-id-domain-currentBankRequisites").parents(".form-group").hide()
            $("#select-id-domain-currentCryptoRequisites").attr("disabled", false)
            $("#select-id-domain-currentCryptoRequisites").parents(".form-group").show()
        } else {
            select2domaincurrentCurrency = "/reference/common-reference?type=2";
            $("#select-id-domain-currentBankRequisites").attr("disabled", false)
            $("#select-id-domain-currentBankRequisites").parents(".form-group").show()
            $("#select-id-domain-currentCryptoRequisites").attr("disabled", "disabled")
            $("#select-id-domain-currentCryptoRequisites").parents(".form-group").hide()
        }

        $("#select-id-domain-targetCryptoRequisites").parents(".form-group").hide()
        $("#targetIsCrypto").change(function () {
            $("#select-id-domain-targetBankRequisites").val("").trigger("change")
            $("#select-id-domain-targetCryptoRequisites").val("").trigger("change")
            $("#select-id-domain-targetCurrency").val("").trigger("change")
            if ($(this).is(":checked")) {
                select2domaintargetCurrency = "/reference/common-reference?type=4";
                $("#select-id-domain-targetBankRequisites").attr("disabled", "disabled")
                $("#select-id-domain-targetBankRequisites").parents(".form-group").hide()
                $("#select-id-domain-targetCryptoRequisites").attr("disabled", false)
                $("#select-id-domain-targetCryptoRequisites").parents(".form-group").show()
            } else {
                select2domaintargetCurrency = "/reference/common-reference?type=2";
                $("#select-id-domain-targetBankRequisites").attr("disabled", false)
                $("#select-id-domain-targetBankRequisites").parents(".form-group").show()
                $("#select-id-domain-targetCryptoRequisites").attr("disabled", "disabled")
                $("#select-id-domain-targetCryptoRequisites").parents(".form-group").hide()
            }
            updateCommissionSourceVisibility();
            calculateResult();
        })

        if ($("#targetIsCrypto").is(":checked")) {
            select2domaintargetCurrency = "/reference/common-reference?type=4";
            $("#select-id-domain-targetBankRequisites").attr("disabled", "disabled")
            $("#select-id-domain-targetBankRequisites").parents(".form-group").hide()
            $("#select-id-domain-targetCryptoRequisites").attr("disabled", false)
            $("#select-id-domain-targetCryptoRequisites").parents(".form-group").show()
        } else {
            select2domaintargetCurrency = "/reference/common-reference?type=2";
            $("#select-id-domain-targetBankRequisites").attr("disabled", false)
            $("#select-id-domain-targetBankRequisites").parents(".form-group").show()
            $("#select-id-domain-targetCryptoRequisites").attr("disabled", "disabled")
            $("#select-id-domain-targetCryptoRequisites").parents(".form-group").hide()
        }

        var conversionForm = $("form");
        var conversionSubmit = conversionForm.find("button[type='submit']");
        conversionSubmit.attr("type", "button");
        conversionSubmit.on("click", function (event) {
            event.preventDefault();
            var displayValues = {
                currentSum: $("#currentSum").val(),
                exchangeRate: $("#exchangeRate").val(),
                resultSum: $("#resultSum").val()
            };
            prepareConversionFormData();
            if (conversionForm.valid && !conversionForm.valid()) {
                restoreConversionDisplayData(displayValues);
                return false;
            }

            swal({
                title: "Подтвердить заявку?",
                text: "Заявка уйдет в обработку после подтверждения.",
                type: "warning",
                showCancelButton: true,
                confirmButtonText: "Подтвердить",
                cancelButtonText: "Отмена",
                closeOnConfirm: true
            }, function (isConfirm) {
                if (isConfirm) {
                    $("#conversion-confirmed").val("true");
                    conversionForm[0].submit();
                } else {
                    restoreConversionDisplayData(displayValues);
                }
            });
            return false;
        });

        conversionForm.on("submit", function (event) {
            if ($("#conversion-confirmed").val() !== "true") {
                event.preventDefault();
                return false;
            }
            prepareConversionFormData();
            return true;
        });

        updateCommissionSourceVisibility();
        calculateResult();
    </script>
</@main.render>
