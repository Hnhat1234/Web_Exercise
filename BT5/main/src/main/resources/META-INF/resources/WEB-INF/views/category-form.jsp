<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="app.validation.InputChecks" %>
<%@ page import="app.model.Category" %>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Category</title>
<style>
:root { color-scheme: light; }
* { box-sizing: border-box; }
body { margin: 0; font-family: system-ui, -apple-system, "Segoe UI", Roboto, Arial, sans-serif; background: #f4f5f7; color: #1f2933; }
.topbar { display: flex; align-items: center; justify-content: space-between; padding: 14px 24px; background: #fff; border-bottom: 1px solid #e4e7eb; }
.brand { font-weight: 600; }
.topbar form { margin: 0; }
.signout { padding: 7px 14px; border: 1px solid #cbd2d9; border-radius: 6px; background: #fff; font-size: 13px; cursor: pointer; }
.signout:hover { background: #f4f5f7; }
.wrap { max-width: 560px; margin: 48px auto; padding: 0 24px; }
h1 { font-size: 22px; margin: 0 0 20px; }
.error { padding: 10px 14px; margin: 0 0 16px; border-radius: 6px; font-size: 14px; background: #fde8e8; color: #a61b1b; }
form.card { background: #fff; border: 1px solid #e4e7eb; border-radius: 8px; padding: 20px; }
label { display: block; margin-bottom: 16px; font-size: 13px; font-weight: 600; color: #52606d; }
input[type="text"], textarea { display: block; width: 100%; margin-top: 6px; padding: 9px 12px; border: 1px solid #cbd2d9; border-radius: 6px; font-size: 14px; font-family: inherit; font-weight: 400; color: #1f2933; }
textarea { resize: vertical; min-height: 90px; }
.buttons { display: flex; align-items: center; gap: 12px; }
.btn { padding: 9px 16px; border: 1px solid #cbd2d9; border-radius: 6px; background: #fff; font-size: 14px; color: #1f2933; text-decoration: none; cursor: pointer; }
.btn.primary { background: #1f2933; border-color: #1f2933; color: #fff; }
.btn.primary:hover { background: #323f4b; }
.btn:hover { background: #f4f5f7; }
.btn.primary:hover { background: #323f4b; }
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
    String ctx = request.getContextPath();
    Category category = (Category) request.getAttribute("category");
    Long categoryId = (Long) request.getAttribute("categoryId");
    String error = (String) request.getAttribute("error");
    String categoryName = category == null ? "" : category.getName();
    String description = category == null ? "" : category.getDescription();
    boolean editing = categoryId != null;
    String action = editing ? ctx + "/admin/categories/" + categoryId : ctx + "/admin/categories";
  %>
  <h1><%= editing ? "Edit category" : "New category" %></h1>

  <% if (error != null) { %>
    <p class="error"><%= InputChecks.escapeHtml(error) %></p>
  <% } %>

  <form class="card" action="<%= action %>" method="post">
    <label>
      Name
      <input type="text" name="name" value="<%= InputChecks.escapeHtml(categoryName) %>" maxlength="50" required>
    </label>
    <label>
      Description
      <textarea name="description" maxlength="255"><%= InputChecks.escapeHtml(description) %></textarea>
    </label>
    <div class="buttons">
      <button class="btn primary" type="submit">Save</button>
      <a class="btn" href="<%= ctx %>/admin/categories">Cancel</a>
    </div>
  </form>
</main>
</body>
</html>
