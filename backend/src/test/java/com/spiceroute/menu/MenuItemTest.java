package com.spiceroute.menu;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MenuItemTest {

    @Test
    void constructorCreatesImageSlugAndExposesMenuFields() {
        MenuItem item = new MenuItem("Chicken Dum Biryani", "Basmati rice",
                new BigDecimal("340.00"), "Biryani", 2, "🍛", 25, false);

        assertEquals("Chicken Dum Biryani", item.getName());
        assertEquals("Basmati rice", item.getDescription());
        assertEquals(new BigDecimal("340.00"), item.getPrice());
        assertEquals("Biryani", item.getCategory());
        assertEquals(2, item.getCategoryRank());
        assertEquals("🍛", item.getEmoji());
        assertEquals("chicken-dum-biryani.jpg", item.getImage());
        assertTrue(item.isAvailable());
        assertFalse(item.isVegetarian());
        assertEquals(25, item.getPrepMinutes());
        assertNull(item.getId());
    }

    @Test
    void availabilityAndReplacementUpdateOnlyClientManagedFields() {
        MenuItem item = new MenuItem("Paneer Tikka", "Original",
                new BigDecimal("100.00"), "Starters", 1, "🧀", 10, true);
        String originalImage = item.getImage();
        UpdateMenuItemRequest replacement = new UpdateMenuItemRequest(
                "Paneer Tikka Special", "Updated", new BigDecimal("125.00"),
                "Mains", 2, "✨", 15, true, false);

        item.setAvailable(false);
        assertFalse(item.isAvailable());
        item.replaceWith(replacement);

        assertEquals("Paneer Tikka Special", item.getName());
        assertEquals("Updated", item.getDescription());
        assertEquals(new BigDecimal("125.00"), item.getPrice());
        assertEquals("Mains", item.getCategory());
        assertEquals(2, item.getCategoryRank());
        assertEquals("✨", item.getEmoji());
        assertEquals(15, item.getPrepMinutes());
        assertTrue(item.isVegetarian());
        assertFalse(item.isAvailable());
        assertEquals(originalImage, item.getImage());
    }
}
