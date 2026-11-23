<#import "/spring.ftl" as spring/>
<#import "../layout/main.ftl" as main/>
<#import "../partials/form.ftl" as form/>

<#assign arr = {"/output" : 'output', "#" : 'action.create'} />

<@main.render arr arr>
    <div class="row">
        <div class="col-md-12">
            <@form.print "" "action.view">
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
                <@form.inputFileView "pdfAttachment.file" domain.pdfAttachment!"" />
                <@form.inputText "domain.comment" "text" true "" ""/>
                <@form.inputText "domain.brokerageCommission" "text" true "" "inputmode=decimal"/>
                <@form.inputText "domain.totalCommission" "text" true "" "inputmode=decimal"/>
                <@form.inputText "domain.totalSum" "text" true "" "inputmode=decimal"/>
                <@spring.formHiddenInput "domain.id" />
            </@form.print>
        </div>
    </div>
    <script type="text/javascript">

        $("input").attr("disabled", "disabled")
        $("select").attr("disabled", "disabled")
        $("form").find("button[type='submit']").remove()
        $(function () {
            ["sum", "brokerageCommission", "totalCommission", "totalSum"].forEach(function (id) {
                var input = $("#" + id);
                input.val(MoneyDecimal.formatPlain(input.val(), 2, 2));
            });
        });

    </script>
</@main.render>
