<#import "/spring.ftl" as spring/>
<#import "../partials/table/horizontal_table.ftl" as tableMacro/>
<#import "../layout/main.ftl" as main/>

<#assign arr = {"/employee" : 'employee'} />

<@main.render arr arr "employee">
    <@tableMacro.render table/>

    <script>
        var ${table.tableCamelCaseId()}dataTableSelectedRow = function (data) {
            $.ajax({
                url: '/api/employee?id=' + data.id,
                success: function (employee) {
                    showModal(employee)
                }
            })
        };

        function showModal(employee) {
            var $employeeModal = $("#employeeModal");
            console.log(employee)
            $employeeModal.find("#actions").html(createActions(employee))
            $employeeModal.find("#content").html(createHtml(employee))
            $employeeModal.modal("show")
        }

        function createActions(employee){
            return `<div class="dropdown ">
                <button class="btn btn-info dropdown-toggle" type="button" id="dropdownMenuButton" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
                    Действия
                </button>
                <div class="dropdown-menu" aria-labelledby="dropdownMenuButton">
                    <li><a class="dropdown-item" href="/employee/change-password?id=` + employee.id +`">Смена пароля</a></li>
                    <li><a class="dropdown-item" href="/employee/edit?id=` + employee.id +`">Редактировать</a></li>
                    <li><a class="dropdown-item" href="/employee/activate?id=` + employee.id +`">Активировать</a></li>
                    <li><a class="dropdown-item" href="/employee/deactivate?id=` + employee.id +`">Отключить</a></li>
                </div>
            </div>`
        }

        function createHtml(employee) {
            let anketa = employee.anketa ? `<tr><td>PDF Анкеты:</td><td><a class="btn btn-info" href="` + employee.anketa + `">Скачать</a></td></tr>` : "";
            return `
                <div>
                    <table class="table">
                        <tbody>
                             <tr><td>Почта:</td><td>` + employee.email + `</td></tr>
                             <tr><td>Телефон:</td><td>` + employee.phone + `</td></tr>
                             <tr><td>Тип лица:</td><td>` + employee.physical + `</td></tr>
                             <tr><td>ФИО / наименование:</td><td>` + employee.fullName + `</td></tr>
                             <tr><td>Статус:</td><td>` + employee.status + `</td></tr>
                             ` + anketa + `

                        </tbody>
                    </table>
                </div>
            `
        }

        $('#employeeModal').on('hidden.bs.modal', function () {
            ${table.tableCamelCaseId()}dataTable.rows().deselect();
        });
    </script>
    <div class="modal" id="employeeModal" tabindex="-1" role="dialog" aria-labelledby="exampleModalLabel"
         aria-hidden="true">
        <div class="modal-dialog" role="document">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title" id="exampleModalLabel">Клиент</h5>
                </div>
                <div class="modal-body" id="content">

                </div>
                <div class="modal-footer row" style="justify-content: end">
                    <div class="col-md-10 text-right" id="actions">

                    </div>
                    <div class="col-md-2 ">
                        <button type="button" class="btn btn-danger" id="employeeModalBtnClose"
                                data-dismiss="modal"><@spring.message "action.close"/></button>
                    </div>


                </div>
            </div>
        </div>
    </div>
</@main.render>