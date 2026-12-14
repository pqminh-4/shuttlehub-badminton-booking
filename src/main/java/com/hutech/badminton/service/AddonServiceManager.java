package com.hutech.badminton.service;

import com.hutech.badminton.exception.BusinessException;
import com.hutech.badminton.exception.ResourceNotFoundException;
import com.hutech.badminton.model.AddonService;
import com.hutech.badminton.repository.AddonServiceRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddonServiceManager {

    private final AddonServiceRepository addonServiceRepository;

    public AddonServiceManager(AddonServiceRepository addonServiceRepository) {
        this.addonServiceRepository = addonServiceRepository;
    }

    @Transactional(readOnly = true)
    public List<AddonService> findAll() {
        return addonServiceRepository.findAllByOrderByCategoryAscNameAsc();
    }

    @Transactional(readOnly = true)
    public List<AddonService> findAvailableForBooking() {
        return addonServiceRepository.findByActiveTrueAndStockQuantityGreaterThanOrderByCategoryAscNameAsc(0);
    }

    @Transactional(readOnly = true)
    public AddonService findById(Long id) {
        return addonServiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy dịch vụ #" + id));
    }

    @Transactional
    public AddonService save(AddonService service) {
        service.setName(service.getName().trim());
        service.setUnit(service.getUnit().trim());
        return addonServiceRepository.save(service);
    }

    @Transactional
    public void toggleActive(Long id) {
        AddonService service = findById(id);
        service.setActive(!service.isActive());
        addonServiceRepository.save(service);
    }

    @Transactional
    public void delete(Long id) {
        AddonService service = findById(id);
        try {
            addonServiceRepository.delete(service);
            addonServiceRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessException("Không thể xóa dịch vụ '" + service.getName()
                    + "' vì đã xuất hiện trong hóa đơn đặt sân. Hãy tạm ẩn dịch vụ thay vì xóa.");
        }
    }
}
