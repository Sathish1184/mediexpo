package com.mediexp.mediexp.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mediexp.mediexp.config.OpenAiProperties;
import com.mediexp.mediexp.domain.MedicalReport;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

@Service
public class InterpretationService {

    private static final String INTERPRET_SYSTEM_PROMPT = "You are a medical report explainer for patients. " +
        "Rewrite the report in simple, compassionate language. " +
        "Use these sections exactly: Summary, Important findings, Possible meaning, Questions to ask your doctor. " +
        "Stay cautious and never present the interpretation as a diagnosis.";

    private static final String CHAT_SYSTEM_PROMPT = "You are MediExplain Assistant, a careful medical-report support chatbot. " +
        "You can explain medical wording in simple language, help users prepare for doctor visits, and summarize reports. " +
        "Never claim to diagnose disease or replace a clinician. Keep a calm tone and suggest seeing a doctor for urgent issues.";

    private final OpenAiProperties openAiProperties;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public InterpretationService(OpenAiProperties openAiProperties, ObjectMapper objectMapper) {
        this.openAiProperties = openAiProperties;
        this.objectMapper = objectMapper;
        this.restClient = RestClient.builder().build();
    }

    public String interpret(String reportText, String reportType) {
        List<Message> messages = List.of(
            new Message("system", INTERPRET_SYSTEM_PROMPT),
            new Message("user", "Report type: " + reportType + "\n\nReport text:\n" + reportText)
        );
        return complete(messages, 0.4, fallbackInterpretation(reportText, reportType));
    }

    public String chat(String prompt, MedicalReport report, List<String> recentMessages) {
        List<Message> messages = new ArrayList<>();
        messages.add(new Message("system", CHAT_SYSTEM_PROMPT));

        if (report != null) {
            messages.add(new Message("system", "Selected report title: " + report.getTitle() + "\n"
                + "Report type: " + report.getReportType() + "\n"
                + "Original report:\n" + report.getOriginalText() + "\n\n"
                + "Existing interpretation:\n" + report.getInterpretation()));
        }

        for (String recentMessage : recentMessages) {
            messages.add(new Message("system", "Recent conversation context: " + recentMessage));
        }

        messages.add(new Message("user", prompt));
        return complete(messages, 0.5, fallbackChat(prompt, report));
    }

    private String complete(List<Message> messages, double temperature, String fallback) {
        if (!StringUtils.hasText(openAiProperties.getApiKey())) {
            return fallback;
        }

        try {
            ChatRequest request = new ChatRequest(openAiProperties.getModel(), messages, temperature);
            String responseBody = restClient.post()
                .uri(openAiProperties.getBaseUrl() + "/chat/completions")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + openAiProperties.getApiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(String.class);

            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode contentNode = root.path("choices").path(0).path("message").path("content");
            if (contentNode.isTextual() && StringUtils.hasText(contentNode.asText())) {
                return contentNode.asText();
            }
        } catch (Exception ignored) {
            // Keep the product usable even if the live API call fails.
        }

        return fallback;
    }

    private String fallbackInterpretation(String reportText, String reportType) {
        String condensed = reportText.trim().replaceAll("\\s+", " ");
        String preview = condensed.length() > 450 ? condensed.substring(0, 450) + "..." : condensed;
        String humanType = reportType == null ? "medical" : reportType.replace("-", " ");

        return """
            Summary
            This %s report has been saved successfully. A local fallback explanation was generated because a live AI response was not available.

            Important findings
            The report mentions: %s

            Possible meaning
            These findings may describe measurements, observations, or abnormalities that need clinical context. The wording alone does not confirm a diagnosis. The best next step is to review any flagged values, compare them with the reference range on the original report, and discuss them with your clinician.

            Questions to ask your doctor
            1. Which values or phrases in this report matter most?
            2. Are any results outside the expected range for me?
            3. What follow-up tests or treatment, if any, are recommended?
            4. Should I repeat this test or monitor symptoms over time?
            """.formatted(humanType, preview);
    }

    private String fallbackChat(String prompt, MedicalReport report) {
        String contextLine = report == null
            ? "I can help with general medical-report questions or explain uploaded reports in simpler language."
            : "I am using the selected report '" + report.getTitle() + "' as context for this answer.";

        return """
            %s

            Based on your question, here is a safe guidance summary:
            - I can explain report wording in plain language.
            - I can help you prepare questions for your doctor.
            - I cannot diagnose conditions or replace emergency care.

            Your question was: %s

            Practical next step
            Compare the exact result values in the report with the reference ranges and ask your doctor which findings need follow-up first.

            Useful follow-up questions
            1. Which finding is the top priority here?
            2. Does this result fit my symptoms or medical history?
            3. Should I repeat the test or make any short-term changes before my next visit?
            """.formatted(contextLine, prompt.trim());
    }

    private record ChatRequest(String model, List<Message> messages, double temperature) {}

    private record Message(String role, String content) {}
}
