package com.pluribus.iwms.faq.controller;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pluribus.iwms.auth.dto.response.MessageResponse;
import com.pluribus.iwms.auth.security.JwtAuthFilter;
import com.pluribus.iwms.auth.security.JwtTokenProvider;
import com.pluribus.iwms.auth.security.UserDetailsServiceImpl;
import com.pluribus.iwms.common.config.SecurityConfig;
import com.pluribus.iwms.faq.dto.response.FaqResponse;
import com.pluribus.iwms.faq.exception.FaqNotFoundException;
import com.pluribus.iwms.faq.service.FaqService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FaqController.class)
@Import(SecurityConfig.class)
@DisplayName("FaqController Security & Validation Tests")
class FaqControllerSecurityTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockitoBean private FaqService faqService;
    @MockitoBean private UserDetailsServiceImpl userDetailsService;
    @MockitoBean private JwtTokenProvider jwtTokenProvider;
    @MockitoBean private JwtAuthFilter jwtAuthFilter;

    private static final Instant NOW = Instant.now();

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private FaqResponse activeFaqResponse() {
        return FaqResponse.builder()
                .id(1L)
                .question("What is IWMS?")
                .answer("Internship management system.")
                .questionTr("IWMS nedir?")
                .answerTr("Staj yönetim sistemi.")
                .category("General")
                .isActive(true)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();
    }

    private FaqResponse inactiveFaqResponse() {
        return FaqResponse.builder()
                .id(2L)
                .question("Old FAQ?")
                .answer("Old answer.")
                .category("General")
                .isActive(false)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();
    }

    private String validBody() {
        return """
                {"question": "What is IWMS?", "answer": "Internship management system.", "category": "General", "isActive": true}
                """;
    }

    @BeforeEach
    void setUp() throws Exception {
        doAnswer(inv -> {
            HttpServletRequest req = inv.getArgument(0);
            HttpServletResponse res = inv.getArgument(1);
            FilterChain chain = inv.getArgument(2);
            chain.doFilter(req, res);
            return null;
        }).when(jwtAuthFilter).doFilter(any(), any(), any());

        when(faqService.getActiveFaqs()).thenReturn(List.of(activeFaqResponse()));
        when(faqService.getAllFaqsForAdmin()).thenReturn(List.of(activeFaqResponse(), inactiveFaqResponse()));
        when(faqService.getAvailableCategories()).thenReturn(List.of("General", "Application", "Documents", "Technical", "Company", "Evaluation"));
        when(faqService.createFaq(any())).thenReturn(activeFaqResponse());
        when(faqService.updateFaq(anyLong(), any())).thenReturn(activeFaqResponse());
        when(faqService.deleteFaq(anyLong())).thenReturn(new MessageResponse("FAQ deactivated successfully"));
        when(faqService.hardDeleteFaq(anyLong())).thenReturn(new MessageResponse("FAQ deleted permanently"));
    }

    // =======================================================================
    // GET /api/faqs — tüm kimlik doğrulanmış kullanıcılar
    // =======================================================================

    @Test
    @DisplayName("GET /api/faqs - STUDENT erişebilir, 200 + aktif listesi")
    @WithMockUser(roles = "STUDENT")
    void getActiveFaqs_asStudent_returns200() throws Exception {
        mockMvc.perform(get("/api/faqs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].question").value("What is IWMS?"))
                .andExpect(jsonPath("$[0].answer").value("Internship management system."))
                .andExpect(jsonPath("$[0].questionTr").value("IWMS nedir?"))
                .andExpect(jsonPath("$[0].answerTr").value("Staj yönetim sistemi."))
                .andExpect(jsonPath("$[0].isActive").value(true))
                .andExpect(jsonPath("$[0].createdAt").exists())
                .andExpect(jsonPath("$[0].updatedAt").exists());
    }

    @Test
    @DisplayName("GET /api/faqs - ADMIN erişebilir, 200")
    @WithMockUser(roles = "ADMIN")
    void getActiveFaqs_asAdmin_returns200() throws Exception {
        mockMvc.perform(get("/api/faqs"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/faqs - COORDINATOR erişebilir, 200")
    @WithMockUser(roles = "COORDINATOR")
    void getActiveFaqs_asCoordinator_returns200() throws Exception {
        mockMvc.perform(get("/api/faqs"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/faqs - SUPERVISOR erişebilir, 200")
    @WithMockUser(roles = "SUPERVISOR")
    void getActiveFaqs_asSupervisor_returns200() throws Exception {
        mockMvc.perform(get("/api/faqs"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/faqs - kimlik doğrulama yoksa 403")
    void getActiveFaqs_unauthenticated_returns403() throws Exception {
        mockMvc.perform(get("/api/faqs"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(faqService);
    }

    // =======================================================================
    // GET /api/faqs/categories — tüm kimlik doğrulanmış kullanıcılar
    // =======================================================================

    @Test
    @DisplayName("GET /api/faqs/categories - STUDENT erişebilir, 200 + kategori listesi")
    @WithMockUser(roles = "STUDENT")
    void getCategories_asStudent_returns200() throws Exception {
        mockMvc.perform(get("/api/faqs/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(6))
                .andExpect(jsonPath("$[0]").value("General"));
    }

    @Test
    @DisplayName("GET /api/faqs/categories - ADMIN erişebilir, 200")
    @WithMockUser(roles = "ADMIN")
    void getCategories_asAdmin_returns200() throws Exception {
        mockMvc.perform(get("/api/faqs/categories"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/faqs/categories - kimlik doğrulama yoksa 403")
    void getCategories_unauthenticated_returns403() throws Exception {
        mockMvc.perform(get("/api/faqs/categories"))
                .andExpect(status().isForbidden());
    }

    // =======================================================================
    // GET /api/faqs/admin — sadece ADMIN
    // =======================================================================

    @Test
    @DisplayName("GET /api/faqs/admin - ADMIN erişebilir, 200 + tüm FAQ'lar (active+inactive)")
    @WithMockUser(roles = "ADMIN")
    void getAllFaqsForAdmin_asAdmin_returns200WithAllFaqs() throws Exception {
        mockMvc.perform(get("/api/faqs/admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].isActive").value(true))
                .andExpect(jsonPath("$[1].isActive").value(false));
    }

    @Test
    @DisplayName("GET /api/faqs/admin - STUDENT erişemez, 403")
    @WithMockUser(roles = "STUDENT")
    void getAllFaqsForAdmin_asStudent_returns403() throws Exception {
        mockMvc.perform(get("/api/faqs/admin"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/faqs/admin - COORDINATOR erişemez, 403")
    @WithMockUser(roles = "COORDINATOR")
    void getAllFaqsForAdmin_asCoordinator_returns403() throws Exception {
        mockMvc.perform(get("/api/faqs/admin"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/faqs/admin - SUPERVISOR erişemez, 403")
    @WithMockUser(roles = "SUPERVISOR")
    void getAllFaqsForAdmin_asSupervisor_returns403() throws Exception {
        mockMvc.perform(get("/api/faqs/admin"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/faqs/admin - kimlik doğrulama yoksa 403")
    void getAllFaqsForAdmin_unauthenticated_returns403() throws Exception {
        mockMvc.perform(get("/api/faqs/admin"))
                .andExpect(status().isForbidden());
    }

    // =======================================================================
    // POST /api/faqs — sadece ADMIN
    // =======================================================================

    @Test
    @DisplayName("POST /api/faqs - ADMIN oluşturabilir, 201")
    @WithMockUser(roles = "ADMIN")
    void createFaq_asAdmin_returns201() throws Exception {
        mockMvc.perform(post("/api/faqs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.question").value("What is IWMS?"))
                .andExpect(jsonPath("$.isActive").value(true));
    }

    @Test
    @DisplayName("POST /api/faqs - STUDENT erişemez, 403")
    @WithMockUser(roles = "STUDENT")
    void createFaq_asStudent_returns403() throws Exception {
        mockMvc.perform(post("/api/faqs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /api/faqs - COORDINATOR erişemez, 403")
    @WithMockUser(roles = "COORDINATOR")
    void createFaq_asCoordinator_returns403() throws Exception {
        mockMvc.perform(post("/api/faqs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /api/faqs - SUPERVISOR erişemez, 403")
    @WithMockUser(roles = "SUPERVISOR")
    void createFaq_asSupervisor_returns403() throws Exception {
        mockMvc.perform(post("/api/faqs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /api/faqs - kimlik doğrulama yoksa 403")
    void createFaq_unauthenticated_returns403() throws Exception {
        mockMvc.perform(post("/api/faqs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody()))
                .andExpect(status().isForbidden());
    }

    // -----------------------------------------------------------------------
    // POST validation
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("POST /api/faqs - question boş ise 400")
    @WithMockUser(roles = "ADMIN")
    void createFaq_blankQuestion_returns400() throws Exception {
        String body = """
                {"question": "   ", "answer": "Some answer.", "category": "General"}
                """;
        mockMvc.perform(post("/api/faqs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.question").exists());
    }

    @Test
    @DisplayName("POST /api/faqs - answer boş ise 400")
    @WithMockUser(roles = "ADMIN")
    void createFaq_blankAnswer_returns400() throws Exception {
        String body = """
                {"question": "Valid question?", "answer": "", "category": "General"}
                """;
        mockMvc.perform(post("/api/faqs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.answer").exists());
    }

    @Test
    @DisplayName("POST /api/faqs - question alanı eksik ise 400")
    @WithMockUser(roles = "ADMIN")
    void createFaq_missingQuestion_returns400() throws Exception {
        String body = """
                {"answer": "Answer only", "category": "General"}
                """;
        mockMvc.perform(post("/api/faqs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.question").exists());
    }

    @Test
    @DisplayName("POST /api/faqs - answer alanı eksik ise 400")
    @WithMockUser(roles = "ADMIN")
    void createFaq_missingAnswer_returns400() throws Exception {
        String body = """
                {"question": "Question only?", "category": "General"}
                """;
        mockMvc.perform(post("/api/faqs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.answer").exists());
    }

    @Test
    @DisplayName("POST /api/faqs - category alanı eksik ise 400")
    @WithMockUser(roles = "ADMIN")
    void createFaq_missingCategory_returns400() throws Exception {
        String body = """
                {"question": "Valid Q?", "answer": "Valid A"}
                """;
        mockMvc.perform(post("/api/faqs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.category").exists());
    }

    @Test
    @DisplayName("POST /api/faqs - question 500 karakteri aşarsa 400")
    @WithMockUser(roles = "ADMIN")
    void createFaq_questionExceeds500Chars_returns400() throws Exception {
        String longQuestion = "Q".repeat(501);
        String body = String.format("{\"question\": \"%s\", \"answer\": \"Some answer.\", \"category\": \"General\"}", longQuestion);
        mockMvc.perform(post("/api/faqs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.question").exists());
    }

    @Test
    @DisplayName("POST /api/faqs - questionTr 500 karakteri aşarsa 400")
    @WithMockUser(roles = "ADMIN")
    void createFaq_questionTrExceeds500Chars_returns400() throws Exception {
        String longTr = "T".repeat(501);
        String body = String.format(
                "{\"question\": \"Q\", \"answer\": \"A\", \"category\": \"General\", \"questionTr\": \"%s\"}",
                longTr
        );
        mockMvc.perform(post("/api/faqs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.questionTr").exists());
    }

    @Test
    @DisplayName("POST /api/faqs - question tam 500 karakter ise 201 (sınır dahil)")
    @WithMockUser(roles = "ADMIN")
    void createFaq_questionExactly500Chars_returns201() throws Exception {
        String exact500 = "Q".repeat(500);
        String body = String.format("{\"question\": \"%s\", \"answer\": \"Some answer.\", \"category\": \"General\"}", exact500);
        mockMvc.perform(post("/api/faqs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());
    }

    // =======================================================================
    // PUT /api/faqs/{id} — sadece ADMIN
    // =======================================================================

    @Test
    @DisplayName("PUT /api/faqs/{id} - ADMIN güncelleyebilir, 200")
    @WithMockUser(roles = "ADMIN")
    void updateFaq_asAdmin_returns200() throws Exception {
        mockMvc.perform(put("/api/faqs/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @DisplayName("PUT /api/faqs/{id} - STUDENT güncelleyemez, 403")
    @WithMockUser(roles = "STUDENT")
    void updateFaq_asStudent_returns403() throws Exception {
        mockMvc.perform(put("/api/faqs/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("PUT /api/faqs/{id} - COORDINATOR güncelleyemez, 403")
    @WithMockUser(roles = "COORDINATOR")
    void updateFaq_asCoordinator_returns403() throws Exception {
        mockMvc.perform(put("/api/faqs/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("PUT /api/faqs/{id} - kimlik doğrulama yoksa 403")
    void updateFaq_unauthenticated_returns403() throws Exception {
        mockMvc.perform(put("/api/faqs/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("PUT /api/faqs/{id} - ADMIN blank question ile 400")
    @WithMockUser(roles = "ADMIN")
    void updateFaq_blankQuestion_returns400() throws Exception {
        String body = """
                {"question": "", "answer": "Valid"}
                """;
        mockMvc.perform(put("/api/faqs/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.question").exists());
    }

    @Test
    @DisplayName("PUT /api/faqs/{id} - ADMIN blank answer ile 400")
    @WithMockUser(roles = "ADMIN")
    void updateFaq_blankAnswer_returns400() throws Exception {
        String body = """
                {"question": "Valid?", "answer": "   "}
                """;
        mockMvc.perform(put("/api/faqs/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.answer").exists());
    }

    @Test
    @DisplayName("PUT /api/faqs/{id} - ADMIN çok uzun question ile 400")
    @WithMockUser(roles = "ADMIN")
    void updateFaq_questionExceeds500Chars_returns400() throws Exception {
        String longQuestion = "Q".repeat(501);
        String body = String.format("{\"question\": \"%s\", \"answer\": \"A\"}", longQuestion);
        mockMvc.perform(put("/api/faqs/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.question").exists());
    }

    @Test
    @DisplayName("PUT /api/faqs/{id} - olmayan id ise 404")
    @WithMockUser(roles = "ADMIN")
    void updateFaq_notFound_returns404() throws Exception {
        when(faqService.updateFaq(anyLong(), any())).thenThrow(new FaqNotFoundException(99L));

        mockMvc.perform(put("/api/faqs/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("FAQ not found: 99"));
    }

    // =======================================================================
    // DELETE /api/faqs/{id} (soft delete) — sadece ADMIN
    // =======================================================================

    @Test
    @DisplayName("DELETE /api/faqs/{id} - ADMIN silebilir (soft), 200")
    @WithMockUser(roles = "ADMIN")
    void deleteFaq_asAdmin_returns200() throws Exception {
        mockMvc.perform(delete("/api/faqs/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("FAQ deactivated successfully"));

        verify(faqService).deleteFaq(1L);
    }

    @Test
    @DisplayName("DELETE /api/faqs/{id} - STUDENT silemez, 403")
    @WithMockUser(roles = "STUDENT")
    void deleteFaq_asStudent_returns403() throws Exception {
        mockMvc.perform(delete("/api/faqs/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("DELETE /api/faqs/{id} - COORDINATOR silemez, 403")
    @WithMockUser(roles = "COORDINATOR")
    void deleteFaq_asCoordinator_returns403() throws Exception {
        mockMvc.perform(delete("/api/faqs/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("DELETE /api/faqs/{id} - kimlik doğrulama yoksa 403")
    void deleteFaq_unauthenticated_returns403() throws Exception {
        mockMvc.perform(delete("/api/faqs/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("DELETE /api/faqs/{id} - olmayan id ise 404")
    @WithMockUser(roles = "ADMIN")
    void deleteFaq_notFound_returns404() throws Exception {
        when(faqService.deleteFaq(99L)).thenThrow(new FaqNotFoundException(99L));

        mockMvc.perform(delete("/api/faqs/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("FAQ not found: 99"));
    }

    // =======================================================================
    // DELETE /api/faqs/{id}/hard — sadece ADMIN
    // =======================================================================

    @Test
    @DisplayName("DELETE /api/faqs/{id}/hard - ADMIN kalıcı silebilir, 200")
    @WithMockUser(roles = "ADMIN")
    void hardDeleteFaq_asAdmin_returns200() throws Exception {
        mockMvc.perform(delete("/api/faqs/1/hard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("FAQ deleted permanently"));

        verify(faqService).hardDeleteFaq(1L);
    }

    @Test
    @DisplayName("DELETE /api/faqs/{id}/hard - STUDENT silemez, 403")
    @WithMockUser(roles = "STUDENT")
    void hardDeleteFaq_asStudent_returns403() throws Exception {
        mockMvc.perform(delete("/api/faqs/1/hard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("DELETE /api/faqs/{id}/hard - COORDINATOR silemez, 403")
    @WithMockUser(roles = "COORDINATOR")
    void hardDeleteFaq_asCoordinator_returns403() throws Exception {
        mockMvc.perform(delete("/api/faqs/1/hard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("DELETE /api/faqs/{id}/hard - kimlik doğrulama yoksa 403")
    void hardDeleteFaq_unauthenticated_returns403() throws Exception {
        mockMvc.perform(delete("/api/faqs/1/hard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("DELETE /api/faqs/{id}/hard - olmayan id ise 404")
    @WithMockUser(roles = "ADMIN")
    void hardDeleteFaq_notFound_returns404() throws Exception {
        when(faqService.hardDeleteFaq(99L)).thenThrow(new FaqNotFoundException(99L));

        mockMvc.perform(delete("/api/faqs/99/hard"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("FAQ not found: 99"));
    }
}
