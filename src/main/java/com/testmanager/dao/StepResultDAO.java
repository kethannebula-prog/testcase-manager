package com.testmanager.dao;

import com.testmanager.model.StepResult;
import com.testmanager.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StepResultDAO {

  public List<StepResult> findByRun(int runId) {
    List<StepResult> list = new ArrayList<>();
    String sql = "SELECT * FROM step_results WHERE run_id=? ORDER BY id ASC";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setInt(1, runId);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) list.add(map(rs));
      }
    } catch (Exception e) { throw new RuntimeException(e); }
    return list;
  }

  public List<StepResult> findByRunAndTestCase(int runId, int testCaseId) {
    List<StepResult> list = new ArrayList<>();
    String sql = "SELECT sr.*, ts.step_number FROM step_results sr JOIN test_steps ts ON sr.step_id=ts.id WHERE sr.run_id=? AND sr.test_case_id=? ORDER BY ts.step_number ASC";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setInt(1, runId);
      ps.setInt(2, testCaseId);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) list.add(map(rs));
      }
    } catch (Exception e) { throw new RuntimeException(e); }
    return list;
  }

  public void initResults(int runId, int testCaseId, List<Integer> stepIds) {
    String sql = "INSERT INTO step_results (run_id, test_case_id, step_id, status) VALUES (?,?,?,'Pending')";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
      for (int stepId : stepIds) {
        ps.setInt(1, runId);
        ps.setInt(2, testCaseId);
        ps.setInt(3, stepId);
        ps.addBatch();
      }
      ps.executeBatch();
    } catch (Exception e) { throw new RuntimeException(e); }
  }

  public void updateResult(int resultId, String status, String actualResult, String notes) {
    String sql = "UPDATE step_results SET status=?, actual_result=?, notes=?, executed_at=CURRENT_TIMESTAMP WHERE id=?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, status);
      ps.setString(2, actualResult);
      ps.setString(3, notes);
      ps.setInt(4, resultId);
      ps.executeUpdate();
    } catch (Exception e) { throw new RuntimeException(e); }
  }

  public int countByRunAndStatus(int runId, String status) {
    String sql = "SELECT COUNT(*) FROM step_results WHERE run_id=? AND status=?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setInt(1, runId);
      ps.setString(2, status);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) return rs.getInt(1);
      }
    } catch (Exception e) { throw new RuntimeException(e); }
    return 0;
  }

  private StepResult map(ResultSet rs) throws SQLException {
    StepResult sr = new StepResult();
    sr.setId(rs.getInt("id"));
    sr.setRunId(rs.getInt("run_id"));
    sr.setTestCaseId(rs.getInt("test_case_id"));
    sr.setStepId(rs.getInt("step_id"));
    sr.setStatus(rs.getString("status"));
    sr.setActualResult(rs.getString("actual_result"));
    sr.setNotes(rs.getString("notes"));
    Timestamp ts = rs.getTimestamp("executed_at");
    if (ts != null) sr.setExecutedAt(ts.toLocalDateTime());
    return sr;
  }
}
