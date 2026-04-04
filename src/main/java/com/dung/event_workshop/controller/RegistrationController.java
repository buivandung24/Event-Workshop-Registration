package com.dung.event_workshop.controller;

import com.dung.event_workshop.dto.CartDto;
import com.dung.event_workshop.dto.RegistrationFormDto;
import com.dung.event_workshop.dto.SessionSelectionDto;
import com.dung.event_workshop.entity.Registration;
import com.dung.event_workshop.entity.User;
import com.dung.event_workshop.service.AddOnService;
import com.dung.event_workshop.service.RegistrationService;
import com.dung.event_workshop.service.SessionService;
import com.dung.event_workshop.security.CustomUserDetails;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/registration")
@RequiredArgsConstructor
public class RegistrationController {

    private final SessionService sessionService;
    private final RegistrationService registrationService;
    private final AddOnService addOnService;

    // =========================================================
    // BƯỚC 1: Nhập thông tin cá nhân
    // =========================================================
    @GetMapping("/step1")
    public String step1(Model model, HttpSession httpSession) {
        // Nếu đã có data từ lần trước thì pre-fill lại form
        RegistrationFormDto existing = (RegistrationFormDto) httpSession.getAttribute("registrationForm");
        model.addAttribute("form", existing != null ? existing : new RegistrationFormDto());
        return "registration/step1-personal";
    }

    @PostMapping("/step1")
    public String submitStep1(@ModelAttribute("form") RegistrationFormDto formDto,
                              HttpSession httpSession,
                              RedirectAttributes redirectAttributes) {

        // Lưu form vào HTTP session để dùng ở các bước sau
        httpSession.setAttribute("registrationForm", formDto);

        // Redirect sang step2, truyền track qua URL
        return "redirect:/registration/step2?track=" + formDto.getTrack();
    }

    // =========================================================
    // BƯỚC 2: Chọn session
    // =========================================================
    @GetMapping("/step2")
    public String step2(@RequestParam String track, Model model, HttpSession httpSession) {

        // Nếu chưa có form ở session thì quay về step1
        if (httpSession.getAttribute("registrationForm") == null) {
            return "redirect:/registration/step1";
        }

        model.addAttribute("track", track);
        model.addAttribute("sessions", sessionService.convertToDto(
                sessionService.getSessionsByTrack(track)));
        SessionSelectionDto selection = new SessionSelectionDto();
        selection.setTrack(track);
        model.addAttribute("selection", selection);

        return "registration/step2-sessions";
    }

    @PostMapping("/step2")
    public String submitStep2(@ModelAttribute SessionSelectionDto selectionDto,
                              HttpSession httpSession) {

        // Đảm bảo track được set vào selectionDto (lấy từ form nếu cần)
        if (selectionDto.getTrack() == null || selectionDto.getTrack().isBlank()) {
            RegistrationFormDto formDto = (RegistrationFormDto) httpSession.getAttribute("registrationForm");
            if (formDto != null) {
                selectionDto.setTrack(formDto.getTrack());
            }
        }

        // Lưu lựa chọn session vào HTTP session
        httpSession.setAttribute("sessionSelection", selectionDto);

        return "redirect:/registration/cart";
    }

    // =========================================================
    // CART: Hiển thị giỏ hàng + chọn AddOn
    // =========================================================
    @GetMapping("/cart")
    public String viewCart(Model model,
                           Authentication authentication,
                           HttpSession httpSession) {

        // Kiểm tra đủ data từ các bước trước
        RegistrationFormDto formDto = (RegistrationFormDto) httpSession.getAttribute("registrationForm");
        SessionSelectionDto selectionDto = (SessionSelectionDto) httpSession.getAttribute("sessionSelection");

        if (formDto == null || selectionDto == null) {
            return "redirect:/registration/step1";
        }

        User user = getCurrentUser(authentication);

        // Xây dựng CartDto từ data trong HTTP session để preview
        CartDto cart = buildCartPreview(formDto, selectionDto, user);
        model.addAttribute("cart", cart);
        model.addAttribute("allAddOns", addOnService.convertToDto(addOnService.getAllAddOns()));

        return "registration/cart";
    }

    // =========================================================
    // COMPLETE: Hoàn tất đăng ký
    // =========================================================
    @PostMapping("/complete")
    public String completeRegistration(@RequestParam(required = false) List<Long> addOnIds,
                                       Authentication authentication,
                                       HttpSession httpSession,
                                       RedirectAttributes redirectAttributes) {

        RegistrationFormDto formDto = (RegistrationFormDto) httpSession.getAttribute("registrationForm");
        SessionSelectionDto selectionDto = (SessionSelectionDto) httpSession.getAttribute("sessionSelection");

        if (formDto == null || selectionDto == null) {
            return "redirect:/registration/step1";
        }

        User user = getCurrentUser(authentication);

        // Tạo Registration thật vào database
        Registration registration = registrationService.createRegistration(
                formDto,
                selectionDto,
                addOnIds != null ? addOnIds : List.of(),
                user
        );

        // Xóa data tạm khỏi HTTP session sau khi hoàn tất
        httpSession.removeAttribute("registrationForm");
        httpSession.removeAttribute("sessionSelection");

        // Truyền registrationId sang trang success
        redirectAttributes.addFlashAttribute("registrationId", registration.getId());
        redirectAttributes.addFlashAttribute("message", "Đăng ký thành công!");

        return "redirect:/registration/success";
    }

    @GetMapping("/success")
    public String success(Model model) {
        // message và registrationId được truyền qua Flash Attribute từ completeRegistration
        return "registration/success";
    }

    // =========================================================
    // HELPER METHODS
    // =========================================================

    // Lấy User từ Authentication (đã fix: cast đúng qua CustomUserDetails)
    private User getCurrentUser(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            return userDetails.getUser();
        }
        throw new RuntimeException("User not authenticated");
    }

    // Xây dựng CartDto preview từ HTTP session (chưa lưu DB)
    private CartDto buildCartPreview(RegistrationFormDto formDto,
                                     SessionSelectionDto selectionDto,
                                     User user) {

        // Nếu fullTrack thì load toàn bộ sessions theo track, ngược lại load theo ID đã chọn
        List<com.dung.event_workshop.entity.Session> sessions;
        if (selectionDto.isFullTrack()) {
            sessions = sessionService.getSessionsByTrack(selectionDto.getTrack());
        } else {
            sessions = sessionService.findSessionsByIds(selectionDto.getSelectedSessionIds());
        }

        // Tính giá tạm (chưa có addon — addon chọn ở cart, chưa biết lúc preview)
        java.math.BigDecimal trackPrice =
                com.dung.event_workshop.util.PriceCalculator.calculateTotal(
                        sessions, List.of(), selectionDto.getTrack());

        return CartDto.builder()
                .fullName(user.getFullName())
                .professionalTitle(user.getProfessionalTitle())
                .companyName(user.getCompanyName())
                .email(user.getEmail())
                .trackChosen(selectionDto.getTrack())
                .selectedSessions(sessionService.convertToDto(sessions))
                .selectedAddOns(List.of())   // AddOn chưa chọn ở bước này
                .totalPrice(trackPrice)      // Giá track, addon cộng thêm khi complete
                .hasTimeConflict(
                        com.dung.event_workshop.util.TimeConflictChecker.hasConflict(sessions))
                .build();
    }
}