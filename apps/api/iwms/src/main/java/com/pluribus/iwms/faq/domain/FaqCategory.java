package com.pluribus.iwms.faq.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum FaqCategory {
    GENERAL("General"),
    APPLICATION("Application"),
    DOCUMENTS("Documents"),
    TECHNICAL("Technical"),
    COMPANY("Company"),
    EVALUATION("Evaluation");

    private final String value;
}
