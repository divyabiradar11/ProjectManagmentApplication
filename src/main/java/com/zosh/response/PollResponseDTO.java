package com.zosh.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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
}