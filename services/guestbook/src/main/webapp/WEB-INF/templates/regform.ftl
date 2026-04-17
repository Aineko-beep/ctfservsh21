<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Форма регистрации</title>
    <link rel="stylesheet" href="/css/general.css">
</head>
<body>
    <h1>Заполните форму</h1>
    <div class="form_container">
        <form id="login" action="/regform" method="POST">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            <div class="form_element">
                <label for="username">Учётная запись:</label>
                <br/>
                <input type="text" name="username" id="username" placeholder="Учётная запись" required minlength="3" maxlength="32"/>
            </div>
            <div class="form_element">
                <label for="firstname">Имя пользователя:</label>
                <br/>
                <input type="text" name="firstname" id="firstname" placeholder="Имя" required maxlength="64"/>
            </div>
            <div class="form_element">
                <label for="lastname">Фамилия пользователя:</label>
                <br/>
                <input type="text" name="lastname" id="lastname" placeholder="Фамилия" required maxlength="64"/>
            </div>
            <div class="form_element">
                <label for="password">Пароль:</label>
                <br/>
                <input type="password" name="password" id="password" placeholder="Пароль" required minlength="8" maxlength="128"/>
            </div>
            <br/>
            <input type="submit" value="Зарегистрироваться" id="button">
        </form>
    </div>
</body>
</html>
