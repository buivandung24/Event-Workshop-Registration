package com.dung.event_workshop.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionDto {

    private Long id;
    private String title;
    private String track;
    private String roomNumber;
    private String speakerName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    // Thông tin bổ sung cho view
    private String timeDisplay;   // Ví dụ: "09:00 - 10:30"
}