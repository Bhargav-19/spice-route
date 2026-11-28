package com.spiceroute.menu;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data writes the implementation for us at startup. Method names are the
 * query language: findByAvailableTrue() becomes "where available = true".
 */
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    List<MenuItem> findByAvailableTrueOrderByCategoryRankAscNameAsc();

    List<MenuItem> findByCategoryIgnoreCaseAndAvailableTrue(String category);
}
