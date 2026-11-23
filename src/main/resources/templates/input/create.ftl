<#import "/spring.ftl" as spring/>
<#import "../layout/main.ftl" as main/>
<#import "../partials/form.ftl" as form/>

<#assign arr = {"/input" : 'input', "#" : 'action.create'} />

<@main.render arr arr>
    <div class="row">
        <div class="col-md-12">
            <#if user.hasRole("ROLE_CLIENT")>
                <div class="row text-center panel">
                    <div class="panel-body">
                        <h4 class="text-left">Валюта</h4>
                        <table class="table">
                            <thead>
                            <tr>
                                <th>Валюта</th>
                                <th>Доступный баланс</th>
                                <th>Сумма в Блоке</th>
                                <th>Всего</th>
                            </tr>
                            </thead>
                            <tbody>
                            <#if bankAccount.collection?has_content>
                                <#list bankAccount.collection as item >
                                    <#if item.sum?? && item.sum?string != "">
                                        <tr>
                                            <th>${item.currency.title}</th>
                                            <th>${item.availableSum}</th>
                                            <th>${item.blockedSum}</th>
                                            <th>${item.sum}</th>
                                        </tr>
                                    </#if>
                                </#list>
                            </#if>
                            </tbody>
                        </table>
                    </div>
                </div>
            </#if>
            <@form.print "" "action.create">
                <div class="form-group">
                    <label class="control-label col-sm-4">
                        <@spring.message"domain.clientFio"/>:
                        <span style="color:red">*</span></label>
                    <div class="col-sm-8">
                        <input type="text" value="${user.fullName}" class="form-control" required="" aria-required="true">

                    </div>
                </div>
                <@form.inputText "domain.contractNumber" "text" true "" "readonly"/>
                <@form.inputText "domain.bill" "text" true "" "readonly"/>
                <@form.inputText "domain.sum" "text" true "" "inputmode=decimal"/>
                <@form.select2 "domain.currency" "/reference/client-currency" domain.currency!"" "" true/>
                <@form.select2 "domain.bankRequisites" "/reference/broker/bank/requisites" domain.bankRequisites!"" "" true/>
                <@form.inputText "domain.comment" "text" false "" ""/>
            </@form.print>
        </div>
    </div>
    <script type="text/javascript" src="/assets/js/core/money-format.js"></script>
    <script type="text/javascript">
        MoneyFormat.bindInput("#sum", 2);
    </script>
</@main.render>
