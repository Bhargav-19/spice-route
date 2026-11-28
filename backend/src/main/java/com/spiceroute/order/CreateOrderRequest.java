package com.spiceroute.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * What the browser is allowed to send us.
 *
 * Note what is missing: no price, no total. The client says *what* it wants and
 * *how many*; the server decides what that costs. Anything else lets a customer
 * open devtools and order biryani for one rupee.
 */
public record CreateOrderRequest(

        @NotBlank(message = "Customer name is required")
        String customerName,

        @Min(value = 1, message = "Table number must be 1 or higher")
        int tableNumber,

        @NotEmpty(message = "An order needs at least one item")
        @Valid
        List<Line> items

) {
    public record Line(
            @NotNull(message = "menuItemId is required")
            Long menuItemId,

            @Min(value = 1, message = "Quantity must be at least 1")
            int quantity
    ) {
    }
}
