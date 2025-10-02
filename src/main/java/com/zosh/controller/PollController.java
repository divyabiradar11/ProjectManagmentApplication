package com.zosh.controller;

import com.zosh.exception.ProjectException;
import com.zosh.exception.UserException;
import com.zosh.model.Poll;
import com.zosh.model.User;
import com.zosh.request.CreatePollRequest;
import com.zosh.request.VoteRequestDTO;
import com.zosh.response.PollResponseDTO;
import com.zosh.service.PollService;
import com.zosh.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/polls")
public class PollController {

    private final PollService pollService;
    private final UserService userService;

    // ================= Create Poll =================
    @PostMapping("/create")
    public ResponseEntity<Poll> createPoll(
            @RequestHeader("Authorization") String jwt,
            @RequestBody CreatePollRequest req) throws ProjectException, UserException {

        Long userId = userService.findUserProfileByJwt(jwt).getId();
        Poll createdPoll = pollService.createPoll(userId, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdPoll);
    }

    // ================= Deactivate Poll =================
    @PostMapping("/deactivate/{pollId}")
    public ResponseEntity<String> deactivatePoll(
            @RequestHeader("Authorization") String jwt,
            @PathVariable Long pollId) throws ProjectException, UserException {

        Long userId = userService.findUserProfileByJwt(jwt).getId();
        String message = pollService.deactivatePoll(pollId, userId);
        return ResponseEntity.ok(message);
    }

    // ================= Get Polls =================
    @GetMapping("/active")
    public ResponseEntity<List<PollResponseDTO>> getActivePolls(
            @RequestHeader("Authorization") String jwt,
            @RequestParam(required = false) String key) throws ProjectException, UserException {

        Long userId = userService.findUserProfileByJwt(jwt).getId();
        List<PollResponseDTO> polls = pollService.getAllActivePollsWithResults(key, userId);
        return ResponseEntity.ok(polls);
    }

    // ================= Cast Vote =================
    @PostMapping("/vote")
    public ResponseEntity<String> castVote(@RequestBody VoteRequestDTO request,
                                           @RequestHeader("Authorization") String jwt) throws ProjectException, UserException {
        User user=userService.findUserProfileByJwt(jwt);
        String message = pollService.castVote(request,user);
        return ResponseEntity.ok(message);
    }
}
