package com.zosh.service;

import com.zosh.model.ActionReport;
import com.zosh.response.ActionReportResponse;

import java.time.LocalDate;

public interface ActionReportService {
    // User submits or updates their daily report
    ActionReport submitReport(Long userId, String toDo, String inProgress, String blockers);
    public ActionReportResponse getReportByUserAndDate(Long userId, LocalDate reportDate);

}
