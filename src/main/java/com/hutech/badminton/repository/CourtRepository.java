package com.hutech.badminton.repository;

import com.hutech.badminton.model.Court;
import com.hutech.badminton.model.enums.CourtStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CourtRepository extends JpaRepository<Court, Long> {

    List<Court> findAllByOrderByDisplayOrderAscIdAsc();

    List<Court> findByStatusOrderByDisplayOrderAscIdAsc(CourtStatus status);

    Optional<Court> findByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

    long countByStatus(CourtStatus status);
}
