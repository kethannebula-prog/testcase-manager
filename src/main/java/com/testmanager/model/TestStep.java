package com.testmanager.model;

import java.time.LocalDateTime;

public class TestStep {
  private int id;
  private int testCaseId;
  private int stepNumber;
  private String description;
  private String expectedResult;
  private LocalDateTime createdAt;

  public int getId() { return id; }
  public void setId(int id) { this.id = id; }
  public int getTestCaseId() { return testCaseId; }
  public void setTestCaseId(int testCaseId) { this.testCaseId = testCaseId; }
  public int getStepNumber() { return stepNumber; }
  public void setStepNumber(int stepNumber) { this.stepNumber = stepNumber; }
  public String getDescription() { return description; }
  public void setDescription(String description) { this.description = description; }
  public String getExpectedResult() { return expectedResult; }
  public void setExpectedResult(String expectedResult) { this.expectedResult = expectedResult; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
