<#import "/spring.ftl" as spring/>
<#import "../layout/main.ftl" as main/>
<#import "../partials/form.ftl" as form/>

<#assign arr = {"/input" : 'input', "#" : 'action.create'} />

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
                <@form.inputText "domain.sum" "text" true "" "inputmode=decimal"/>
                <@form.select2 "domain.currency" "/reference/common-reference?type=2" domain.currency!"" "" true/>
                <@form.select2 "domain.bankRequisites" "/reference/broker/bank/requisites" domain.bankRequisites!"" "" true/>
                <@form.inputFileView "pdfAttachment.file" domain.pdfAttachment!"" />
                <@form.inputText "domain.comment" "text" false "" ""/>
                <@spring.formHiddenInput "domain.id" />
            </@form.print>
        </div>
    </div>
    <script type="text/javascript" src="/assets/js/core/money-format.js"></script>
    <script type="text/javascript">
        $(".file-styled").uniform({
            fileButtonClass: 'action btn bg-blue',
            fileButtonHtml: '<@spring.message "action.add"/>',
        });
        $("input").attr("disabled", "disabled")
        $("select").attr("disabled", "disabled")
        $("form").find("button[type='submit']").remove()

        MoneyFormat.bindInput("#sum", 2);
    </script>
</@main.render>
