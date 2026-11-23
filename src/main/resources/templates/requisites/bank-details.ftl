<#import "/spring.ftl" as spring/>
<#import "../layout/main.ftl" as main/>
<#import "../partials/form.ftl" as form/>
<#import "../partials/table/horizontal_table.ftl" as tableMacro/>

<#assign arr = {"/" : 'requisites.bank', "#" : 'action.edit'} />

<@main.render arr arr "requisites.bank">
    <div class="row">
        <div class="col-md-12">
            <div class="panel">
                <div class="panel-body">
                    <@form.inputTextSelectableWithoutValue "bankRequisites" bankRequisites!"" />
                    <@form.inputTextSelectableWithoutValue "domain.currency" currency!"" />
                </div>
            </div>
        </div>
        <div class="col-md-12">
            <div class="panel">
                <div class="panel-body dataTables_wrapper">
                    <table class="table table-responsive table-bordered table-hover">
                        <thead>
                        <tr>
                            <th>Клиент</th>
                            <th>Сумма</th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list bankAccounts as item>
                            <tr>
                                <th>${item.employee.fullName}</th>
                                <th>${item.sum?string["#,##0.00######"]}</th>
                                <th><a class="btn btn-primary" href="/requisites/bank/distillation/${bankRequisites.selectorId}?currency=${currency.selectorId}&client=${item.employee.selectorId}">Перенести</a></th>
                            </tr>
                        </#list>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</@main.render>
