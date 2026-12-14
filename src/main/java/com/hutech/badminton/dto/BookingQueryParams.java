package com.hutech.badminton.dto;

import org.springframework.data.domain.Pageable;

import java.util.List;

public record BookingQueryParams(
        Pageable pageable,
        String normalizedSort,
        int normalizedPage,
        int normalizedSize,
        List<String> warnings
) {
}
