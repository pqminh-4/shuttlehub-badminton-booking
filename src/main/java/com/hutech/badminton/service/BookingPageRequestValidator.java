package com.hutech.badminton.service;

import com.hutech.badminton.dto.BookingQueryParams;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Bo kiem tra & chuan hoa tham so phan trang / sap xep an toan (Chuan COS141 Bai 7.1):
 * - Gioi han maxPageSize = 20 tranh tan cong DoS (?size=100000)
 * - Whitelist truong sap xep tranh loi HTTP 500 PropertyReferenceException
 * - Bo sung tie-breaker theo id de thu tu on dinh giua cac trang
 */
@Component
public class BookingPageRequestValidator {

    public static final int DEFAULT_PAGE = 0;
    public static final int DEFAULT_SIZE = 10;
    public static final int MAX_PAGE_SIZE = 20;
    public static final String DEFAULT_SORT_FIELD = "createdAt";
    public static final String DEFAULT_SORT_DIR = "desc";

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "createdAt", "bookingDate", "totalAmount", "bookingCode"
    );

    public BookingQueryParams validate(String rawPage, String rawSize, String rawSort) {
        List<String> warnings = new ArrayList<>();

        int page = DEFAULT_PAGE;
        if (rawPage != null && !rawPage.isBlank()) {
            try {
                page = Integer.parseInt(rawPage.trim());
                if (page < 0) {
                    warnings.add("Chỉ số trang (" + rawPage + ") không hợp lệ, đã tự động chuyển về trang đầu tiên.");
                    page = DEFAULT_PAGE;
                }
            } catch (NumberFormatException ex) {
                warnings.add("Tham số trang '" + rawPage + "' không phải số nguyên, đã đặt lại về trang 1.");
                page = DEFAULT_PAGE;
            }
        }

        int size = DEFAULT_SIZE;
        if (rawSize != null && !rawSize.isBlank()) {
            try {
                size = Integer.parseInt(rawSize.trim());
                if (size <= 0) {
                    warnings.add("Kích thước trang phải lớn hơn 0, đã đặt về mặc định (" + DEFAULT_SIZE + ").");
                    size = DEFAULT_SIZE;
                } else if (size > MAX_PAGE_SIZE) {
                    warnings.add("Kích thước trang (" + size + ") vượt giới hạn tối đa " + MAX_PAGE_SIZE
                            + ", hệ thống đã tự động giới hạn còn " + MAX_PAGE_SIZE + " bản ghi/trang.");
                    size = MAX_PAGE_SIZE;
                }
            } catch (NumberFormatException ex) {
                warnings.add("Tham số kích thước trang '" + rawSize + "' không hợp lệ, đã đặt về " + DEFAULT_SIZE + ".");
                size = DEFAULT_SIZE;
            }
        }

        String sortField = DEFAULT_SORT_FIELD;
        Sort.Direction direction = Sort.Direction.DESC;

        if (rawSort != null && !rawSort.isBlank()) {
            String[] parts = rawSort.trim().split(",");
            String requestedField = parts[0].trim();
            if (ALLOWED_SORT_FIELDS.contains(requestedField)) {
                sortField = requestedField;
                if (parts.length > 1) {
                    String dir = parts[1].trim().toLowerCase();
                    if ("asc".equals(dir)) {
                        direction = Sort.Direction.ASC;
                    } else if ("desc".equals(dir)) {
                        direction = Sort.Direction.DESC;
                    } else {
                        warnings.add("Chiều sắp xếp '" + parts[1] + "' không hợp lệ, mặc định giảm dần (desc).");
                    }
                }
            } else {
                warnings.add("Trường sắp xếp '" + requestedField + "' không được hỗ trợ, đã khôi phục mặc định (Ngày tạo mới nhất).");
            }
        }

        String normalizedSort = sortField + "," + (direction == Sort.Direction.ASC ? "asc" : "desc");
        Sort stableSort = Sort.by(
                new Sort.Order(direction, sortField),
                new Sort.Order(Sort.Direction.DESC, "id")
        );
        Pageable pageable = PageRequest.of(page, size, stableSort);
        return new BookingQueryParams(pageable, normalizedSort, page, size, warnings);
    }
}
