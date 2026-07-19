package com.testmanager.util;

import com.testmanager.model.TestCase;
import com.testmanager.model.TestStep;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class FileParser {

  public static class ImportResult {
    public List<TestCase> testCases = new ArrayList<>();
    public List<String> errors = new ArrayList<>();
    public int totalImported;
  }

  public ImportResult parseExcel(InputStream is, int projectId) {
    ImportResult result = new ImportResult();
    try (Workbook wb = new XSSFWorkbook(is)) {
      Sheet sheet = wb.getSheetAt(0);
      Map<Integer, TestCase> caseMap = new LinkedHashMap<>();

      for (int i = 1; i <= sheet.getLastRowNum(); i++) {
        Row row = sheet.getRow(i);
        if (row == null) continue;
        try {
          String tcId = getCellStr(row.getCell(0));
          if (tcId.isEmpty()) continue;

          TestCase tc = caseMap.computeIfAbsent(tcId.hashCode(), k -> {
            TestCase c = new TestCase();
            c.setProjectId(projectId);
            c.setTitle(getCellStr(row.getCell(1)));
            c.setDescription(getCellStr(row.getCell(2)));
            c.setPriority(getCellStr(row.getCell(3)));
            if (c.getPriority().isEmpty()) c.setPriority("Medium");
            c.setStatus("Active");
            c.setSteps(new ArrayList<>());
            return c;
          });

          String stepDesc = getCellStr(row.getCell(4));
          String expected = getCellStr(row.getCell(5));
          if (!stepDesc.isEmpty()) {
            TestStep step = new TestStep();
            step.setTestCaseId(0);
            step.setStepNumber(tc.getSteps().size() + 1);
            step.setDescription(stepDesc);
            step.setExpectedResult(expected);
            tc.getSteps().add(step);
          }
        } catch (Exception e) {
          result.errors.add("Row " + (i + 1) + ": " + e.getMessage());
        }
      }
      result.testCases.addAll(caseMap.values());
      result.totalImported = result.testCases.size();
    } catch (Exception e) {
      result.errors.add("Failed to parse Excel: " + e.getMessage());
    }
    return result;
  }

  public ImportResult parseCSV(InputStream is, int projectId) {
    ImportResult result = new ImportResult();
    try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
      String headerLine = br.readLine();
      if (headerLine == null) { result.errors.add("Empty CSV file"); return result; }
      String[] headers = parseCsvLine(headerLine);

      int tcIdIdx = indexOf(headers, "TestCaseID", 0);
      int titleIdx = indexOf(headers, "Title", 1);
      int descIdx = indexOf(headers, "Description", 2);
      int prioIdx = indexOf(headers, "Priority", 3);
      int stepIdx = indexOf(headers, "StepDescription", 4);
      int expIdx = indexOf(headers, "ExpectedResult", 5);

      Map<String, TestCase> caseMap = new LinkedHashMap<>();
      String line;
      while ((line = br.readLine()) != null) {
        if (line.trim().isEmpty()) continue;
        String[] cols = parseCsvLine(line);
        String tcId = cols.length > tcIdIdx ? cols[tcIdIdx].trim() : "";
        if (tcId.isEmpty()) continue;

        TestCase tc = caseMap.get(tcId);
        if (tc == null) {
          tc = new TestCase();
          tc.setProjectId(projectId);
          tc.setTitle(cols.length > titleIdx ? cols[titleIdx].trim() : "");
          tc.setDescription(cols.length > descIdx ? cols[descIdx].trim() : "");
          String prio = cols.length > prioIdx ? cols[prioIdx].trim() : "";
          tc.setPriority(prio.isEmpty() ? "Medium" : prio);
          tc.setStatus("Active");
          tc.setSteps(new ArrayList<>());
          caseMap.put(tcId, tc);
        }

        String stepDesc = cols.length > stepIdx ? cols[stepIdx].trim() : "";
        if (!stepDesc.isEmpty()) {
          TestStep step = new TestStep();
          step.setStepNumber(tc.getSteps().size() + 1);
          step.setDescription(stepDesc);
          step.setExpectedResult(cols.length > expIdx ? cols[expIdx].trim() : "");
          tc.getSteps().add(step);
        }
      }
      result.testCases.addAll(caseMap.values());
      result.totalImported = result.testCases.size();
    } catch (Exception e) {
      result.errors.add("Failed to parse CSV: " + e.getMessage());
    }
    return result;
  }

  private String[] parseCsvLine(String line) {
    List<String> fields = new ArrayList<>();
    boolean inQuotes = false;
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < line.length(); i++) {
      char c = line.charAt(i);
      if (c == '"') {
        inQuotes = !inQuotes;
      } else if (c == ',' && !inQuotes) {
        fields.add(sb.toString());
        sb = new StringBuilder();
      } else {
        sb.append(c);
      }
    }
    fields.add(sb.toString());
    return fields.toArray(new String[0]);
  }

  private int indexOf(String[] arr, String val, int def) {
    for (int i = 0; i < arr.length; i++) {
      if (arr[i].trim().equalsIgnoreCase(val)) return i;
    }
    return def;
  }

  public ImportResult parseJSON(InputStream is, int projectId) {
    ImportResult result = new ImportResult();
    try {
      ObjectMapper mapper = new ObjectMapper();
      JsonStructure struct = mapper.readValue(is, JsonStructure.class);
      for (JsonTc jtc : struct.testCases) {
        TestCase tc = new TestCase();
        tc.setProjectId(projectId);
        tc.setTitle(jtc.title);
        tc.setDescription(jtc.description);
        tc.setPriority(jtc.priority != null ? jtc.priority : "Medium");
        tc.setStatus("Active");
        tc.setSteps(new ArrayList<>());
        if (jtc.steps != null) {
          int num = 1;
          for (JsonStep js : jtc.steps) {
            TestStep step = new TestStep();
            step.setStepNumber(num++);
            step.setDescription(js.description);
            step.setExpectedResult(js.expectedResult);
            tc.getSteps().add(step);
          }
        }
        result.testCases.add(tc);
      }
      result.totalImported = result.testCases.size();
    } catch (Exception e) {
      result.errors.add("Failed to parse JSON: " + e.getMessage());
    }
    return result;
  }

  public ImportResult parseYAML(InputStream is, int projectId) {
    ImportResult result = new ImportResult();
    try {
      ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
      JsonStructure struct = mapper.readValue(is, JsonStructure.class);
      for (JsonTc jtc : struct.testCases) {
        TestCase tc = new TestCase();
        tc.setProjectId(projectId);
        tc.setTitle(jtc.title);
        tc.setDescription(jtc.description);
        tc.setPriority(jtc.priority != null ? jtc.priority : "Medium");
        tc.setStatus("Active");
        tc.setSteps(new ArrayList<>());
        if (jtc.steps != null) {
          int num = 1;
          for (JsonStep js : jtc.steps) {
            TestStep step = new TestStep();
            step.setStepNumber(num++);
            step.setDescription(js.description);
            step.setExpectedResult(js.expectedResult);
            tc.getSteps().add(step);
          }
        }
        result.testCases.add(tc);
      }
      result.totalImported = result.testCases.size();
    } catch (Exception e) {
      result.errors.add("Failed to parse YAML: " + e.getMessage());
    }
    return result;
  }

  private String getCellStr(Cell cell) {
    if (cell == null) return "";
    switch (cell.getCellType()) {
      case STRING: return cell.getStringCellValue().trim();
      case NUMERIC: return String.valueOf((long) cell.getNumericCellValue());
      case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
      default: return "";
    }
  }

  static class JsonStructure {
    public List<JsonTc> testCases;
  }

  static class JsonTc {
    public String title;
    public String description;
    public String priority;
    public List<JsonStep> steps;
  }

  static class JsonStep {
    public String description;
    public String expectedResult;
  }
}
