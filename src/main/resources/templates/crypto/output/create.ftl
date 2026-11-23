<#import "/spring.ftl" as spring/>
<#import "../../layout/main.ftl" as main/>
<#import "../../partials/form.ftl" as form/>

<#assign arr = {"/crypto/output" : 'cryptoOutput', "#" : 'action.create'} />

<@main.render arr arr>
    <div class="row">
        <div class="col-md-12">
            <#if user.hasRole("ROLE_CLIENT")>
                <div class="row text-center panel">
                    <div class="panel-body">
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
                            <#if purseAccount.collection?has_content >
                                <#list purseAccount.collection as item >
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
                <@form.select2 "domain.currency" "/reference/client-purse" domain.currency!"" "" true/>
                <@form.inputText "domain.sum" "text" true "" "inputmode=decimal"/>
                <@form.select2 "domain.clientPurse" "/reference/crypto/requisites" domain.purse!"" "" true/>
                <@form.fileInput "attachmentForm.file" false "accept='application/pdf' "/>
                <@form.inputText "domain.comment" "text" false "" ""/>
            </@form.print>
        </div>
    </div>
    <script type="text/javascript">
        $(".file-styled").uniform({
            fileButtonClass: 'action btn bg-blue',
            fileButtonHtml: '<@spring.message "action.add"/>',
        });
    </script>
</@main.render>
