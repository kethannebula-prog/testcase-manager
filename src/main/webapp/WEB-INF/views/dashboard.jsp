<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>Test Manager - Projects</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header>
  <div class="container">
    <h1><a href="${pageContext.request.contextPath}/dashboard">Test Case Manager</a></h1>
    <nav><a href="${pageContext.request.contextPath}/dashboard">Dashboard</a></nav>
  </div>
</header>
<main class="container">
  <div class="page-header">
    <h2>Projects</h2>
    <button class="btn" onclick="showModal('projectModal')">+ New Project</button>
  </div>

  <c:if test="${empty projects}">
    <div class="empty-state">
      <p>No projects yet. Create your first project to get started.</p>
    </div>
  </c:if>

  <div class="project-grid">
    <c:forEach var="p" items="${projects}">
      <div class="card project-card">
        <div class="card-body">
          <h3><a href="${pageContext.request.contextPath}/testcases?projectId=${p.id}">${p.name}</a></h3>
          <p class="text-muted">${p.description}</p>
          <div class="stats">
            <span>${tcCounts[p.id]} test cases</span>
            <span>${runCounts[p.id]} runs</span>
          </div>
        </div>
        <div class="card-actions">
          <a href="${pageContext.request.contextPath}/testcases?projectId=${p.id}" class="btn btn-sm">Test Cases</a>
          <a href="${pageContext.request.contextPath}/runs?projectId=${p.id}" class="btn btn-sm btn-secondary">Runs</a>
          <a href="${pageContext.request.contextPath}/import?projectId=${p.id}" class="btn btn-sm btn-secondary">Import</a>
          <form method="post" action="${pageContext.request.contextPath}/project" style="display:inline">
            <input type="hidden" name="action" value="delete">
            <input type="hidden" name="id" value="${p.id}">
            <button class="btn btn-sm btn-danger" onclick="return confirm('Delete project?')">Delete</button>
          </form>
        </div>
      </div>
    </c:forEach>
  </div>
</main>

<div id="projectModal" class="modal">
  <div class="modal-content">
    <span class="close" onclick="hideModal('projectModal')">&times;</span>
    <h3>New Project</h3>
    <form method="post" action="${pageContext.request.contextPath}/project">
      <input type="hidden" name="action" value="create">
      <div class="form-group">
        <label>Project Name</label>
        <input type="text" name="name" required>
      </div>
      <div class="form-group">
        <label>Description</label>
        <textarea name="description" rows="3"></textarea>
      </div>
      <button type="submit" class="btn">Create</button>
    </form>
  </div>
</div>

<script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
