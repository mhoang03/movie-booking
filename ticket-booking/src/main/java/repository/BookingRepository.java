package com.datve.ticket_booking.repository;

import com.datve.ticket_booking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    // 1. Tìm lịch sử đặt vé theo ID người dùng (Dùng cho trang history.html)
    // Sắp xếp theo thời gian đặt vé mới nhất lên trên
    List<Booking> findByUserIdOrderByBookingTimeDesc(Long userId);

    // 2. Tìm theo tên khách hàng (Nếu Hoàng vẫn muốn giữ lại để tìm kiếm thủ công)
    List<Booking> findByCustomerName(String customerName);
}