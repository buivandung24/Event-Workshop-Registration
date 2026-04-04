package com.dung.event_workshop.service;

import com.dung.event_workshop.dto.SessionDto;
import com.dung.event_workshop.entity.Session;
import com.dung.event_workshop.repository.SessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SessionService {

    private final SessionRepository sessionRepository;

    // Lấy tất cả sessions
    public List<Session> getAllSessions() {
        return sessionRepository.findAll();
    }

    // Lấy sessions theo track
    public List<Session> getSessionsByTrack(String track) {
        return sessionRepository.findByTrack(track);
    }

    // Chuyển đổi Entity → DTO để hiển thị trên view
    public List<SessionDto> convertToDto(List<Session> sessions) {
        return sessions.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private SessionDto convertToDto(Session session) {
        String timeDisplay = session.getStartTime().toLocalTime() + " - " 
                           + session.getEndTime().toLocalTime();

        return SessionDto.builder()
                .id(session.getId())
                .title(session.getTitle())
                .track(session.getTrack())
                .roomNumber(session.getRoomNumber())
                .speakerName(session.getSpeakerName())
                .startTime(session.getStartTime())
                .endTime(session.getEndTime())
                .timeDisplay(timeDisplay)
                .build();
    }

    // Lấy danh sách session theo danh sách ID
    public List<Session> findSessionsByIds(List<Long> sessionIds) {
        if (sessionIds == null || sessionIds.isEmpty()) {
            return List.of();
        }
        return sessionRepository.findAllByIdIn(sessionIds);
    }
}