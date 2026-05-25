package com.mediexp.mediexp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ReportForm {

    @NotBlank(message = "Report title is required.")
    @Size(max = 255, message = "Title is too long.")
    private String title;

    @NotBlank(message = "Report type is required.")
    private String reportType = "blood-test";

    @NotBlank(message = "Report content is required.")
    @Size(min = 30, message = "Please paste a little more of the report so the interpretation is useful.")
    private String originalText;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = reportType;
    }

    public String getOriginalText() {
        return originalText;
    }

    public void setOriginalText(String originalText) {
        this.originalText = originalText;
    }
}
