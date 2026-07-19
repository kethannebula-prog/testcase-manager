package com.testmanager.controller;

import com.testmanager.dao.*;
import com.testmanager.model.*;
import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

public class ProjectServlet extends HttpServlet {

  private final ProjectDAO projectDAO = new ProjectDAO();
  private final TestCaseDAO testCaseDAO = new TestCaseDAO();
  private final TestStepDAO testStepDAO = new TestStepDAO();

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
    String action = req.getParameter("action");
    if ("testcases".equals(action)) {
      int projectId = Integer.parseInt(req.getParameter("projectId"));
      Project project = projectDAO.findById(projectId);
      if (project == null) { resp.sendRedirect(req.getContextPath() + "/dashboard"); return; }
      List<TestCase> testCases = testCaseDAO.findByProject(projectId);
      for (TestCase tc : testCases) tc.setSteps(testStepDAO.findByTestCase(tc.getId()));
      req.setAttribute("testCases", testCases);
      req.setAttribute("project", project);
      req.getRequestDispatcher("/WEB-INF/views/testcases/list.jsp").forward(req, resp);
    } else {
      resp.sendRedirect(req.getContextPath() + "/dashboard");
    }
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
    String action = req.getParameter("action");

    if ("create".equals(action)) {
      String name = req.getParameter("name");
      String desc = req.getParameter("description");
      Project p = new Project();
      p.setName(name);
      p.setDescription(desc);
      int id = projectDAO.save(p);
      resp.sendRedirect(req.getContextPath() + "/dashboard");
    } else if ("update".equals(action)) {
      int id = Integer.parseInt(req.getParameter("id"));
      Project p = projectDAO.findById(id);
      if (p != null) {
        p.setName(req.getParameter("name"));
        p.setDescription(req.getParameter("description"));
        projectDAO.update(p);
      }
      resp.sendRedirect(req.getContextPath() + "/project?action=testcases&projectId=" + id);
    } else if ("delete".equals(action)) {
      int id = Integer.parseInt(req.getParameter("id"));
      projectDAO.delete(id);
      resp.sendRedirect(req.getContextPath() + "/dashboard");
    }
  }
}
