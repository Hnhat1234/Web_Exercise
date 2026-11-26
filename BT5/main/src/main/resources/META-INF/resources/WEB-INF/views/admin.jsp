<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="app.validation.InputChecks" %>
<%@ page import="app.model.User" %>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Admin</title>
<style>
:root { color-scheme: light; }
* { box-sizing: border-box; }
body { margin: 0; font-family: system-ui, -apple-system, "Segoe UI", Roboto, Arial, sans-serif; background: #f4f5f7; color: #1f2933; }
.topbar { display: flex; align-items: center; justify-content: space-between; padding: 14px 24px; background: #fff; border-bottom: 1px solid #e4e7eb; }
.brand { font-weight: 600; }
.topbar form { margin: 0; }
.signout { padding: 7px 14px; border: 1px solid #cbd2d9; border-radius: 6px; background: #fff; font-size: 13px; cursor: pointer; }
.signout:hover { background: #f4f5f7; }
.wrap { max-width: 760px; margin: 48px auto; padding: 0 24px; }
h1 { font-size: 22px; margin: 0 0 24px; }
table { width: 100%; border-collapse: collapse; background: #fff; border: 1px solid #e4e7eb; border-radius: 8px; overflow: hidden; }
th, td { text-align: left; padding: 11px 16px; font-size: 14px; border-bottom: 1px solid #eef0f2; }
th { background: #f8f9fa; color: #52606d; font-weight: 600; font-size: 13px; }
tbody tr:last-child td { border-bottom: 0; }
.empty { color: #52606d; font-size: 14px; }
</style>
</head>
<body>
<header class="topbar">
  <span class="brand">Admin</span>
  <form action="${pageContext.request.contextPath}/logout" method="post">
    <button class="signout" type="submit">Sign out</button>
  </form>
</header>
<main class="wrap">
  <%
    String username = (String) request.getAttribute("username");
    @SuppressWarnings("unchecked")
    java.util.List<User> users = (java.util.List<User>) request.getAttribute("users");
  %>
  <h1>Signed in as <%= InputChecks.escapeHtml(username) %></h1>
  <%
    if (users == null || users.isEmpty()) {
  %>
    <p class="empty">No accounts yet.</p>
  <%
    } else {
  %>
    <table>
      <thead>
        <tr><th>Username</th><th>Email</th><th>Role</th></tr>
      </thead>
      <tbody>
        <%
          for (User user : users) {
        %>
        <tr>
          <td><%= InputChecks.escapeHtml(user.getUsername()) %></td>
          <td><%= InputChecks.escapeHtml(user.getEmail()) %></td>
          <td><%= user.getRole().name() %></td>
        </tr>
        <%
          }
        %>
      </tbody>
    </table>
  <%
    }
  %>
</main>
</body>
</html>
