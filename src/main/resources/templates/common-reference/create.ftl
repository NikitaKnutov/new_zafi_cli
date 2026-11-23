<#import "/spring.ftl" as spring/>
<#import "../partials/form.ftl" as form/>
<#import "../layout/main.ftl" as main/>

<#assign arr = {"/common-reference" : 'commonReference', "/common-reference" : 'action.create'} />

<@main.render arr arr "commonReference">
    <div class="row">
        <div class="col-md-12">
            <@form.print "" "action.create">
                <@form.select2 "domain.type" "/reference/common-reference-type" domain.type!"" "" true/>
                <@form.inputText "domain.title" "text" true "" ""/>
                <@form.inputText "domain.code" "text" true "" ""/>
            </@form.print>
        </div>
    </div>
</@main.render>