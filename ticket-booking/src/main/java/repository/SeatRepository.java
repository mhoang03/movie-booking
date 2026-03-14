package com.datve.ticket_booking.repository;

import com.datve.ticket_booking.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {

    // 1. Lấy danh sách ghế theo Suất chiếu (Dùng cho trang chọn ghế seats.html)
    List<Seat> findByShowtimeId(Long showtimeId);

    // 2. Tìm danh sách ghế trống của một suất chiếu (Dùng để kiểm tra trước khi đặt)
    List<Seat> findByShowtimeIdAndIsBookedFalse(Long showtimeId);

    // 3. Đếm số lượng ghế đã được đặt trong một suất chiếu (Dùng cho báo cáo Admin)
    long countByShowtimeIdAndIsBookedTrue(Long showtimeId);

    // 4. Xóa tất cả ghế của một suất chiếu (Dùng khi Admin muốn reset suất chiếu)
    void deleteByShowtimeId(Long showtimeId);
}