package com.testmanager.dao;

import com.testmanager.model.TestRun;
import com.testmanager.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TestRunDAO {

  public List<TestRun> findByProject(int projectId) {
    List<TestRun> list = new ArrayList<>();
    String sql = "SELECT * FROM test_runs WHERE project_id=? ORDER BY started_at DESC";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setInt(1, projectId);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) list.add(map(rs));
      }
    } catch (Exception e) { throw new RuntimeException(e); }
    return list;
  }

  public TestRun findById(int id) {
    String sql = "SELECT * FROM test_runs WHERE id=?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setInt(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) return map(rs);
      }
    } catch (Exception e) { throw new RuntimeException(e); }
    return null;
  }

  public int save(TestRun run) {
    String sql = "INSERT INTO test_runs (project_id, name, status, executed_by) VALUES (?,?,?,?)";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
      ps.setInt(1, run.getProjectId());
      ps.setString(2, run.getName());
      ps.setString(3, run.getStatus() != null ? run.getStatus() : "In Progress");
      ps.setString(4, run.getExecutedBy());
      ps.executeUpdate();
      try (ResultSet rs = ps.getGeneratedKeys()) {
        if (rs.next()) return rs.getInt(1);
      }
    } catch (Exception e) { throw new RuntimeException(e); }
    return -1;
  }

  public void updateStatus(int runId, String status) {
    String sql = "UPDATE test_runs SET status=? WHERE id=?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, status);
      ps.setInt(2, runId);
      ps.executeUpdate();
    } catch (Exception e) { throw new RuntimeException(e); }
  }

  public void updateCounts(int runId, int total, int passed, int failed, int blocked) {
    String sql = "UPDATE test_runs SET total_steps=?, passed=?, failed=?, blocked=?, completed_at=CURRENT_TIMESTAMP, status='Completed' WHERE id=?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setInt(1, total);
      ps.setInt(2, passed);
      ps.setInt(3, failed);
      ps.setInt(4, blocked);
      ps.setInt(5, runId);
      ps.executeUpdate();
    } catch (Exception e) { throw new RuntimeException(e); }
  }

  private TestRun map(ResultSet rs) throws SQLException {
    TestRun run = new TestRun();
    run.setId(rs.getInt("id"));
    run.setProjectId(rs.getInt("project_id"));
    run.setName(rs.getString("name"));
    run.setStatus(rs.getString("status"));
    run.setExecutedBy(rs.getString("executed_by"));
    run.setTotalSteps(rs.getInt("total_steps"));
    run.setPassed(rs.getInt("passed"));
    run.setFailed(rs.getInt("failed"));
    run.setBlocked(rs.getInt("blocked"));
    Timestamp st = rs.getTimestamp("started_at");
    if (st != null) run.setStartedAt(st.toLocalDateTime());
    Timestamp ct = rs.getTimestamp("completed_at");
    if (ct != null) run.setCompletedAt(ct.toLocalDateTime());
    return run;
  }
}
