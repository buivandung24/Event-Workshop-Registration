package com.dung.event_workshop.repository;

import com.dung.event_workshop.entity.Registration;
import com.dung.event_workshop.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    long countByUser_Id(Long userId);

    List<Registration> findByUser(User user);

    List<Registration> findByUserId(Long userId);

    // Tìm registration mới nhất của user
    Optional<Registration> findFirstByUserOrderByRegistrationDateDesc(User user);
}
