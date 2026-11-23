<#import "/spring.ftl" as spring/>
<#import "../../partials/table/horizontal_table.ftl" as tableMacro/>
<#import "../../layout/main.ftl" as main/>

<#assign arr = {"/crypto/input" : 'cryptoInput', "#" : 'action.view'} />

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