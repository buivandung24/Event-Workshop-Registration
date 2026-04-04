package com.dung.event_workshop.repository;

import com.dung.event_workshop.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {

    // Lấy tất cả session theo track
    List<Session> findByTrack(String track);

    // Tìm session theo danh sách ID (dùng khi lưu registration)
    List<Session> findAllByIdIn(List<Long> ids);
}
