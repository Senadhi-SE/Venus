<%-- 
    Document   : test
    Created on : Aug 12, 2025, 11:39:13 AM
    Author     : senad
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>JSP Page</title>
    </head>
    <body>
        <h1>animals</h1>
        <form action="AnimalController" method="POST">
            <h3>enter animal name</h3>
            <input name="name"/>
            <button type="submit">sumbit</button>
        </form>
    </body>
</html>
