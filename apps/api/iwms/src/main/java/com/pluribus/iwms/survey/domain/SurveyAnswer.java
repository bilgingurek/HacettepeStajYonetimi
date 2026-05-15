package com.pluribus.iwms.survey.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "survey_answers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SurveyAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "submission_id", nullable = false)
    private SurveySubmission submission;

    @Column(name = "question_id", nullable = false)
    private Long questionId;

    @Column(name = "rating_value")
    private Integer ratingValue;

    @Column(name = "option_id")
    private Long optionId;

    @Column(name = "text_value")
    private String textValue;
}
