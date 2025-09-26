package com.zosh.util;

import com.zosh.model.User;
import com.zosh.repository.UserRepository;
import com.zosh.service.EmailService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

@Component
public class DailyReportReminderScheduler {

    private final UserRepository userRepository;
    private final EmailService mailService;

    public DailyReportReminderScheduler(UserRepository userRepository, EmailService mailService) {
        this.userRepository = userRepository;
        this.mailService = mailService;
    }

    // Run every day at 10 AM
    @Scheduled(cron = "0 0 10 * * ?")
//    @Scheduled(cron = "*/5 * * * * ?")
    public void sendDailyReminders() {
        // Skip Sunday
        if (LocalDate.now().getDayOfWeek() == DayOfWeek.SUNDAY) {
            return;
        }

        List<User> users = userRepository.findAll();

        for (User user : users) {
            if (user.getEmail() != null) {
                mailService.sendDailyReportReminder(user.getEmail(), user.getFullName());
            }
        }
    }
}
