<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Клиенты</title>
    <style>
        body { font-family: sans-serif; background: #f5f5f5; margin: 0; }
        .wrap { max-width: 900px; margin: 40px auto; }
        .panel { background: #fff; padding: 20px; border-radius: 8px; margin-bottom: 20px;
                 box-shadow: 0 2px 8px rgba(0,0,0,.1); }
        h1 { font-size: 22px; margin: 0 0 16px; }
        table { width: 100%; border-collapse: collapse; }
        th, td { text-align: left; padding: 8px; border-bottom: 1px solid #eee; }
        th { background: #fafafa; }
        input { padding: 8px; margin-right: 8px; }
        button { padding: 8px 16px; background: #2f6fd0; color: #fff; border: 0; border-radius: 4px;
                 cursor: pointer; }
        .top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
        .error { color: #c00; margin-bottom: 12px; }
        a { color: #2f6fd0; }
    </style>
</head>
<body>
<div class="wrap">
    <div class="top">
        <span>Администратор: <b>${user!"—"}</b></span>
        <a href="/logout">Выйти</a>
    </div>

    <div class="panel">
        <h1>Новый клиент</h1>
        <#if error??>
            <div class="error">${error}</div>
        </#if>
        <form method="post" action="/clients">
            <input type="text" name="name" placeholder="Имя">
            <input type="text" name="street" placeholder="Улица">
            <input type="text" name="phones" placeholder="Телефоны через запятую">
            <button type="submit">Создать</button>
        </form>
    </div>

    <div class="panel">
        <h1>Клиенты</h1>
        <table>
            <tr>
                <th>Id</th>
                <th>Имя</th>
                <th>Адрес</th>
                <th>Телефоны</th>
            </tr>
            <#list clients as client>
                <tr>
                    <td>${client.id}</td>
                    <td>${client.name}</td>
                    <td><#if client.address??>${client.address.street!""}</#if></td>
                    <td><#list client.phones as phone>${phone.number}<#sep>, </#sep></#list></td>
                </tr>
            <#else>
                <tr><td colspan="4">Пока пусто</td></tr>
            </#list>
        </table>
    </div>
</div>
</body>
</html>
