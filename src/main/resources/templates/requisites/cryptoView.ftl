<#import "/spring.ftl" as spring/>
<#import "../layout/main.ftl" as main/>
<#import "../partials/form.ftl" as form/>

<#assign arr = {"/" : 'requisites.crypto', "#" : 'action.edit'} />

<@main.render arr arr "requisites.crypto">
    <div class="row">
        <div class="col-md-12">
            <@form.print "" "action.view">
                <@form.inputText "domain.addressCrypto" "text" true/>
                <@form.select2 "domain.network" "/reference/common-reference?type=5" domain.network!"" "" true/>
                <@form.select2 "domain.cryptoType" "/reference/common-reference?type=6" domain.cryptoType!"" "" true/>
                <@form.select2Multiple "domain.currency" "/reference/common-reference?type=4" domain.currency!"" true/>
                <@form.textArea "domain.comment" false/>
            </@form.print>
        </div>
    </div>
    <script>
        $("input").attr("disabled", "disabled")
        $("select").attr("disabled", "disabled")
        $("form").find("button[type='submit']").remove()
    </script>
</@main.render>