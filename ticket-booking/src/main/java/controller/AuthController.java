package com.datve.ticket_booking.controller;

import com.datve.ticket_booking.entity.User;
import com.datve.ticket_booking.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*") // Cho phép mọi nguồn truy cập để tránh lỗi CORS
public class AuthController {

    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * 1. API ĐĂNG KÝ: Thêm kiểm tra dữ liệu đầu vào
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        // Kiểm tra xem các trường có bị trống không
        if (user.getUsername() == null || user.getUsername().trim().isEmpty() ||
                user.getPassword() == null || user.getPassword().trim().isEmpty() ||
                user.getFullName() == null || user.getFullName().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Vui lòng điền đầy đủ tất cả các trường!");
        }

        // Kiểm tra trùng tên đăng nhập
        if (userRepository.existsByUsername(user.getUsername())) {
            return ResponseEntity.badRequest().body("Tên đăng nhập đã tồn tại!");
        }

        // Thiết lập mặc định
        user.setRole("USER");
        userRepository.save(user);

        return ResponseEntity.ok("Đăng ký tài khoản thành công! Mời bạn đăng nhập.");
    }

    /**
     * 2. API ĐĂNG NHẬP: Trả về thông báo chi tiết
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String username = credentials.get("username");
        String password = credentials.get("password");

        // Kiểm tra đầu vào
        if (username == null || password == null) {
            return ResponseEntity.badRequest().body("Thiếu tên đăng nhập hoặc mật khẩu!");
        }

        Optional<User> userOpt = userRepository.findByUsername(username);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // So sánh mật khẩu (Trong thực tế nên dùng BCrypt, nhưng demo dùng equals là OK)
            if (user.getPassword().equals(password)) {
                // Xóa password trước khi gửi về client để bảo mật
                user.setPassword(null);
                System.out.println("User [" + username + "] đăng nhập thành công với vai trò: " + user.getRole());
                return ResponseEntity.ok(user);
            }
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Sai tài khoản hoặc mật khẩu!");
    }
}