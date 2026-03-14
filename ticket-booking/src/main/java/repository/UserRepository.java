package com.datve.ticket_booking.repository;

import com.datve.ticket_booking.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // THÊM DÒNG NÀY: Để lấy đối tượng User dựa trên username
    Optional<User> findByUsername(String username);

    // DÒNG NÀY CŨ: Dùng để kiểm tra tên đăng nhập đã tồn tại chưa
    boolean existsByUsername(String username);
}