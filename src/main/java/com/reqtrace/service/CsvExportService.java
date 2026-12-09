package com.reqtrace.service;

import com.reqtrace.dto.TraceabilityRowDTO;
import com.reqtrace.model.enums.BugStatus;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CsvExportService {

    private final CoverageService coverageService;

    public CsvExportService(CoverageService coverageService) {
        this.coverageService = coverageService;
    }

    public byte[] exportTraceabilityCsv(Long projectId) {
        List<TraceabilityRowDTO> rows = coverageService.getTraceabilityMatrix(projectId);
        StringBuilder sb = new StringBuilder();
        sb.append("Requirement Code,Project,Title,Priority,Status,Linked Test Cases,Test Results,Linked Bugs,Open Bugs,Coverage Health\n");

        for (TraceabilityRowDTO row : rows) {
            String testCodes = row.getTestCases().isEmpty()
                    ? "NONE"
                    : row.getTestCases().stream()
                        .map(t -> t.getTcCode() + " (" + t.getResultStatus() + ")")
                        .collect(Collectors.joining("; "));

            String testResults = row.getTestCases().isEmpty()
                    ? "UNCOVERED"
                    : row.getTestCases().stream()
                        .map(t -> t.getResultStatus().name())
                        .distinct()
                        .collect(Collectors.joining(", "));

            String bugs = row.getBugs().isEmpty()
                    ? "NONE"
                    : row.getBugs().stream()
                        .map(b -> b.getBugCode() + " [" + b.getSeverity() + "/" + b.getStatus() + "]")
                        .collect(Collectors.joining("; "));

            long openBugs = row.getBugs().stream()
                    .filter(b -> b.getStatus() == BugStatus.OPEN)
                    .count();

            sb.append(escapeCsv(row.getReqCode())).append(',')
              .append(escapeCsv(row.getProjectKey())).append(',')
              .append(escapeCsv(row.getTitle())).append(',')
              .append(escapeCsv(row.getPriority().name())).append(',')
              .append(escapeCsv(row.getStatus().name())).append(',')
              .append(escapeCsv(testCodes)).append(',')
              .append(escapeCsv(testResults)).append(',')
              .append(escapeCsv(bugs)).append(',')
              .append(openBugs).append(',')
              .append(escapeCsv(row.getCoverageHealth()))
              .append('\n');
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        boolean needsQuotes = value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r");
        String escaped = value.replace("\"", "\"\"");
        return needsQuotes ? "\"" + escaped + "\"" : escaped;
    }
}
