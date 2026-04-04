package com.dung.event_workshop.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartDto {

    private Long registrationId;           // Nếu đã lưu tạm

    private String fullName;
    private String professionalTitle;
    private String companyName;
    private String email;
    private String trackChosen;

    private List<SessionDto> selectedSessions;
    private List<AddOnDto> selectedAddOns;

    private BigDecimal totalPrice;

    private boolean hasTimeConflict;
}