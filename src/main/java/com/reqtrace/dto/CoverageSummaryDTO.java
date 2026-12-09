package com.reqtrace.dto;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CoverageSummaryDTO {
    private long totalRequirements;
    private long coveredRequirements;
    private long uncoveredRequirements;
    private double coveragePercentage;

    private long totalTestCases;
    private long passedTestCases;
    private long failedTestCases;
    private long notRunTestCases;
    private double testsPassedPercentage;

    private long openBugs;
    private long fixedBugs;
    private long closedBugs;

    private Map<String, Long> requirementsByStatus = new LinkedHashMap<>();
    private Map<String, Long> testResultsBreakdown = new LinkedHashMap<>();
    private List<RequirementDTO> uncoveredList = new ArrayList<>();

    public long getTotalRequirements() { return totalRequirements; }
    public void setTotalRequirements(long totalRequirements) { this.totalRequirements = totalRequirements; }

    public long getCoveredRequirements() { return coveredRequirements; }
    public void setCoveredRequirements(long coveredRequirements) { this.coveredRequirements = coveredRequirements; }

    public long getUncoveredRequirements() { return uncoveredRequirements; }
    public void setUncoveredRequirements(long uncoveredRequirements) { this.uncoveredRequirements = uncoveredRequirements; }

    public double getCoveragePercentage() { return coveragePercentage; }
    public void setCoveragePercentage(double coveragePercentage) { this.coveragePercentage = coveragePercentage; }

    public long getTotalTestCases() { return totalTestCases; }
    public void setTotalTestCases(long totalTestCases) { this.totalTestCases = totalTestCases; }

    public long getPassedTestCases() { return passedTestCases; }
    public void setPassedTestCases(long passedTestCases) { this.passedTestCases = passedTestCases; }

    public long getFailedTestCases() { return failedTestCases; }
    public void setFailedTestCases(long failedTestCases) { this.failedTestCases = failedTestCases; }

    public long getNotRunTestCases() { return notRunTestCases; }
    public void setNotRunTestCases(long notRunTestCases) { this.notRunTestCases = notRunTestCases; }

    public double getTestsPassedPercentage() { return testsPassedPercentage; }
    public void setTestsPassedPercentage(double testsPassedPercentage) { this.testsPassedPercentage = testsPassedPercentage; }

    public long getOpenBugs() { return openBugs; }
    public void setOpenBugs(long openBugs) { this.openBugs = openBugs; }

    public long getFixedBugs() { return fixedBugs; }
    public void setFixedBugs(long fixedBugs) { this.fixedBugs = fixedBugs; }

    public long getClosedBugs() { return closedBugs; }
    public void setClosedBugs(long closedBugs) { this.closedBugs = closedBugs; }

    public Map<String, Long> getRequirementsByStatus() { return requirementsByStatus; }
    public void setRequirementsByStatus(Map<String, Long> requirementsByStatus) { this.requirementsByStatus = requirementsByStatus; }

    public Map<String, Long> getTestResultsBreakdown() { return testResultsBreakdown; }
    public void setTestResultsBreakdown(Map<String, Long> testResultsBreakdown) { this.testResultsBreakdown = testResultsBreakdown; }

    public List<RequirementDTO> getUncoveredList() { return uncoveredList; }
    public void setUncoveredList(List<RequirementDTO> uncoveredList) { this.uncoveredList = uncoveredList; }
}
