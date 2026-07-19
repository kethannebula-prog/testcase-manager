<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>${testCase.title} - Details</title>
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
  <div class="breadcrumb">
    <a href="${pageContext.request.contextPath}/dashboard">Projects</a> /
    <a href="${pageContext.request.contextPath}/testcases?projectId=${project.id}">${project.name}</a> /
    ${testCase.title}
  </div>

  <div class="card">
    <div class="card-body">
      <div class="page-header">
        <div>
          <h2>${testCase.title}</h2>
          <span class="badge badge-${testCase.priority}">${testCase.priority}</span>
          <span class="badge badge-${testCase.status}">${testCase.status}</span>
        </div>
        <button class="btn btn-secondary" onclick="showModal('editModal')">Edit</button>
      </div>
      <p>${testCase.description}</p>
    </div>
  </div>

  <h3>Steps (${testCase.steps.size()})</h3>
  <table class="table">
    <thead>
      <tr>
        <th>#</th>
        <th>Description</th>
        <th>Expected Result</th>
      </tr>
    </thead>
    <tbody>
      <c:forEach var="step" items="${testCase.steps}">
        <tr>
          <td>${step.stepNumber}</td>
          <td>${step.description}</td>
          <td>${step.expectedResult}</td>
        </tr>
      </c:forEach>
    </tbody>
  </table>

  <a href="${pageContext.request.contextPath}/runs?projectId=${project.id}" class="btn">Run Tests</a>
</main>

<div id="editModal" class="modal">
  <div class="modal-content">
    <span class="close" onclick="hideModal('editModal')">&times;</span>
    <h3>Edit Test Case</h3>
    <form method="post" action="${pageContext.request.contextPath}/testcases">
      <input type="hidden" name="action" value="update">
      <input type="hidden" name="projectId" value="${project.id}">
      <input type="hidden" name="id" value="${testCase.id}">
      <div class="form-group">
        <label>Title</label>
        <input type="text" name="title" value="${testCase.title}" required>
      </div>
      <div class="form-group">
        <label>Description</label>
        <textarea name="description" rows="2">${testCase.description}</textarea>
      </div>
      <div class="form-group">
        <label>Priority</label>
        <select name="priority">
          <option ${testCase.priority == 'Low' ? 'selected' : ''}>Low</option>
          <option ${testCase.priority == 'Medium' ? 'selected' : ''}>Medium</option>
          <option ${testCase.priority == 'High' ? 'selected' : ''}>High</option>
          <option ${testCase.priority == 'Critical' ? 'selected' : ''}>Critical</option>
        </select>
      </div>
      <button type="submit" class="btn">Save</button>
    </form>
  </div>
</div>

<script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
