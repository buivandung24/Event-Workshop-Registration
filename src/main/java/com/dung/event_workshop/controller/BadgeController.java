package com.dung.event_workshop.controller;

import com.dung.event_workshop.entity.Registration;
import com.dung.event_workshop.security.CustomUserDetails;
import com.dung.event_workshop.service.PdfService;
import com.dung.event_workshop.service.RegistrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/badge")
@RequiredArgsConstructor
public class BadgeController {

    private final PdfService pdfService;
    private final RegistrationService registrationService;

    /**
     * Tải badge PDF.
     * - USER: chỉ tải được badge của chính mình.
     * - ADMIN: tải được badge của bất kỳ ai.
     */
    @GetMapping("/download/{id}")
    public ResponseEntity<byte[]> downloadBadge(@PathVariable Long id,
                                                Authentication authentication) {

        Registration registration = registrationService.getRegistrationById(id);

        // Kiểm tra quyền: USER chỉ tải badge của mình
        if (authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            boolean isAdmin = userDetails.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            if (!isAdmin) {
                Long currentUserId = userDetails.getUser().getId();
                if (!registration.getUser().getId().equals(currentUserId)) {
                    return ResponseEntity.status(403).build();
                }
            }
        }

        // Generate PDF
        byte[] pdfBytes = pdfService.generateBadge(registration);

        // Tên file: badge-{id}-{fullName}.pdf
        String safeName = registration.getUser().getFullName()
                .replaceAll("[^a-zA-Z0-9_\\-]", "_");
        String filename = "badge-" + id + "-" + safeName + ".pdf";

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + filename + "\"")
                .body(pdfBytes);
    }
}