<#import "/spring.ftl" as spring/>
<#import "../partials/form.ftl" as form/>
<#import "../layout/main.ftl" as main/>

<#assign arr = {"/common-reference" : 'commonReference', "/common-reference" : 'action.create'} />

<@main.render arr arr "commonReference">
    <div class="row">
        <div class="col-md-12">
            <@form.print "" "action.edit">
                <@form.inputTextSelectable "domain.type" domain.type!""/>
                <@spring.formHiddenInput "domain.id"/>
                <@form.inputText "domain.title" "text" true "" ""/>
                <@form.inputText "domain.code" "text" true "" ""/>
                <@form.checkBox "domain.enabled" true/>
            </@form.print>
        </div>
    </div>
</@main.render>