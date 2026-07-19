package com.testmanager.dao;

import com.testmanager.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class RunTestCaseDAO {

  public void addTestCases(int runId, java.util.List<Integer> testCaseIds) {
    String sql = "INSERT INTO run_test_cases (run_id, test_case_id) VALUES (?,?)";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
      for (int tcId : testCaseIds) {
        ps.setInt(1, runId);
        ps.setInt(2, tcId);
        ps.addBatch();
      }
      ps.executeBatch();
    } catch (Exception e) { throw new RuntimeException(e); }
  }

  public java.util.List<Integer> findTestCasesByRun(int runId) {
    java.util.List<Integer> list = new java.util.ArrayList<>();
    String sql = "SELECT test_case_id FROM run_test_cases WHERE run_id=?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setInt(1, runId);
      try (java.sql.ResultSet rs = ps.executeQuery()) {
        while (rs.next()) list.add(rs.getInt("test_case_id"));
      }
    } catch (Exception e) { throw new RuntimeException(e); }
    return list;
  }

  public void updateTestCaseStatus(int runId, int testCaseId, String status) {
    String sql = "UPDATE run_test_cases SET status=? WHERE run_id=? AND test_case_id=?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, status);
      ps.setInt(2, runId);
      ps.setInt(3, testCaseId);
      ps.executeUpdate();
    } catch (Exception e) { throw new RuntimeException(e); }
  }
}
