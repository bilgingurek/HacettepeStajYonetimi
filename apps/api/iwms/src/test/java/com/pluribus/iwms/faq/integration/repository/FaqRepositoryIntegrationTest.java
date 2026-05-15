package com.pluribus.iwms.faq.integration.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.pluribus.iwms.faq.domain.Faq;
import com.pluribus.iwms.faq.repository.FaqRepository;

import jakarta.persistence.EntityManager;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("FaqRepository Integration Tests")
class FaqRepositoryIntegrationTest {

    @Autowired private FaqRepository faqRepository;
    @Autowired private EntityManager entityManager;

    @BeforeEach
    void setUp() {
        faqRepository.deleteAll();
        faqRepository.flush();
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private Faq save(String question, String answer, boolean active) {
        Faq saved = faqRepository.save(Faq.builder()
                .question(question)
                .answer(answer)
                .active(active)
                .build());
        faqRepository.flush();
        return saved;
    }

    // =======================================================================
    // findAllByActiveTrueOrderByCreatedAtDesc — sadece aktif FAQ'ları döner
    // =======================================================================

    @Test
    @DisplayName("findAllByActiveTrueOrderByCreatedAtDesc: sadece aktif FAQ'ları döner")
    void findAllActive_returnsOnlyActiveFaqs() {
        save("Active Q1", "Active A1", true);
        save("Active Q2", "Active A2", true);
        save("Inactive Q", "Inactive A", false);

        List<Faq> result = faqRepository.findAllByActiveTrueOrderByCreatedAtDesc();

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(Faq::isActive);
        assertThat(result).extracting(Faq::getQuestion)
                .containsExactlyInAnyOrder("Active Q1", "Active Q2");
    }

    @Test
    @DisplayName("findAllByActiveTrueOrderByCreatedAtDesc: boş repo için boş liste döner")
    void findAllActive_emptyRepository_returnsEmptyList() {
        assertThat(faqRepository.findAllByActiveTrueOrderByCreatedAtDesc()).isEmpty();
    }

    @Test
    @DisplayName("findAllByActiveTrueOrderByCreatedAtDesc: tümü inactive ise boş liste döner")
    void findAllActive_allInactive_returnsEmptyList() {
        save("Q1", "A1", false);
        save("Q2", "A2", false);

        assertThat(faqRepository.findAllByActiveTrueOrderByCreatedAtDesc()).isEmpty();
    }

    @Test
    @DisplayName("findAllByActiveTrueOrderByCreatedAtDesc: createdAt DESC sırasıyla döner")
    void findAllActive_orderedByCreatedAtDesc() throws InterruptedException {
        Faq first = save("First Q", "A", true);
        Thread.sleep(5);
        Faq second = save("Second Q", "A", true);
        Thread.sleep(5);
        Faq third = save("Third Q", "A", true);

        List<Faq> result = faqRepository.findAllByActiveTrueOrderByCreatedAtDesc();

        assertThat(result).extracting(Faq::getId)
                .containsExactly(third.getId(), second.getId(), first.getId());
    }

    // =======================================================================
    // findAllByOrderByCreatedAtDesc — tüm FAQ'ları döner
    // =======================================================================

    @Test
    @DisplayName("findAllByOrderByCreatedAtDesc: active ve inactive FAQ'ları birlikte döner")
    void findAll_returnsAllFaqs() {
        save("Q1", "A1", true);
        save("Q2", "A2", false);
        save("Q3", "A3", true);

        List<Faq> result = faqRepository.findAllByOrderByCreatedAtDesc();

        assertThat(result).hasSize(3);
        assertThat(result).extracting(Faq::isActive)
                .containsExactlyInAnyOrder(true, true, false);
    }

    @Test
    @DisplayName("findAllByOrderByCreatedAtDesc: boş repo için boş liste döner")
    void findAll_emptyRepository_returnsEmptyList() {
        assertThat(faqRepository.findAllByOrderByCreatedAtDesc()).isEmpty();
    }

    @Test
    @DisplayName("findAllByOrderByCreatedAtDesc: createdAt DESC sırasıyla döner (mixed active)")
    void findAll_orderedByCreatedAtDesc() throws InterruptedException {
        Faq first = save("First Q", "A", true);
        Thread.sleep(5);
        Faq second = save("Second Q", "A", false);
        Thread.sleep(5);
        Faq third = save("Third Q", "A", true);

        List<Faq> result = faqRepository.findAllByOrderByCreatedAtDesc();

        assertThat(result).extracting(Faq::getId)
                .containsExactly(third.getId(), second.getId(), first.getId());
    }

    // =======================================================================
    // save — @PrePersist / @PreUpdate lifecycle hooks
    // =======================================================================

    @Test
    @DisplayName("save: yeni FAQ kaydederken createdAt ve updatedAt otomatik atanır ve eşittir")
    void save_persistsWithCreatedAtAndUpdatedAtEqual() {
        Faq saved = save("Q", "A", true);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
        assertThat(saved.getCreatedAt()).isEqualTo(saved.getUpdatedAt());
    }

    @Test
    @DisplayName("save: mevcut FAQ güncellenirken updatedAt değişir, createdAt değişmez")
    void save_onUpdate_updatedAtChangesAndCreatedAtRemains() throws InterruptedException {
        Faq saved = save("Q", "A", true);
        Instant originalCreatedAt = saved.getCreatedAt();
        Instant originalUpdatedAt = saved.getUpdatedAt();

        entityManager.clear();
        Thread.sleep(10);

        Faq fetched = faqRepository.findById(saved.getId()).orElseThrow();
        fetched.setAnswer("Updated answer");
        Faq updated = faqRepository.saveAndFlush(fetched);

        assertThat(updated.getCreatedAt().truncatedTo(java.time.temporal.ChronoUnit.MILLIS))
                .isEqualTo(originalCreatedAt.truncatedTo(java.time.temporal.ChronoUnit.MILLIS));
        assertThat(updated.getUpdatedAt()).isAfter(originalUpdatedAt);
    }

    @Test
    @DisplayName("save: Türkçe alanlar kalıcı şekilde persist edilir")
    void save_withTurkishFields_persistsCorrectly() {
        Faq faq = faqRepository.save(Faq.builder()
                .question("What is IWMS?")
                .answer("Internship management system.")
                .questionTr("IWMS nedir?")
                .answerTr("Staj yönetim sistemi.")
                .active(true)
                .build());
        faqRepository.flush();
        entityManager.clear();

        Optional<Faq> found = faqRepository.findById(faq.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getQuestionTr()).isEqualTo("IWMS nedir?");
        assertThat(found.get().getAnswerTr()).isEqualTo("Staj yönetim sistemi.");
    }

    @Test
    @DisplayName("save: Türkçe alanlar null olarak persist edilebilir")
    void save_withNullTurkishFields_persistsAsNull() {
        Faq saved = faqRepository.save(Faq.builder()
                .question("EN only")
                .answer("EN only")
                .questionTr(null)
                .answerTr(null)
                .active(true)
                .build());
        faqRepository.flush();
        entityManager.clear();

        Faq found = faqRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getQuestionTr()).isNull();
        assertThat(found.getAnswerTr()).isNull();
    }

    @Test
    @DisplayName("save: isActive default TRUE olmalı")
    void save_defaultActiveIsTrue() {
        Faq saved = faqRepository.save(Faq.builder()
                .question("Q")
                .answer("A")
                .build());
        faqRepository.flush();

        assertThat(saved.isActive()).isTrue();
    }

    @Test
    @DisplayName("save: category default 'General' olmalı")
    void save_defaultCategoryIsGeneral() {
        Faq saved = faqRepository.save(Faq.builder()
                .question("Q")
                .answer("A")
                .build());
        faqRepository.flush();

        assertThat(saved.getCategory()).isEqualTo("General");
    }

    @Test
    @DisplayName("save: belirtilen category kalıcı şekilde persist edilir")
    void save_withCustomCategory_persistsCorrectly() {
        Faq faq = faqRepository.save(Faq.builder()
                .question("Tech question?")
                .answer("Tech answer.")
                .category("Technical")
                .active(true)
                .build());
        faqRepository.flush();
        entityManager.clear();

        Faq found = faqRepository.findById(faq.getId()).orElseThrow();
        assertThat(found.getCategory()).isEqualTo("Technical");
    }

    @Test
    @DisplayName("save: category güncellenebilir")
    void save_categoryCanBeUpdated() {
        Faq saved = save("Q", "A", true);
        saved.setCategory("Documents");
        faqRepository.saveAndFlush(saved);
        entityManager.clear();

        Faq updated = faqRepository.findById(saved.getId()).orElseThrow();
        assertThat(updated.getCategory()).isEqualTo("Documents");
    }

    // =======================================================================
    // findById
    // =======================================================================

    @Test
    @DisplayName("findById: mevcut id için FAQ döner")
    void findById_existingFaq_returnsFaq() {
        Faq saved = save("Q", "A", true);

        Optional<Faq> result = faqRepository.findById(saved.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getQuestion()).isEqualTo("Q");
        assertThat(result.get().isActive()).isTrue();
    }

    @Test
    @DisplayName("findById: olmayan id için Optional.empty döner")
    void findById_nonExistentId_returnsEmpty() {
        assertThat(faqRepository.findById(999L)).isEmpty();
    }

    // =======================================================================
    // delete
    // =======================================================================

    @Test
    @DisplayName("delete: entity'yi DB'den tamamen kaldırır")
    void delete_removesEntityFromRepository() {
        Faq saved = save("Q", "A", true);

        faqRepository.delete(saved);
        faqRepository.flush();

        assertThat(faqRepository.findById(saved.getId())).isEmpty();
        assertThat(faqRepository.findAll()).isEmpty();
    }

    @Test
    @DisplayName("delete: diğer FAQ'ları etkilemez")
    void delete_doesNotAffectOtherFaqs() {
        Faq toDelete = save("To Delete", "A", true);
        Faq toKeep1 = save("To Keep 1", "A", true);
        Faq toKeep2 = save("To Keep 2", "A", false);

        faqRepository.delete(toDelete);
        faqRepository.flush();

        List<Faq> remaining = faqRepository.findAll();
        assertThat(remaining).hasSize(2);
        assertThat(remaining).extracting(Faq::getId)
                .containsExactlyInAnyOrder(toKeep1.getId(), toKeep2.getId());
    }

    // =======================================================================
    // Soft delete semantic — setActive(false) + save
    // =======================================================================

    @Test
    @DisplayName("soft delete: setActive(false) + save ile FAQ hala tabloda fakat aktif listesine dönmez")
    void softDelete_keepsRowButExcludesFromActiveQuery() {
        Faq faq = save("Q", "A", true);
        faq.setActive(false);
        faqRepository.saveAndFlush(faq);

        assertThat(faqRepository.findAllByActiveTrueOrderByCreatedAtDesc()).isEmpty();
        assertThat(faqRepository.findAllByOrderByCreatedAtDesc()).hasSize(1);
        assertThat(faqRepository.findAllByOrderByCreatedAtDesc().get(0).isActive()).isFalse();
    }

    @Test
    @DisplayName("soft delete: reaktive edilebilir (active=true olarak geri alınabilir)")
    void softDelete_canBeReactivated() {
        Faq faq = save("Q", "A", true);
        faq.setActive(false);
        faqRepository.saveAndFlush(faq);

        faq.setActive(true);
        faqRepository.saveAndFlush(faq);

        assertThat(faqRepository.findAllByActiveTrueOrderByCreatedAtDesc()).hasSize(1);
    }

    // =======================================================================
    // count
    // =======================================================================

    @Test
    @DisplayName("count: boş repo 0 döner")
    void count_emptyRepository_returnsZero() {
        assertThat(faqRepository.count()).isZero();
    }

    @Test
    @DisplayName("count: tüm FAQ'ları sayar (active + inactive)")
    void count_returnsAllFaqCount() {
        save("Q1", "A1", true);
        save("Q2", "A2", false);
        save("Q3", "A3", true);

        assertThat(faqRepository.count()).isEqualTo(3);
    }
}
