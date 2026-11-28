package com.spiceroute.menu;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * The full state of a menu item, for PUT.
 *
 * Every field is required, and that is the point of the verb: PUT replaces the
 * resource, so whatever is not sent is not "left alone", it is gone. Sending a
 * partial body here would quietly wipe the fields you omitted -- which is
 * exactly why changing one thing belongs in a PATCH instead.
 */
public record UpdateMenuItemRequest(

        @NotBlank(message = "Name is required")
        String name,

        @NotBlank(message = "Description is required")
        String description,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Price must be more than zero")
        BigDecimal price,

        @NotBlank(message = "Category is required")
        String category,

        @Min(value = 1, message = "Category rank starts at 1")
        int categoryRank,

        String emoji,

        @Min(value = 0, message = "Prep time cannot be negative")
        int prepMinutes,

        boolean vegetarian,

        boolean available
) {
}
