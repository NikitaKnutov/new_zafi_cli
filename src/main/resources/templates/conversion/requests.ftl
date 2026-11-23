<#import "/spring.ftl" as spring/>
<#import "../partials/table/horizontal_table.ftl" as tableMacro/>
<#import "../layout/main.ftl" as main/>

<#assign arr = {"/" : 'conversionReuests'} />

<@main.render arr arr "conversionReuests">
    <@tableMacro.render table/>
</@main.render>