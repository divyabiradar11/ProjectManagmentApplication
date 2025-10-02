package com.zosh.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.zosh.exception.MailsException;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender javaMailSender;


    public void sendEmailWithToken(String userEmail, String link) throws MessagingException, MailsException {
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "utf-8");
        

        String subject = "Join Project Team Invitation";
        String text = "Click the link to join the project team: " + link;

        helper.setSubject(subject);
        helper.setText(text, true);
        helper.setTo(userEmail);

        try {
            javaMailSender.send(mimeMessage);
        } catch (MailException e) {
            throw new MailsException("Failed to send email");
        }
    }
    public void sendDailyReportReminder(String toEmail, String userName) {
        String subject = "Reminder: Submit Your Daily Action Report";
        String message = "Hello " + userName + ",\n\n"
                + "This is a gentle reminder to submit your Daily Action Report for today.\n\n"
                + "Your report helps us track progress, identify blockers, and ensure smooth project management.\n\n"
                + "Please make sure to submit it before the end of the day.\n\n"
                + "Thank you for your cooperation,\n"
                + "Project Management Team";


        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setTo(toEmail);
        mailMessage.setSubject(subject);
        mailMessage.setText(message);

        javaMailSender.send(mailMessage);
    }

    // Temporary OTP storage
    private Map<String, String> otpStorage = new HashMap<>();

    // Generate random 6-digit OTP
    private String generateOTP() {
        SecureRandom random = new SecureRandom();
        int otp = 100000 + random.nextInt(900000);
        return String.valueOf(otp);
    }

    // Send OTP Email
    public void sendOtpEmail(String toEmail) {
        String otp = generateOTP();
        otpStorage.put(toEmail, otp);

        String subject = "Password Reset OTP";
        String message = "Hello,\n\n"
                + "We received a request to reset your password.\n"
                + "Your OTP is: " + otp + "\n\n"
                + "This OTP is valid for 10 minutes.\n\n"
                + "If you did not request a password reset, please ignore this email.\n\n"
                + "Project Management Team";

        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setTo(toEmail);
        mailMessage.setSubject(subject);
        mailMessage.setText(message);

        javaMailSender.send(mailMessage);
    }

    // Validate OTP
    public void validateOtp(String email, String inputOtp) {
        if (!otpStorage.containsKey(email)) {
            throw new RuntimeException("No OTP found for this email. Request a new one.");
        }

        String storedOtp = otpStorage.get(email);
        if (!storedOtp.equals(inputOtp)) {
            throw new RuntimeException("Invalid OTP. Please try again.");
        }

        // OTP verified → remove from storage
        otpStorage.remove(email);
    }
}

