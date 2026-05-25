package com.mediexp.mediexp.controller;

import com.mediexp.mediexp.domain.AppUser;
import com.mediexp.mediexp.domain.MedicalReport;
import com.mediexp.mediexp.dto.ReportForm;
import com.mediexp.mediexp.service.ChatAssistantService;
import com.mediexp.mediexp.service.ReportService;
import com.mediexp.mediexp.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ReportController {

    private final ReportService reportService;
    private final ChatAssistantService chatAssistantService;
    private final UserService userService;

    public ReportController(ReportService reportService,
                            ChatAssistantService chatAssistantService,
                            UserService userService) {
        this.reportService = reportService;
        this.chatAssistantService = chatAssistantService;
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(defaultValue = "") String q,
                            @RequestParam(defaultValue = "all") String type,
                            Authentication authentication,
                            Model model) {
        AppUser currentUser = currentUser(authentication);
        var reports = reportService.findReportsForUser(currentUser, q, type);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("reports", reports);
        model.addAttribute("summary", reportService.summarizeReports(reportService.findReportsForUser(currentUser)));
        model.addAttribute("query", q);
        model.addAttribute("selectedType", type);
        return "dashboard";
    }

    @GetMapping("/reports/new")
    public String newReport(Model model, Authentication authentication) {
        model.addAttribute("currentUser", currentUser(authentication));
        if (!model.containsAttribute("reportForm")) {
            model.addAttribute("reportForm", new ReportForm());
        }
        return "report-form";
    }

    @PostMapping("/reports")
    public String createReport(@Valid @ModelAttribute("reportForm") ReportForm reportForm,
                               BindingResult bindingResult,
                               Authentication authentication,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        AppUser currentUser = currentUser(authentication);
        if (bindingResult.hasErrors()) {
            model.addAttribute("currentUser", currentUser);
            return "report-form";
        }

        MedicalReport report = reportService.createReport(currentUser, reportForm);
        redirectAttributes.addFlashAttribute("successMessage", "Report analyzed successfully.");
        return "redirect:/reports/" + report.getId();
    }

    @PostMapping("/reports/seed-demo")
    public String seedDemoReports(Authentication authentication, RedirectAttributes redirectAttributes) {
        AppUser currentUser = currentUser(authentication);
        reportService.seedSampleReportsForUser(currentUser);
        chatAssistantService.seedWelcomeConversation(currentUser);
        redirectAttributes.addFlashAttribute("successMessage", "Demo reports added to your account.");
        return "redirect:/dashboard";
    }

    @GetMapping("/reports/{id}")
    public String reportView(@PathVariable Long id, Authentication authentication, Model model) {
        AppUser currentUser = currentUser(authentication);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("report", reportService.getOwnedReport(id, currentUser));
        return "report-view";
    }

    @PostMapping("/reports/{id}/delete")
    public String deleteReport(@PathVariable Long id,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        AppUser currentUser = currentUser(authentication);
        reportService.deleteOwnedReport(id, currentUser);
        redirectAttributes.addFlashAttribute("successMessage", "Report deleted.");
        return "redirect:/dashboard";
    }

    private AppUser currentUser(Authentication authentication) {
        return userService.findByEmail(authentication.getName());
    }
}
