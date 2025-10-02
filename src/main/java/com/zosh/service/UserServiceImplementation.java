package com.zosh.service;

import java.io.File;
import java.util.Calendar;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

import com.zosh.exception.ProjectException;
import com.zosh.exception.UserNotFoundException;
import com.zosh.file.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.zosh.config.JwtProvider;
import com.zosh.exception.UserException;
import com.zosh.model.PasswordResetToken;
import com.zosh.model.User;
import com.zosh.repository.PasswordResetTokenRepository;
import com.zosh.repository.UserRepository;
import org.springframework.web.multipart.MultipartFile;

@Service
public class UserServiceImplementation implements UserService {
	@Autowired
	private UserRepository userRepository;
	@Autowired
	private PasswordResetTokenRepository passwordResetTokenRepository;
	@Autowired
	private PasswordEncoder passwordEncoder;
	@Autowired
	private JavaMailSender javaMailSender;
    @Autowired
    private FileService fileService;

//	@Autowired
//	private ProjectService projectService;

	@Override
	public User findUserProfileByJwt(String jwt) throws UserException, ProjectException {
		String email = JwtProvider.getEmailFromJwtToken(jwt);

		User user = userRepository.findByEmail(email);

//		int projectSize=projectService.getProjectsByTeam(user,null,null).size();
//		user.setProjectSize(projectSize);

		userRepository.save(user);

		if (user == null) {
			throw new UserException("user not exist with email " + email);
		}
		return user;
	}

	@Override
	public User findUserByEmail(String username) throws UserException {

		User user = userRepository.findByEmail(username);

		if (user != null) {

			return user;
		}

		throw new UserException("user not exist with username " + username);
	}

	@Override
	public User findUserById(Long userId) throws UserException {
		Optional<User> opt = userRepository.findById(userId);

		if (opt.isEmpty()) {
			throw new UserException("user not found with id " + userId);
		}
		return opt.get();
	}

	@Override
	public User updateUsersProjectSize(User user, int number) {
		user.setProjectSize(user.getProjectSize()+number);
		if(user.getProjectSize()==-1){
			return user;
		}
		return userRepository.save(user);
	}

	@Override
	public void updatePassword(User user, String newPassword) {
		user.setPassword(passwordEncoder.encode(newPassword));
		userRepository.save(user);
	}

	@Override
	public void sendPasswordResetEmail(User user) {

		// Generate a random token (you might want to use a library for this)
		String resetToken = generateRandomToken();

		// Calculate expiry date
		Date expiryDate = calculateExpiryDate();

		// Save the token in the database
		PasswordResetToken passwordResetToken = new PasswordResetToken(resetToken, user, expiryDate);
		passwordResetTokenRepository.save(passwordResetToken);

		// Send an email containing the reset link
		sendEmail(user.getEmail(), "Password Reset",
				"Click the following link to reset your password: http://localhost:5454/reset-password?token="
						+ resetToken);
	}

	private void sendEmail(String to, String subject, String message) {
		SimpleMailMessage mailMessage = new SimpleMailMessage();

		mailMessage.setTo(to);
		mailMessage.setSubject(subject);
		mailMessage.setText(message);

		javaMailSender.send(mailMessage);
	}

	private String generateRandomToken() {
		return UUID.randomUUID().toString();
	}

	private Date calculateExpiryDate() {
		Calendar cal = Calendar.getInstance();
		cal.setTime(new Date());
		cal.add(Calendar.MINUTE, 10);
		return cal.getTime();
	}
    @Override
    public String resetPassword(Long userId, String password) {
        try {
            User user= userRepository.findById(userId).orElseThrow(
                    ()-> new UsernameNotFoundException("No user present with this this details please provide valid details.")
            );
            user.setPassword(passwordEncoder.encode(password));
            userRepository.save(user);
            return "Password reset successfully";
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public User uploadOrUpdateProfileImage(String jwt, MultipartFile file) throws Exception {
        User user = findUserProfileByJwt(jwt);
        if (user == null) {
            throw new UserNotFoundException("User not found or unauthorized");
        }

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }

        String fileName = fileService.uploadFile(file, "profile_image");

        user.setImage(fileName);
        return userRepository.save(user);
    }

    @Override
    public User updateUser(User updateUser, User userRequest) {
        if (updateUser == null) {
            throw new UserNotFoundException("User is not present with these details.");
        }

        boolean updated = false;

        // Update email if provided
        if (userRequest.getEmail() != null && !userRequest.getEmail().isEmpty()) {
            // Check if email is already used by another user
            userRepository.findByEmailId(userRequest.getEmail()).ifPresent(existingUser -> {
                if (!existingUser.getId().equals(updateUser.getId())) {
                    throw new UsernameNotFoundException("User is present with same EmailId");
                }
            });
            updateUser.setEmail(userRequest.getEmail());
            updated = true;
        }

        // Update full name if provided
        if (userRequest.getFullName() != null && !userRequest.getFullName().isEmpty()) {
            updateUser.setFullName(userRequest.getFullName());
            updated = true;
        }

        // Save only if there was an update
        if (updated) {
            return userRepository.save(updateUser);
        }

        return updateUser; // no changes, return as is
    }

}
