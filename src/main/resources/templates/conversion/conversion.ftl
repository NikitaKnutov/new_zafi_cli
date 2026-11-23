<#import "/spring.ftl" as spring/>
<#import "../layout/main.ftl" as main/>
<#import "../partials/form.ftl" as form/>

<#assign arr = {"/" : 'conversion', "#" : 'action.conversion'} />

<@main.render arr arr "conversion">
    <div class="row">
        <div class="col-md-12">
            <@form.print "" "action.conversion">
                <div class="row">
                    <div class="col-md-5">
                        <@form.checkBox "domain.currentIsCrypto" true/>
                        <@form.checkBox "domain.reverseExchangeRate" true/>
                        <@form.select2 "domain.currentBankRequisites" "/reference/broker/bank/requisites" domain.bankRequisites!"" "" true/>
                        <@form.select2 "domain.currentCryptoRequisites" "/reference/broker/crypto/requisites" domain.clientBankRequisites!"" "disabled" true/>
                        <@form.select2 "domain.currentCurrency" "/reference/common-reference?type=2" "" "" true/>
                        <@form.inputText "domain.currentSum" "text" true "" "inputmode=decimal min=0 step=any"/>
                        <@form.inputText "domain.exchangeRate" "text" true "" "inputmode=decimal min=0 step=any"/>
                    </div>
                    <div class="col-md-1">
                        <i data-arrow class="icon-arrow-right7" style="font-size: 50px!important;"></i>
                    </div>
                    <div class="col-md-5">
                        <@form.checkBox "domain.targetIsCrypto"  true/>
                        <@form.select2 "domain.targetBankRequisites" "/reference/broker/bank/requisites" domain.bankRequisites!"" "" true/>
                        <@form.select2 "domain.targetCryptoRequisites" "/reference/broker/crypto/requisites" domain.clientBankRequisites!"" "disabled" true/>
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
                        <@form.inputText "domain.resultSum" "text" true "" "inputmode=decimal readonly min=0 step=any"/>
                    </div>
                </div>
            </@form.print>
        </div>
    </div>
    <script>
        function formatDecimalSubmit(value) {
            return MoneyDecimal.formatPlain(value, 8, 2);
        }

        function formatDecimalDisplay(value) {
            return MoneyDecimal.formatDisplay(value, 8, 2);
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
            const result = MoneyDecimal.calculateConversionResult({
                currentSum: $("#currentSum").val(),
                exchangeRate: $("#exchangeRate").val(),
                currentIsCrypto: $("#currentIsCrypto").is(":checked"),
                targetIsCrypto: $("#targetIsCrypto").is(":checked"),
                reverseExchangeRate: $("#reverseExchangeRate").is(":checked"),
                commissionSource: getCommissionSource()
            });

            if (!result) {
                $("#resultSum").val('');
                return;
            }

            $("#resultSum").val(formatDecimalDisplay(result.resultSum));
        }

        // Обработчики событий
        $("#currentSum").on('input', calculateResult);
        $("#exchangeRate").on('input', calculateResult);
        $("input[name='commissionSource']").change(calculateResult);

        $("#reverseExchangeRate").change(function () {
            if ($(this).is(":checked")) {
                $("[data-arrow]").removeClass("icon-arrow-right7")
                $("[data-arrow]").addClass("icon-arrow-left7")
            } else {
                $("[data-arrow]").addClass("icon-arrow-right7")
                $("[data-arrow]").removeClass("icon-arrow-left7")
            }
            calculateResult();
        });

        function prepareFormData() {
            $("#resultSum").val(formatDecimalSubmit($("#resultSum").val()));
            $("#currentSum").val(formatDecimalSubmit($("#currentSum").val()));
            $("#exchangeRate").val(formatDecimalSubmit($("#exchangeRate").val()));
            return true;
        }

        // Назначаем обработчик на отправку формы
        $(document).on('submit', 'form', function(e) {
            if (!prepareFormData()) {
                e.preventDefault();
            }
        });

        // Инициализация при загрузке
        $(document).ready(function() {
            if ($("#reverseExchangeRate").is(":checked")) {
                $("[data-arrow]").removeClass("icon-arrow-right7")
                $("[data-arrow]").addClass("icon-arrow-left7")
            } else {
                $("[data-arrow]").addClass("icon-arrow-right7")
                $("[data-arrow]").removeClass("icon-arrow-left7")
            }
            updateCommissionSourceVisibility();
            calculateResult();

            // Форматируем начальные значения
            $("#currentSum").val(formatDecimalDisplay($("#currentSum").val()));
            $("#exchangeRate").val(formatDecimalDisplay($("#exchangeRate").val()));
            $("#resultSum").val(formatDecimalDisplay($("#resultSum").val()));
        });

        $("#select-id-domain-currentCryptoRequisites").parents(".form-group").hide()
        $("#currentIsCrypto").change(function () {
            $("#select-id-domain-currentBankRequisites").val("").trigger("change")
            $("#select-id-domain-currentCryptoRequisites").val("").trigger("change")
            $("#select-id-domain-currentCurrency").val("").trigger("change")
            if ($(this).is(":checked")) {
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
            updateCommissionSourceVisibility();
            calculateResult();
        })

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
    </script>
</@main.render>
