package com.zosh.controller;

import com.zosh.exception.ProjectException;
import com.zosh.exception.UserNotFoundException;
import com.zosh.file.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.zosh.exception.UserException;
import com.zosh.model.User;
import com.zosh.service.UserService;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;

@RestController
public class UserController {
	
	
	private UserService userService;
    @Autowired
    private FileService fileService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping("/api/users/profile")
	public ResponseEntity<User> getUserProfileHandler(
			@RequestHeader("Authorization") String jwt) throws UserException, ProjectException {

		User user = userService.findUserProfileByJwt(jwt);
		user.setPassword(null);

		return new ResponseEntity<>(user, HttpStatus.ACCEPTED);
	}
	
	@GetMapping("/api/users/{userId}")
	public ResponseEntity<User> findUserById(
			@PathVariable Long userId,
			@RequestHeader("Authorization") String jwt) throws UserException {

		User user = userService.findUserById(userId);
		user.setPassword(null);

		return new ResponseEntity<>(user, HttpStatus.ACCEPTED);
	}

    @PostMapping("/api/users/resetPassword")
    public ResponseEntity<?> resetPassword(@RequestParam String newPassword, @RequestHeader("Authorization") String jwt){
        try{
            User user = userService.findUserProfileByJwt(jwt);
            String res=userService.resetPassword(user.getId(),newPassword);
          return ResponseEntity.ok(res);
        }
        catch (UserException | ProjectException e) {
            return ResponseEntity.status(400).body(e.getMessage());
        } catch (RuntimeException r){
           return ResponseEntity.status(500).body(r.getMessage());
        }
    }


    @PostMapping("/profile/image")
    public ResponseEntity<?> uploadOrUpdateProfileImage(
            @RequestHeader("Authorization") String jwt,
            @RequestPart("file") MultipartFile file) {
        try {
            User updatedUser = userService.uploadOrUpdateProfileImage(jwt, file);
            return ResponseEntity.ok(updatedUser);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to upload or update image: " + e.getMessage());
        }
    }


    @GetMapping("/image")
    public ResponseEntity<?> fetchImage(
            @RequestHeader("Authorization") String jwt,
            @RequestParam String folder) {
        try {
            // ✅ Validate user from token
            User user = userService.findUserProfileByJwt(jwt);
            if (user == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Unauthorized: Invalid or expired token");
            }

            System.err.println(user.getImage());
            // ✅ Fetch image
            Resource resource = fileService.fetchImage(folder, user.getImage());

            // ✅ Determine content type (e.g., image/jpeg, image/png)
            String contentType = Files.probeContentType(resource.getFile().toPath());
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(resource);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to fetch image: " + e.getMessage());
        }
    }

    @PostMapping("/api/users/updateUserDetails")
    public ResponseEntity<?> updateUserDetails(@RequestHeader("Authorization") String jwt,@RequestBody User requestDetails) throws ProjectException, UserException {
       User user= userService.findUserProfileByJwt(jwt);
       User updatedUser=userService.updateUser(user,requestDetails);
       return ResponseEntity.ok(updatedUser);
    }
}
