package com.zosh.controller;


import com.zosh.exception.OtpNotFoundException;
import com.zosh.model.Subscription;
import com.zosh.repository.SubscriptionRepository;
import com.zosh.request.ResetPasswordRequest;
import com.zosh.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.zosh.config.JwtProvider;
import com.zosh.exception.UserException;
import com.zosh.model.User;
import com.zosh.repository.UserRepository;
import com.zosh.request.LoginRequest;
import com.zosh.response.AuthResponse;


@RestController
@RequestMapping("/auth")
public class AuthController {

	@Autowired
	private UserRepository userRepository;
	@Autowired
	private PasswordEncoder passwordEncoder;
	@Autowired
	private CustomeUserServiceImplementation customUserDetails;
	
	@Autowired
    private UserService userService;

	@Autowired
	private SubscriptionService subscriptionService;

    @Autowired
    private EmailService emailService;

	@Autowired
	private SubscriptionRepository subscriptionRepository;
    @Autowired
    private ForgotPasswordService forgotPasswordService;
	

	@PostMapping("/signup")
	public ResponseEntity<AuthResponse> createUserHandler(
			@RequestBody User user) throws UserException {

		String email = user.getEmail();
		String password = user.getPassword();
		String fullName = user.getFullName();
		String role=user.getRole();

		User isEmailExist = userRepository.findByEmail(email);

		if (isEmailExist!=null) {

			throw new UserException("Email Is Already Used With Another Account");
		}

		// Create new user
		User createdUser = new User();
		createdUser.setEmail(email);
		createdUser.setFullName(fullName);
		createdUser.setPassword(passwordEncoder.encode(password));
		createdUser.setRole(role);

		User savedUser = userRepository.save(createdUser);

		Subscription subscription = subscriptionService.createSubscription(savedUser);

//		subscriptionRepository.save(subscription);

		Authentication authentication = new UsernamePasswordAuthenticationToken(email, password);
		SecurityContextHolder.getContext().setAuthentication(authentication);

		String token = JwtProvider.generateToken(authentication);

		AuthResponse authResponse = new AuthResponse();
		authResponse.setJwt(token);
		authResponse.setMessage("Register Success");

		return new ResponseEntity<AuthResponse>(authResponse, HttpStatus.OK);

	}

	@PostMapping("/signin")
	public ResponseEntity<AuthResponse> signin(@RequestBody LoginRequest loginRequest) {

		String username = loginRequest.getEmail();
		String password = loginRequest.getPassword();

		System.out.println(username + " ----- " + password);

		Authentication authentication = authenticate(username, password);
		SecurityContextHolder.getContext().setAuthentication(authentication);

		String token = JwtProvider.generateToken(authentication);
		AuthResponse authResponse = new AuthResponse();

		authResponse.setMessage("Login Success");
		authResponse.setJwt(token);

		return new ResponseEntity<AuthResponse>(authResponse, HttpStatus.OK);
	}

	private Authentication authenticate(String username, String password) {
		UserDetails userDetails = customUserDetails.loadUserByUsername(username);

		System.out.println("sign in userDetails - " + userDetails);

		if (userDetails == null) {
			System.out.println("sign in userDetails - null " + userDetails);
			throw new BadCredentialsException("Invalid username or password");
		}
		if (!passwordEncoder.matches(password, userDetails.getPassword())) {
			System.out.println("sign in userDetails - password not match " + userDetails);
			throw new BadCredentialsException("Invalid username or password");
		}
		return new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
	}
    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestParam String email) {
        try {
            User user=userRepository.findByEmail(email);
            if(user==null){
                return ResponseEntity.status(400).body("provide valid email.");
            }
            emailService.sendOtpEmail(email);
            return ResponseEntity.ok("OTP sent to your email: " + email);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Failed to send OTP: " + e.getMessage());
        }
    }
//
//    // Step 2: Verify OTP
    @PostMapping("/verify-otp")
    public ResponseEntity<String> verifyOtp(@RequestParam String email, @RequestParam String otp) {
        try {
            emailService.validateOtp(email, otp);
            return ResponseEntity.ok("OTP verified successfully. You may now reset your password.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


//    @PostMapping("/forgot-password")
//    public ResponseEntity<?> forgotPassword(@RequestParam String email) {
//        try {
//            forgotPasswordService.sendOtpEmail(email);
//            return ResponseEntity.ok("OTP sent to email: " + email);
//        } catch (Exception ex) {
//            return ResponseEntity
//                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body("Failed to send OTP: " + ex.getMessage());
//        }
//    }

//    @PostMapping("/verify-otp")
//    public ResponseEntity<?> verifyOtp(@RequestParam String email, @RequestParam String otp) {
//        try {
//            forgotPasswordService.validateOtp(email, otp);
//            return ResponseEntity.ok("OTP verified successfully. You may now reset your password.");
//        }  catch (Exception ex) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + ex.getMessage());
//        }
//    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ResetPasswordRequest request) {
        try {
            forgotPasswordService.changePassword(request.getEmail(), request.getPassword());
            return ResponseEntity.ok("Password changed successfully.");
        }  catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + ex.getMessage());
        }
    }



    @PutMapping("/update")
    public ResponseEntity<?> updateUserHandler(
            @RequestHeader("Authorization") String jwt,//Long userId
            @RequestBody User updatedUser) {
        try {
            // ✅ Get logged-in user from JWT
            User existingUser = userService.findUserProfileByJwt(jwt);

            if (existingUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Unauthorized: Invalid or expired token");
            }

            // ✅ Check if email is being updated & already exists
            if (!existingUser.getEmail().equals(updatedUser.getEmail())) {
                User emailCheck = userRepository.findByEmail(updatedUser.getEmail());
                if (emailCheck != null) {
                    return ResponseEntity.status(HttpStatus.CONFLICT)
                            .body("Email already in use with another account");
                }
                existingUser.setEmail(updatedUser.getEmail());
            }

            // ✅ Update allowed fields
            if (updatedUser.getFullName() != null) {
                existingUser.setFullName(updatedUser.getFullName());
            }
            if (updatedUser.getPassword() != null && !updatedUser.getPassword().isEmpty()) {
                existingUser.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
            }
            if (updatedUser.getRole() != null) {
                existingUser.setRole(updatedUser.getRole());
            }

            //Save updates
            User savedUser = userRepository.save(existingUser);

            return ResponseEntity.ok(savedUser);

        } catch (UserException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Something went wrong while updating user: " + e.getMessage());
        }
    }

}
