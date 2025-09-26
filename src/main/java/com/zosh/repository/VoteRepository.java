package com.zosh.repository;

import com.zosh.model.Vote;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VoteRepository extends JpaRepository<Vote,Long> {
    boolean existsByVoterIdAndOptionPollId(Long voteId, Long optionPollId);
}
