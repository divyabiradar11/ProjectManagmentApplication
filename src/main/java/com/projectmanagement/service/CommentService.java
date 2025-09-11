package com.projectmanagement.service;

import com.projectmanagement.Modal.Comment;

import java.util.List;

public interface CommentService {

    Comment createComment(Long issueId,Long userId,String comment) throws Exception;

    void deleteComment(Long CommentId,Long userId) throws Exception;

    List<Comment>findCommentByIssueId(Long issueId);
}
