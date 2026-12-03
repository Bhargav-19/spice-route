package com.spiceroute.order;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.spiceroute.menu.MenuItem;
import com.spiceroute.menu.MenuItemRepository;
import com.spiceroute.menu.MenuSeeder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:spiceroute-test;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class ApplicationFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FoodOrderRepository orders;

    @Autowired
    private MenuItemRepository menuItems;

    @Autowired
    private MenuSeeder menuSeeder;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void clearOrders() {
        orders.deleteAll();
    }

    @Test
    void menuEndpointsSupportBrowseCreateReplaceAvailabilityAndNotFound() throws Exception {
        MenuItem existing = menuItems.findByAvailableTrueOrderByCategoryRankAscNameAsc().get(0);

        mockMvc.perform(get("/api/menu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].image").exists());
        mockMvc.perform(get("/api/menu/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
        mockMvc.perform(get("/api/menu/category/biryani"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("Biryani"));
        mockMvc.perform(get("/api/menu/{id}", existing.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(existing.getId()));
        mockMvc.perform(get("/api/menu/999999"))
                .andExpect(status().isNotFound());

        MvcResult created = mockMvc.perform(post("/api/menu")
                        .contentType("application/json")
                        .content(menuJson("Test Dish", "15.00", true)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.name").value("Test Dish"))
                .andReturn();
        JsonNode createdJson = objectMapper.readTree(
                created.getResponse().getContentAsString());
        long id = createdJson.get("id").asLong();

        mockMvc.perform(put("/api/menu/{id}", id)
                        .contentType("application/json")
                        .content(menuJson("Updated Dish", "20.00", true)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Dish"))
                .andExpect(jsonPath("$.price").value(20.00));
        mockMvc.perform(patch("/api/menu/{id}/availability", id)
                        .param("available", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false));

        mockMvc.perform(put("/api/menu/999999")
                        .contentType("application/json")
                        .content(menuJson("Missing", "15.00", true)))
                .andExpect(status().isNotFound());
        mockMvc.perform(patch("/api/menu/999999/availability")
                        .param("available", "true"))
                .andExpect(status().isNotFound());
    }

    @Test
    void menuValidationSeederAndCorsConfigurationAreExercised() throws Exception {
        mockMvc.perform(post("/api/menu")
                        .contentType("application/json")
                        .content(menuJson("", "0", true)))
                .andExpect(status().isBadRequest());

        long countBefore = menuItems.count();
        menuSeeder.run();
        assertEquals(countBefore, menuItems.count());

        mockMvc.perform(options("/api/menu")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin",
                        "http://localhost:5173"));
    }

    @Test
    void orderCanBePlacedAdvancedAndListedWithServerCalculatedPrice() throws Exception {
        MenuItem item = saveMenuItem("Order Test Dish", "12.50", true);

        MvcResult placed = mockMvc.perform(post("/api/orders")
                        .contentType("application/json")
                        .content(orderJson(item.getId(), 2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(25.00))
                .andExpect(jsonPath("$.itemCount").value(2))
                .andExpect(jsonPath("$.status").value("PLACED"))
                .andExpect(header().exists("X-Request-Id"))
                .andReturn();
        long orderId = objectMapper.readTree(placed.getResponse().getContentAsString())
                .get("id").asLong();

        mockMvc.perform(get("/api/orders/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(orderId));
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(orderId));
        mockMvc.perform(patch("/api/orders/{id}/status/COOKING", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COOKING"));
        mockMvc.perform(patch("/api/orders/{id}/status/PLACED", orderId))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch("/api/orders/{id}/status/CANCELLED", orderId))
                .andExpect(status().isBadRequest());
        mockMvc.perform(delete("/api/orders/{id}", orderId))
                .andExpect(status().isConflict());
        mockMvc.perform(patch("/api/orders/{id}/status/READY", orderId))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/orders/{id}/status/SERVED", orderId))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/orders/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("SERVED"));
    }

    @Test
    void invalidOrderRequestsAndMissingOrdersReturnClientErrors() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType("application/json")
                        .content(orderJson(999999L, 1)))
                .andExpect(status().isNotFound());

        MenuItem unavailable = saveMenuItem("Sold Out Dish", "10.00", false);
        mockMvc.perform(post("/api/orders")
                        .contentType("application/json")
                        .content(orderJson(unavailable.getId(), 1)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/orders")
                        .contentType("application/json")
                        .content("{\"customerName\":\" \",\"tableNumber\":0,\"items\":[]}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch("/api/orders/999999/status/READY"))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/orders/999999"))
                .andExpect(status().isNotFound());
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

        mockMvc.perform(delete("/api/orders/{id}", order.getId()))
                .andExpect(status().isConflict());
    }

    @Test
    void healthResponseIncludesRequestCorrelationId() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.service").value("Spice Route API"))
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.kitchenScreens").isNumber())
                .andExpect(header().exists("X-Request-Id"));
    }

    @Test
    void statusEndpointCannotBypassCancellationRules() throws Exception {
        FoodOrder order = orders.save(new FoodOrder("Customer", 1));

        mockMvc.perform(patch("/api/orders/{id}/status/CANCELLED", order.getId()))
                .andExpect(status().isBadRequest());
    }

    private MenuItem saveMenuItem(String name, String price, boolean available) {
        MenuItem item = new MenuItem(name, "Test description",
                new BigDecimal(price), "Test", 7, "🍽️", 10, true);
        item.setAvailable(available);
        return menuItems.save(item);
    }

    private String menuJson(String name, String price, boolean available) throws Exception {
        return objectMapper.writeValueAsString(Map.of(
                "name", name,
                "description", "Test description",
                "price", new BigDecimal(price),
                "category", "Test",
                "categoryRank", 7,
                "emoji", "🍽️",
                "prepMinutes", 10,
                "vegetarian", true,
                "available", available
        ));
    }

    private String orderJson(Long menuItemId, int quantity) throws Exception {
        return objectMapper.writeValueAsString(Map.of(
                "customerName", "Customer",
                "tableNumber", 4,
                "items", List.of(Map.of("menuItemId", menuItemId, "quantity", quantity))
        ));
    }
}
