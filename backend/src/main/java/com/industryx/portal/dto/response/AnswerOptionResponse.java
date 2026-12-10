package com.industryx.portal.dto.response;

import lombok.Data;

@Data
public class AnswerOptionResponse {
    private Long id;
    private String optionText;
    private Integer optionIndex;
    // Note: isCorrect is NOT exposed to avoid leaking answers
}
