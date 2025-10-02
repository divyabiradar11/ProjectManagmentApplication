package com.zosh.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PollResponseDTO {
    private Long pollId;
    private String question;
    private boolean global;
    private String status;
    private List<PollOptionResponseDTO> options;
    private String createdBy;
    @JsonFormat(pattern = "dd-MM-yyyy HH:mm")
    private LocalDateTime createdAt;
    @JsonFormat(pattern = "dd-MM-yyyy HH:mm")
    private LocalDateTime expiredTime;
}