<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Message To</title>
    <link rel="stylesheet" href="/css/general.css">
</head>
<body>
    <h1>Сообщение для ${recipient?html}</h1>
    <div class="form_container">
        <form id=sendMessageForm action="/sendto" method="POST" modelAttribute="note">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            <div class="form_element">
                <label for="message">Сообщение:</label>
                <br />
                <textarea id="message" name="message"></textarea>
                <input type="hidden" id="recipient" name="recipient" value="${recipient?html}" />
            </div>
            <input type="submit" value="Submit">
        </form>
    </div>
</body>
</html>