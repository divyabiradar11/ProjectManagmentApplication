package com.zosh.repository;

import com.zosh.model.ActionReport;
import com.zosh.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ActionReportRepository extends JpaRepository<ActionReport, Long> {
    List<ActionReport> findByUser(User user);
    List<ActionReport> findByReportDate(LocalDate date);

    Optional<ActionReport> findByUserAndReportDate(User user, LocalDate reportDate);
}
