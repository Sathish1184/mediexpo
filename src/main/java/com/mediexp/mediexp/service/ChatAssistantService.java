package com.mediexp.mediexp.service;

import com.mediexp.mediexp.domain.AppUser;
import com.mediexp.mediexp.domain.ChatMessage;
import com.mediexp.mediexp.domain.MedicalReport;
import com.mediexp.mediexp.dto.ChatForm;
import com.mediexp.mediexp.repository.ChatMessageRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChatAssistantService {

    private final ChatMessageRepository chatMessageRepository;
    private final ReportService reportService;
    private final InterpretationService interpretationService;

    public ChatAssistantService(ChatMessageRepository chatMessageRepository,
                                ReportService reportService,
                                InterpretationService interpretationService) {
        this.chatMessageRepository = chatMessageRepository;
        this.reportService = reportService;
        this.interpretationService = interpretationService;
    }

    public List<ChatMessage> recentMessages(AppUser user) {
        return chatMessageRepository.findTop20ByUserOrderByCreatedAtDesc(user)
            .stream()
            .sorted(Comparator.comparing(ChatMessage::getCreatedAt))
            .toList();
    }

    public long messageCount(AppUser user) {
        return chatMessageRepository.countByUser(user);
    }

    @Transactional
    public void sendMessage(AppUser user, ChatForm form) {
        MedicalReport report = form.getReportId() == null ? null : reportService.getOwnedReport(form.getReportId(), user);
        List<String> recentMessages = recentMessages(user).stream()
            .map(message -> message.getRole() + ": " + message.getContent())
            .toList();

        ChatMessage userMessage = new ChatMessage();
        userMessage.setUser(user);
        userMessage.setReport(report);
        userMessage.setRole("user");
        userMessage.setContent(form.getPrompt().trim());
        chatMessageRepository.save(userMessage);

        String reply = interpretationService.chat(form.getPrompt(), report, recentMessages);

        ChatMessage assistantMessage = new ChatMessage();
        assistantMessage.setUser(user);
        assistantMessage.setReport(report);
        assistantMessage.setRole("assistant");
        assistantMessage.setContent(reply);
        chatMessageRepository.save(assistantMessage);
    }

    @Transactional
    public void clearMessages(AppUser user) {
        chatMessageRepository.deleteByUser(user);
    }

    @Transactional
    public void seedWelcomeConversation(AppUser user) {
        if (chatMessageRepository.countByUser(user) > 0) {
            return;
        }

        ChatMessage assistantMessage = new ChatMessage();
        assistantMessage.setUser(user);
        assistantMessage.setRole("assistant");
        assistantMessage.setContent("""
            Welcome to MediExplain Assistant.

            I can help you:
            - summarize a saved report in simpler language
            - suggest practical follow-up questions for your doctor
            - explain common lab or radiology wording carefully

            Pick one of your demo reports and ask a question to see the full workflow.
            """);
        chatMessageRepository.save(assistantMessage);
    }
}
