<#import "/spring.ftl" as spring/>
<#import "../layout/main.ftl" as main/>
<#import "../partials/form.ftl" as form/>

<#assign arr = {"/" : 'requisites.bank', "#" : 'distillation-bank'} />

<@main.render arr arr "distillation-bank">
    <@form.print "" "action.distillation-bank">
        <div class="row">
            <div class="col-md-5">
                <@form.select2 "domain.currentRequisites" "/reference/broker/bank/requisites" domain.currentRequisites!"" "" true/>
                <@form.select2 "domain.currentClient" "/reference/employee" domain.currentClient!"" "" true/>
                <@form.select2 "domain.currentCurrency" "/reference/common-reference?type=2" domain.currentCurrency!"" "" true/>
                <@form.inputText "domain.currentSum" "text" true "" "inputmode=decimal min=0"/>
            </div>
            <div class="col-md-1">
                <i class="icon-arrow-right6"></i>
            </div>
            <div class="col-md-5">
                <@form.select2 "domain.targetRequisites" "/reference/broker/bank/requisites" domain.targetRequisites!"" "" true/>
                <@form.select2 "domain.targetClient" "/reference/employee" domain.targetClient!"" "" true/>
                <@form.select2 "domain.targetCurrency" "/reference/common-reference?type=2" domain.targetCurrency!"" "" true/>
                <@form.inputText "domain.targetSum" "text" true "" "inputmode=decimal min=0"/>
            </div>
        </div>
    </@form.print>
</@main.render>