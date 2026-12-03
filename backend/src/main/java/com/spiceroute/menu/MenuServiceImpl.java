package com.spiceroute.menu;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

/**
 * The only class in the whole app that knows MenuItem is backed by JPA.
 *
 * @Service marks this as a component the same way @RestController does for a
 * controller -- Spring finds it during component scanning and injects it
 * wherever the MenuService interface is asked for. Nothing outside this file
 * imports MenuItemRepository.
 */
@Service
public class MenuServiceImpl implements MenuService {

    private static final Logger log = LoggerFactory.getLogger(MenuServiceImpl.class);

    private final MenuItemRepository repository;

    public MenuServiceImpl(MenuItemRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuItem> availableItems() {
        return repository.findByAvailableTrueOrderByCategoryRankAscNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> categories() {
        return repository.findByAvailableTrueOrderByCategoryRankAscNameAsc()
                .stream()
                .map(MenuItem::getCategory)
                .distinct()
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuItem> byCategory(String category) {
        return repository.findByCategoryIgnoreCaseAndAvailableTrue(category);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MenuItem> find(Long id) {
        return repository.findById(id);
    }

    @Override
    @Transactional
    public MenuItem create(UpdateMenuItemRequest request) {
        MenuItem item = new MenuItem(
                request.name(), request.description(), request.price(),
                request.category(), request.categoryRank(), request.emoji(),
                request.prepMinutes(), request.vegetarian());
        item.setAvailable(request.available());
        MenuItem saved = repository.save(item);
        log.info("Menu item created itemId={} category={}", saved.getId(), saved.getCategory());
        return saved;
    }

    @Override
    @Transactional
    public MenuItem replace(Long id, UpdateMenuItemRequest request) {
        MenuItem item = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No menu item with id " + id));
        item.replaceWith(request);
        MenuItem saved = repository.save(item);
        log.info("Menu item replaced itemId={}", saved.getId());
        return saved;
    }

    @Override
    @Transactional
    public MenuItem setAvailability(Long id, boolean available) {
        MenuItem item = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No menu item with id " + id));
        item.setAvailable(available);
        MenuItem saved = repository.save(item);
        log.info("Menu item availability changed itemId={} available={}",
                saved.getId(), available);
        return saved;
    }
}
