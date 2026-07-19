package com.testmanager.model;

import java.time.LocalDateTime;
import java.util.List;

public class TestRun {
  private int id;
  private int projectId;
  private String name;
  private String status;
  private String executedBy;
  private int totalSteps;
  private int passed;
  private int failed;
  private int blocked;
  private LocalDateTime startedAt;
  private LocalDateTime completedAt;
  private List<Integer> testCaseIds;

  public int getId() { return id; }
  public void setId(int id) { this.id = id; }
  public int getProjectId() { return projectId; }
  public void setProjectId(int projectId) { this.projectId = projectId; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
  public String getExecutedBy() { return executedBy; }
  public void setExecutedBy(String executedBy) { this.executedBy = executedBy; }
  public int getTotalSteps() { return totalSteps; }
  public void setTotalSteps(int totalSteps) { this.totalSteps = totalSteps; }
  public int getPassed() { return passed; }
  public void setPassed(int passed) { this.passed = passed; }
  public int getFailed() { return failed; }
  public void setFailed(int failed) { this.failed = failed; }
  public int getBlocked() { return blocked; }
  public void setBlocked(int blocked) { this.blocked = blocked; }
  public LocalDateTime getStartedAt() { return startedAt; }
  public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }
  public LocalDateTime getCompletedAt() { return completedAt; }
  public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
  public List<Integer> getTestCaseIds() { return testCaseIds; }
  public void setTestCaseIds(List<Integer> testCaseIds) { this.testCaseIds = testCaseIds; }
}
