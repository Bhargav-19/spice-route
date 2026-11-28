package com.spiceroute.order;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:spiceroute-test;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class OrderCancellationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FoodOrderRepository orders;

    @BeforeEach
    void clearOrders() {
        orders.deleteAll();
    }

    @Test
    void cancellationIsRetainedAndCountedWithoutAppearingInOrderLists() throws Exception {
        FoodOrder order = orders.save(new FoodOrder("Customer", 1));

        mockMvc.perform(delete("/api/orders/{id}", order.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/orders/cancelled/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1));
        mockMvc.perform(get("/api/orders/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void statusEndpointCannotBypassCancellationRules() throws Exception {
        FoodOrder order = orders.save(new FoodOrder("Customer", 1));

        mockMvc.perform(patch("/api/orders/{id}/status/CANCELLED", order.getId()))
                .andExpect(status().isBadRequest());
    }
}
