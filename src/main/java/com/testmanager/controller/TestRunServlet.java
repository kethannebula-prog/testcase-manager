package com.testmanager.controller;

import com.testmanager.dao.*;
import com.testmanager.model.*;
import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class TestRunServlet extends HttpServlet {

  private final ProjectDAO projectDAO = new ProjectDAO();
  private final TestCaseDAO testCaseDAO = new TestCaseDAO();
  private final TestStepDAO testStepDAO = new TestStepDAO();
  private final TestRunDAO testRunDAO = new TestRunDAO();
  private final StepResultDAO stepResultDAO = new StepResultDAO();
  private final RunTestCaseDAO runTestCaseDAO = new RunTestCaseDAO();

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
    int projectId = Integer.parseInt(req.getParameter("projectId"));
    Project project = projectDAO.findById(projectId);
    if (project == null) { resp.sendRedirect(req.getContextPath() + "/dashboard"); return; }

    String runIdStr = req.getParameter("id");
    if (runIdStr != null) {
      int runId = Integer.parseInt(runIdStr);
      TestRun run = testRunDAO.findById(runId);
      List<Integer> tcIds = runTestCaseDAO.findTestCasesByRun(runId);
      List<TestCase> testCases = tcIds.stream().map(id -> {
        TestCase tc = testCaseDAO.findById(id);
        if (tc != null) tc.setSteps(testStepDAO.findByTestCase(id));
        return tc;
      }).collect(Collectors.toList());
      List<StepResult> allResults = stepResultDAO.findByRun(runId);

      req.setAttribute("run", run);
      req.setAttribute("testCases", testCases);
      req.setAttribute("results", allResults);
      req.setAttribute("project", project);
      req.getRequestDispatcher("/WEB-INF/views/testruns/execute.jsp").forward(req, resp);
      return;
    }

    List<TestRun> runs = testRunDAO.findByProject(projectId);
    List<TestCase> allTestCases = testCaseDAO.findByProject(projectId);
    for (TestCase tc : allTestCases) tc.setSteps(testStepDAO.findByTestCase(tc.getId()));
    req.setAttribute("runs", runs);
    req.setAttribute("testCases", allTestCases);
    req.setAttribute("project", project);
    req.getRequestDispatcher("/WEB-INF/views/testruns/list.jsp").forward(req, resp);
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
    int projectId = Integer.parseInt(req.getParameter("projectId"));
    String action = req.getParameter("action");

    if ("create".equals(action)) {
      String name = req.getParameter("name");
      String executedBy = req.getParameter("executedBy");
      String[] tcIds = req.getParameterValues("testCaseIds");

      TestRun run = new TestRun();
      run.setProjectId(projectId);
      run.setName(name);
      run.setExecutedBy(executedBy);
      run.setStatus("In Progress");
      int runId = testRunDAO.save(run);

      if (tcIds != null) {
        List<Integer> ids = java.util.Arrays.stream(tcIds).map(Integer::parseInt).collect(Collectors.toList());
        runTestCaseDAO.addTestCases(runId, ids);

        for (int tcId : ids) {
          List<TestStep> steps = testStepDAO.findByTestCase(tcId);
          List<Integer> stepIds = steps.stream().map(TestStep::getId).collect(Collectors.toList());
          stepResultDAO.initResults(runId, tcId, stepIds);
        }
      }

      resp.sendRedirect(req.getContextPath() + "/runs?projectId=" + projectId + "&id=" + runId);

    } else if ("updateStep".equals(action)) {
      int resultId = Integer.parseInt(req.getParameter("resultId"));
      String status = req.getParameter("status");
      String actualResult = req.getParameter("actualResult");
      String notes = req.getParameter("notes");
      stepResultDAO.updateResult(resultId, status, actualResult, notes);

      int runId = Integer.parseInt(req.getParameter("runId"));
      int passed = stepResultDAO.countByRunAndStatus(runId, "Passed");
      int failed = stepResultDAO.countByRunAndStatus(runId, "Failed");
      int blocked = stepResultDAO.countByRunAndStatus(runId, "Blocked");
      int total = passed + failed + blocked;
      testRunDAO.updateCounts(runId, total, passed, failed, blocked);

      resp.sendRedirect(req.getContextPath() + "/runs?projectId=" + projectId + "&id=" + runId);
    }
  }
}
