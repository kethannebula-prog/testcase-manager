<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>${project.name} - Test Runs</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header>
  <div class="container">
    <h1><a href="${pageContext.request.contextPath}/dashboard">Test Case Manager</a></h1>
    <nav>
      <a href="${pageContext.request.contextPath}/dashboard">Dashboard</a>
      <a href="${pageContext.request.contextPath}/testcases?projectId=${project.id}">Test Cases</a>
    </nav>
  </div>
</header>
<main class="container">
  <div class="page-header">
    <div>
      <h2>${project.name} - Test Runs</h2>
    </div>
    <button class="btn" onclick="showModal('runModal')">+ New Run</button>
  </div>

  <div class="breadcrumb">
    <a href="${pageContext.request.contextPath}/dashboard">Projects</a> / ${project.name} / Runs
  </div>

  <c:if test="${empty runs}">
    <div class="empty-state">
      <p>No test runs yet. Create a new run to start testing.</p>
    </div>
  </c:if>

  <div class="run-list">
    <c:forEach var="r" items="${runs}">
      <div class="card run-card">
        <div class="card-body">
          <div class="run-header">
            <h3><a href="${pageContext.request.contextPath}/runs?projectId=${project.id}&id=${r.id}">${r.name}</a></h3>
            <span class="badge badge-${r.status}">${r.status}</span>
          </div>
          <p class="text-muted">By: ${r.executedBy} | Started: ${r.startedAt}</p>
          <div class="progress-bar">
            <div class="progress-pass" style="width:${r.totalSteps > 0 ? r.passed * 100 / r.totalSteps : 0}%"></div>
            <div class="progress-fail" style="width:${r.totalSteps > 0 ? r.failed * 100 / r.totalSteps : 0}%"></div>
            <div class="progress-block" style="width:${r.totalSteps > 0 ? r.blocked * 100 / r.totalSteps : 0}%"></div>
          </div>
          <div class="stats">
            <span class="text-pass">${r.passed} passed</span>
            <span class="text-fail">${r.failed} failed</span>
            <span class="text-block">${r.blocked} blocked</span>
            <span>${r.totalSteps} total</span>
          </div>
        </div>
      </div>
    </c:forEach>
  </div>
</main>

<div id="runModal" class="modal">
  <div class="modal-content modal-lg">
    <span class="close" onclick="hideModal('runModal')">&times;</span>
    <h3>New Test Run</h3>
    <form method="post" action="${pageContext.request.contextPath}/runs">
      <input type="hidden" name="action" value="create">
      <input type="hidden" name="projectId" value="${project.id}">
      <div class="form-group">
        <label>Run Name</label>
        <input type="text" name="name" required>
      </div>
      <div class="form-group">
        <label>Executed By</label>
        <input type="text" name="executedBy">
      </div>
      <div class="form-group">
        <label>Select Test Cases</label>
        <div class="checkbox-list">
          <c:forEach var="tc" items="${testCases}">
            <label class="checkbox-item">
              <input type="checkbox" name="testCaseIds" value="${tc.id}">
              ${tc.title} (${tc.steps.size()} steps)
            </label>
          </c:forEach>
        </div>
      </div>
      <button type="submit" class="btn">Start Run</button>
    </form>
  </div>
</div>

<script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
