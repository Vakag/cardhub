package com.gopivaka.cardhub.controller;

import com.gopivaka.cardhub.dto.CardDto;
import com.gopivaka.cardhub.dto.SummaryDto;
import com.gopivaka.cardhub.exception.ResourceNotFoundException;
import com.gopivaka.cardhub.service.CardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CardController.class)
@AutoConfigureMockMvc(addFilters = false)
class CardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CardService cardService;

    @Test
    void getAllCards_returnsCardList() throws Exception {
        when(cardService.getAllCards()).thenReturn(List.of(
                new CardDto(1L, "Gopi Vaka", "4242", "Visa",
                        new BigDecimal("12000.00"), new BigDecimal("2500.00"),
                        new BigDecimal("9500.00"), "ACTIVE")
        ));

        mockMvc.perform(get("/api/cards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].lastFour").value("4242"))
                .andExpect(jsonPath("$[0].network").value("Visa"))
                .andExpect(jsonPath("$[0].availableCredit").value(9500.00));
    }

    @Test
    void getSummary_returnsMonthlyTotals() throws Exception {
        when(cardService.getSummary(1L)).thenReturn(new SummaryDto(
                1L, new BigDecimal("350.00"), new BigDecimal("11650.00"),
                new BigDecimal("350.00"), new BigDecimal("150.00"), 4,
                Map.of("Groceries", new BigDecimal("300.00"))));

        mockMvc.perform(get("/api/cards/1/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSpentThisMonth").value(350.00))
                .andExpect(jsonPath("$.spendingByCategory.Groceries").value(300.00));
    }

    @Test
    void getCard_returns404ForUnknownCard() throws Exception {
        when(cardService.getCard(99L)).thenThrow(new ResourceNotFoundException("Card not found: 99"));

        mockMvc.perform(get("/api/cards/99"))
                .andExpect(status().isNotFound());
    }
}
