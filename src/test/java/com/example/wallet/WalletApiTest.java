package com.example.wallet;

import java.util.UUID;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class WalletApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Test
    void transferDebitsSourceAndCreditsDestination() throws Exception {
        UUID from = createAccount();
        UUID to = createAccount();
        deposit(from, 100);
        deposit(to, 10);

        transfer(from, to, 100)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.from.balancePaise").value(0))
                .andExpect(jsonPath("$.to.balancePaise").value(110))
                .andExpect(jsonPath("$.amountPaise").value(100));

        expectBalance(from, 0);
        expectBalance(to, 110);
    }

    @Test
    void transferWithInsufficientFundsLeavesBothBalancesIntact() throws Exception {
        UUID from = createAccount();
        UUID to = createAccount();
        deposit(from, 40);
        deposit(to, 10);

        transfer(from, to, 41)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INSUFFICIENT_FUNDS"));

        expectBalance(from, 40);
        expectBalance(to, 10);
    }

    private UUID createAccount() throws Exception {
        String response = mvc.perform(post("/api/v1/accounts"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.balancePaise").value(0))
                .andReturn().getResponse().getContentAsString();
        return UUID.fromString(json.readTree(response).get("accountId").asText());
    }

    private void deposit(UUID accountId, int amountPaise) throws Exception {
        mvc.perform(post("/api/v1/accounts/{accountId}/deposits", accountId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"amountPaise":%d}
                        """.formatted(amountPaise)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balancePaise").value(amountPaise));
    }

    private ResultActions transfer(UUID from, UUID to, long amountPaise) throws Exception {
        return mvc.perform(post("/api/v1/transfers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fromAccountId":"%s","toAccountId":"%s","amountPaise":%d}
                        """.formatted(from, to, amountPaise)));
    }

    private void expectBalance(UUID accountId, int expectedPaise) throws Exception {
        mvc.perform(get("/api/v1/accounts/{accountId}/balance", accountId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balancePaise").value(expectedPaise));
    }
}
