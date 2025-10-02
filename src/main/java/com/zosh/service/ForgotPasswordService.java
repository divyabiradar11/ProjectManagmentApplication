package com.zosh.service;

import com.zosh.model.User;
import com.zosh.repository.UserRepository;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class ForgotPasswordService {

    private final JavaMailSender javaMailSender;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // OTP storage (email -> OTP + expiry)
    private Map<String, OtpDetails> otpStorage = new HashMap<>();

    public ForgotPasswordService(JavaMailSender javaMailSender,
                                 UserRepository userRepository,
                                 PasswordEncoder passwordEncoder) {
        this.javaMailSender = javaMailSender;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Inner class to hold OTP details
    private static class OtpDetails {
        private String otp;
        private LocalDateTime expiryTime;

        public OtpDetails(String otp, LocalDateTime expiryTime) {
            this.otp = otp;
            this.expiryTime = expiryTime;
        }

        public String getOtp() {
            return otp;
        }

        public LocalDateTime getExpiryTime() {
            return expiryTime;
        }
    }

    private String generateOTP() {
        SecureRandom random = new SecureRandom();
        return String.valueOf(100000 + random.nextInt(900000)); // 6-digit OTP
    }

    // Step 1: Send OTP
    public void sendOtpEmail(String toEmail) {
        String otp = generateOTP();
        LocalDateTime expiryTime = LocalDateTime.now().plusMinutes(10);

        otpStorage.put(toEmail, new OtpDetails(otp, expiryTime));

        String subject = "Password Reset OTP";
        String message = "Hello,\n\nYour OTP is: " + otp +
                "\nThis OTP is valid for 10 minutes.\n\n" +
                "If you did not request a reset, please ignore this email.\n\n" +
                "Project Management Team";

        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setTo(toEmail);
        mailMessage.setSubject(subject);
        mailMessage.setText(message);

        javaMailSender.send(mailMessage);
    }

    // Step 2: Validate OTP
    public void validateOtp(String email, String inputOtp) {
        if (!otpStorage.containsKey(email)) {
            throw new RuntimeException("No OTP found. Please request a new one.");
        }

        OtpDetails otpDetails = otpStorage.get(email);

        if (LocalDateTime.now().isAfter(otpDetails.getExpiryTime())) {
            otpStorage.remove(email);
            throw new RuntimeException("OTP expired. Request a new one.");
        }

        if (!otpDetails.getOtp().equals(inputOtp)) {
            throw new RuntimeException("Invalid OTP.");
        }

        // If valid → keep entry until password is reset
    }

    // Step 3: Change Password after OTP is validated
    public void changePassword(String email, String newPassword) {
//        if (!otpStorage.containsKey(email)) {
//            throw new RuntimeException("OTP verification required before changing password.");
//        }

        User user = userRepository.findByEmailId(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        // Remove OTP after password reset
        otpStorage.remove(email);
    }
}
