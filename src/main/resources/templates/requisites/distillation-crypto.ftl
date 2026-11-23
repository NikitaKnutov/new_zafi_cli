<#import "/spring.ftl" as spring/>
<#import "../layout/main.ftl" as main/>
<#import "../partials/form.ftl" as form/>

<#assign arr = {"/" : 'distillation-crypto', "#" : 'action.distillation-crypto'} />

<@main.render arr arr "distillation-crypto">
    <@form.print "" "action.distillation-crypto">
        <div class="row">
            <div class="col-md-5">
                <@form.select2 "domain.currentCryptoRequisites" "/reference/broker/crypto/requisites" domain.currentCryptoRequisites!"" "" true/>
                <@form.select2 "domain.currentClient" "/reference/employee" domain.currentClient!"" "" true/>
                <@form.select2 "domain.currentCurrency" "/reference/common-reference?type=4" domain.currentCurrency!"" "" true/>
                <@form.inputText "domain.currentSum" "text" true "" "inputmode=decimal min=0"/>
            </div>
            <div class="col-md-1">
                <i class="icon-arrow-right6"></i>
            </div>
            <div class="col-md-5">
                <@form.select2 "domain.targetCryptoRequisites" "/reference/broker/crypto/requisites" domain.targetCryptoRequisites!"" "" true/>
                <@form.select2 "domain.targetClient" "/reference/employee" domain.targetClient!"" "" true/>
                <@form.select2 "domain.targetCurrency" "/reference/common-reference?type=4" domain.targetCurrency!"" "" true/>
                <@form.inputText "domain.targetSum" "text" true "" "inputmode=decimal min=0"/>
            </div>
        </div>
    </@form.print>
</@main.render>