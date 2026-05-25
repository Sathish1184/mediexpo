package com.mediexp.mediexp.dto;

import jakarta.validation.constraints.NotBlank;

public class ChatForm {

    private Long reportId;

    @NotBlank(message = "Ask something so the assistant has context to work with.")
    private String prompt;

    public Long getReportId() {
        return reportId;
    }

    public void setReportId(Long reportId) {
        this.reportId = reportId;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }
}
