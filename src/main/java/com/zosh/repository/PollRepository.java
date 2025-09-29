package com.zosh.repository;

import com.zosh.model.Poll;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PollRepository extends JpaRepository<Poll,Long> {
    List<Poll> findByStatus(String active);

    List<Poll> findByStatusAndCreatedById(String active, Long userId);
}
