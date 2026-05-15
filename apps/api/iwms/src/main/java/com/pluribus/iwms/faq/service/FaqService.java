package com.pluribus.iwms.faq.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pluribus.iwms.auth.dto.response.MessageResponse;
import com.pluribus.iwms.faq.domain.Faq;
import com.pluribus.iwms.faq.dto.request.FaqUpsertRequest;
import com.pluribus.iwms.faq.dto.response.FaqResponse;
import com.pluribus.iwms.faq.exception.FaqNotFoundException;
import com.pluribus.iwms.faq.domain.FaqCategory;
import com.pluribus.iwms.faq.repository.FaqRepository;
import java.util.Arrays;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FaqService {

    private final FaqRepository faqRepository;

    @Transactional(readOnly = true)
    public List<String> getAvailableCategories() {
        return Arrays.stream(FaqCategory.values())
                .map(FaqCategory::getValue)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FaqResponse> getActiveFaqs() {
        return faqRepository.findAllByActiveTrueOrderByCreatedAtDesc().stream()
                .map(FaqResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FaqResponse> getAllFaqsForAdmin() {
        return faqRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(FaqResponse::fromEntity)
                .toList();
    }

    @Transactional
    public FaqResponse createFaq(FaqUpsertRequest request) {
        Faq faq = Faq.builder()
                .question(request.getQuestion().trim())
                .answer(request.getAnswer().trim())
                .questionTr(request.getQuestionTr() != null ? request.getQuestionTr().trim() : null)
                .answerTr(request.getAnswerTr() != null ? request.getAnswerTr().trim() : null)
                .category(request.getCategory() != null ? request.getCategory() : "General")
                .active(request.getIsActive() == null || request.getIsActive())
                .build();

        return FaqResponse.fromEntity(faqRepository.save(faq));
    }

    @Transactional
    public FaqResponse updateFaq(Long faqId, FaqUpsertRequest request) {
        Faq faq = findFaqById(faqId);
        faq.setQuestion(request.getQuestion().trim());
        faq.setAnswer(request.getAnswer().trim());
        faq.setQuestionTr(request.getQuestionTr() != null ? request.getQuestionTr().trim() : null);
        faq.setAnswerTr(request.getAnswerTr() != null ? request.getAnswerTr().trim() : null);
        faq.setCategory(request.getCategory() != null ? request.getCategory() : "General");
        faq.setActive(request.getIsActive() == null || request.getIsActive());

        return FaqResponse.fromEntity(faqRepository.save(faq));
    }

    @Transactional
    public MessageResponse deleteFaq(Long faqId) {
        Faq faq = findFaqById(faqId);
        faq.setActive(false);
        faqRepository.save(faq);

        return new MessageResponse("FAQ deactivated successfully");
    }

    @Transactional
    public MessageResponse hardDeleteFaq(Long faqId) {
        Faq faq = findFaqById(faqId);
        faqRepository.delete(faq);

        return new MessageResponse("FAQ deleted permanently");
    }

    private Faq findFaqById(Long faqId) {
        return faqRepository.findById(faqId)
                .orElseThrow(() -> new FaqNotFoundException(faqId));
    }
}
