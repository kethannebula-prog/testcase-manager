<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>Import Test Cases</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header>
  <div class="container">
    <h1><a href="${pageContext.request.contextPath}/dashboard">Test Case Manager</a></h1>
    <nav>
      <a href="${pageContext.request.contextPath}/dashboard">Dashboard</a>
      <a href="${pageContext.request.contextPath}/testcases?projectId=${projectId}">Test Cases</a>
    </nav>
  </div>
</header>
<main class="container">
  <h2>Import Test Cases</h2>

  <c:if test="${imported > 0}">
    <div class="alert alert-success">Imported ${imported} test cases successfully!</div>
  </c:if>
  <c:if test="${not empty errors}">
    <div class="alert alert-danger">
      <c:forEach var="err" items="${errors}"><p>${err}</p></c:forEach>
    </div>
  </c:if>

  <div class="card">
    <div class="card-body">
      <h3>Upload File</h3>
      <form method="post" action="${pageContext.request.contextPath}/import" enctype="multipart/form-data">
        <input type="hidden" name="projectId" value="${projectId}">
        <div class="form-group">
          <label>Format</label>
          <select name="format" id="formatSelect">
            <option value="excel">Excel (.xlsx)</option>
            <option value="csv">CSV</option>
            <option value="json">JSON</option>
            <option value="yaml">YAML</option>
          </select>
        </div>
        <div class="form-group" id="fileGroup">
          <label>File</label>
          <input type="file" name="file" accept=".xlsx,.csv,.json,.yaml,.yml">
        </div>
        <button type="submit" class="btn">Import</button>
      </form>
    </div>
  </div>

  <div class="card">
    <div class="card-body">
      <h3>Manual Input</h3>
      <p class="text-muted">Format: TC: Test Case Title on one line, then Step: description | expected result on following lines.</p>
      <form method="post" action="${pageContext.request.contextPath}/import">
        <input type="hidden" name="projectId" value="${projectId}">
        <div class="form-group">
          <textarea name="manualData" rows="10" style="width:100%;font-family:monospace" placeholder="TC: Login Test
Step: Enter valid username | User should be accepted
Step: Enter valid password | Password should be accepted
Step: Click Login | User is redirected to dashboard

TC: Logout Test
Step: Click logout button | User is logged out and redirected to login page"></textarea>
        </div>
        <button type="submit" class="btn">Import Manual</button>
      </form>
    </div>
  </div>

  <div class="card">
    <div class="card-body">
      <h3>Sample Formats</h3>
      <div class="sample-formats">
        <div>
          <h4>CSV</h4>
          <pre>TestCaseID,Title,Description,Priority,StepDescription,ExpectedResult
TC1,Login Test,Verify login functionality,High,Enter username,Field accepts input
TC1,Login Test,Verify login functionality,High,Enter password,Field accepts input
TC1,Login Test,Verify login functionality,High,Click login,Redirect to dashboard</pre>
        </div>
        <div>
          <h4>JSON</h4>
          <pre>{
  "testCases": [
    {
      "title": "Login Test",
      "description": "Verify login",
      "priority": "High",
      "steps": [
        {"description": "Enter username", "expectedResult": "Field accepts input"},
        {"description": "Click login", "expectedResult": "Redirect to dashboard"}
      ]
    }
  ]
}</pre>
        </div>
        <div>
          <h4>YAML</h4>
          <pre>testCases:
  - title: Login Test
    description: Verify login
    priority: High
    steps:
      - description: Enter username
        expectedResult: Field accepts input
      - description: Click login
        expectedResult: Redirect to dashboard</pre>
        </div>
      </div>
    </div>
  </div>
</main>

<script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
