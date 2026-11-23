<#import "/spring.ftl" as spring/>
<#import "layout/main.ftl" as main/>

<#assign arr = {"/home" : 'home'} />


<@main.render arr arr>
    <div class="row">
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
                    <#if bankAccounts.collection?has_content>
                        <#list bankAccounts.collection as item >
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
                <hr class="hr-condensed"/>

                <h4 class="text-left">Криптовалюта</h4>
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
                    <#if purseAccounts.collection?has_content >
                        <#list purseAccounts.collection as item >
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
    </div>
</@main.render>
