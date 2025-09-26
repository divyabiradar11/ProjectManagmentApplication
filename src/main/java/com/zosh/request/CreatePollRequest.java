package com.zosh.request;


import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CreatePollRequest {

    private String question;


    private List< String> options;

    @JsonFormat(pattern = "dd-MM-yyyy HH:mm")
    private LocalDateTime expiryDate; // must be in future (checked in service)

    private boolean global;  // true = org-wide, false = project-level

    private Long projectId;  // required if global=false (checked in service)
}

