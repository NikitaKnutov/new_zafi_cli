<#import "/spring.ftl" as spring/>
<#import "../../layout/main.ftl" as main/>
<#import "../../partials/form.ftl" as form/>
<#import "../../partials/table/horizontal_table.ftl" as tableMacro/>

<#assign arr = {"/crypto/output" : 'cryptoOutput', "#" : 'action.view'} />

<@main.render arr arr>
    <style>
        .custom-li.active{
            background-color: #0a68b4!important;
        }
    </style>
    <@tableMacro.render table/>
    <script>
        $(".custom-a").each(function (){
            if ($(this).attr("href") === window.location.pathname){
                $(this).addClass("active")
            }
        })
    </script>
</@main.render>