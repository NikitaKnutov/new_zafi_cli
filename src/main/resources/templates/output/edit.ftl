<#import "/spring.ftl" as spring/>
<#import "../layout/main.ftl" as main/>
<#import "../partials/form.ftl" as form/>

<#assign arr = {"/output" : 'output', "#" : 'action.create'} />

<@main.render arr arr>
    <div class="row">
        <div class="col-md-12">
            <@form.print "" "action.create">
                <div class="form-group">
                    <label class="control-label col-sm-4">
                        <@spring.message"domain.clientFio"/>:
                        <span style="color:red">*</span></label>
                    <div class="col-sm-8">
                        <input type="text" value="${domain.clientFio}" class="form-control" required="" aria-required="true">
                    </div>
                </div>
                <@form.inputText "domain.contractNumber" "text" true "" ""/>
                <@form.inputText "domain.bill" "text" true "" ""/>
                <@form.select2 "domain.currency" "/reference/common-reference?type=2" domain.currency!"" "" true/>
                <@form.inputText "domain.sum" "text" true "" "inputmode=decimal"/>
                <@form.select2 "domain.bankRequisites" "/reference/broker/bank/requisites" domain.bankRequisites!"" "" true/>
                <@form.select2 "domain.clientBankRequisites" "/reference/bank/requisites" domain.clientBankRequisites!"" "" true/>                <@form.inputFileView "attachmentForm.file" domain.attachment!"" />
                <@form.inputText "domain.comment" "text" false "" ""/>
                <div class="row">
                    <#list domain.commissionForms as item >
                        <div class="panel panel-default commissions <#if item?index != 0 > hidden </#if> m-10 col-md-5">
                            <div class="panel-heading">
                                Коммиссия - ${item?index + 1}
                            </div>
                            <div class="panel-body">
                                <@form.select2 "domain.commissionForms[${item?index}].type" "/reference/common-reference?type=3" "" "disabled" true/>
                                <@form.inputText "domain.commissionForms[${item?index}].percent" "number" true "" "disabled min=0 data-percent='${item?index}'"/>
                                <@form.inputText "domain.commissionForms[${item?index}].commissionSum" "text" true "" "inputmode=decimal disabled data-sum='${item?index}'"/>
                                <@form.inputText "domain.commissionForms[${item?index}].comment" "text" true "" "disabled"/>
                                <@form.checkBox "domain.commissionForms[${item?index}].brokersCommission"  true/>
                            </div>
                        </div>
                    </#list>
                    <div class="col-md-12 text-center">
                        <button type="button" id="plusBtn" class="btn btn-primary">
                            <i class="icon-plus2"></i>
                        </button>
                        <button type="button" id="minusBtn" class="btn btn-danger">
                            <i class="icon-minus2"></i>
                        </button>
                    </div>
                </div>
                <div class="form-group">
                    <label class="control-label col-sm-4">
                        итого Приход:</label>
                    <div class="col-sm-8">
                        <input type="text" inputmode="decimal" id="debitSum" name="brokerageCommission" value="" class="form-control "  >

                    </div>
                </div>
                <div class="form-group">
                    <label class="control-label col-sm-4">
                        итого Уход:</label>
                    <div class="col-sm-8">
                        <input type="text" inputmode="decimal" id="creditSum" value="" class="form-control ">

                    </div>
                </div>
                <@form.inputText "domain.brokerageCommission" "text" true "" "inputmode=decimal"/>
                <@form.inputText "domain.otherCommission" "text" true "" "inputmode=decimal"/>
                <@form.inputText "domain.totalCommission" "text" true "" "inputmode=decimal"/>
                <@form.inputText "domain.totalSum" "text" true "" "inputmode=decimal readonly"/>
                <@spring.formHiddenInput "domain.id" />
            </@form.print>
        </div>
    </div>
    <script type="text/javascript">

        const firstCard = $(".commissions:not(.hidden):first")
        firstCard.find("select").prop("disabled", false)
        firstCard.find("input").prop("disabled", false)


        $("[data-percent]").change(function (){
            let index = $(this).attr("data-percent")
            let sum = MoneyDecimal.calculateCommissionFromPercent($("#sum").val(), $(this).val(), 2)
            $("[data-sum='" + index + "']").val(sum.toPlainString(2, 2))
            recount()
        })

        $("[data-sum]").change(function (){
            let index = $(this).attr("data-sum")
            let percent = MoneyDecimal.calculatePercentFromCommission($("#sum").val(), $(this).val())
            $("[data-percent='" + index + "']").val(percent.toPlainString(8, 0))
        })

        $('[data-sum], input[type="checkbox"], .commissions select').change(function (){
            recount()
        })

        function recount(){
            let rows = [];
            $(".commissions:not(.hidden)").each(function (e, i){
                let selectVal = $(i).find('select').select2('data')[0]
                if (selectVal){
                    rows.push({
                        typeTitle: selectVal.title,
                        sum: $(i).find('[data-sum]').val(),
                        brokersCommission: $(i).find('input[type="checkbox"]').is(':checked')
                    });
                }
            })

            let result = MoneyDecimal.calculateOutputTotals({
                baseSum: $("#sum").val(),
                scale: 2,
                rows: rows
            });
            $("#brokerageCommission").val(result.brokerageCommission.toPlainString(2, 2))
            $("#otherCommission").val(result.otherCommission.toPlainString(2, 2))
            $("#totalSum").val(result.totalSum.toPlainString(2, 2))
            $("#totalCommission").val(result.totalCommission.toPlainString(2, 2))
            $("#debitSum").val(result.debitSum.toPlainString(2, 2))
            $("#creditSum").val(result.creditSum.toPlainString(2, 2))
        }

        $("#plusBtn").click(function (){
            const currentCard = $(".commissions.hidden:first")
            currentCard.find("select").prop("disabled", false)
            currentCard.find("input").prop("disabled", false)
            currentCard.removeClass("hidden")
        })
        $("#minusBtn").click(function (){
            const currentCard = $(".commissions:not(.hidden):last")
            currentCard.find("select").prop("disabled", "disabled")
            currentCard.find("input").prop("disabled", "disabled")
            currentCard.addClass("hidden")
        })

        $(".file-styled").uniform({
            fileButtonClass: 'action btn bg-blue',
            fileButtonHtml: '<@spring.message "action.add"/>',
        });
        $(function () {
            ["sum", "brokerageCommission", "totalCommission", "totalSum"].forEach(function (id) {
                var input = $("#" + id);
                input.val(MoneyDecimal.formatPlain(input.val(), 2, 2));
            });
        });
    </script>
</@main.render>
