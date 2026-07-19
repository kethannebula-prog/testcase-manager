package com.testmanager.model;

import java.time.LocalDateTime;

public class StepResult {
  private int id;
  private int runId;
  private int testCaseId;
  private int stepId;
  private String status;
  private String actualResult;
  private String notes;
  private LocalDateTime executedAt;

  public int getId() { return id; }
  public void setId(int id) { this.id = id; }
  public int getRunId() { return runId; }
  public void setRunId(int runId) { this.runId = runId; }
  public int getTestCaseId() { return testCaseId; }
  public void setTestCaseId(int testCaseId) { this.testCaseId = testCaseId; }
  public int getStepId() { return stepId; }
  public void setStepId(int stepId) { this.stepId = stepId; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
  public String getActualResult() { return actualResult; }
  public void setActualResult(String actualResult) { this.actualResult = actualResult; }
  public String getNotes() { return notes; }
  public void setNotes(String notes) { this.notes = notes; }
  public LocalDateTime getExecutedAt() { return executedAt; }
  public void setExecutedAt(LocalDateTime executedAt) { this.executedAt = executedAt; }
}
