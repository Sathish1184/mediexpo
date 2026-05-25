package com.mediexp.mediexp.controller;

import com.mediexp.mediexp.domain.AppUser;
import com.mediexp.mediexp.dto.ChatForm;
import com.mediexp.mediexp.service.ChatAssistantService;
import com.mediexp.mediexp.service.ReportService;
import com.mediexp.mediexp.service.UserService;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AssistantController {

    private final ChatAssistantService chatAssistantService;
    private final ReportService reportService;
    private final UserService userService;

    public AssistantController(ChatAssistantService chatAssistantService,
                               ReportService reportService,
                               UserService userService) {
        this.chatAssistantService = chatAssistantService;
        this.reportService = reportService;
        this.userService = userService;
    }

    @GetMapping("/assistant")
    public String assistant(@RequestParam(required = false) Long reportId,
                            Authentication authentication,
                            Model model) {
        AppUser currentUser = currentUser(authentication);
        var reports = reportService.findReportsForUser(currentUser);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("reports", reports);
        model.addAttribute("messages", chatAssistantService.recentMessages(currentUser));
        model.addAttribute("messageCount", chatAssistantService.messageCount(currentUser));
        model.addAttribute("promptIdeas", List.of(
            "Summarize this report for a patient with no medical background.",
            "Which three findings should I ask my doctor about first?",
            "Turn this report into a short appointment checklist.",
            "What does this result usually mean in plain language?"
        ));

        ChatForm chatForm = new ChatForm();
        chatForm.setReportId(reportId);
        model.addAttribute("chatForm", chatForm);
        if (reportId != null) {
            model.addAttribute("selectedReport", reportService.getOwnedReport(reportId, currentUser));
        }
        return "assistant";
    }

    @PostMapping("/assistant")
    public String sendMessage(@Valid @ModelAttribute("chatForm") ChatForm chatForm,
                              BindingResult bindingResult,
                              Authentication authentication,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        AppUser currentUser = currentUser(authentication);
        if (bindingResult.hasErrors()) {
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("reports", reportService.findReportsForUser(currentUser));
            model.addAttribute("messages", chatAssistantService.recentMessages(currentUser));
            return "assistant";
        }

        chatAssistantService.sendMessage(currentUser, chatForm);
        redirectAttributes.addFlashAttribute("successMessage", "Assistant replied to your message.");
        return chatForm.getReportId() == null ? "redirect:/assistant" : "redirect:/assistant?reportId=" + chatForm.getReportId();
    }

    @PostMapping("/assistant/clear")
    public String clearAssistant(Authentication authentication, RedirectAttributes redirectAttributes) {
        AppUser currentUser = currentUser(authentication);
        chatAssistantService.clearMessages(currentUser);
        chatAssistantService.seedWelcomeConversation(currentUser);
        redirectAttributes.addFlashAttribute("successMessage", "Assistant history cleared and reset with a welcome message.");
        return "redirect:/assistant";
    }

    private AppUser currentUser(Authentication authentication) {
        return userService.findByEmail(authentication.getName());
    }
}
