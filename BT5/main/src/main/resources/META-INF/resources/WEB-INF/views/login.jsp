<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="app.validation.InputChecks" %>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Sign in</title>
<style>
:root { color-scheme: light; }
* { box-sizing: border-box; }
body { margin: 0; font-family: system-ui, -apple-system, "Segoe UI", Roboto, Arial, sans-serif; background: #f4f5f7; color: #1f2933; }
.card { max-width: 360px; margin: 72px auto; background: #fff; border: 1px solid #e4e7eb; border-radius: 8px; padding: 28px 24px; }
h1 { font-size: 20px; font-weight: 600; margin: 0 0 18px; }
label { display: block; font-size: 13px; color: #52606d; margin: 14px 0 5px; }
input { width: 100%; padding: 9px 10px; border: 1px solid #cbd2d9; border-radius: 6px; font-size: 14px; }
input:focus { outline: 2px solid #bfdbfe; border-color: #2563eb; }
button { width: 100%; margin-top: 20px; padding: 10px; border: 0; border-radius: 6px; background: #2563eb; color: #fff; font-size: 14px; cursor: pointer; }
button:hover { background: #1d4ed8; }
.error { color: #b91c1c; font-size: 13px; margin: 0 0 10px; }
.notice { color: #047857; font-size: 13px; margin: 0 0 10px; }
.muted { font-size: 13px; color: #52606d; margin: 16px 0 0; }
.muted + .muted { margin-top: 6px; }
a { color: #2563eb; }
</style>
</head>
<body>
<main class="card">
  <h1>Sign in</h1>
  <%
    String error = (String) request.getAttribute("error");
    if (error != null) {
  %>
    <p class="error"><%= InputChecks.escapeHtml(error) %></p>
  <%
    }
    if ("1".equals(request.getParameter("registered"))) {
  %>
    <p class="notice">Your account has been created. Please sign in.</p>
  <%
    }
  %>
  <form action="${pageContext.request.contextPath}/login" method="post">
    <label for="username">Username</label>
    <input type="text" id="username" name="username" autocomplete="username" required>
    <label for="password">Password</label>
    <input type="password" id="password" name="password" autocomplete="current-password" required>
    <button type="submit">Sign in</button>
  </form>
  <p class="muted">Don't have an account? <a href="${pageContext.request.contextPath}/register">Register</a></p>
  <p class="muted">Administrator? <a href="${pageContext.request.contextPath}/admin/register">Admin sign-up</a></p>
</main>
</body>
</html>
