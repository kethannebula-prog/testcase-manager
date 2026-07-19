package com.testmanager.model;

import java.time.LocalDateTime;
import java.util.List;

public class TestCase {
  private int id;
  private int projectId;
  private String title;
  private String description;
  private String priority;
  private String status;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  private List<TestStep> steps;

  public int getId() { return id; }
  public void setId(int id) { this.id = id; }
  public int getProjectId() { return projectId; }
  public void setProjectId(int projectId) { this.projectId = projectId; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public String getDescription() { return description; }
  public void setDescription(String description) { this.description = description; }
  public String getPriority() { return priority; }
  public void setPriority(String priority) { this.priority = priority; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
  public LocalDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
  public List<TestStep> getSteps() { return steps; }
  public void setSteps(List<TestStep> steps) { this.steps = steps; }
}
