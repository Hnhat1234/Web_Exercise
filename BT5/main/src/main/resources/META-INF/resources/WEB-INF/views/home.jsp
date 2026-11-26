<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="app.validation.InputChecks" %>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Home</title>
<style>
:root { color-scheme: light; }
* { box-sizing: border-box; }
body { margin: 0; font-family: system-ui, -apple-system, "Segoe UI", Roboto, Arial, sans-serif; background: #f4f5f7; color: #1f2933; }
.topbar { display: flex; align-items: center; justify-content: space-between; padding: 14px 24px; background: #fff; border-bottom: 1px solid #e4e7eb; }
.brand { font-weight: 600; }
.topbar form { margin: 0; }
.signout { padding: 7px 14px; border: 1px solid #cbd2d9; border-radius: 6px; background: #fff; font-size: 13px; cursor: pointer; }
.signout:hover { background: #f4f5f7; }
.wrap { max-width: 640px; margin: 48px auto; padding: 0 24px; }
h1 { font-size: 22px; margin: 0 0 8px; }
p { color: #52606d; font-size: 14px; }
</style>
</head>
<body>
<header class="topbar">
  <span class="brand">User Home</span>
  <form action="${pageContext.request.contextPath}/logout" method="post">
    <button class="signout" type="submit">Sign out</button>
  </form>
</header>
<main class="wrap">
  <%
    String username = (String) request.getAttribute("username");
    String role = (String) request.getAttribute("role");
  %>
  <h1>Welcome, <%= InputChecks.escapeHtml(username) %></h1>
  <p>You are signed in as <strong><%= InputChecks.escapeHtml(role) %></strong>.</p>
</main>
</body>
</html>
