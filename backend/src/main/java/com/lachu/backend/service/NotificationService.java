package com.lachu.backend.service;

import com.lachu.backend.dto.ExpenseDTO;
import com.lachu.backend.entity.Profile;
import com.lachu.backend.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final ProfileRepository profileRepository;
    private final EmailService emailService;
    private final ExpenseService expenseService;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    @Scheduled(cron = "0 0 22 * * *", zone = "Asia/Kolkata")
    public void sendDailyReminder() {
        for (Profile profile : profileRepository.findAll()) {
            if (!Boolean.TRUE.equals(profile.getIsActive())) continue;

            String body = "<p>Hi " + escape(profile.getName()) + ",</p>"
                    + "<p>Don't forget to add today's income and expenses.</p>"
                    + "<p><a href='" + frontendUrl + "'>Open Money Manager</a></p>";

            send(profile, "Daily reminder: add your transactions", body);
        }
    }

    @Scheduled(cron = "0 0 23 * * *", zone = "Asia/Kolkata")
    public void sendDailyExpenseSummary() {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));

        for (Profile profile : profileRepository.findAll()) {
            if (!Boolean.TRUE.equals(profile.getIsActive())) continue;

            List<ExpenseDTO> expenses =
                    expenseService.getExpensesForUserOnDate(profile.getId(), today);
            if (expenses.isEmpty()) continue;

            StringBuilder body = new StringBuilder("<p>Today's expenses:</p><ul>");
            for (ExpenseDTO expense : expenses) {
                body.append("<li>")
                        .append(escape(expense.getName()))
                        .append(" (").append(escape(expense.getCategoryName())).append("): ₹")
                        .append(expense.getAmount())
                        .append("</li>");
            }
            body.append("</ul>");

            send(profile, "Your daily expense summary", body.toString());
        }
    }

    private void send(Profile profile, String subject, String body) {
        try {
            emailService.sendMail(profile.getEmail(), subject, body);
        } catch (Exception e) {
            log.error("Email failed for profile {}", profile.getId(), e);
        }
    }

    private String escape(String value) {
        return value == null ? "" : HtmlUtils.htmlEscape(value, "UTF-8");
    }
}