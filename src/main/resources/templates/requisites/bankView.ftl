<#import "/spring.ftl" as spring/>
<#import "../layout/main.ftl" as main/>
<#import "../partials/form.ftl" as form/>
<#import "../partials/table/horizontal_table.ftl" as tableMacro/>

<#assign arr = {"/" : 'requisites.bank', "#" : 'action.edit'} />

<@main.render arr arr "requisites.bank">
    <div class="row">
        <div class="col-md-12">
            <@form.print "" "action.view">
                <@form.inputText "domain.currentAccount" "text" true "" "maxlength=255 inputmode=numeric pattern=[0-9]*"/>
                <@form.select2Multiple "domain.currency" "/reference/common-reference?type=2" domain.currency!"" true/>
                <@form.inputText "domain.biq" "number" false "" "min=0"/>
                <@form.inputText "domain.bankName" "text" true/>
                <@form.inputText "domain.swiftCode" "text" false/>
                <@form.checkBox "domain.status" true/>
                <@form.textArea "domain.comment" false/>
                <div class="panel">
                    <div class="panel-heading">
                        <@spring.message "domain.bankAddress" />
                    </div>
                    <div class="panel-body">
                        <@form.inputText "domain.country" "text" true/>
                        <@form.inputText "domain.city" "text" true/>
                        <@form.inputText "domain.street" "text" true/>
                        <@form.inputText "domain.postCode" "text" false/>
                        <@form.inputText "domain.building" "text" true/>
                        <@form.inputText "domain.office" "text" true/>
                    </div>
                </div>
            </@form.print>
        </div>
    </div>
    <script>
        $("#status").parents(".form-group").find('.control-label').text("Статус активности")
        $("input").attr("disabled", "disabled")
        $("select").attr("disabled", "disabled")
        $("form").find("button[type='submit']").remove()
    </script>
</@main.render>
