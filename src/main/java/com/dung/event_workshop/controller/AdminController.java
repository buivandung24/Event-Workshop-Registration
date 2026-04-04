package com.dung.event_workshop.controller;

import com.dung.event_workshop.entity.Registration;
import com.dung.event_workshop.entity.Session;
import com.dung.event_workshop.entity.User;
import com.dung.event_workshop.repository.RegistrationRepository;
import com.dung.event_workshop.repository.SessionRepository;
import com.dung.event_workshop.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final RegistrationRepository registrationRepository;
    private final SessionRepository sessionRepository;
    private final UserService userService;

    // =========================================================
    // DASHBOARD — thống kê tổng quan
    // =========================================================
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        long totalUsers         = userService.getAllUsers().size();
        long totalRegistrations = registrationRepository.count();
        long totalSessions      = sessionRepository.count();

        List<Registration> recentRegistrations =
                registrationRepository.findAll()
                        .stream()
                        .sorted((a, b) -> b.getRegistrationDate()
                                           .compareTo(a.getRegistrationDate()))
                        .limit(5)
                        .toList();

        model.addAttribute("totalUsers",          totalUsers);
        model.addAttribute("totalRegistrations",  totalRegistrations);
        model.addAttribute("totalSessions",       totalSessions);
        model.addAttribute("recentRegistrations", recentRegistrations);

        return "admin/dashboard";
    }

    // =========================================================
    // REGISTRATIONS — danh sách tất cả đăng ký
    // =========================================================
    @GetMapping("/registrations")
    public String listRegistrations(Model model) {
        List<Registration> registrations = registrationRepository.findAll()
                .stream()
                .sorted((a, b) -> b.getRegistrationDate()
                                   .compareTo(a.getRegistrationDate()))
                .toList();

        model.addAttribute("registrations", registrations);
        return "admin/registrations";
    }

    // Chi tiết 1 đăng ký
    @GetMapping("/registrations/{id}")
    public String registrationDetail(@PathVariable Long id, Model model) {
        Registration registration = registrationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đăng ký #" + id));

        model.addAttribute("registration", registration);
        return "admin/registration-detail";
    }

    // =========================================================
    // USERS — danh sách người dùng
    // =========================================================
    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "admin/users";
    }

    // Khoá / mở khoá tài khoản
    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable Long id,
                             RedirectAttributes redirectAttributes) {
        User user = userService.toggleUserStatus(id);
        String msg = user.isEnabled() ? "Đã mở khoá tài khoản: " : "Đã khoá tài khoản: ";
        redirectAttributes.addFlashAttribute("successMsg", msg + user.getFullName());
        return "redirect:/admin/users";
    }

    // =========================================================
    // SESSIONS — danh sách sessions
    // =========================================================
    @GetMapping("/sessions")
    public String listSessions(Model model) {
        List<Session> sessions = sessionRepository.findAll()
                .stream()
                .sorted((a, b) -> a.getStartTime().compareTo(b.getStartTime()))
                .toList();

        model.addAttribute("sessions", sessions);
        return "admin/sessions";
    }
}