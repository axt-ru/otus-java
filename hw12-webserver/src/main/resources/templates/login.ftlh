<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Вход</title>
    <style>
        body { font-family: sans-serif; background: #f5f5f5; }
        .box { width: 320px; margin: 120px auto; padding: 24px; background: #fff; border-radius: 8px;
               box-shadow: 0 2px 8px rgba(0,0,0,.1); }
        h1 { font-size: 20px; margin-top: 0; }
        input { width: 100%; padding: 8px; margin-bottom: 12px; box-sizing: border-box; }
        button { width: 100%; padding: 10px; background: #2f6fd0; color: #fff; border: 0; border-radius: 4px;
                 cursor: pointer; }
        .error { color: #c00; margin-bottom: 12px; }
    </style>
</head>
<body>
<div class="box">
    <h1>Вход администратора</h1>
    <#if error??>
        <div class="error">${error}</div>
    </#if>
    <form method="post" action="/">
        <input type="text" name="login" placeholder="Логин" autofocus>
        <input type="password" name="password" placeholder="Пароль">
        <button type="submit">Войти</button>
    </form>
</div>
</body>
</html>
