package com.zosh.controller;

import com.zosh.exception.BadRequestException;
import com.zosh.exception.ProjectException;
import com.zosh.exception.ResourceNotFoundException;
import com.zosh.exception.UserException;
import com.zosh.model.ActionReport;
import com.zosh.model.User;
import com.zosh.request.CreateActionReportRequest;
import com.zosh.response.ActionReportResponse;
import com.zosh.service.ActionReportService;
import com.zosh.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/action-reports")
public class ActionReportController {

    @Autowired
    private ActionReportService reportService;

    @Autowired
    private UserService userService;

    @PostMapping
    public ResponseEntity<?> submitReport(
            @RequestBody CreateActionReportRequest req,
            @RequestHeader("Authorization") String jwt) {

        try {
            // ✅ Get logged-in user from JWT
            User user = userService.findUserProfileByJwt(jwt);

            // ✅ Call service
            ActionReport report = reportService.submitReport(
                    user.getId(),
                    req.getToDo(),
                    req.getInProgress(),
                    req.getBlockers()
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(report);

        } catch (BadRequestException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage()));
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(buildErrorResponse(HttpStatus.NOT_FOUND, ex.getMessage()));
        } catch (UserException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(buildErrorResponse(HttpStatus.UNAUTHORIZED, ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR,ex.getMessage()));
        }
    }

    // ✅ Utility method for error JSON
    private Map<String, Object> buildErrorResponse(HttpStatus status, String message) {
        Map<String, Object> errorDetails = new HashMap<>();
        errorDetails.put("status", status.value());
        errorDetails.put("error", status.getReasonPhrase());
        errorDetails.put("message", message);
        errorDetails.put("timestamp", LocalDateTime.now().toString());
        return errorDetails;
    }

    @GetMapping("/userReportDetails")
    public ResponseEntity<ActionReportResponse> getReportByUserAndDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
    @RequestHeader("Authorization") String jwt) throws ProjectException, UserException {
        User user=userService.findUserProfileByJwt(jwt);

        ActionReportResponse response = reportService.getReportByUserAndDate(user.getId(), date);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/reportsByDate")
    public ResponseEntity<?> getReportsByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        try {
            List<ActionReportResponse> reports = reportService.getReportByDate(date);
            if (reports.isEmpty()) {
                return ResponseEntity.status(404).body(Map.of("message", "No reports found for the given date"));
            }
            return ResponseEntity.ok(reports);
        } catch (BadRequestException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Internal server error"));
        }
    }

}
