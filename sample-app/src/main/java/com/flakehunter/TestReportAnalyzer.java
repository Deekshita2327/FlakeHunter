
package com.flakehunter;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TestReportAnalyzer {

    public static void main(String[] args) throws Exception {

        File historyFolder = new File("test-history");

        // Get all execution folders
        File[] executions = historyFolder.listFiles(File::isDirectory);

        if (executions == null) {
            System.out.println("Test history folder not found.");
            return;
        }

        // Sort execution folders
        Arrays.sort(executions,
                Comparator.comparing(File::getName));

        int totalTests = 0;
        int totalFailures = 0;
        int totalErrors = 0;
        int totalSkipped = 0;

        List<String> executionHistory = new ArrayList<>();

        // Individual test history
        // Index 0 = Total runs
        // Index 1 = Passed
        // Index 2 = Failed
        // Index 3 = Errors
        // Index 4 = Skipped
        Map<String, int[]> testHistory = new HashMap<>();

        DocumentBuilderFactory factory =
                DocumentBuilderFactory.newInstance();

        DocumentBuilder builder = factory.newDocumentBuilder();

        // Read every execution folder
        for (File execution : executions) {

            File[] reports = execution.listFiles(
                    (dir, name) ->
                            name.startsWith("TEST-") && name.endsWith(".xml")
            );

            if (reports == null || reports.length == 0) {
                System.out.println("No XML report in " + execution.getName());
                continue;
            }

            // Read each XML report
            Arrays.sort(reports, Comparator.comparing(File::getName));

            for (File report : reports) {

                Document document = builder.parse(report);
                Element root = document.getDocumentElement();

                // Extract overall test statistics
                int tests = Integer.parseInt(root.getAttribute("tests"));
                int failures = Integer.parseInt(root.getAttribute("failures"));
                int errors = Integer.parseInt(root.getAttribute("errors"));
                int skipped = Integer.parseInt(root.getAttribute("skipped"));

                int passed = tests - failures - errors - skipped;

                totalTests += tests;
                totalFailures += failures;
                totalErrors += errors;
                totalSkipped += skipped;

                System.out.println(
                        execution.getName()
                        + " -> Passed: " + passed
                        + ", Failed: " + failures
                        + ", Errors: " + errors
                        + ", Skipped: " + skipped
                );

                // Record execution result
                String result;

                if (failures > 0) {
                    result = "FAIL";
                } else if (errors > 0) {
                    result = "ERROR";
                } else if (skipped > 0) {
                    result = "SKIPPED";
                } else {
                    result = "PASS";
                }

                executionHistory.add(result);

                // Extract individual test details
                NodeList testCases =
                        root.getElementsByTagName("testcase");

                for (int i = 0; i < testCases.getLength(); i++) {

                    Element testCase =
                            (Element) testCases.item(i);

                    String testName =
                            testCase.getAttribute("name");

                    String className =
                            testCase.getAttribute("classname");

                    String duration =
                            testCase.getAttribute("time");

                    System.out.println("Test Name: " + testName);
                    System.out.println("Test Class: " + className);
                    System.out.println("Duration: " + duration + " seconds");

                    // Create unique test identifier
                    String testKey = className + "." + testName;

                    // Get existing statistics or create new ones
                    int[] stats = testHistory.getOrDefault(
                            testKey, new int[5]);

                    stats[0]++;

                    // Identify individual test result
                    if (testCase.getElementsByTagName("failure")
                            .getLength() > 0) {

                        stats[2]++;

                    } else if (testCase.getElementsByTagName("error")
                            .getLength() > 0) {

                        stats[3]++;

                    } else if (testCase.getElementsByTagName("skipped")
                            .getLength() > 0) {

                        stats[4]++;

                    } else {

                        stats[1]++;
                    }

                    // Save updated statistics
                    testHistory.put(testKey, stats);
                }
            }
        }

        // Calculate overall statistics
        int totalPassed = totalTests - totalFailures
                - totalErrors - totalSkipped;

        int completedRuns = totalTests - totalSkipped;

        double failureRate = completedRuns == 0 ? 0 :
                (totalFailures + totalErrors) * 100.0 / completedRuns;

        double instabilityScore = (totalPassed + totalFailures) == 0
                ? 0
                : Math.min(totalPassed, totalFailures) * 100.0
                  / (totalPassed + totalFailures);

        System.out.println("\n========== OVERALL TEST HISTORY ==========");
        System.out.println("Total Test Executions: " + totalTests);
        System.out.println("Passed: " + totalPassed);
        System.out.println("Failed: " + totalFailures);
        System.out.println("Errors: " + totalErrors);
        System.out.println("Skipped: " + totalSkipped);

        System.out.printf("Failure Rate: %.2f%%\n", failureRate);
        System.out.printf("Instability Score: %.2f%%\n", instabilityScore);

        // Display execution history
        System.out.println("\n========== EXECUTION HISTORY ==========");

        for (int i = 0; i < executionHistory.size(); i++) {
            System.out.println(
                    "Execution " + (i + 1) + ": "
                    + executionHistory.get(i)
            );
        }

        // Classify overall reliability
        String reliabilityStatus;

        if (totalPassed > 0 && (totalFailures + totalErrors) > 0) {
            reliabilityStatus = "POTENTIALLY FLAKY";

        } else if (totalPassed > 0 && totalFailures == 0
                && totalErrors == 0 && totalSkipped == 0) {

            reliabilityStatus = "STABLE PASSING";

        } else if (totalPassed == 0 && totalFailures > 0
                && totalErrors == 0 && totalSkipped == 0) {

            reliabilityStatus = "CONSISTENTLY FAILING";

        } else {
            reliabilityStatus = "INSUFFICIENT OR MIXED RESULTS";
        }

        System.out.println("\nReliability Status: " + reliabilityStatus);

        // Display individual test history
        System.out.println("\n========== INDIVIDUAL TEST HISTORY ==========");

        for (Map.Entry<String, int[]> entry : testHistory.entrySet()) {

            int[] stats = entry.getValue();

            int runs = stats[0];
            int passed = stats[1];
            int failed = stats[2];
            int errors = stats[3];
            int skipped = stats[4];

            int completedTestRuns = runs - skipped;

            double individualFailureRate = completedTestRuns == 0
                    ? 0
                    : (failed + errors) * 100.0 / completedTestRuns;

            double individualInstabilityScore = (passed + failed) == 0
                    ? 0
                    : Math.min(passed, failed) * 100.0
                      / (passed + failed);

            System.out.println("\nTest: " + entry.getKey());
            System.out.println("Total Runs: " + runs);
            System.out.println("Passed: " + passed);
            System.out.println("Failed: " + failed);
            System.out.println("Errors: " + errors);
            System.out.println("Skipped: " + skipped);

            System.out.printf(
                    "Failure Rate: %.2f%%\n",
                    individualFailureRate
            );

            System.out.printf(
                    "Instability Score: %.2f%%\n",
                    individualInstabilityScore
            );
        }
    }
}
