package com.zosh.service;

import com.zosh.exception.BadRequestException;
import com.zosh.exception.ResourceNotFoundException;
import com.zosh.model.ActionReport;
import com.zosh.model.User;
import com.zosh.repository.ActionReportRepository;
import com.zosh.repository.UserRepository;
import com.zosh.response.ActionReportResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ActionReportServiceImpl implements ActionReportService{
    @Autowired
    private ActionReportRepository reportRepo;

    @Autowired
    private UserRepository userRepo;

    @Override
    public ActionReport submitReport(Long userId, String toDo, String inProgress, String blockers) {
        try {
            // ===== Validate Inputs =====
            if (userId == null) {
                throw new BadRequestException("User ID cannot be null");
            }
            if ((toDo == null || toDo.isBlank()) &&
                    (inProgress == null || inProgress.isBlank()) &&
                    (blockers == null || blockers.isBlank())) {
                throw new BadRequestException("At least one field (ToDo, InProgress, Blockers) must be filled");
            }

            // ===== Find User =====
            User user = userRepo.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User with ID " + userId + " not found"));

            // ===== Check if today's report already exists =====
            boolean alreadySubmitted = reportRepo.findByUser(user).stream()
                    .anyMatch(r -> r.getReportDate().equals(LocalDate.now()));

            if (alreadySubmitted) {
                throw new BadRequestException("You have already submitted a report for today.");
            }

            // ===== Create new report =====
            ActionReport report = new ActionReport();
            report.setUser(user);
            report.setReportDate(LocalDate.now());
            report.setToDo(toDo != null ? toDo.trim() : null);
            report.setInProgress(inProgress != null ? inProgress.trim() : null);
            report.setBlockers(blockers != null ? blockers.trim() : null);

            return reportRepo.save(report);

        }  catch (Exception ex) {
            throw new RuntimeException("Unexpected error while submitting Action Report: " + ex.getMessage(), ex);
        }
    }

    @Override
    public ActionReportResponse getReportByUserAndDate(Long userId, LocalDate reportDate) {
        if (userId == null) {
            throw new BadRequestException("User ID cannot be null");
        }
        if (reportDate == null) {
            throw new BadRequestException("Report date cannot be null");
        }

        // ✅ Find User
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User with ID " + userId + " not found"));

        // ✅ Find Report
        ActionReport report = reportRepo.findByUserAndReportDate(user, reportDate)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No Action Report found for user " + userId + " on " + reportDate
                ));

        // ✅ Map entity → response DTO
        return new ActionReportResponse(
                report.getId(),
                user.getId(),
                user.getFullName(),
                report.getReportDate(),
                report.getToDo(),
                report.getInProgress(),
                report.getBlockers()
        );
    }

    @Override
    public List<ActionReportResponse> getReportByDate(LocalDate reportDate) {
        if (reportDate == null) {
            throw new BadRequestException("Report date cannot be null");
        }

        // ✅ Fetch all reports for the given date
        List<ActionReport> reports = reportRepo.findByReportDate(reportDate);

        // ✅ Map to DTOs
        return reports.stream()
                .map(report -> new ActionReportResponse(
                        report.getId(),
                        report.getUser().getId(),
                        report.getUser().getFullName(),
                        report.getReportDate(),
                        report.getToDo(),
                        report.getInProgress(),
                        report.getBlockers()
                ))
                .toList();
    }



}
