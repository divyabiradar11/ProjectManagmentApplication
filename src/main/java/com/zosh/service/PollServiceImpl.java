package com.zosh.service;

import com.zosh.domain.PMAConstant;
import com.zosh.exception.BadRequestException;
import com.zosh.exception.ResourceNotFoundException;
import com.zosh.exception.UnauthorizedException;
import com.zosh.model.*;
import com.zosh.repository.*;
import com.zosh.request.CreatePollRequest;
import com.zosh.request.VoteRequestDTO;
import com.zosh.response.PollOptionResponseDTO;
import com.zosh.response.PollResponseDTO;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
@Service
public class PollServiceImpl implements PollService {
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final PollRepository pollRepository;
    private final PollOptionRepository pollOptionRepository;
    private final VoteRepository voteRepository;
    @Override
    public Poll createPoll(Long creatorId, CreatePollRequest req) {
        // ===== Validate User =====
        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // ===== Validate Question =====
        if (req.getQuestion() == null || req.getQuestion().isBlank()) {
            throw new BadRequestException("Poll question cannot be empty");
        }

        // ===== Validate Options =====
        if (req.getOptions() == null || req.getOptions().size() < 2) {
            throw new BadRequestException("Poll must have at least 2 options");
        }
        Set<String> uniqueOptions = new HashSet<>();
        for (String option : req.getOptions()) {
            if (option == null || option.isBlank()) {
                throw new BadRequestException("Poll options cannot be empty");
            }
            if (!uniqueOptions.add(option.trim().toLowerCase())) {
                throw new BadRequestException("Duplicate poll option found: " + option);
            }
        }

        // ===== Validate Expiry Date =====
        if (req.getExpiryDate() != null && req.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Expiry date must be in the future");
        }

        // ===== Validate Project =====
        if (req.getProjectId() == null) {
            throw new BadRequestException("ProjectId is required to create a poll");
        }
        Project project = projectRepository.findById(req.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

//        // ===== Check: Only Project Creator Can Create Poll =====
//        if (!project.getOwner().getId().equals(creator.getId())) {
//            throw new UnauthorizedException("Only the project creator can create polls");
//        }

        // ===== Create Poll =====
        Poll poll = new Poll();
        poll.setQuestion(req.getQuestion());
        poll.setCreatedById(creator.getId());
        poll.setExpiryDate(req.getExpiryDate());
        poll.setCreatedAt(LocalDateTime.now());
        poll.setStatus(PMAConstant.STATUS_ACTIVE);
        poll.setProject(project);

        // ===== Map Options =====
        List<PollOption> pollOptions = req.getOptions().stream()
                .map(optText -> {
                    PollOption option = new PollOption();
                    option.setOptionText(optText);
                    option.setPoll(poll);
                    return option;
                }).toList();

        poll.setOptions(new ArrayList<>(pollOptions));

        return pollRepository.save(poll);
    }

    @Transactional
    @Override
    public String deactivatePoll(Long pollId, Long userId) {
        try {
            // ===== Find Poll =====
            Poll poll = pollRepository.findById(pollId)
                    .orElseThrow(() -> new ResourceNotFoundException("Poll not found"));

            // ===== Find User =====
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));

            // ===== Authorization: Only Poll Creator Can Deactivate =====
            if (!poll.getCreatedById().equals(user.getId())) {
                throw new UnauthorizedException("Only the poll creator can deactivate this poll");
            }

            // ===== Soft Delete (mark inactive) =====
            poll.setStatus(PMAConstant.STATUS_INACTIVE);
            pollRepository.save(poll);

            return "Poll deactivated successfully";

        } catch (ResourceNotFoundException | UnauthorizedException e) {
            return "Error: " + e.getMessage();
        } catch (Exception e) {
            // Catch unexpected errors
            return "An unexpected error occurred: " + e.getMessage();
        }
    }

    @Override
    public List<PollResponseDTO> getAllActivePollsWithResults() {
        try {
            List<Poll> activePolls = pollRepository.findByStatus("ACTIVE");

            if (activePolls.isEmpty()) {
                throw new ResourceNotFoundException("No active polls found");
            }

            List<PollResponseDTO> responseList = new ArrayList<>();

            for (Poll poll : activePolls) {
                // Count total votes across all options
                long totalVotes = poll.getOptions().stream()
                        .flatMap(opt -> opt.getVotes().stream())
                        .count();

                List<PollOptionResponseDTO> optionResponses = new ArrayList<>();

                for (PollOption option : poll.getOptions()) {
                    long optionVotes = option.getVotes().size();

                    double percentage = 0.0;
                    if (totalVotes > 0) {
                        percentage = (optionVotes * 100.0) / totalVotes;
                    }

                    optionResponses.add(new PollOptionResponseDTO(
                            option.getId(),
                            option.getOptionText(),
                            percentage
                    ));
                }

                responseList.add(new PollResponseDTO(
                        poll.getId(),
                        poll.getQuestion(),
                        poll.isGlobal(),
                        poll.getStatus(),
                        optionResponses,
                        null,
                        poll.getCreatedAt(),
                        poll.getExpiryDate()
                ));
            }

            return responseList;

        } catch (ResourceNotFoundException e) {
            throw e; // rethrow so controller can handle cleanly
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch active polls: " + e.getMessage(), e);
        }
    }

    @Transactional
    @Override
    public String castVote(VoteRequestDTO request,User user) {
        try {
            // ===== Validate user =====
//            User user = userRepository.findById(request.getUserId())
//                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));

            // ===== Validate poll =====
            Poll poll = pollRepository.findById(request.getPollId())
                    .orElseThrow(() -> new ResourceNotFoundException("Poll not found"));

            if (!PMAConstant.STATUS_ACTIVE.equalsIgnoreCase(poll.getStatus())) {
                throw new BadRequestException("Poll is not active");
            }

            if (poll.getExpiryDate() != null && poll.getExpiryDate().isBefore(LocalDateTime.now())) {
                throw new BadRequestException("Poll has expired");
            }

            // ===== Validate option =====
            PollOption option = pollOptionRepository.findById(request.getOptionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Option not found"));

            if (!option.getPoll().getId().equals(poll.getId())) {
                throw new BadRequestException("Option does not belong to the given poll");
            }

            // ===== Check if user already voted in this poll =====
            boolean alreadyVoted = voteRepository.existsByVoterIdAndOptionPollId(user.getId(), poll.getId());
            if (alreadyVoted) {
                throw new BadRequestException("You have already voted in this poll");
            }

            // ===== Save vote =====
            Vote vote = new Vote();
            vote.setOption(option);
            vote.setVoter(user);
            vote.setStatus(PMAConstant.STATUS_ACTIVE);

            voteRepository.save(vote);

            return "Vote cast successfully";

        } catch (ResourceNotFoundException | BadRequestException e) {
            throw e; // pass specific exceptions upward
        } catch (Exception e) {
            throw new RuntimeException("Failed to cast vote: " + e.getMessage(), e);
        }
    }


    @Override
    public List<PollResponseDTO> getAllActivePollsWithResults(String key, Long userId) {
        try {
            List<Poll> activePolls;

            if (key != null && key.equalsIgnoreCase("user")) {
                // ✅ Fetch only polls created by this user
                activePolls = pollRepository.findByStatusAndCreatedById("ACTIVE", userId);
            } else {
                // ✅ Fetch all active polls
                activePolls = pollRepository.findByStatus("ACTIVE");
            }

            if (activePolls.isEmpty()) {
                throw new ResourceNotFoundException("No active polls found");
            }

            List<PollResponseDTO> responseList = new ArrayList<>();

            for (Poll poll : activePolls) {
                long totalVotes = poll.getOptions().stream()
                        .flatMap(opt -> opt.getVotes().stream())
                        .count();

                List<PollOptionResponseDTO> optionResponses = new ArrayList<>();

                for (PollOption option : poll.getOptions()) {
                    long optionVotes = option.getVotes().size();

                    double percentage = (totalVotes > 0) ? (optionVotes * 100.0) / totalVotes : 0.0;

                    optionResponses.add(new PollOptionResponseDTO(
                            option.getId(),
                            option.getOptionText(),
                            percentage
                    ));
                }
          User user=userRepository.findById(poll.getCreatedById()).orElse(null);
                responseList.add(new PollResponseDTO(
                        poll.getId(),
                        poll.getQuestion(),
                        poll.isGlobal(),
                        poll.getStatus(),
                        optionResponses,
                        user.getFullName(),
                        poll.getCreatedAt(),
                        poll.getExpiryDate()

                ));
            }

            return responseList;

        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch active polls: " + e.getMessage(), e);
        }
    }

}
