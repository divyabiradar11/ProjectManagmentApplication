package com.projectmanagement.service;

import com.projectmanagement.Modal.Issue;
import com.projectmanagement.Modal.Project;
import com.projectmanagement.Modal.User;
import com.projectmanagement.repository.IssueRepository;
import com.projectmanagement.request.IssueRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class IssueServiceImpl implements IssueService {

    @Autowired
    private IssueRepository issueRepository;

    //@Autowired
   // private IssueRequest issueRequest;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private UserService userService;

    @Override
    public Issue getIssueById(Long issueId) throws Exception {
        Optional<Issue> issue = issueRepository.findById(issueId);
        if (issue.isPresent()) {
            return issue.get();
        }
        throw new Exception("No issues found with issueId" + issueId);
    }

    @Override
    public List<Issue> getIssueByProjectId(Long projectId) throws Exception {
        return issueRepository.findByProjectId(projectId);
    }

    @Override
    public Issue createIssue(IssueRequest issue, User user) throws Exception {
        Project project=projectService.getProjectById(issue.getProjectID());

        Issue Issue =new Issue();
        issue.setTitle(issue.getTitle());
        issue.setDescription(issue.getDescription());
        issue.setStatus(issue.getStatus());
        issue.setProjectID(issue.getProjectID());
        issue.setPriority(issue.getPriority());
        issue.setDueDate(issue.getDueDate());

        return issueRepository.save(Issue);
    }

    @Override
    public void deleteIssue(Long issueId, Long userId) throws Exception {
        getIssueById(issueId);
        issueRepository.deleteById(issueId);

    }

    @Override
    public Issue addUserToIssue(Long issueId, Long userId) throws Exception {
        User user = userService.findUserById(userId);
        Issue issue = getIssueById(issueId);
        issue.setAssignee(user);
        return issueRepository.save(issue);
    }

    @Override
    public Issue updateStatus(Long issueId, String status) throws Exception {
        Issue issue=getIssueById(issueId);

        issue.setStatus(status);
        return issueRepository.save(issue);
    }
}
