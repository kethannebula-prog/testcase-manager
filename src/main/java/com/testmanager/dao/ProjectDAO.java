package com.testmanager.dao;

import com.testmanager.model.Project;
import com.testmanager.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProjectDAO {

  public List<Project> findAll() {
    List<Project> list = new ArrayList<>();
    String sql = "SELECT * FROM projects ORDER BY created_at DESC";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {
      while (rs.next()) list.add(map(rs));
    } catch (Exception e) { throw new RuntimeException(e); }
    return list;
  }

  public Project findById(int id) {
    String sql = "SELECT * FROM projects WHERE id=?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setInt(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) return map(rs);
      }
    } catch (Exception e) { throw new RuntimeException(e); }
    return null;
  }

  public int save(Project p) {
    String sql = "INSERT INTO projects (name, description) VALUES (?,?)";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
      ps.setString(1, p.getName());
      ps.setString(2, p.getDescription());
      ps.executeUpdate();
      try (ResultSet rs = ps.getGeneratedKeys()) {
        if (rs.next()) return rs.getInt(1);
      }
    } catch (Exception e) { throw new RuntimeException(e); }
    return -1;
  }

  public void update(Project p) {
    String sql = "UPDATE projects SET name=?, description=?, updated_at=CURRENT_TIMESTAMP WHERE id=?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, p.getName());
      ps.setString(2, p.getDescription());
      ps.setInt(3, p.getId());
      ps.executeUpdate();
    } catch (Exception e) { throw new RuntimeException(e); }
  }

  public void delete(int id) {
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement("DELETE FROM projects WHERE id=?")) {
      ps.setInt(1, id);
      ps.executeUpdate();
    } catch (Exception e) { throw new RuntimeException(e); }
  }

  private Project map(ResultSet rs) throws SQLException {
    Project p = new Project();
    p.setId(rs.getInt("id"));
    p.setName(rs.getString("name"));
    p.setDescription(rs.getString("description"));
    p.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
    p.setUpdatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toLocalDateTime() : null);
    return p;
  }
}
