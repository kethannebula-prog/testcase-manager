<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>${run.name} - Execute</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header>
  <div class="container">
    <h1><a href="${pageContext.request.contextPath}/dashboard">Test Case Manager</a></h1>
    <nav>
      <a href="${pageContext.request.contextPath}/dashboard">Dashboard</a>
      <a href="${pageContext.request.contextPath}/testcases?projectId=${project.id}">Test Cases</a>
      <a href="${pageContext.request.contextPath}/runs?projectId=${project.id}">Runs</a>
    </nav>
  </div>
</header>
<main class="container">
  <div class="breadcrumb">
    <a href="${pageContext.request.contextPath}/dashboard">Projects</a> /
    <a href="${pageContext.request.contextPath}/runs?projectId=${project.id}">${project.name}</a> /
    ${run.name}
  </div>

  <div class="page-header">
    <div>
      <h2>${run.name}</h2>
      <span class="badge badge-${run.status}">${run.status}</span>
    </div>
    <div class="run-summary">
      <div class="summary-item text-pass">Passed: ${run.passed}</div>
      <div class="summary-item text-fail">Failed: ${run.failed}</div>
      <div class="summary-item text-block">Blocked: ${run.blocked}</div>
      <div class="summary-item">Total: ${run.totalSteps}</div>
    </div>
  </div>

  <c:forEach var="tc" items="${testCases}">
    <div class="card">
      <div class="card-body">
        <h3>${tc.title}</h3>
        <c:if test="${not empty tc.steps}">
          <table class="table">
            <thead>
              <tr>
                <th>#</th>
                <th>Step</th>
                <th>Expected</th>
                <th>Status</th>
                <th>Actual Result</th>
                <th>Notes</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="step" items="${tc.steps}">
                <c:set var="sr" value="${null}" />
                <c:forEach var="r" items="${results}">
                  <c:if test="${r.stepId == step.id}">
                    <c:set var="sr" value="${r}" />
                  </c:if>
                </c:forEach>
                <tr class="step-row-${sr != null ? sr.status : 'Pending'}">
                  <td>${step.stepNumber}</td>
                  <td>${step.description}</td>
                  <td>${step.expectedResult}</td>
                  <td><span class="badge badge-${sr != null ? sr.status : 'Pending'}">${sr != null ? sr.status : 'Pending'}</span></td>
                  <td>${sr != null ? sr.actualResult : ''}</td>
                  <td>${sr != null ? sr.notes : ''}</td>
                  <td>
                    <c:if test="${run.status == 'In Progress' || run.status == 'Completed'}">
                      <button class="btn btn-sm btn-pass" onclick="executeStep(${sr.id}, 'Passed', ${run.id}, ${project.id})">Pass</button>
                      <button class="btn btn-sm btn-fail" onclick="executeStep(${sr.id}, 'Failed', ${run.id}, ${project.id})">Fail</button>
                      <button class="btn btn-sm btn-block" onclick="executeStep(${sr.id}, 'Blocked', ${run.id}, ${project.id})">Block</button>
                    </c:if>
                  </td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </c:if>
      </div>
    </div>
  </c:forEach>
</main>

<form id="stepForm" method="post" action="${pageContext.request.contextPath}/runs" style="display:none">
  <input type="hidden" name="action" value="updateStep">
  <input type="hidden" name="projectId" id="fProjectId">
  <input type="hidden" name="resultId" id="fResultId">
  <input type="hidden" name="status" id="fStatus">
  <input type="hidden" name="runId" id="fRunId">
</form>

<script>
function executeStep(resultId, status, runId, projectId) {
  if (status === 'Failed' || status === 'Blocked') {
    const notes = prompt('Enter notes/actual result for ' + status + ':');
    if (notes === null) return;
    document.getElementById('fResultId').value = resultId;
    document.getElementById('fStatus').value = status;
    document.getElementById('fRunId').value = runId;
    document.getElementById('fProjectId').value = projectId;
    const form = document.getElementById('stepForm');
    const input = document.createElement('input');
    input.type = 'hidden';
    input.name = 'actualResult';
    input.value = notes;
    form.appendChild(input);
    const notesInput = document.createElement('input');
    notesInput.type = 'hidden';
    notesInput.name = 'notes';
    notesInput.value = notes;
    form.appendChild(notesInput);
    form.submit();
  } else {
    document.getElementById('fResultId').value = resultId;
    document.getElementById('fStatus').value = status;
    document.getElementById('fRunId').value = runId;
    document.getElementById('fProjectId').value = projectId;
    document.getElementById('stepForm').submit();
  }
}
</script>

<script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
