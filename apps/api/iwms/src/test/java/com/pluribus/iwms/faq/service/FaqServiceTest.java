package com.pluribus.iwms.faq.service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pluribus.iwms.auth.dto.response.MessageResponse;
import com.pluribus.iwms.faq.domain.Faq;
import com.pluribus.iwms.faq.dto.request.FaqUpsertRequest;
import com.pluribus.iwms.faq.dto.response.FaqResponse;
import com.pluribus.iwms.faq.exception.FaqNotFoundException;
import com.pluribus.iwms.faq.repository.FaqRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
@DisplayName("FaqService Unit Tests")
class FaqServiceTest {

    @Mock private FaqRepository faqRepository;
    @InjectMocks private FaqService faqService;

    private static final Instant NOW = Instant.now();

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private Faq faqEntity(Long id, String question, String answer, boolean active) {
        Faq faq = Faq.builder()
                .question(question)
                .answer(answer)
                .active(active)
                .build();
        faq.setId(id);
        faq.setCreatedAt(NOW);
        faq.setUpdatedAt(NOW);
        return faq;
    }

    private FaqUpsertRequest mockRequest(String question, String answer,
                                         String questionTr, String answerTr,
                                         Boolean isActive) {
        return mockRequest(question, answer, questionTr, answerTr, isActive, "General");
    }

    private FaqUpsertRequest mockRequest(String question, String answer,
                                         String questionTr, String answerTr,
                                         Boolean isActive, String category) {
        FaqUpsertRequest req = mock(FaqUpsertRequest.class);
        lenient().when(req.getQuestion()).thenReturn(question);
        lenient().when(req.getAnswer()).thenReturn(answer);
        lenient().when(req.getQuestionTr()).thenReturn(questionTr);
        lenient().when(req.getAnswerTr()).thenReturn(answerTr);
        lenient().when(req.getIsActive()).thenReturn(isActive);
        lenient().when(req.getCategory()).thenReturn(category);
        return req;
    }

    // -----------------------------------------------------------------------
    // getAvailableCategories
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("getAvailableCategories()")
    class GetAvailableCategories {

        @Test
        @DisplayName("FaqCategory enum'undaki tüm değerleri döner")
        void returnsAllCategoryValues() {
            List<String> result = faqService.getAvailableCategories();

            assertThat(result).hasSize(6);
            assertThat(result).containsExactly(
                    "General", "Application", "Documents", "Technical", "Company", "Evaluation");
        }

        @Test
        @DisplayName("repository ile etkileşim yapmaz")
        void doesNotInteractWithRepository() {
            faqService.getAvailableCategories();

            verifyNoInteractions(faqRepository);
        }
    }

    // -----------------------------------------------------------------------
    // getActiveFaqs
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("getActiveFaqs()")
    class GetActiveFaqs {

        @Test
        @DisplayName("aktif FAQ listesini döner ve tümü active=true olmalı")
        void returnsOnlyActiveFaqs() {
            Faq a1 = faqEntity(1L, "Q1", "A1", true);
            Faq a2 = faqEntity(2L, "Q2", "A2", true);

            when(faqRepository.findAllByActiveTrueOrderByCreatedAtDesc())
                    .thenReturn(List.of(a1, a2));

            List<FaqResponse> result = faqService.getActiveFaqs();

            assertThat(result).hasSize(2);
            assertThat(result).allMatch(FaqResponse::isActive);
            assertThat(result).extracting(FaqResponse::getId).containsExactly(1L, 2L);
        }

        @Test
        @DisplayName("boş repo için boş liste döner")
        void emptyRepository_returnsEmptyList() {
            when(faqRepository.findAllByActiveTrueOrderByCreatedAtDesc()).thenReturn(List.of());

            assertThat(faqService.getActiveFaqs()).isEmpty();
        }

        @Test
        @DisplayName("inactive endpoint metodunu çağırmaz")
        void doesNotCallAdminRepositoryMethod() {
            when(faqRepository.findAllByActiveTrueOrderByCreatedAtDesc()).thenReturn(List.of());

            faqService.getActiveFaqs();

            verify(faqRepository, never()).findAllByOrderByCreatedAtDesc();
        }
    }

    // -----------------------------------------------------------------------
    // getAllFaqsForAdmin
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("getAllFaqsForAdmin()")
    class GetAllFaqsForAdmin {

        @Test
        @DisplayName("active + inactive FAQ'ları birlikte döner")
        void returnsActiveAndInactiveFaqs() {
            Faq active = faqEntity(1L, "Q1", "A1", true);
            Faq inactive = faqEntity(2L, "Q2", "A2", false);

            when(faqRepository.findAllByOrderByCreatedAtDesc())
                    .thenReturn(List.of(active, inactive));

            List<FaqResponse> result = faqService.getAllFaqsForAdmin();

            assertThat(result).hasSize(2);
            assertThat(result).extracting(FaqResponse::isActive).containsExactly(true, false);
        }

        @Test
        @DisplayName("boş repo için boş liste döner")
        void emptyRepository_returnsEmptyList() {
            when(faqRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of());

            assertThat(faqService.getAllFaqsForAdmin()).isEmpty();
        }

        @Test
        @DisplayName("active endpoint metodunu çağırmaz")
        void doesNotCallActiveOnlyRepositoryMethod() {
            when(faqRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of());

            faqService.getAllFaqsForAdmin();

            verify(faqRepository, never()).findAllByActiveTrueOrderByCreatedAtDesc();
        }
    }

    // -----------------------------------------------------------------------
    // createFaq
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("createFaq(request)")
    class CreateFaq {

        @Test
        @DisplayName("happy path: save çağırır ve response döner")
        void savesAndReturnsResponse() {
            var req = mockRequest("What is IWMS?", "Internship management system.", null, null, null);
            Faq saved = faqEntity(1L, "What is IWMS?", "Internship management system.", true);

            when(faqRepository.save(any(Faq.class))).thenReturn(saved);

            FaqResponse result = faqService.createFaq(req);

            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getQuestion()).isEqualTo("What is IWMS?");
            assertThat(result.isActive()).isTrue();
            verify(faqRepository).save(any(Faq.class));
        }

        @Test
        @DisplayName("kategori belirtilirse o kategori ile kaydeder")
        void withCategory_savesWithGivenCategory() {
            var req = mockRequest("Q", "A", null, null, true, "Technical");
            when(faqRepository.save(any(Faq.class))).thenAnswer(inv -> inv.getArgument(0));

            faqService.createFaq(req);

            ArgumentCaptor<Faq> captor = ArgumentCaptor.forClass(Faq.class);
            verify(faqRepository).save(captor.capture());
            assertThat(captor.getValue().getCategory()).isEqualTo("Technical");
        }

        @Test
        @DisplayName("kategori null ise varsayılan olarak 'General' kaydedilir")
        void nullCategory_defaultsToGeneral() {
            var req = mockRequest("Q", "A", null, null, true, null);
            when(faqRepository.save(any(Faq.class))).thenAnswer(inv -> inv.getArgument(0));

            faqService.createFaq(req);

            ArgumentCaptor<Faq> captor = ArgumentCaptor.forClass(Faq.class);
            verify(faqRepository).save(captor.capture());
            assertThat(captor.getValue().getCategory()).isEqualTo("General");
        }

        @Test
        @DisplayName("isActive=null ise varsayılan olarak aktif kaydedilir")
        void nullIsActive_defaultsToActive() {
            var req = mockRequest("Q", "A", null, null, null);
            when(faqRepository.save(any(Faq.class))).thenReturn(faqEntity(1L, "Q", "A", true));

            faqService.createFaq(req);

            ArgumentCaptor<Faq> captor = ArgumentCaptor.forClass(Faq.class);
            verify(faqRepository).save(captor.capture());
            assertThat(captor.getValue().isActive()).isTrue();
        }

        @Test
        @DisplayName("isActive=false ise inactive kaydedilir")
        void isActiveFalse_savesAsInactive() {
            var req = mockRequest("Q", "A", null, null, false);
            when(faqRepository.save(any(Faq.class))).thenReturn(faqEntity(1L, "Q", "A", false));

            faqService.createFaq(req);

            ArgumentCaptor<Faq> captor = ArgumentCaptor.forClass(Faq.class);
            verify(faqRepository).save(captor.capture());
            assertThat(captor.getValue().isActive()).isFalse();
        }

        @Test
        @DisplayName("Türkçe alanlar dolu ise her iki dil de persist edilir")
        void withTurkishFields_persistsBothLanguages() {
            var req = mockRequest("What is IWMS?", "Internship management.", "IWMS nedir?", "Staj yönetim sistemi.", true);
            when(faqRepository.save(any(Faq.class))).thenAnswer(inv -> inv.getArgument(0));

            FaqResponse result = faqService.createFaq(req);

            assertThat(result.getQuestion()).isEqualTo("What is IWMS?");
            assertThat(result.getQuestionTr()).isEqualTo("IWMS nedir?");
            assertThat(result.getAnswerTr()).isEqualTo("Staj yönetim sistemi.");
        }

        @Test
        @DisplayName("question/answer başındaki ve sonundaki boşluklar trim edilir")
        void trimsQuestionAndAnswerWhitespace() {
            var req = mockRequest("  How to apply?  ", "\t Visit the portal. \n", null, null, true);
            when(faqRepository.save(any(Faq.class))).thenAnswer(inv -> inv.getArgument(0));

            faqService.createFaq(req);

            ArgumentCaptor<Faq> captor = ArgumentCaptor.forClass(Faq.class);
            verify(faqRepository).save(captor.capture());
            assertThat(captor.getValue().getQuestion()).isEqualTo("How to apply?");
            assertThat(captor.getValue().getAnswer()).isEqualTo("Visit the portal.");
        }

        @Test
        @DisplayName("Türkçe alanlar dolu ise onlar da trim edilir")
        void trimsTurkishFieldsWhenPresent() {
            var req = mockRequest("Q", "A", "  Soru?  ", "  Cevap.  ", true);
            when(faqRepository.save(any(Faq.class))).thenAnswer(inv -> inv.getArgument(0));

            faqService.createFaq(req);

            ArgumentCaptor<Faq> captor = ArgumentCaptor.forClass(Faq.class);
            verify(faqRepository).save(captor.capture());
            assertThat(captor.getValue().getQuestionTr()).isEqualTo("Soru?");
            assertThat(captor.getValue().getAnswerTr()).isEqualTo("Cevap.");
        }

        @Test
        @DisplayName("Türkçe alanlar null ise null olarak kaydedilir (trim çağrılmaz)")
        void nullTurkishFields_persistedAsNull() {
            var req = mockRequest("Q", "A", null, null, true);
            when(faqRepository.save(any(Faq.class))).thenAnswer(inv -> inv.getArgument(0));

            faqService.createFaq(req);

            ArgumentCaptor<Faq> captor = ArgumentCaptor.forClass(Faq.class);
            verify(faqRepository).save(captor.capture());
            assertThat(captor.getValue().getQuestionTr()).isNull();
            assertThat(captor.getValue().getAnswerTr()).isNull();
        }
    }

    // -----------------------------------------------------------------------
    // updateFaq
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("updateFaq(id, request)")
    class UpdateFaq {

        @Test
        @DisplayName("tüm alanları günceller ve response döner")
        void updatesAllFieldsAndReturnsResponse() {
            Faq existing = faqEntity(1L, "Old Q", "Old A", true);
            var req = mockRequest("New Q", "New A", "Yeni S", "Yeni C", false, "Technical");

            when(faqRepository.findById(1L)).thenReturn(Optional.of(existing));
            when(faqRepository.save(existing)).thenAnswer(inv -> inv.getArgument(0));

            FaqResponse result = faqService.updateFaq(1L, req);

            assertThat(result.getQuestion()).isEqualTo("New Q");
            assertThat(result.getAnswer()).isEqualTo("New A");
            assertThat(result.getQuestionTr()).isEqualTo("Yeni S");
            assertThat(result.getAnswerTr()).isEqualTo("Yeni C");
            assertThat(result.getCategory()).isEqualTo("Technical");
            assertThat(result.isActive()).isFalse();
        }

        @Test
        @DisplayName("kategori null geldiğinde 'General' olarak günceller")
        void nullCategory_updatesToGeneral() {
            Faq existing = faqEntity(1L, "Q", "A", true);
            existing.setCategory("Technical");
            var req = mockRequest("Q2", "A2", null, null, true, null);

            when(faqRepository.findById(1L)).thenReturn(Optional.of(existing));
            when(faqRepository.save(existing)).thenReturn(existing);

            faqService.updateFaq(1L, req);

            assertThat(existing.getCategory()).isEqualTo("General");
        }

        @Test
        @DisplayName("mevcut entity üzerinde mutation yapar (aynı instance save'lenir)")
        void mutatesExistingEntityInPlace() {
            Faq existing = faqEntity(1L, "Old Q", "Old A", true);
            var req = mockRequest("New Q", "New A", null, null, true);

            when(faqRepository.findById(1L)).thenReturn(Optional.of(existing));
            when(faqRepository.save(existing)).thenReturn(existing);

            faqService.updateFaq(1L, req);

            assertThat(existing.getQuestion()).isEqualTo("New Q");
            assertThat(existing.getAnswer()).isEqualTo("New A");
            verify(faqRepository).save(existing);
        }

        @Test
        @DisplayName("update sırasında boşluklar trim edilir")
        void trimsWhitespaceOnUpdate() {
            Faq existing = faqEntity(1L, "Old", "Old", true);
            var req = mockRequest("  Trimmed Q  ", "  Trimmed A  ", "  Tr Q  ", "  Tr A  ", true);

            when(faqRepository.findById(1L)).thenReturn(Optional.of(existing));
            when(faqRepository.save(existing)).thenReturn(existing);

            faqService.updateFaq(1L, req);

            assertThat(existing.getQuestion()).isEqualTo("Trimmed Q");
            assertThat(existing.getAnswer()).isEqualTo("Trimmed A");
            assertThat(existing.getQuestionTr()).isEqualTo("Tr Q");
            assertThat(existing.getAnswerTr()).isEqualTo("Tr A");
        }

        @Test
        @DisplayName("Türkçe alan null ise mevcut değer null'a set edilir")
        void nullTurkishFields_clearsExistingValues() {
            Faq existing = faqEntity(1L, "Q", "A", true);
            existing.setQuestionTr("Önceden vardı");
            existing.setAnswerTr("Önceden vardı");
            var req = mockRequest("Q2", "A2", null, null, true);

            when(faqRepository.findById(1L)).thenReturn(Optional.of(existing));
            when(faqRepository.save(existing)).thenReturn(existing);

            faqService.updateFaq(1L, req);

            assertThat(existing.getQuestionTr()).isNull();
            assertThat(existing.getAnswerTr()).isNull();
        }

        @Test
        @DisplayName("id bulunamazsa FaqNotFoundException fırlatır ve save çağırmaz")
        void notFound_throwsFaqNotFoundException() {
            when(faqRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> faqService.updateFaq(99L, mockRequest("Q", "A", null, null, true)))
                    .isInstanceOf(FaqNotFoundException.class)
                    .hasMessageContaining("99");

            verify(faqRepository, never()).save(any());
        }

        @Test
        @DisplayName("isActive=null ise varsayılan olarak aktif yapılır")
        void nullIsActive_defaultsToActive() {
            Faq existing = faqEntity(1L, "Q", "A", false);
            var req = mockRequest("Q2", "A2", null, null, null);

            when(faqRepository.findById(1L)).thenReturn(Optional.of(existing));
            when(faqRepository.save(existing)).thenReturn(existing);

            faqService.updateFaq(1L, req);

            assertThat(existing.isActive()).isTrue();
        }
    }

    // -----------------------------------------------------------------------
    // deleteFaq (soft delete)
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("deleteFaq(id) - soft delete")
    class DeleteFaq {

        @Test
        @DisplayName("active=true olan FAQ'yı active=false yapar")
        void setsActiveToFalseAndReturnsMessage() {
            Faq faq = faqEntity(1L, "Q", "A", true);

            when(faqRepository.findById(1L)).thenReturn(Optional.of(faq));
            when(faqRepository.save(faq)).thenReturn(faq);

            MessageResponse result = faqService.deleteFaq(1L);

            assertThat(faq.isActive()).isFalse();
            assertThat(result.getMessage()).isEqualTo("FAQ deactivated successfully");
            verify(faqRepository).save(faq);
        }

        @Test
        @DisplayName("zaten inactive olan FAQ idempotent şekilde save'lenir")
        void alreadyInactive_stillSavesAndReturnsMessage() {
            Faq faq = faqEntity(1L, "Q", "A", false);

            when(faqRepository.findById(1L)).thenReturn(Optional.of(faq));
            when(faqRepository.save(faq)).thenReturn(faq);

            MessageResponse result = faqService.deleteFaq(1L);

            assertThat(faq.isActive()).isFalse();
            assertThat(result.getMessage()).isEqualTo("FAQ deactivated successfully");
            verify(faqRepository).save(faq);
        }

        @Test
        @DisplayName("id bulunamazsa FaqNotFoundException fırlatır ve save çağırmaz")
        void notFound_throwsFaqNotFoundException() {
            when(faqRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> faqService.deleteFaq(99L))
                    .isInstanceOf(FaqNotFoundException.class)
                    .hasMessageContaining("99");

            verify(faqRepository, never()).save(any());
        }

        @Test
        @DisplayName("soft delete hard delete çağırmaz")
        void doesNotCallHardDelete() {
            Faq faq = faqEntity(1L, "Q", "A", true);
            when(faqRepository.findById(1L)).thenReturn(Optional.of(faq));
            when(faqRepository.save(faq)).thenReturn(faq);

            faqService.deleteFaq(1L);

            verify(faqRepository, never()).delete(any());
            verify(faqRepository, never()).deleteById(any());
        }
    }

    // -----------------------------------------------------------------------
    // hardDeleteFaq
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("hardDeleteFaq(id)")
    class HardDeleteFaq {

        @Test
        @DisplayName("entity'yi repository'den kalıcı siler ve mesaj döner")
        void deletesEntityAndReturnsMessage() {
            Faq faq = faqEntity(1L, "Q", "A", true);

            when(faqRepository.findById(1L)).thenReturn(Optional.of(faq));

            MessageResponse result = faqService.hardDeleteFaq(1L);

            assertThat(result.getMessage()).isEqualTo("FAQ deleted permanently");
            verify(faqRepository).delete(faq);
        }

        @Test
        @DisplayName("id bulunamazsa FaqNotFoundException fırlatır ve delete çağırmaz")
        void notFound_throwsFaqNotFoundException() {
            when(faqRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> faqService.hardDeleteFaq(99L))
                    .isInstanceOf(FaqNotFoundException.class)
                    .hasMessageContaining("99");

            verify(faqRepository, never()).delete(any());
        }

        @Test
        @DisplayName("hard delete save çağırmaz")
        void doesNotCallSave() {
            Faq faq = faqEntity(1L, "Q", "A", true);
            when(faqRepository.findById(1L)).thenReturn(Optional.of(faq));

            faqService.hardDeleteFaq(1L);

            verify(faqRepository, never()).save(any());
        }
    }
}
