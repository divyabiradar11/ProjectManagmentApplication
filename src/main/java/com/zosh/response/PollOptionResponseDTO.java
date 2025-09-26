package com.zosh.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PollOptionResponseDTO {
    private Long optionId;
    private String optionText;
    private double votePercentage; // 0 - 100 %
}
