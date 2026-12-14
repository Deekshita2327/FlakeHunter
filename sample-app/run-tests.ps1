
# Run the controlled test 10 times and save every report

$historyFolder = "test-history"

New-Item -ItemType Directory -Force -Path $historyFolder | Out-Null

for ($i = 1; $i -le 10; $i++) {

    Write-Host "`nExecution $i"

    $fail = ($i % 2 -eq 0)

    if ($fail) {
        mvn "-Dtest=ControlledFlakyTest" "-Dflakehunter.demo.fail=true" test
    }
    else {
        mvn "-Dtest=ControlledFlakyTest" test
    }

    $exitCode = $LASTEXITCODE

    # Create a separate folder for this execution
    $folder = "$historyFolder/execution-$i"
    New-Item -ItemType Directory -Force -Path $folder | Out-Null

    # Copy the XML and text reports
    $reportFolder = "target/surefire-reports"

    Copy-Item "$reportFolder/TEST-com.flakehunter.ControlledFlakyTest.xml" $folder
    Copy-Item "$reportFolder/com.flakehunter.ControlledFlakyTest.txt" $folder

    # Save execution details
    @"
Execution: $i
Expected configuration: $(if ($fail) { "FAIL" } else { "PASS" })
Maven exit code: $exitCode
Timestamp: $(Get-Date)
"@ | Out-File "$folder/execution-info.txt"

}

Write-Host "`nAll 10 executions completed."
