package com.industryx.portal.dto.response;

import lombok.Data;
import java.util.List;

@Data
public class QuestionResponse {
    private Long id;
    private String questionText;
    private Integer marks;
    private String difficulty;
    private String topic;
    private List<AnswerOptionResponse> options;
}
