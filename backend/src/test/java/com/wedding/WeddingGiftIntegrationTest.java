package com.wedding;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wedding.config.WebSocketConfig;
import com.wedding.gift.dto.response.WeddingGiftWebSocketMessage;
import com.wedding.gift.repository.WeddingGiftRepository;
import com.wedding.gift.service.DisplayStateService;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(WeddingGiftIntegrationTest.TestMessagingConfig.class)
class WeddingGiftIntegrationTest {

    record SentMessage(String destination, Object payload) {
    }

    static class RecordingSimpMessagingTemplate extends SimpMessagingTemplate {
        private final List<SentMessage> sentMessages = Collections.synchronizedList(new ArrayList<>());

        RecordingSimpMessagingTemplate() {
            super((message, timeout) -> true);
        }

        @Override
        public void convertAndSend(String destination, Object payload) throws MessagingException {
            sentMessages.add(new SentMessage(destination, payload));
        }

        public List<SentMessage> getSentMessages() {
            return List.copyOf(sentMessages);
        }

        public void clear() {
            sentMessages.clear();
        }
    }

    @TestConfiguration
    static class TestMessagingConfig {
        @Bean
        @Primary
        RecordingSimpMessagingTemplate recordingSimpMessagingTemplate() {
            return new RecordingSimpMessagingTemplate();
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private WeddingGiftRepository giftRepository;

    @Autowired
    private RecordingSimpMessagingTemplate messagingTemplate;

    @Autowired
    private DisplayStateService displayStateService;

    private String authToken;

    @BeforeEach
    void setUp() throws Exception {
        giftRepository.deleteAll();
        displayStateService.reset();
        messagingTemplate.clear();

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "admin",
                                "password", "testpassword"
                        ))))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode node = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        authToken = "Bearer " + node.get("token").asText();
    }

    @Test
    @DisplayName("Protected endpoints require authentication while /latest is public for Display Screen")
    void authenticationAndDisplayAccess() throws Exception {
        mockMvc.perform(get("/api/wedding-gifts"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/wedding-gifts/dashboard"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/wedding-gifts/latest"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/wedding-gifts/display-mode"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mode").value("LATEST_GUEST"));

        mockMvc.perform(put("/api/wedding-gifts/display-mode")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mode\":\"WELCOME\"}"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/auth/me").header("Authorization", authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"));
    }

    @Test
    @DisplayName("Register USD and KHR gifts, trim whitespace, and broadcast AFTER_COMMIT WebSocket event")
    void registerUsdAndKhrGifts() throws Exception {
        UUID req1 = UUID.randomUUID();
        mockMvc.perform(post("/api/wedding-gifts")
                        .header("Authorization", authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "  Vet   Seyha  ",
                                "currency", "USD",
                                "amount", 100.00,
                                "guestFrom", "  Prey Veng  ",
                                "guestType", "GROOM",
                                "paymentMethod", "CASH",
                                "clientRequestId", req1.toString()
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Vet Seyha"))
                .andExpect(jsonPath("$.guestFrom").value("Prey Veng"))
                .andExpect(jsonPath("$.currency").value("USD"))
                .andExpect(jsonPath("$.amount").value(100.00))
                .andExpect(jsonPath("$.guestType").value("GROOM"))
                .andExpect(jsonPath("$.paymentMethod").value("CASH"));

        assertThat(messagingTemplate.getSentMessages()).hasSize(1);
        SentMessage firstEvent = messagingTemplate.getSentMessages().get(0);
        assertThat(firstEvent.destination()).isEqualTo(WebSocketConfig.LATEST_GIFT_TOPIC);
        WeddingGiftWebSocketMessage wsPayload = (WeddingGiftWebSocketMessage) firstEvent.payload();
        assertThat(wsPayload.event()).isEqualTo(WeddingGiftWebSocketMessage.EVENT_CREATED);
        assertThat(wsPayload.data().name()).isEqualTo("Vet Seyha");

        // Register KHR QR gift
        mockMvc.perform(post("/api/wedding-gifts")
                        .header("Authorization", authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Sokha Chan",
                                "currency", "KHR",
                                "amount", 400000,
                                "guestFrom", "Phnom Penh",
                                "guestType", "BRIDE",
                                "paymentMethod", "QR",
                                "clientRequestId", UUID.randomUUID().toString()
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.currency").value("KHR"))
                .andExpect(jsonPath("$.amount").value(400000.00))
                .andExpect(jsonPath("$.guestType").value("BRIDE"))
                .andExpect(jsonPath("$.paymentMethod").value("QR"));

        // Latest endpoint (unauthenticated for display screen) returns Sokha Chan
        mockMvc.perform(get("/api/wedding-gifts/latest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Sokha Chan"))
                .andExpect(jsonPath("$.currency").value("KHR"));
    }

    @Test
    @DisplayName("Validation rejects empty name, zero/negative amount, and decimal KHR amount")
    void validationRules() throws Exception {
        // Empty name
        mockMvc.perform(post("/api/wedding-gifts")
                        .header("Authorization", authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "   ",
                                "currency", "USD",
                                "amount", 50,
                                "guestFrom", "Kandal",
                                "guestType", "GROOM"
                        ))))
                .andExpect(status().isBadRequest());

        // Zero amount
        mockMvc.perform(post("/api/wedding-gifts")
                        .header("Authorization", authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Guest A",
                                "currency", "USD",
                                "amount", 0,
                                "guestFrom", "Kandal",
                                "guestType", "GROOM"
                        ))))
                .andExpect(status().isBadRequest());

        // Negative amount
        mockMvc.perform(post("/api/wedding-gifts")
                        .header("Authorization", authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Guest B",
                                "currency", "USD",
                                "amount", -25,
                                "guestFrom", "Kandal",
                                "guestType", "GROOM"
                        ))))
                .andExpect(status().isBadRequest());

        // Decimal KHR amount
        mockMvc.perform(post("/api/wedding-gifts")
                        .header("Authorization", authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Guest C",
                                "currency", "KHR",
                                "amount", 50000.50,
                                "guestFrom", "Takeo",
                                "guestType", "BRIDE"
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("KHR amount must be a whole number"));

        assertThat(messagingTemplate.getSentMessages()).isEmpty();
        assertThat(giftRepository.count()).isZero();
    }

    @Test
    @DisplayName("Submitting twice with same clientRequestId prevents duplicate records")
    void duplicateSubmissionPrevention() throws Exception {
        UUID requestId = UUID.randomUUID();
        String payload = objectMapper.writeValueAsString(Map.of(
                "name", "Dara Kim",
                "currency", "USD",
                "amount", 50.00,
                "guestFrom", "Siem Reap",
                "guestType", "GROOM",
                "clientRequestId", requestId.toString()
        ));

        MvcResult first = mockMvc.perform(post("/api/wedding-gifts")
                        .header("Authorization", authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn();

        MvcResult second = mockMvc.perform(post("/api/wedding-gifts")
                        .header("Authorization", authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andReturn();

        long id1 = objectMapper.readTree(first.getResponse().getContentAsString()).get("id").asLong();
        long id2 = objectMapper.readTree(second.getResponse().getContentAsString()).get("id").asLong();

        assertThat(id1).isEqualTo(id2);
        assertThat(giftRepository.countByDeletedAtIsNull()).isEqualTo(1);
        assertThat(messagingTemplate.getSentMessages()).hasSize(1);
    }

    @Test
    @DisplayName("Edit old gift keeps latest preview intact; delete latest gift restores previous latest gift")
    void editOldAndDeleteLatestBehavior() throws Exception {
        long firstId = createGift("First Guest", "USD", 50, "Kampot", "GROOM");
        long secondId = createGift("Latest Guest", "KHR", 200000, "Battambang", "BRIDE");
        messagingTemplate.clear();

        // Edit older gift -> should NOT broadcast overwrite to latest preview
        mockMvc.perform(put("/api/wedding-gifts/" + firstId)
                        .header("Authorization", authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "First Guest Updated",
                                "currency", "USD",
                                "amount", 75.00,
                                "guestFrom", "Kampot",
                                "guestType", "GROOM"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("First Guest Updated"));

        assertThat(messagingTemplate.getSentMessages()).isEmpty();

        mockMvc.perform(get("/api/wedding-gifts/latest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(secondId))
                .andExpect(jsonPath("$.name").value("Latest Guest"));

        // Edit latest gift -> SHOULD broadcast WEDDING_GIFT_UPDATED
        mockMvc.perform(put("/api/wedding-gifts/" + secondId)
                        .header("Authorization", authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Latest Guest Edited",
                                "currency", "KHR",
                                "amount", 250000,
                                "guestFrom", "Battambang",
                                "guestType", "BRIDE"
                        ))))
                .andExpect(status().isOk());

        assertThat(messagingTemplate.getSentMessages()).hasSize(1);
        WeddingGiftWebSocketMessage editMsg = (WeddingGiftWebSocketMessage) messagingTemplate.getSentMessages().get(0).payload();
        assertThat(editMsg.event()).isEqualTo(WeddingGiftWebSocketMessage.EVENT_UPDATED);
        assertThat(editMsg.data().name()).isEqualTo("Latest Guest Edited");

        messagingTemplate.clear();

        // Soft delete latest gift -> SHOULD broadcast WEDDING_GIFT_DELETED with previous valid gift (firstId)
        mockMvc.perform(delete("/api/wedding-gifts/" + secondId)
                        .header("Authorization", authToken))
                .andExpect(status().isNoContent());

        assertThat(messagingTemplate.getSentMessages()).hasSize(1);
        WeddingGiftWebSocketMessage deleteMsg = (WeddingGiftWebSocketMessage) messagingTemplate.getSentMessages().get(0).payload();
        assertThat(deleteMsg.event()).isEqualTo(WeddingGiftWebSocketMessage.EVENT_DELETED);
        assertThat(deleteMsg.data().id()).isEqualTo(firstId);
        assertThat(deleteMsg.data().name()).isEqualTo("First Guest Updated");

        // Soft deleted record still exists in DB with deletedAt set, but excluded from active queries
        assertThat(giftRepository.findById(secondId).orElseThrow().getDeletedAt()).isNotNull();
        assertThat(giftRepository.countByDeletedAtIsNull()).isEqualTo(1);

        // Toggle display mode to WELCOME and verify broadcast, then verify creating a new gift returns to LATEST_GUEST
        messagingTemplate.clear();
        mockMvc.perform(put("/api/wedding-gifts/display-mode")
                        .header("Authorization", authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mode\":\"WELCOME\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mode").value("WELCOME"));

        assertThat(messagingTemplate.getSentMessages()).hasSize(1);
        WeddingGiftWebSocketMessage welcomeMsg = (WeddingGiftWebSocketMessage) messagingTemplate.getSentMessages().get(0).payload();
        assertThat(welcomeMsg.event()).isEqualTo(WeddingGiftWebSocketMessage.EVENT_DISPLAY_MODE_CHANGED);
        assertThat(welcomeMsg.displayMode().name()).isEqualTo("WELCOME");

        createGift("Next Guest", "USD", 20, "Kandal", "GROOM", "CASH");
        mockMvc.perform(get("/api/wedding-gifts/display-mode"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mode").value("LATEST_GUEST"));
    }

    @Test
    @DisplayName("Dashboard statistics and Excel export report separate USD and KHR totals accurately")
    void dashboardAndExcelExport() throws Exception {
        createGift("Groom USD", "USD", 100, "Prey Veng", "GROOM", "CASH");
        createGift("Bride USD", "USD", 50.50, "Phnom Penh", "BRIDE", "QR");
        createGift("Bride KHR", "KHR", 400000, "Takeo", "BRIDE", "QR");
        long deletedId = createGift("Deleted Gift", "USD", 999, "Kandal", "GROOM", "CASH");

        mockMvc.perform(delete("/api/wedding-gifts/" + deletedId)
                        .header("Authorization", authToken))
                .andExpect(status().isNoContent());

        // Verify dashboard stats exclude deleted gift and keep USD/KHR & Cash/QR separate
        mockMvc.perform(get("/api/wedding-gifts/dashboard")
                        .header("Authorization", authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalGifts").value(3))
                .andExpect(jsonPath("$.groomGuests").value(1))
                .andExpect(jsonPath("$.brideGuests").value(2))
                .andExpect(jsonPath("$.totalUsd").value(150.50))
                .andExpect(jsonPath("$.totalKhr").value(400000))
                .andExpect(jsonPath("$.todayGifts").value(3))
                .andExpect(jsonPath("$.cashGifts").value(1))
                .andExpect(jsonPath("$.qrGifts").value(2))
                .andExpect(jsonPath("$.cashTotalUsd").value(100.00))
                .andExpect(jsonPath("$.qrTotalUsd").value(50.50))
                .andExpect(jsonPath("$.qrTotalKhr").value(400000));

        // Verify filtering by guestType, currency, and paymentMethod
        mockMvc.perform(get("/api/wedding-gifts")
                        .header("Authorization", authToken)
                        .param("guestType", "BRIDE")
                        .param("currency", "KHR")
                        .param("paymentMethod", "QR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.items[0].name").value("Bride KHR"))
                .andExpect(jsonPath("$.items[0].paymentMethod").value("QR"));

        // Verify offline location suggestions endpoint excludes deleted records and filters by query
        mockMvc.perform(get("/api/wedding-gifts/locations")
                        .header("Authorization", authToken)
                        .param("q", "prey"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0]").value("Prey Veng"));

        mockMvc.perform(get("/api/wedding-gifts/locations")
                        .header("Authorization", authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));

        // Verify Excel export
        MvcResult exportResult = mockMvc.perform(get("/api/wedding-gifts/export")
                        .header("Authorization", authToken))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString(".xlsx")))
                .andReturn();

        byte[] xlsxBytes = exportResult.getResponse().getContentAsByteArray();
        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(xlsxBytes))) {
            assertThat(wb.getNumberOfSheets()).isEqualTo(2);
            Sheet summary = wb.getSheet("Financial Summary");
            assertThat(summary).isNotNull();
            assertThat((long) summary.getRow(3).getCell(1).getNumericCellValue()).isEqualTo(3L);
            assertThat(summary.getRow(6).getCell(1).getNumericCellValue()).isEqualTo(150.50);
            assertThat(summary.getRow(9).getCell(1).getNumericCellValue()).isEqualTo(400000.0);
        }
    }

    @Test
    @DisplayName("Operator can push any specific gift record to the second monitor and refresh keeps it until a new gift arrives")
    void selectSpecificGiftForSecondMonitor() throws Exception {
        long firstId = createGift("First Guest", "USD", 50.00, "Prey Veng", "GROOM", "CASH");
        long secondId = createGift("Second Guest", "KHR", 200000, "Svay Rieng", "BRIDE", "QR");
        messagingTemplate.clear();

        // Unauthenticated request is rejected
        mockMvc.perform(post("/api/wedding-gifts/" + firstId + "/display"))
                .andExpect(status().isUnauthorized());

        // Operator pushes the older first gift onto the second monitor
        mockMvc.perform(post("/api/wedding-gifts/" + firstId + "/display")
                        .header("Authorization", authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(firstId))
                .andExpect(jsonPath("$.name").value("First Guest"));

        // Verify WebSocket broadcast event
        assertThat(messagingTemplate.getSentMessages()).hasSize(1);
        SentMessage sent = messagingTemplate.getSentMessages().get(0);
        assertThat(sent.destination()).isEqualTo(WebSocketConfig.LATEST_GIFT_TOPIC);
        WeddingGiftWebSocketMessage wsMsg = (WeddingGiftWebSocketMessage) sent.payload();
        assertThat(wsMsg.event()).isEqualTo(WeddingGiftWebSocketMessage.EVENT_DISPLAY_SELECTED);
        assertThat(wsMsg.data().id()).isEqualTo(firstId);

        // Refreshing /latest returns the pinned first gift
        mockMvc.perform(get("/api/wedding-gifts/latest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(firstId))
                .andExpect(jsonPath("$.name").value("First Guest"));

        // Registering a new gift unpins and shows the newly created gift
        long thirdId = createGift("Third Guest", "USD", 100.00, "Phnom Penh", "BRIDE", "CASH");
        mockMvc.perform(get("/api/wedding-gifts/latest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(thirdId))
                .andExpect(jsonPath("$.name").value("Third Guest"));

        // Soft-deleting a pinned gift falls back to latest valid gift
        mockMvc.perform(post("/api/wedding-gifts/" + secondId + "/display")
                        .header("Authorization", authToken))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/wedding-gifts/" + secondId)
                        .header("Authorization", authToken))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/wedding-gifts/latest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(thirdId));
    }

    @Test
    @DisplayName("Only ADMIN can view financial totals on dashboard and export Excel; OPERATOR sees counts only and can still edit/delete")
    void roleBasedPermissionsForAdminAndOperator() throws Exception {
        long giftId = createGift("Role Check Guest", "USD", 120.00, "Svay Rieng", "BRIDE", "CASH");
        createGift("Role Check Guest 2", "KHR", 200000, "Prey Veng", "GROOM", "QR");

        // Admin sees financial totals and can export Excel
        mockMvc.perform(get("/api/wedding-gifts/dashboard")
                        .header("Authorization", authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.canViewFinancialTotals").value(true))
                .andExpect(jsonPath("$.totalGifts").value(2))
                .andExpect(jsonPath("$.totalUsd").value(120.00))
                .andExpect(jsonPath("$.totalKhr").value(200000));

        // Login as staff OPERATOR
        MvcResult operatorLogin = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "operator",
                                "password", "operatorpassword"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.operator.role").value("OPERATOR"))
                .andReturn();
        String operatorToken = "Bearer " + objectMapper.readTree(operatorLogin.getResponse().getContentAsString()).get("token").asText();

        // Operator gets counts only — all money totals are null
        mockMvc.perform(get("/api/wedding-gifts/dashboard")
                        .header("Authorization", operatorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.canViewFinancialTotals").value(false))
                .andExpect(jsonPath("$.totalGifts").value(2))
                .andExpect(jsonPath("$.groomGuests").value(1))
                .andExpect(jsonPath("$.brideGuests").value(1))
                .andExpect(jsonPath("$.todayGifts").value(2))
                .andExpect(jsonPath("$.cashGifts").value(1))
                .andExpect(jsonPath("$.qrGifts").value(1))
                .andExpect(jsonPath("$.totalUsd").value((Object) null))
                .andExpect(jsonPath("$.totalKhr").value((Object) null))
                .andExpect(jsonPath("$.groomTotalUsd").value((Object) null))
                .andExpect(jsonPath("$.brideTotalKhr").value((Object) null));

        // Operator is blocked from Excel export (403 Forbidden)
        mockMvc.perform(get("/api/wedding-gifts/export")
                        .header("Authorization", operatorToken))
                .andExpect(status().isForbidden());

        // Operator can still edit, push to second monitor, and soft-delete gifts
        mockMvc.perform(put("/api/wedding-gifts/" + giftId)
                        .header("Authorization", operatorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Role Check Guest Edited",
                                "currency", "USD",
                                "amount", 150.00,
                                "guestFrom", "Svay Rieng",
                                "guestType", "BRIDE",
                                "paymentMethod", "QR"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Role Check Guest Edited"));

        mockMvc.perform(post("/api/wedding-gifts/" + giftId + "/display")
                        .header("Authorization", operatorToken))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/wedding-gifts/" + giftId)
                        .header("Authorization", operatorToken))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Public health endpoints return 200 UP without authentication")
    void healthEndpointsArePublic() throws Exception {
        for (String path : new String[]{"/", "/health", "/api/health"}) {
            mockMvc.perform(get(path))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("UP"));
        }
    }

    private long createGift(String name, String currency, double amount, String guestFrom, String guestType) throws Exception {
        return createGift(name, currency, amount, guestFrom, guestType, "CASH");
    }

    private long createGift(String name, String currency, double amount, String guestFrom, String guestType, String paymentMethod) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/wedding-gifts")
                        .header("Authorization", authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", name,
                                "currency", currency,
                                "amount", amount,
                                "guestFrom", guestFrom,
                                "guestType", guestType,
                                "paymentMethod", paymentMethod,
                                "clientRequestId", UUID.randomUUID().toString()
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }
}
