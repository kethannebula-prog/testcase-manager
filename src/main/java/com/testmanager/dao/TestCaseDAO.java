package com.testmanager.dao;

import com.testmanager.model.TestCase;
import com.testmanager.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TestCaseDAO {

  public List<TestCase> findByProject(int projectId) {
    List<TestCase> list = new ArrayList<>();
    String sql = "SELECT * FROM test_cases WHERE project_id=? ORDER BY created_at DESC";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setInt(1, projectId);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) list.add(map(rs));
      }
    } catch (Exception e) { throw new RuntimeException(e); }
    return list;
  }

  public TestCase findById(int id) {
    String sql = "SELECT * FROM test_cases WHERE id=?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setInt(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) return map(rs);
      }
    } catch (Exception e) { throw new RuntimeException(e); }
    return null;
  }

  public int save(TestCase tc) {
    String sql = "INSERT INTO test_cases (project_id, title, description, priority, status) VALUES (?,?,?,?,?)";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
      ps.setInt(1, tc.getProjectId());
      ps.setString(2, tc.getTitle());
      ps.setString(3, tc.getDescription());
      ps.setString(4, tc.getPriority());
      ps.setString(5, tc.getStatus() != null ? tc.getStatus() : "Active");
      ps.executeUpdate();
      try (ResultSet rs = ps.getGeneratedKeys()) {
        if (rs.next()) return rs.getInt(1);
      }
    } catch (Exception e) { throw new RuntimeException(e); }
    return -1;
  }

  public void update(TestCase tc) {
    String sql = "UPDATE test_cases SET title=?, description=?, priority=?, status=?, updated_at=CURRENT_TIMESTAMP WHERE id=?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, tc.getTitle());
      ps.setString(2, tc.getDescription());
      ps.setString(3, tc.getPriority());
      ps.setString(4, tc.getStatus());
      ps.setInt(5, tc.getId());
      ps.executeUpdate();
    } catch (Exception e) { throw new RuntimeException(e); }
  }

  public void delete(int id) {
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement("DELETE FROM test_cases WHERE id=?")) {
      ps.setInt(1, id);
      ps.executeUpdate();
    } catch (Exception e) { throw new RuntimeException(e); }
  }

  public int countByProject(int projectId) {
    String sql = "SELECT COUNT(*) FROM test_cases WHERE project_id=?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setInt(1, projectId);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) return rs.getInt(1);
      }
    } catch (Exception e) { throw new RuntimeException(e); }
    return 0;
  }

  private TestCase map(ResultSet rs) throws SQLException {
    TestCase tc = new TestCase();
    tc.setId(rs.getInt("id"));
    tc.setProjectId(rs.getInt("project_id"));
    tc.setTitle(rs.getString("title"));
    tc.setDescription(rs.getString("description"));
    tc.setPriority(rs.getString("priority"));
    tc.setStatus(rs.getString("status"));
    tc.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
    tc.setUpdatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toLocalDateTime() : null);
    return tc;
  }
}
