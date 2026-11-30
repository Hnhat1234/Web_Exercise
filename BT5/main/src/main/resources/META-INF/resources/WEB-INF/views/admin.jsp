<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="app.validation.InputChecks" %>
<%@ page import="app.model.User" %>
<%@ page import="org.springframework.data.domain.Page" %>
<%@ page import="java.net.URLEncoder" %>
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
.nav { display: flex; align-items: center; gap: 18px; }
.nav a { color: #52606d; text-decoration: none; font-size: 14px; }
.nav a:hover { color: #1f2933; }
.topbar form { margin: 0; }
.signout { padding: 7px 14px; border: 1px solid #cbd2d9; border-radius: 6px; background: #fff; font-size: 13px; cursor: pointer; }
.signout:hover { background: #f4f5f7; }
.wrap { max-width: 820px; margin: 48px auto; padding: 0 24px; }
h1 { font-size: 22px; margin: 0 0 24px; }
.search { display: flex; gap: 8px; margin: 0 0 20px; }
.search input[type="text"] { flex: 1; padding: 9px 12px; border: 1px solid #cbd2d9; border-radius: 6px; font-size: 14px; }
.btn { padding: 9px 16px; border: 1px solid #cbd2d9; border-radius: 6px; background: #fff; font-size: 14px; cursor: pointer; }
.btn:hover { background: #f4f5f7; }
table { width: 100%; border-collapse: collapse; background: #fff; border: 1px solid #e4e7eb; border-radius: 8px; overflow: hidden; }
th, td { text-align: left; padding: 11px 16px; font-size: 14px; border-bottom: 1px solid #eef0f2; }
th { background: #f8f9fa; color: #52606d; font-weight: 600; font-size: 13px; }
tbody tr:last-child td { border-bottom: 0; }
.empty { color: #52606d; font-size: 14px; }
.pager { display: flex; gap: 6px; margin-top: 18px; }
.pager a, .pager span { padding: 6px 11px; border: 1px solid #cbd2d9; border-radius: 6px; font-size: 13px; text-decoration: none; color: #52606d; background: #fff; }
.pager .current { background: #1f2933; border-color: #1f2933; color: #fff; }
</style>
</head>
<body>
<header class="topbar">
  <span class="brand">Admin</span>
  <div class="nav">
    <a href="${pageContext.request.contextPath}/admin">Users</a>
    <a href="${pageContext.request.contextPath}/admin/categories">Categories</a>
    <form action="${pageContext.request.contextPath}/logout" method="post">
      <button class="signout" type="submit">Sign out</button>
    </form>
  </div>
</header>
<main class="wrap">
  <%
    String username = (String) request.getAttribute("username");
    String name = (String) request.getAttribute("name");
    @SuppressWarnings("unchecked")
    Page<User> users = (Page<User>) request.getAttribute("users");
    Integer currentPage = (Integer) request.getAttribute("currentPage");
    Integer totalPages = (Integer) request.getAttribute("totalPages");
    Integer size = (Integer) request.getAttribute("size");
    String ctx = request.getContextPath();
    String encodedName = URLEncoder.encode(name == null ? "" : name, "UTF-8");
    int cp = currentPage == null ? 1 : currentPage;
    int tp = totalPages == null ? 0 : totalPages;
  %>
  <h1>Signed in as <%= InputChecks.escapeHtml(username) %></h1>

  <form class="search" action="<%= ctx %>/search/username" method="get">
    <input type="text" name="name" value="<%= InputChecks.escapeHtml(name) %>" placeholder="Search by username">
    <input type="hidden" name="size" value="<%= size == null ? 3 : size %>">
    <button class="btn" type="submit">Search</button>
  </form>

  <%
    if (users == null || users.isEmpty()) {
  %>
    <p class="empty">No accounts found.</p>
  <%
    } else {
  %>
    <table>
      <thead>
        <tr><th>Username</th><th>Email</th><th>Role</th></tr>
      </thead>
      <tbody>
        <%
          for (User user : users.getContent()) {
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
      if (tp > 1) {
    %>
    <div class="pager">
      <%
        for (int p = 1; p <= tp; p++) {
          if (p == cp) {
      %>
        <span class="current"><%= p %></span>
      <%
          } else {
      %>
        <a href="<%= ctx %>/search/username?name=<%= encodedName %>&page=<%= p %>&size=<%= size == null ? 3 : size %>"><%= p %></a>
      <%
          }
        }
      %>
    </div>
    <%
      }
    %>
  <%
    }
  %>
</main>
</body>
</html>
