package com.testmanager.controller;

import com.testmanager.dao.*;
import com.testmanager.model.*;
import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;

public class DashboardServlet extends HttpServlet {

  private final ProjectDAO projectDAO = new ProjectDAO();
  private final TestCaseDAO testCaseDAO = new TestCaseDAO();
  private final TestRunDAO testRunDAO = new TestRunDAO();

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
    java.util.List<Project> projects = projectDAO.findAll();
    req.setAttribute("projects", projects);

    java.util.Map<Integer, Integer> tcCounts = new java.util.HashMap<>();
    java.util.Map<Integer, Integer> runCounts = new java.util.HashMap<>();
    for (Project p : projects) {
      tcCounts.put(p.getId(), testCaseDAO.countByProject(p.getId()));
      runCounts.put(p.getId(), testRunDAO.findByProject(p.getId()).size());
    }
    req.setAttribute("tcCounts", tcCounts);
    req.setAttribute("runCounts", runCounts);
    req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
  }
}
