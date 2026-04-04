package com.dung.event_workshop.service;

import com.dung.event_workshop.dto.RegisterDto;
import com.dung.event_workshop.entity.User;
import com.dung.event_workshop.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // ── Đăng ký tài khoản mới ────────────────────────────────────

    /**
     * Kiểm tra hợp lệ và tạo User mới từ RegisterDto.
     * Ném IllegalArgumentException nếu dữ liệu vi phạm ràng buộc
     * để controller bắt và hiển thị thông báo lỗi.
     */
    public User register(RegisterDto dto) {

        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Mật khẩu xác nhận không khớp!");
        }

        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("Tên đăng nhập đã được sử dụng!");
        }

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email đã được sử dụng!");
        }

        User newUser = User.builder()
                .username(dto.getUsername())
                .password(passwordEncoder.encode(dto.getPassword()))
                .email(dto.getEmail())
                .fullName(dto.getFullName())
                .professionalTitle(dto.getProfessionalTitle())
                .companyName(dto.getCompanyName())
                .role("USER")
                .enabled(true)
                .build();

        return userRepository.save(newUser);
    }

    // ── Truy vấn ─────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        List<User> users = userRepository.findAll();
        for (User u : users) {
            Hibernate.initialize(u.getRegistrations());
        }
        return users;
    }

    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user #" + id));
    }

    // ── Khoá / mở khoá tài khoản (Admin) ─────────────────────────

    /**
     * Toggle trạng thái enabled của user.
     * @return User sau khi cập nhật (để controller lấy tên hiển thị thông báo)
     */
    public User toggleUserStatus(Long id) {
        User user = getUserById(id);
        user.setEnabled(!user.isEnabled());
        return userRepository.save(user);
    }
}