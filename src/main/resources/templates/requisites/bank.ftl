<#import "/spring.ftl" as spring/>
<#import "../layout/main.ftl" as main/>
<#import "../partials/form.ftl" as form/>
<#import "../partials/table/horizontal_table.ftl" as tableMacro/>

<#assign arr = {"/" : 'requisites.bank', "#" : 'action.edit'} />

<@main.render arr arr "requisites.bank">
    <div class="row">
        <div class="col-md-12">
            <@tableMacro.render table/>
            <#if user.hasRole("ROLE_ADMIN") && bankAccounts?has_content>
                <div class="panel">
                    <div class="panel-body">
                            <#list banks.collection as bank>
                                <h4>${bank.getSelectorTitle()}</h4>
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

                                        <#list bankAccounts.collection as item>
                                            <#if item.requisitesId == bank.id>
                                                <tr>
                                                    <th>${item.currency.title}</th>
                                                    <th>
                                                        <#if item.availableSum?is_number>
                                                            ${item.availableSum?string["#,##0.00######"]}
                                                        <#else>
                                                            ${item.availableSum}
                                                        </#if>
                                                    </th>
                                                    <th>
                                                        <#if item.blockedSum?is_number>
                                                            ${item.blockedSum?string["#,##0.00######"]}
                                                        <#else>
                                                            ${item.blockedSum}
                                                        </#if>
                                                    </th>
                                                    <th>
                                                        <#if item.sum?is_number>
                                                            ${item.sum?string["#,##0.00######"]}
                                                        <#else>
                                                            ${item.sum}
                                                        </#if>
                                                    </th>
                                                    <th>
                                                        <div class="btn-group">
                                                            <button class="btn btn-info" type="button" bank-id="${item.requisitesId}" currency-id="${item.currency.id}"> История </button>
                                                            <a class="btn btn-info" href="/requisites/bank/details/${item.requisitesId}?currency=${item.currency.id}"><@spring.message "action.more"/></a>
                                                        </div>
                                                    </th>
                                                </tr>
                                            </#if>
                                        </#list>
                                    </tbody>
                                </table>
                            </#list>
                    </div>
                </div>
            </#if>
        </div>
    </div>
    <div id="history-modal" class="modal fade">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header bg-info">
                    <button type="button" class="close" data-dismiss="modal">&times;</button>
                    <h4 class="modal-title" id="select-modal-title">
                        <@spring.message 'histories'/>
                    </h4>
                </div>
                <div class="modal-body">
                    <ul class="media-list">

                    </ul>
                </div>
            </div>
        </div>
    </div>

    <script>
        $("[bank-id]").click(function (){
            var $bankId = $(this).attr("bank-id");
            var $currencyId = $(this).attr("currency-id");
            $.ajax({
                url: "/api/requisites?requisitesId=" + $bankId + "&currencyId="+ $currencyId,
                type: 'GET',
                dataType: 'json',
                success: function(response) {
                    $("#history-modal").find(".media-list").empty()
                    let data = JSON.stringify(response);
                    $(response).each(function (e, a){
                        var sumFormatted = (a.sum !== null && a.sum !== undefined) ? MoneyFormat.formatDecimal(a.sum, 8, 2) : '';
                        $("#history-modal").find(".media-list").append(`
                             <li class="media">
                                <div class="media-left">
                                    <a href="#"
                                       class="btn border-primary text-primary btn-icon btn-flat btn-sm btn-rounded">
                                        <i class="icon-git-commit"></i>
                                    </a>
                                </div>
                                <div class="media-body">
                                    ` + a.type + ` - ` + a.createdBy + `
                                    <div class="media-annotation">Дата: `+ a.createdAt + `</div>
                                    <div class="media-annotation">Сумма: `+ sumFormatted + `</div>
                                </div>
                            </li>
                        `)
                    })

                },
                error: function(error) {
                    $("#history-modal").find("media-list").empty()
                    console.error('Error:', error);
                }
            });

            $("#history-modal").modal("show")
        })
    </script>
</@main.render>
