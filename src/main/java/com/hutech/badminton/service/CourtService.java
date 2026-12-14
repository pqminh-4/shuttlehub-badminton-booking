package com.hutech.badminton.service;

import com.hutech.badminton.exception.BusinessException;
import com.hutech.badminton.exception.ResourceNotFoundException;
import com.hutech.badminton.model.Court;
import com.hutech.badminton.model.enums.CourtStatus;
import com.hutech.badminton.repository.CourtRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CourtService {

    private final CourtRepository courtRepository;

    public CourtService(CourtRepository courtRepository) {
        this.courtRepository = courtRepository;
    }

    @Transactional(readOnly = true)
    public List<Court> findAll() {
        return courtRepository.findAllByOrderByDisplayOrderAscIdAsc();
    }

    @Transactional(readOnly = true)
    public List<Court> findActiveCourts() {
        return courtRepository.findByStatusOrderByDisplayOrderAscIdAsc(CourtStatus.ACTIVE);
    }

    @Transactional(readOnly = true)
    public Court findById(Long id) {
        return courtRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sân #" + id));
    }

    @Transactional
    public Court save(Court court) {
        String cleanCode = court.getCode().trim().toUpperCase();
        court.setCode(cleanCode);
        court.setName(court.getName().trim());
        court.setSurfaceType(court.getSurfaceType().trim());

        boolean duplicate = (court.getId() == null)
                ? courtRepository.existsByCodeIgnoreCase(cleanCode)
                : courtRepository.existsByCodeIgnoreCaseAndIdNot(cleanCode, court.getId());
        if (duplicate) {
            throw new BusinessException("Mã sân '" + cleanCode + "' đã tồn tại trong hệ thống.");
        }
        return courtRepository.save(court);
    }

    @Transactional
    public void toggleStatus(Long id) {
        Court court = findById(id);
        court.setStatus(court.getStatus() == CourtStatus.ACTIVE
                ? CourtStatus.MAINTENANCE
                : CourtStatus.ACTIVE);
        courtRepository.save(court);
    }

    @Transactional
    public void delete(Long id) {
        Court court = findById(id);
        try {
            courtRepository.delete(court);
            courtRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessException("Không thể xóa sân '" + court.getName()
                    + "' vì đã có lịch sử đơn đặt sân. Hãy chuyển sang trạng thái Bảo trì thay vì xóa.");
        }
    }
}
