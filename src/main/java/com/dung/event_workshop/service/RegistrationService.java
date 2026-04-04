package com.dung.event_workshop.service;

import com.dung.event_workshop.dto.CartDto;
import com.dung.event_workshop.dto.RegistrationFormDto;
import com.dung.event_workshop.dto.SessionSelectionDto;
import com.dung.event_workshop.entity.Registration;
import com.dung.event_workshop.entity.Session;
import com.dung.event_workshop.entity.User;
import com.dung.event_workshop.repository.RegistrationRepository;
import com.dung.event_workshop.repository.UserRepository;
import com.dung.event_workshop.util.PriceCalculator;
import com.dung.event_workshop.util.TimeConflictChecker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final UserRepository userRepository;
    private final SessionService sessionService;
    private final AddOnService addOnService;

    // Tạo Registration mới từ form
    public Registration createRegistration(RegistrationFormDto formDto, 
                                           SessionSelectionDto selectionDto, 
                                           List<Long> selectedAddOnIds,
                                           User user) {

        // Nếu chọn Full Track thì load toàn bộ sessions của track đó
        List<Session> selectedSessions;
        if (selectionDto.isFullTrack()) {
            selectedSessions = sessionService.getSessionsByTrack(selectionDto.getTrack());
        } else {
            selectedSessions = sessionService.findSessionsByIds(selectionDto.getSelectedSessionIds());
        }

        List<com.dung.event_workshop.entity.AddOn> selectedAddOns = addOnService.findAddOnsByIds(selectedAddOnIds);

        // Kiểm tra conflict thời gian (chỉ khi chọn thủ công)
        if (!selectionDto.isFullTrack() && TimeConflictChecker.hasConflict(selectedSessions)) {
            throw new RuntimeException("Có xung đột thời gian giữa các session. Vui lòng chọn lại!");
        }

        // Tính tổng tiền (track price + addons)
        BigDecimal totalPrice = PriceCalculator.calculateTotal(selectedSessions, selectedAddOns, selectionDto.getTrack());

        // Tạo Registration
        Registration registration = Registration.builder()
                .user(user)
                .registrationDate(LocalDateTime.now())
                .trackChosen(selectionDto.getTrack())
                .totalPrice(totalPrice)
                .status("COMPLETED")
                .sessions(selectedSessions)
                .addOns(selectedAddOns)
                .build();

        return registrationRepository.save(registration);
    }

    // Lấy Registration theo User
    public List<Registration> getRegistrationsByUser(User user) {
        return registrationRepository.findByUser(user);
    }

    // Lấy Registration theo ID
    public Registration getRegistrationById(Long id) {
        return registrationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đăng ký!"));
    }

    // Chuyển Registration thành CartDto để hiển thị
    public CartDto convertToCartDto(Registration registration) {
        List<Session> sessions = registration.getSessions();
        List<com.dung.event_workshop.entity.AddOn> addOns = registration.getAddOns();

        return CartDto.builder()
                .registrationId(registration.getId())
                .fullName(registration.getUser().getFullName())
                .professionalTitle(registration.getUser().getProfessionalTitle())
                .companyName(registration.getUser().getCompanyName())
                .email(registration.getUser().getEmail())
                .trackChosen(registration.getTrackChosen())
                .selectedSessions(sessionService.convertToDto(sessions))
                .selectedAddOns(addOnService.convertToDto(addOns))
                .totalPrice(registration.getTotalPrice())
                .hasTimeConflict(TimeConflictChecker.hasConflict(sessions))
                .build();
    }
}