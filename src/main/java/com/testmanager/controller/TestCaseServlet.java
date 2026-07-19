package com.testmanager.controller;

import com.testmanager.dao.*;
import com.testmanager.model.*;
import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

public class TestCaseServlet extends HttpServlet {

  private final ProjectDAO projectDAO = new ProjectDAO();
  private final TestCaseDAO testCaseDAO = new TestCaseDAO();
  private final TestStepDAO testStepDAO = new TestStepDAO();

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
    int projectId = Integer.parseInt(req.getParameter("projectId"));
    Project project = projectDAO.findById(projectId);
    if (project == null) { resp.sendRedirect(req.getContextPath() + "/dashboard"); return; }

    String tcIdStr = req.getParameter("id");
    if (tcIdStr != null) {
      int tcId = Integer.parseInt(tcIdStr);
      TestCase tc = testCaseDAO.findById(tcId);
      if (tc != null) tc.setSteps(testStepDAO.findByTestCase(tcId));
      req.setAttribute("testCase", tc);
      req.setAttribute("project", project);
      req.getRequestDispatcher("/WEB-INF/views/testcases/detail.jsp").forward(req, resp);
      return;
    }

    List<TestCase> testCases = testCaseDAO.findByProject(projectId);
    for (TestCase tc : testCases) tc.setSteps(testStepDAO.findByTestCase(tc.getId()));
    req.setAttribute("testCases", testCases);
    req.setAttribute("project", project);
    req.getRequestDispatcher("/WEB-INF/views/testcases/list.jsp").forward(req, resp);
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
    int projectId = Integer.parseInt(req.getParameter("projectId"));
    String action = req.getParameter("action");

    if ("create".equals(action)) {
      String title = req.getParameter("title");
      String desc = req.getParameter("description");
      String priority = req.getParameter("priority");

      TestCase tc = new TestCase();
      tc.setProjectId(projectId);
      tc.setTitle(title);
      tc.setDescription(desc);
      tc.setPriority(priority != null ? priority : "Medium");
      tc.setStatus("Active");
      int tcId = testCaseDAO.save(tc);

      String[] stepDescs = req.getParameterValues("stepDesc");
      String[] stepExpected = req.getParameterValues("stepExpected");
      if (stepDescs != null) {
        for (int i = 0; i < stepDescs.length; i++) {
          if (stepDescs[i] != null && !stepDescs[i].isEmpty()) {
            TestStep step = new TestStep();
            step.setTestCaseId(tcId);
            step.setStepNumber(i + 1);
            step.setDescription(stepDescs[i]);
            step.setExpectedResult(stepExpected != null && i < stepExpected.length ? stepExpected[i] : null);
            testStepDAO.save(step);
          }
        }
      }
      resp.sendRedirect(req.getContextPath() + "/testcases?projectId=" + projectId);

    } else if ("update".equals(action)) {
      int tcId = Integer.parseInt(req.getParameter("id"));
      TestCase tc = testCaseDAO.findById(tcId);
      if (tc != null) {
        tc.setTitle(req.getParameter("title"));
        tc.setDescription(req.getParameter("description"));
        tc.setPriority(req.getParameter("priority"));
        testCaseDAO.update(tc);
      }
      resp.sendRedirect(req.getContextPath() + "/testcases?projectId=" + projectId + "&id=" + tcId);

    } else if ("delete".equals(action)) {
      int tcId = Integer.parseInt(req.getParameter("id"));
      testCaseDAO.delete(tcId);
      resp.sendRedirect(req.getContextPath() + "/testcases?projectId=" + projectId);
    }
  }
}
