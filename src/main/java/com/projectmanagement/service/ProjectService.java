package com.projectmanagement.service;

import com.projectmanagement.Modal.Chat;
import com.projectmanagement.Modal.Project;
import com.projectmanagement.Modal.User;
import org.springframework.boot.autoconfigure.liquibase.LiquibaseProperties;

import java.util.List;

public interface ProjectService {
    Project createProject(Project project,User user)throws Exception;

    List<Project>getProjectByTeam(User user, String category, String tag)throws Exception;

    Project getProjectById(Long projectId)throws Exception;

    void deleteProject(Long projectId,Long userId)throws Exception;

    Project updateProject(Project updatedProject ,Long id)throws Exception;

    void addUserToProject(Long projectId,Long userId)throws Exception;

    void removeUserFromProject(Long projectId,Long userId)throws Exception;

    Chat getChatByProjectId(Long projectId)throws Exception;

    List<Project>searchProject(String keyword,User user)throws Exception;

//    Project createProject(Project project, com.projectmanagement.Modal.User user) throws Exception;
//
//    List<Project> getProjectByTeam(com.projectmanagement.Modal.User user, String category, String tag) throws Exception;
}
