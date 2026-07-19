<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>${project.name} - Test Cases</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header>
  <div class="container">
    <h1><a href="${pageContext.request.contextPath}/dashboard">Test Case Manager</a></h1>
    <nav>
      <a href="${pageContext.request.contextPath}/dashboard">Dashboard</a>
      <a href="${pageContext.request.contextPath}/runs?projectId=${project.id}">Runs</a>
      <a href="${pageContext.request.contextPath}/import?projectId=${project.id}">Import</a>
    </nav>
  </div>
</header>
<main class="container">
  <div class="page-header">
    <div>
      <h2>${project.name}</h2>
      <p class="text-muted">${project.description}</p>
    </div>
    <button class="btn" onclick="showModal('tcModal')">+ New Test Case</button>
  </div>

  <div class="breadcrumb">
    <a href="${pageContext.request.contextPath}/dashboard">Projects</a> / ${project.name}
  </div>

  <c:if test="${empty testCases}">
    <div class="empty-state">
      <p>No test cases yet. Create one manually or <a href="${pageContext.request.contextPath}/import?projectId=${project.id}">import from file</a>.</p>
    </div>
  </c:if>

  <div class="testcase-list">
    <c:forEach var="tc" items="${testCases}">
      <div class="card testcase-card">
        <div class="card-body">
          <div class="tc-header">
            <h3><a href="${pageContext.request.contextPath}/testcases?projectId=${project.id}&id=${tc.id}">${tc.title}</a></h3>
            <span class="badge badge-${tc.priority}">${tc.priority}</span>
            <span class="badge badge-${tc.status}">${tc.status}</span>
          </div>
          <p class="text-muted">${tc.description}</p>
          <div class="stats">
            <span>${tc.steps.size()} steps</span>
          </div>
        </div>
        <div class="card-actions">
          <form method="post" action="${pageContext.request.contextPath}/testcases" style="display:inline">
            <input type="hidden" name="action" value="delete">
            <input type="hidden" name="id" value="${tc.id}">
            <input type="hidden" name="projectId" value="${project.id}">
            <button class="btn btn-sm btn-danger" onclick="return confirm('Delete test case?')">Delete</button>
          </form>
        </div>
      </div>
    </c:forEach>
  </div>
</main>

<div id="tcModal" class="modal">
  <div class="modal-content modal-lg">
    <span class="close" onclick="hideModal('tcModal')">&times;</span>
    <h3>New Test Case</h3>
    <form method="post" action="${pageContext.request.contextPath}/testcases">
      <input type="hidden" name="action" value="create">
      <input type="hidden" name="projectId" value="${project.id}">
      <div class="form-group">
        <label>Title</label>
        <input type="text" name="title" required>
      </div>
      <div class="form-row">
        <div class="form-group">
          <label>Description</label>
          <textarea name="description" rows="2"></textarea>
        </div>
        <div class="form-group">
          <label>Priority</label>
          <select name="priority">
            <option>Low</option>
            <option selected>Medium</option>
            <option>High</option>
            <option>Critical</option>
          </select>
        </div>
      </div>
      <div class="form-group">
        <label>Test Steps</label>
        <div id="stepContainer">
          <div class="step-row">
            <input type="text" name="stepDesc" placeholder="Step description" class="step-desc">
            <input type="text" name="stepExpected" placeholder="Expected result" class="step-expected">
            <button type="button" class="btn btn-sm" onclick="removeStep(this)">X</button>
          </div>
        </div>
        <button type="button" class="btn btn-sm btn-secondary" onclick="addStep()">+ Add Step</button>
      </div>
      <button type="submit" class="btn">Create</button>
    </form>
  </div>
</div>

<script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
