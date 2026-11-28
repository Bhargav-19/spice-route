package com.spiceroute.menu;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * The database is in-memory, so it starts empty on every run. This fills it
 * with a real menu at boot -- a demo that opens on an empty screen teaches
 * nothing.
 */
@Component
public class MenuSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(MenuSeeder.class);

    private static final boolean VEG = true;
    private static final boolean NON_VEG = false;

    private final MenuItemRepository repository;

    public MenuSeeder(MenuItemRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }

        repository.saveAll(List.of(
                // Starters
                item("Paneer Tikka", "Charred cottage cheese, hung curd, kasuri methi", "260", "Starters", 1, "🧀", 12, VEG),
                item("Chicken 65", "Guntur chilli, curry leaf, a squeeze of lime", "290", "Starters", 1, "🍗", 14, NON_VEG),
                item("Gobi Manchurian", "Cauliflower tossed in soy, ginger and garlic", "220", "Starters", 1, "🥦", 10, VEG),
                item("Onion Pakora", "Sliced onion, gram flour, monsoon weather", "150", "Starters", 1, "🧅", 8, VEG),

                // Biryani
                item("Chicken Dum Biryani", "Sealed handi, aged basmati, bone-in chicken", "340", "Biryani", 2, "🍛", 25, NON_VEG),
                item("Mutton Dum Biryani", "Slow cooked mutton, saffron, fried onion", "420", "Biryani", 2, "🥩", 30, NON_VEG),
                item("Veg Dum Biryani", "Seasonal vegetables, mint, whole spice", "260", "Biryani", 2, "🥗", 22, VEG),

                // Curries
                item("Butter Chicken", "Tandoori chicken, tomato, cream, fenugreek", "360", "Curries", 3, "🍲", 18, NON_VEG),
                item("Paneer Butter Masala", "Cashew gravy, kasuri methi, a spoon of cream", "300", "Curries", 3, "🫕", 16, VEG),
                item("Dal Tadka", "Yellow lentils, ghee tempering, burnt garlic", "190", "Curries", 3, "🥣", 14, VEG),
                item("Andhra Chicken Curry", "Roasted coconut, red chilli, tamarind", "330", "Curries", 3, "🌶️", 20, NON_VEG),

                // Breads
                item("Butter Naan", "Tandoor, plenty of butter", "70", "Breads", 4, "🫓", 6, VEG),
                item("Garlic Naan", "Crushed garlic, coriander, sea salt", "90", "Breads", 4, "🧄", 6, VEG),
                item("Laccha Paratha", "Layered, flaky, worth the wait", "80", "Breads", 4, "🥐", 8, VEG),

                // Desserts
                item("Gulab Jamun", "Two pieces, warm sugar syrup, cardamom", "120", "Desserts", 5, "🍮", 5, VEG),
                item("Double Ka Meetha", "Hyderabadi bread pudding, saffron milk", "160", "Desserts", 5, "🍯", 7, VEG),

                // Drinks
                item("Masala Chai", "Ginger, cardamom, boiled the long way", "60", "Drinks", 6, "☕", 4, VEG),
                item("Sweet Lassi", "Thick curd, sugar, chilled clay glass", "110", "Drinks", 6, "🥛", 3, VEG),
                item("Fresh Lime Soda", "Sweet, salt or mixed -- your call", "90", "Drinks", 6, "🍋", 2, VEG)
        ));

        log.info("Seeded {} menu items", repository.count());
    }

    private static MenuItem item(String name, String description, String price, String category,
                                 int rank, String emoji, int prepMinutes, boolean vegetarian) {
        return new MenuItem(name, description, new BigDecimal(price), category,
                rank, emoji, prepMinutes, vegetarian);
    }
}
