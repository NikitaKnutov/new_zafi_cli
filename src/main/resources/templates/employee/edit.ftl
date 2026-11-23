<#import "/spring.ftl" as spring/>
<#import "../layout/main.ftl" as main/>
<#import "../partials/form.ftl" as form/>

<#assign arr = {"/employee" : 'employee', "#" : 'action.edit'} />

<@main.render arr arr "employee">
    <div class="row">
        <div class="col-md-12">
            <@form.print "" "action.create">
                <@form.radioButton "domain.physical" domain.radioValues/>
                <@form.inputText "domain.email" "email" true "" " "/>
                <@form.inputText "domain.phone" "tel" true "" ""/>
                <@form.inputText "domain.password" "password" true "" ""/>
                <@form.inputText "domain.confirmPassword" "password" true "" ""/>
                <@form.inputText "domain.fullName" "" true "" ""/>
                <@form.inputText "domain.contractNumber" "text" true "" "maxlength=50"/>
                <@form.inputText "domain.personalAccountNumber" "text" true "" "maxlength=50"/>
                <@form.select2 "domain.status" "/reference/common-reference?type=1" domain.status!"" "" true/>
                <@form.inputFileView "domain.anketa" domain.anketa!"" />
                <@spring.formHiddenInput "domain.id" />
            </@form.print>
        </div>
    </div>
</@main.render>
