package com.projectmanagement.service;


import com.projectmanagement.Modal.Project;
import com.projectmanagement.Modal.User;

public interface UserService {
    static User findUserProfileByjwt(String jwt) {
        return null;
    }

    User findUserProfileByJwt(String jwt)throws Exception;

    User findUserByEmail(String email)throws Exception;

    User findUserById(Long userId)throws Exception;

    User updateUsersProjectSize(User user,int number);

    Project getProjectByTeam(User user, String category, String tag);
}
