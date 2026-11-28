package com.spiceroute.menu;

import java.util.List;
import java.util.Optional;

/**
 * The seam between the controller and the repository. The controller depends
 * on this interface only -- never on MenuItemRepository, never on JPA.
 */
public interface MenuService {

    List<MenuItem> availableItems();

    List<String> categories();

    List<MenuItem> byCategory(String category);

    Optional<MenuItem> find(Long id);

    MenuItem create(UpdateMenuItemRequest request);

    MenuItem replace(Long id, UpdateMenuItemRequest request);

    MenuItem setAvailability(Long id, boolean available);
}
