package com.testmanager.controller;

import com.testmanager.dao.TestCaseDAO;
import com.testmanager.dao.TestStepDAO;
import com.testmanager.model.TestCase;
import com.testmanager.model.TestStep;
import com.testmanager.service.ImportService;
import com.testmanager.util.FileParser;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 10 * 1024 * 1024)
public class ImportServlet extends HttpServlet {

  private final FileParser fileParser = new FileParser();
  private final ImportService importService = new ImportService();
  private final TestCaseDAO testCaseDAO = new TestCaseDAO();
  private final TestStepDAO testStepDAO = new TestStepDAO();

  @Override
  protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
    String projectId = req.getParameter("projectId");
    if (projectId != null) req.setAttribute("projectId", Integer.parseInt(projectId));
    req.getRequestDispatcher("/WEB-INF/views/testcases/import.jsp").forward(req, resp);
  }

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
    int projectId = Integer.parseInt(req.getParameter("projectId"));
    String format = req.getParameter("format");
    Part filePart = req.getPart("file");
    String manualData = req.getParameter("manualData");

    FileParser.ImportResult parseResult = new FileParser.ImportResult();

    if (filePart != null && filePart.getSize() > 0) {
      switch (format) {
        case "excel":
          parseResult = fileParser.parseExcel(filePart.getInputStream(), projectId);
          break;
        case "csv":
          parseResult = fileParser.parseCSV(filePart.getInputStream(), projectId);
          break;
        case "json":
          parseResult = fileParser.parseJSON(filePart.getInputStream(), projectId);
          break;
        case "yaml":
          parseResult = fileParser.parseYAML(filePart.getInputStream(), projectId);
          break;
      }
    } else if (manualData != null && !manualData.isEmpty()) {
      parseResult = parseManualInput(manualData, projectId);
    }

    int imported = 0;
    if (!parseResult.testCases.isEmpty()) {
      imported = importService.importTestCases(parseResult.testCases);
    }

    req.setAttribute("imported", imported);
    req.setAttribute("errors", parseResult.errors);
    req.setAttribute("projectId", projectId);
    req.getRequestDispatcher("/WEB-INF/views/testcases/import.jsp").forward(req, resp);
  }

  private FileParser.ImportResult parseManualInput(String data, int projectId) {
    FileParser.ImportResult result = new FileParser.ImportResult();
    String[] lines = data.split("\\n");
    TestCase currentTc = null;

    for (String line : lines) {
      line = line.trim();
      if (line.isEmpty()) continue;

      if (line.startsWith("TC:") || line.startsWith("TestCase:")) {
        if (currentTc != null && currentTc.getSteps() != null && !currentTc.getSteps().isEmpty()) {
          result.testCases.add(currentTc);
        }
        currentTc = new TestCase();
        currentTc.setProjectId(projectId);
        currentTc.setTitle(line.substring(line.indexOf(':') + 1).trim());
        currentTc.setPriority("Medium");
        currentTc.setStatus("Active");
        currentTc.setSteps(new java.util.ArrayList<>());
      } else if (currentTc != null && (line.startsWith("Step:") || Character.isDigit(line.charAt(0)))) {
        TestStep step = new TestStep();
        String stepContent = line.contains(":") ? line.substring(line.indexOf(':') + 1).trim() : line;
        String[] parts = stepContent.split("\\|");
        step.setDescription(parts[0].trim());
        step.setExpectedResult(parts.length > 1 ? parts[1].trim() : "");
        step.setStepNumber(currentTc.getSteps().size() + 1);
        currentTc.getSteps().add(step);
      }
    }

    if (currentTc != null && currentTc.getSteps() != null && !currentTc.getSteps().isEmpty()) {
      result.testCases.add(currentTc);
    }

    result.totalImported = result.testCases.size();
    return result;
  }
}
