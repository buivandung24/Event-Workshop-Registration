package com.dung.event_workshop.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionSelectionDto {

    private String track;                    // TECHNICAL hoặc MANAGEMENT

    private boolean fullTrack;               // true = chọn Full Track

    private List<Long> selectedSessionIds;   // Danh sách ID session người dùng chọn thủ công
}