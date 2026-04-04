package com.dung.event_workshop.config;

import com.dung.event_workshop.entity.AddOn;
import com.dung.event_workshop.entity.Session;
import com.dung.event_workshop.entity.User;
import com.dung.event_workshop.repository.AddOnRepository;
import com.dung.event_workshop.repository.SessionRepository;
import com.dung.event_workshop.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final SessionRepository sessionRepository;
    private final AddOnRepository addOnRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {

        // ==================== 1. TẠO SESSIONS ====================
        if (sessionRepository.count() == 0) {
            System.out.println("Đang seed dữ liệu Sessions...");

            // Technical Track - 4 sessions
            Session tech1 = Session.builder()
                    .title("Introduction to Spring Boot")
                    .track("TECHNICAL")
                    .roomNumber("A101")
                    .speakerName("Nguyễn Văn An")
                    .startTime(LocalDateTime.of(2026, 4, 15, 9, 0))
                    .endTime(LocalDateTime.of(2026, 4, 15, 10, 30))
                    .capacity(50)
                    .build();

            Session tech2 = Session.builder()
                    .title("Microservices Architecture")
                    .track("TECHNICAL")
                    .roomNumber("A102")
                    .speakerName("Trần Thị Bình")
                    .startTime(LocalDateTime.of(2026, 4, 15, 11, 0))
                    .endTime(LocalDateTime.of(2026, 4, 15, 12, 30))
                    .capacity(40)
                    .build();

            Session tech3 = Session.builder()
                    .title("REST API Best Practices")
                    .track("TECHNICAL")
                    .roomNumber("A101")
                    .speakerName("Lê Văn Cường")
                    .startTime(LocalDateTime.of(2026, 4, 15, 14, 0))
                    .endTime(LocalDateTime.of(2026, 4, 15, 15, 30))
                    .capacity(50)
                    .build();

            Session tech4 = Session.builder()
                    .title("Database Optimization with JPA")
                    .track("TECHNICAL")
                    .roomNumber("A103")
                    .speakerName("Phạm Thị Dung")
                    .startTime(LocalDateTime.of(2026, 4, 15, 16, 0))
                    .endTime(LocalDateTime.of(2026, 4, 15, 17, 30))
                    .capacity(35)
                    .build();

            // Management Track - 3 sessions
            Session mgmt1 = Session.builder()
                    .title("Leadership in Tech Teams")
                    .track("MANAGEMENT")
                    .roomNumber("B201")
                    .speakerName("Hoàng Văn Em")
                    .startTime(LocalDateTime.of(2026, 4, 15, 9, 0))
                    .endTime(LocalDateTime.of(2026, 4, 15, 10, 30))
                    .capacity(60)
                    .build();

            Session mgmt2 = Session.builder()
                    .title("Project Management with Agile")
                    .track("MANAGEMENT")
                    .roomNumber("B202")
                    .speakerName("Vũ Thị Giang")
                    .startTime(LocalDateTime.of(2026, 4, 15, 11, 0))
                    .endTime(LocalDateTime.of(2026, 4, 15, 12, 30))
                    .capacity(55)
                    .build();

            Session mgmt3 = Session.builder()
                    .title("Stakeholder Communication")
                    .track("MANAGEMENT")
                    .roomNumber("B201")
                    .speakerName("Đặng Văn Hùng")
                    .startTime(LocalDateTime.of(2026, 4, 15, 14, 0))
                    .endTime(LocalDateTime.of(2026, 4, 15, 15, 30))
                    .capacity(50)
                    .build();

            sessionRepository.saveAll(List.of(tech1, tech2, tech3, tech4, mgmt1, mgmt2, mgmt3));
            System.out.println("✅ Đã tạo 7 Sessions thành công!");
        }

        // ==================== 2. TẠO ADDONS ====================
        if (addOnRepository.count() == 0) {
            System.out.println("Đang seed dữ liệu AddOns...");

            AddOn lunch = AddOn.builder()
                    .name("Networking Lunch")
                    .price(new BigDecimal("500000"))
                    .description("Bữa trưa networking với các chuyên gia")
                    .build();

            AddOn vip = AddOn.builder()
                    .name("VIP Meet & Greet")
                    .price(new BigDecimal("1000000"))
                    .description("Gặp gỡ trực tiếp với speakers trong 30 phút")
                    .build();

            addOnRepository.saveAll(List.of(lunch, vip));
            System.out.println("✅ Đã tạo 2 AddOns thành công!");
        }

        // ==================== 3. TẠO USER ADMIN (để test) ====================
        if (userRepository.count() == 0) {
            System.out.println("Đang tạo User Admin...");

            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .email("admin@event.com")
                    .fullName("Administrator")
                    .professionalTitle("Event Organizer")
                    .companyName("Event Workshop")
                    .role("ADMIN")
                    .enabled(true)
                    .build();

            User testUser = User.builder()
                    .username("user")
                    .password(passwordEncoder.encode("user123"))
                    .email("user@gmail.com")
                    .fullName("Nguyễn Văn Test")
                    .professionalTitle("Software Engineer")
                    .companyName("Tech Corp")
                    .role("USER")
                    .enabled(true)
                    .build();

            userRepository.saveAll(List.of(admin, testUser));
            System.out.println("✅ Đã tạo User Admin và User Test thành công!");
        }
    }
}
