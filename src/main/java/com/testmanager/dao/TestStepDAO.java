package com.testmanager.dao;

import com.testmanager.model.TestStep;
import com.testmanager.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TestStepDAO {

  public List<TestStep> findByTestCase(int testCaseId) {
    List<TestStep> list = new ArrayList<>();
    String sql = "SELECT * FROM test_steps WHERE test_case_id=? ORDER BY step_number ASC";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setInt(1, testCaseId);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) list.add(map(rs));
      }
    } catch (Exception e) { throw new RuntimeException(e); }
    return list;
  }

  public TestStep findById(int id) {
    String sql = "SELECT * FROM test_steps WHERE id=?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setInt(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) return map(rs);
      }
    } catch (Exception e) { throw new RuntimeException(e); }
    return null;
  }

  public int save(TestStep step) {
    String sql = "INSERT INTO test_steps (test_case_id, step_number, description, expected_result) VALUES (?,?,?,?)";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
      ps.setInt(1, step.getTestCaseId());
      ps.setInt(2, step.getStepNumber());
      ps.setString(3, step.getDescription());
      ps.setString(4, step.getExpectedResult());
      ps.executeUpdate();
      try (ResultSet rs = ps.getGeneratedKeys()) {
        if (rs.next()) return rs.getInt(1);
      }
    } catch (Exception e) { throw new RuntimeException(e); }
    return -1;
  }

  public void saveBatch(List<TestStep> steps) {
    String sql = "INSERT INTO test_steps (test_case_id, step_number, description, expected_result) VALUES (?,?,?,?)";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
      for (TestStep step : steps) {
        ps.setInt(1, step.getTestCaseId());
        ps.setInt(2, step.getStepNumber());
        ps.setString(3, step.getDescription());
        ps.setString(4, step.getExpectedResult());
        ps.addBatch();
      }
      ps.executeBatch();
    } catch (Exception e) { throw new RuntimeException(e); }
  }

  public void deleteByTestCase(int testCaseId) {
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement("DELETE FROM test_steps WHERE test_case_id=?")) {
      ps.setInt(1, testCaseId);
      ps.executeUpdate();
    } catch (Exception e) { throw new RuntimeException(e); }
  }

  public void update(TestStep step) {
    String sql = "UPDATE test_steps SET step_number=?, description=?, expected_result=? WHERE id=?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setInt(1, step.getStepNumber());
      ps.setString(2, step.getDescription());
      ps.setString(3, step.getExpectedResult());
      ps.setInt(4, step.getId());
      ps.executeUpdate();
    } catch (Exception e) { throw new RuntimeException(e); }
  }

  private TestStep map(ResultSet rs) throws SQLException {
    TestStep step = new TestStep();
    step.setId(rs.getInt("id"));
    step.setTestCaseId(rs.getInt("test_case_id"));
    step.setStepNumber(rs.getInt("step_number"));
    step.setDescription(rs.getString("description"));
    step.setExpectedResult(rs.getString("expected_result"));
    Timestamp ts = rs.getTimestamp("created_at");
    if (ts != null) step.setCreatedAt(ts.toLocalDateTime());
    return step;
  }
}
