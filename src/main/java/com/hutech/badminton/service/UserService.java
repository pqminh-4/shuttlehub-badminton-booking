package com.hutech.badminton.service;

import com.hutech.badminton.dto.ProfileForm;
import com.hutech.badminton.dto.RegisterForm;
import com.hutech.badminton.exception.BusinessException;
import com.hutech.badminton.exception.ResourceNotFoundException;
import com.hutech.badminton.model.User;
import com.hutech.badminton.model.enums.Role;
import com.hutech.badminton.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng #" + id));
    }

    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản: " + username));
    }

    @Transactional
    public User registerCustomer(RegisterForm form) {
        String cleanUsername = form.getUsername().trim().toLowerCase();
        String cleanEmail = form.getEmail().trim().toLowerCase();

        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new BusinessException("Mật khẩu xác nhận không khớp.");
        }
        if (userRepository.existsByUsernameIgnoreCase(cleanUsername)) {
            throw new BusinessException("Tên đăng nhập '" + cleanUsername + "' đã được sử dụng.");
        }
        if (userRepository.existsByEmailIgnoreCase(cleanEmail)) {
            throw new BusinessException("Email '" + cleanEmail + "' đã được đăng ký tài khoản.");
        }

        User user = new User(
                cleanUsername,
                passwordEncoder.encode(form.getPassword()),
                form.getFullName().trim(),
                cleanEmail,
                form.getPhone().trim(),
                Role.CUSTOMER
        );
        return userRepository.save(user);
    }

    @Transactional
    public User updateProfile(Long userId, ProfileForm form) {
        User user = findById(userId);
        String cleanEmail = form.getEmail().trim().toLowerCase();

        userRepository.findByEmailIgnoreCase(cleanEmail).ifPresent(existing -> {
            if (!existing.getId().equals(userId)) {
                throw new BusinessException("Email '" + cleanEmail + "' đã thuộc về tài khoản khác.");
            }
        });

        user.setFullName(form.getFullName().trim());
        user.setEmail(cleanEmail);
        user.setPhone(form.getPhone().trim());

        if (form.getNewPassword() != null && !form.getNewPassword().isBlank()) {
            if (form.getNewPassword().length() < 6) {
                throw new BusinessException("Mật khẩu mới phải có ít nhất 6 ký tự.");
            }
            user.setPasswordHash(passwordEncoder.encode(form.getNewPassword()));
        }
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public Page<User> searchUsers(String keyword, Role role, Pageable pageable) {
        String cleanKw = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        return userRepository.searchUsers(cleanKw, role, pageable);
    }

    @Transactional
    public void toggleEnabled(Long targetUserId, Long currentAdminId) {
        if (targetUserId.equals(currentAdminId)) {
            throw new BusinessException("Không thể tự khóa tài khoản quản trị viên đang đăng nhập.");
        }
        User user = findById(targetUserId);
        user.setEnabled(!user.isEnabled());
        userRepository.save(user);
    }

    @Transactional
    public void toggleRole(Long targetUserId, Long currentAdminId) {
        if (targetUserId.equals(currentAdminId)) {
            throw new BusinessException("Không thể tự thay đổi vai trò của chính mình.");
        }
        User user = findById(targetUserId);
        user.setRole(user.getRole() == Role.ADMIN ? Role.CUSTOMER : Role.ADMIN);
        userRepository.save(user);
    }
}
