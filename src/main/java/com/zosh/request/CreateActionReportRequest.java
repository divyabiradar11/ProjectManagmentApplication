package com.zosh.request;

import lombok.Data;

@Data
public class CreateActionReportRequest {
    private String toDo;
    private String inProgress;
    private String blockers;
}
