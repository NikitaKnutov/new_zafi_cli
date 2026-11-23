<#import "/spring.ftl" as spring/>
<#import "../layout/main.ftl" as main/>
<#import "../partials/form.ftl" as form/>

<#assign arr = {"/commissions" : 'commissions', "#" : 'action.view'} />

<@main.render arr arr>
    <div class="row">
        <div class="col-md-12">
            <div class="panel">
                <div class="panel-heading"><@spring.message"commissions"/></div>
                <div class="panel-body">
                    <table class="table">
                        <thead>
                        <tr>
                            <th><@spring.message"bankRequisites"/></th>
                            <th><@spring.message"domain.currency"/></th>
                            <th><@spring.message"domain.sum"/></th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list commissions as c>
                            <#if c.bankName??>
                                <tr>
                                    <td>${c.bankName}</td>
                                    <td>${c.currencyTitle}</td>
                                    <td>${c.amount?string["#,##0.00######"]}</td>
                                </tr>
                            </#if>
                        </#list>
                        </tbody>
                    </table>
                </div>
            </div>
            <div class="panel">
                <div class="panel-heading"><@spring.message"commissionsCrypto"/></div>
                <div class="panel-body">
                    <table class="table">
                        <thead>
                        <tr>
                            <th><@spring.message"cryptoRequisites"/></th>
                            <th><@spring.message"domain.currency"/></th>
                            <th><@spring.message"domain.sum"/></th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list commissions as c>
                            <#if c.address?? && c.address?has_content>
                                <tr>
                                    <td>${c.address}</td>
                                    <td>${c.currencyTitle}</td>
                                    <td>${c.amount?string["#,##0.00######"]}</td>
                                </tr>
                            </#if>
                        </#list>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</@main.render>
