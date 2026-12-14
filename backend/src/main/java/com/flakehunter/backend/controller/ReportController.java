package com.flakehunter.backend.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class ReportController {

    @PostMapping("/api/reports/upload")
    public String uploadReport(
            @RequestParam("file") MultipartFile file) {

        return "Report received: " + file.getOriginalFilename();
    }
}