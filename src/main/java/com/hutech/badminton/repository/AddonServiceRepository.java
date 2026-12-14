package com.hutech.badminton.repository;

import com.hutech.badminton.model.AddonService;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AddonServiceRepository extends JpaRepository<AddonService, Long> {

    List<AddonService> findAllByOrderByCategoryAscNameAsc();

    List<AddonService> findByActiveTrueAndStockQuantityGreaterThanOrderByCategoryAscNameAsc(int minStock);
}
