<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="id.ac.telkom.absensicerdas.util.AppUtil"%>
<%
    String error = (String) request.getAttribute("error");
    String emailVal = (String) request.getAttribute("email");
    if (emailVal == null) emailVal = "";
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login - Sistem Absensi Cerdas</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body class="login-body">
    <div class="login-card">
        <h1 style="font-size: 22px; margin-bottom: 4px;">Sistem Absensi Cerdas</h1>
        <p style="font-size: 13.5px; color: #64748b; margin-bottom: 22px;">
            TUBES PBO &middot; Implementasi Java MVC (Servlet &amp; JSP)
        </p>

        <% if (error != null) { %>
            <div class="alert alert-error"><%= AppUtil.esc(error) %></div>
        <% } %>

        <form method="post" action="<%= request.getContextPath() %>/login">
            <div class="form-group">
                <label for="email">Email Telkom University</label>
                <input type="email" id="email" name="email" value="<%= AppUtil.esc(emailVal) %>" placeholder="nama@telkomuniversity.ac.id" required>
            </div>
            <div class="form-group">
                <label for="password">Password</label>
                <input type="password" id="password" name="password" placeholder="Masukkan password" required>
            </div>
            <button type="submit" class="btn btn-primary" style="width: 100%; margin-top: 6px;">Masuk</button>
        </form>

        <div class="demo-accounts">
            <p>Akun Demo (password: 123456):</p>
            <div class="demo-btns">
                <button type="button" class="btn btn-secondary btn-sm" onclick="fill('dosen@telkomuniversity.ac.id')">Dosen</button>
                <button type="button" class="btn btn-secondary btn-sm" onclick="fill('indra@student.telkomuniversity.ac.id')">Mahasiswa (Indra)</button>
                <button type="button" class="btn btn-secondary btn-sm" onclick="fill('admin@telkomuniversity.ac.id')">Admin</button>
            </div>
        </div>
    </div>
    <script>
        function fill(email) {
            document.getElementById('email').value = email;
            document.getElementById('password').value = '123456';
        }
    </script>
</body>
</html>
