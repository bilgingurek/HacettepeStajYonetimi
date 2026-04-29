package com.pluribus.iwms.faq.dto.response;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.pluribus.iwms.faq.domain.Faq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class FaqResponse {

    private Long id;
    private String question;
    private String answer;
    private String questionTr;
    private String answerTr;
    private String category;

    @JsonProperty("isActive")
    private boolean isActive;

    private Instant createdAt;
    private Instant updatedAt;

    public static FaqResponse fromEntity(Faq faq) {
        return FaqResponse.builder()
                .id(faq.getId())
                .question(faq.getQuestion())
                .answer(faq.getAnswer())
                .questionTr(faq.getQuestionTr())
                .answerTr(faq.getAnswerTr())
                .category(faq.getCategory())
                .isActive(faq.isActive())
                .createdAt(faq.getCreatedAt())
                .updatedAt(faq.getUpdatedAt())
                .build();
    }
}
