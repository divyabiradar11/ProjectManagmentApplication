package com.zosh.service;

import com.zosh.model.Poll;
import com.zosh.model.User;
import com.zosh.request.CreatePollRequest;
import com.zosh.request.VoteRequestDTO;
import com.zosh.response.PollResponseDTO;

import java.util.List;

public interface PollService {

    public Poll createPoll(Long creatorId, CreatePollRequest req);
    public String deactivatePoll(Long pollId, Long userId);

    public List<PollResponseDTO> getAllActivePollsWithResults();

    public String castVote(VoteRequestDTO request, User user);

    public List<PollResponseDTO> getAllActivePollsWithResults(String key, Long userId);
}
