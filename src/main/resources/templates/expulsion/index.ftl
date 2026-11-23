<#import "/spring.ftl" as spring/>
<#import "../layout/main.ftl" as main/>
<#import "../partials/form.ftl" as form/>

<#assign arr = {"/expulsion" : 'expulsion', "#" : 'action.view'} />

<@main.render arr arr>
    <div class="row">
        <div class="col-md-12">
            <@form.print "" "action.view" "icon-pencil" true "" "GET">
                <#if user.hasRole("ROLE_ADMIN")>
                    <@form.select2 "domain.employee" "/reference/employee" domain.employee!"" "" false/>
                </#if>
                <@form.inputDate "domain.dateFrom" false/>
                <@form.inputDate "domain.dateTo" false/>
            </@form.print>
            <div class="row">
                <div <#if user.hasRole("ROLE_ADMIN") && domain.employee?has_content>class="col-md-6"<#elseif !user.hasRole("ROLE_ADMIN")>class="col-md-12"</#if>>
                    <div class="panel">
                        <div class="panel-heading">
                            <div class="row">
                                <div class="col-md-6">История</div>
                                <div class="col-md-6 text-right">
                                    <#if history?? && history?has_content>
                                        <button type="button" class="btn btn-sm btn-primary" data-toggle="modal" data-target="#exportModal">
                                            <i class="icon-download4"></i> Экспортировать
                                        </button>
                                    </#if>
                                </div>
                            </div>
                        </div>
                        <div class="panel-body">
                            <ul class="media-list">
                                <#if history?? && history?has_content>
                                    <#list history as a>
                                        <li class="media">
                                            <div class="media-left">
                                                <a href="#"
                                                   class="btn border-primary text-primary btn-icon btn-flat btn-sm btn-rounded">
                                                    <i class="icon-git-commit"></i>
                                                </a>
                                            </div>
                                            <div class="media-body row">
                                                <div class="col-md-5">
                                                    <strong>Операция:</strong> ${a.type}
                                                    <#if user.hasRole("ROLE_ADMIN")>
                                                        <div class="media-annotation"><strong>Пользователь:</strong> ${a.createdBy}</div>
                                                    </#if>
                                                    <div class="media-annotation"><strong>Дата выполнения:</strong> ${a.createdAt}</div>
                                                    <div class="media-annotation"><strong>Сумма:</strong> ${a.sum} ${a.currency}</div>
                                                    <#if a.exchangeRate?? && a.exchangeRate?has_content>
                                                        <div class="media-annotation"><strong>Курс обмена:</strong> ${a.exchangeRate}</div>
                                                    </#if>
                                                    <#if a.commission?? && a.commission?has_content>
                                                        <div class="media-annotation"><strong>Комиссия:</strong> ${a.commission?html}</div>
                                                    </#if>
                                                </div>
                                                <div class="col-md-5">
                                                    <#if a.actionView?has_content>
                                                        <a class="btn btn-info"
                                                           href="${a.actionView}"><@spring.message "action.view"/></a>
                                                    </#if>
                                                </div>
                                            </div>

                                        </li>
                                    </#list>
                                <#else>
                                    <li class="media">История отсутствует.</li>
                                </#if>
                            </ul>
                        </div>
                    </div>
                </div>
                <#if (user.hasRole("ROLE_ADMIN") && domain.employee?has_content) || !user.hasRole("ROLE_ADMIN")>
                    <div <#if user.hasRole("ROLE_ADMIN")>class="col-md-6"<#else>class="col-md-12"</#if>>
                        <div class="panel">
                            <div class="panel-heading">Реквизиты</div>
                            <div class="panel-body">
                                <#if bankAccounts?? && bankAccounts.collection?has_content>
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
                                        </tbody>
                                    </table>
                                    <hr class="hr-condensed"/>
                                </#if>

                                <#if purseAccounts?? && purseAccounts.collection?has_content>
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
                                        </tbody>
                                    </table>
                                </#if>
                            </div>
                        </div>
                    </div>
                </#if>
            </div>
        </div>
    </div>

    
    <div class="modal fade" id="exportModal" tabindex="-1" role="dialog" aria-labelledby="exportModalLabel" aria-hidden="true">
        <div class="modal-dialog" role="document">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title" id="exportModalLabel">Экспортирование истории</h5>
                    <button type="button" class="close" data-dismiss="modal" aria-label="Закрыть">
                        <span aria-hidden="true">&times;</span>
                    </button>
                </div>
                <div class="modal-body">
                    <p>Выберите формат экспорта:</p>
                    <div class="form-group">
                        <label>
                            <input type="radio" name="exportFormat" value="excel" checked> 
                            <i class="icon-file-excel"></i> Excel (.xlsx)
                        </label>
                    </div>
                    <div class="form-group">
                        <label>
                            <input type="radio" name="exportFormat" value="pdf"> 
                            <i class="icon-file-pdf"></i> PDF
                        </label>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-dismiss="modal">Отмена</button>
                    <button type="button" class="btn btn-primary" id="exportBtn">Экспортировать</button>
                </div>
            </div>
        </div>
    </div>

    <script>
        document.getElementById('exportBtn').addEventListener('click', function() {
            var format = document.querySelector('input[name="exportFormat"]:checked').value;
            var dateFrom = document.querySelector('input[name="dateFrom"], input[name="domain.dateFrom"]')?.value || '';
            var dateTo = document.querySelector('input[name="dateTo"], input[name="domain.dateTo"]')?.value || '';
            var employee = document.querySelector('select[name="employee"], select[name="domain.employee"]')?.value || '';

            var url = '/expulsion/export?format=' + format;
            if (dateFrom) url += '&dateFrom=' + encodeURIComponent(dateFrom);
            if (dateTo) url += '&dateTo=' + encodeURIComponent(dateTo);
            if (employee) url += '&employee=' + encodeURIComponent(employee);

            if (format === 'pdf') {
                window.open(url, '_blank');
            } else {
                window.location.href = url;
            }
            $('#exportModal').modal('hide');
        });
    </script>
</@main.render>
