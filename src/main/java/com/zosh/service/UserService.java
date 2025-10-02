package com.zosh.service;

import com.zosh.exception.ProjectException;
import com.zosh.exception.UserException;
import com.zosh.model.User;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {

	public User findUserProfileByJwt(String jwt) throws UserException, ProjectException;
	
	public User findUserByEmail(String email) throws UserException;
	
	public User findUserById(Long userId) throws UserException;

	public User updateUsersProjectSize(User user,int number);

//	public List<User> findAllUsers();

//	public List<User> getPenddingRestaurantOwner();

	void updatePassword(User user, String newPassword);

	void sendPasswordResetEmail(User user);

//	void sendPasswordResetEmail(User user);

    String resetPassword(Long userId,String password);
    public User uploadOrUpdateProfileImage(String jwt, MultipartFile file) throws Exception;

    public User updateUser(User updateUser,User userRequest);
}
