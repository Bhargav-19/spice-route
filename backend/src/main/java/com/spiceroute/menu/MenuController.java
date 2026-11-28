package com.spiceroute.menu;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;

/**
 * HTTP in, HTTP out. Every method here is parse the request, call the
 * service, choose a status code -- no query, no business rule, ever lives in
 * this class. That discipline is what MenuService buys: this file can be read
 * top to bottom as a list of endpoints, with the how somewhere else entirely.
 */
@RestController
@RequestMapping("/api/menu")
public class MenuController {

    private final MenuService service;

    public MenuController(MenuService service) {
        this.service = service;
    }

    /** GET /api/menu -- everything a customer is allowed to order right now. */
    @GetMapping
    public List<MenuItem> all() {
        return service.availableItems();
    }

    /** GET /api/menu/categories -- drives the filter chips, already in menu order. */
    @GetMapping("/categories")
    public List<String> categories() {
        return service.categories();
    }

    /** GET /api/menu/category/{name} -- one section of the menu. */
    @GetMapping("/category/{name}")
    public List<MenuItem> byCategory(@PathVariable String name) {
        return service.byCategory(name);
    }

    /** GET /api/menu/{id} -- 404 rather than an empty body when it is missing. */
    @GetMapping("/{id}")
    public ResponseEntity<MenuItem> byId(@PathVariable Long id) {
        return service.find(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * POST /api/menu -- add a new dish to the menu.
     *
     * 201 Created, with a Location header pointing at the new resource -- the
     * caller is not left to guess the id it was given.
     */
    @PostMapping
    public ResponseEntity<MenuItem> create(@Valid @RequestBody UpdateMenuItemRequest incoming) {
        MenuItem saved = service.create(incoming);
        return ResponseEntity.created(URI.create("/api/menu/" + saved.getId())).body(saved);
    }

    /**
     * PUT /api/menu/{id} -- replace the whole dish.
     *
     * Send it twice with the same body and the result is identical, which is
     * what makes PUT safe to retry after a dropped connection.
     */
    @PutMapping("/{id}")
    public MenuItem replace(@PathVariable Long id, @Valid @RequestBody UpdateMenuItemRequest incoming) {
        return service.replace(id, incoming);
    }

    /**
     * PATCH /api/menu/{id}/availability -- the same resource, one field.
     *
     * Marking a dish sold out mid-service should not require the kitchen to
     * send back its description, its price and its prep time just to flip a
     * boolean. That difference is the whole distinction between PUT and PATCH.
     */
    @PatchMapping("/{id}/availability")
    public MenuItem setAvailability(@PathVariable Long id, @RequestParam boolean available) {
        return service.setAvailability(id, available);
    }
}
