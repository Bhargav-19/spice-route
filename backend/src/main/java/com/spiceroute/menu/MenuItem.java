package com.spiceroute.menu;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * One dish on the restaurant's menu.
 *
 * Money is a BigDecimal, never a double -- 0.1 + 0.2 != 0.3 in binary floating
 * point, and a bill that is off by a paisa is a bill nobody trusts.
 */
@Entity
@Table(name = "menu_items")
public class MenuItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 400)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private String category;

    /**
     * Menus have a running order -- starters before dessert. Sorting by category
     * name would open the menu at "Biryani" and close it at "Starters", so the
     * order is stored rather than inferred.
     */
    @Column(nullable = false)
    private int categoryRank;

    private String emoji;

    /**
     * File name of the dish photo, served by the front end from /dishes/.
     * Stored rather than derived from the name so renaming a dish on the menu
     * does not silently break its picture.
     */
    private String image;

    @Column(nullable = false)
    private boolean available = true;

    /**
     * The green or red dot every Indian menu carries. It is a legal marking
     * here, not decoration, so it belongs in the data rather than being guessed
     * from the dish name in the front end.
     */
    @Column(nullable = false)
    private boolean vegetarian;

    private int prepMinutes;

    protected MenuItem() {
        // Required by JPA.
    }

    public MenuItem(String name, String description, BigDecimal price,
                    String category, int categoryRank, String emoji,
                    int prepMinutes, boolean vegetarian) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.categoryRank = categoryRank;
        this.emoji = emoji;
        this.prepMinutes = prepMinutes;
        this.vegetarian = vegetarian;
        this.available = true;
        this.image = slug(name) + ".jpg";
    }

    /** "Chicken Dum Biryani" -> "chicken-dum-biryani" */
    private static String slug(String name) {
        return name.toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getCategory() {
        return category;
    }

    public int getCategoryRank() {
        return categoryRank;
    }

    public String getEmoji() {
        return emoji;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    /**
     * Overwrite every field a client is allowed to set. Used by PUT, and
     * deliberately all-or-nothing: the id and the image stay put because they
     * are not part of what the caller sent.
     */
    void replaceWith(UpdateMenuItemRequest incoming) {
        this.name = incoming.name();
        this.description = incoming.description();
        this.price = incoming.price();
        this.category = incoming.category();
        this.categoryRank = incoming.categoryRank();
        this.emoji = incoming.emoji();
        this.prepMinutes = incoming.prepMinutes();
        this.vegetarian = incoming.vegetarian();
        this.available = incoming.available();
    }

    public String getImage() {
        return image;
    }

    public boolean isVegetarian() {
        return vegetarian;
    }

    public int getPrepMinutes() {
        return prepMinutes;
    }
}
