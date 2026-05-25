package com.mediexp.mediexp.config;

import com.mediexp.mediexp.domain.AppUser;
import com.mediexp.mediexp.dto.RegisterForm;
import com.mediexp.mediexp.service.ChatAssistantService;
import com.mediexp.mediexp.service.ReportService;
import com.mediexp.mediexp.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DemoDataConfig {

    @Bean
    CommandLineRunner seedDemoAccount(UserService userService,
                                      ReportService reportService,
                                      ChatAssistantService chatAssistantService) {
        return args -> {
            String email = "demo@mediexp.local";
            if (!userService.emailExists(email)) {
                RegisterForm form = new RegisterForm();
                form.setName("Demo Patient");
                form.setEmail(email);
                form.setPassword("Demo@12345");
                form.setConfirmPassword("Demo@12345");
                userService.registerUser(form);
            }

            AppUser demoUser = userService.findByEmail(email);
            reportService.seedSampleReportsForUser(demoUser);
            chatAssistantService.seedWelcomeConversation(demoUser);
        };
    }
}
