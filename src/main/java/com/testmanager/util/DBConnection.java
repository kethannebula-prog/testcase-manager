package com.testmanager.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DBConnection {
  private static final String DB_URL = "jdbc:h2:~/testcase_manager;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE";
  private static final String DB_USER = "sa";
  private static final String DB_PASS = "";

  static {
    try {
      Class.forName("org.h2.Driver");
      initSchema();
    } catch (Exception e) {
      throw new RuntimeException("Failed to initialize database", e);
    }
  }

  private static void initSchema() {
    try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
      stmt.execute("CREATE TABLE IF NOT EXISTS projects (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(255) NOT NULL, description VARCHAR(2000), created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

      stmt.execute("CREATE TABLE IF NOT EXISTS test_cases (id INT AUTO_INCREMENT PRIMARY KEY, project_id INT NOT NULL, title VARCHAR(500) NOT NULL, description VARCHAR(2000), priority VARCHAR(20) DEFAULT 'Medium', status VARCHAR(20) DEFAULT 'Active', created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE)");

      stmt.execute("CREATE TABLE IF NOT EXISTS test_steps (id INT AUTO_INCREMENT PRIMARY KEY, test_case_id INT NOT NULL, step_number INT NOT NULL, description VARCHAR(2000) NOT NULL, expected_result VARCHAR(2000), created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY (test_case_id) REFERENCES test_cases(id) ON DELETE CASCADE)");

      stmt.execute("CREATE TABLE IF NOT EXISTS test_runs (id INT AUTO_INCREMENT PRIMARY KEY, project_id INT NOT NULL, name VARCHAR(500) NOT NULL, status VARCHAR(20) DEFAULT 'In Progress', executed_by VARCHAR(255), total_steps INT DEFAULT 0, passed INT DEFAULT 0, failed INT DEFAULT 0, blocked INT DEFAULT 0, started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, completed_at TIMESTAMP, FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE)");

      stmt.execute("CREATE TABLE IF NOT EXISTS run_test_cases (id INT AUTO_INCREMENT PRIMARY KEY, run_id INT NOT NULL, test_case_id INT NOT NULL, status VARCHAR(20) DEFAULT 'Pending', FOREIGN KEY (run_id) REFERENCES test_runs(id) ON DELETE CASCADE, FOREIGN KEY (test_case_id) REFERENCES test_cases(id) ON DELETE CASCADE)");

      stmt.execute("CREATE TABLE IF NOT EXISTS step_results (id INT AUTO_INCREMENT PRIMARY KEY, run_id INT NOT NULL, test_case_id INT NOT NULL, step_id INT NOT NULL, status VARCHAR(20) DEFAULT 'Pending', actual_result VARCHAR(2000), notes VARCHAR(2000), executed_at TIMESTAMP, FOREIGN KEY (run_id) REFERENCES test_runs(id) ON DELETE CASCADE, FOREIGN KEY (test_case_id) REFERENCES test_cases(id) ON DELETE CASCADE, FOREIGN KEY (step_id) REFERENCES test_steps(id) ON DELETE CASCADE)");
    } catch (Exception e) {
      throw new RuntimeException("Failed to initialize database schema", e);
    }
  }

  public static Connection getConnection() {
    try {
      return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    } catch (Exception e) {
      throw new RuntimeException("Failed to get database connection", e);
    }
  }
}
