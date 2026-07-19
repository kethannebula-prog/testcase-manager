package com.testmanager.service;

import com.testmanager.dao.TestCaseDAO;
import com.testmanager.dao.TestStepDAO;
import com.testmanager.model.TestCase;
import com.testmanager.model.TestStep;
import com.testmanager.util.FileParser;
import java.util.List;

public class ImportService {

  private final TestCaseDAO testCaseDAO = new TestCaseDAO();
  private final TestStepDAO testStepDAO = new TestStepDAO();

  public int importTestCases(List<TestCase> testCases) {
    int count = 0;
    for (TestCase tc : testCases) {
      List<TestStep> steps = tc.getSteps();
      tc.setSteps(null);
      int tcId = testCaseDAO.save(tc);
      if (steps != null && !steps.isEmpty()) {
        for (TestStep step : steps) {
          step.setTestCaseId(tcId);
        }
        testStepDAO.saveBatch(steps);
      }
      count++;
    }
    return count;
  }
}
