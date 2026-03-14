package com.datve.ticket_booking.controller;

import com.datve.ticket_booking.entity.Booking;
import com.datve.ticket_booking.entity.Seat;
import com.datve.ticket_booking.repository.BookingRepository;
import com.datve.ticket_booking.repository.SeatRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin("*")
public class BookingController {

    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;

    public BookingController(BookingRepository bookingRepository, SeatRepository seatRepository) {
        this.bookingRepository = bookingRepository;
        this.seatRepository = seatRepository;
    }

    /**
     * 1. API LẤY TẤT CẢ VÉ (Dành cho Admin - MỚI THÊM)
     * Giải quyết lỗi 405 Method Not Allowed ở trang Admin
     */
    @GetMapping
    public ResponseEntity<List<Booking>> getAllBookings() {
        // Lấy tất cả và sắp xếp vé mới nhất lên đầu
        List<Booking> allBookings = bookingRepository.findAll();
        allBookings.sort((b1, b2) -> b2.getBookingTime().compareTo(b1.getBookingTime()));
        return ResponseEntity.ok(allBookings);
    }

    /**
     * 2. API ĐẶT VÉ: Đã cập nhật để lưu User và Showtime
     */
    @PostMapping
    @Transactional
    public ResponseEntity<?> createBooking(@RequestBody Booking bookingRequest) {
        try {
            if (bookingRequest.getSeat() == null || bookingRequest.getSeat().getId() == null) {
                return ResponseEntity.badRequest().body("Thông tin ghế không hợp lệ!");
            }

            Seat seat = seatRepository.findById(bookingRequest.getSeat().getId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy ghế ID: " + bookingRequest.getSeat().getId()));

            if (Boolean.TRUE.equals(seat.getIsBooked())) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Ghế này vừa có người khác đặt mất rồi!");
            }

            // Cập nhật trạng thái ghế
            seat.setIsBooked(true);
            seatRepository.save(seat);

            // Hoàn thiện thông tin đơn hàng
            bookingRequest.setBookingTime(LocalDateTime.now());
            bookingRequest.setSeat(seat);
            bookingRequest.setShowtime(seat.getShowtime());

            Booking savedBooking = bookingRepository.save(bookingRequest);
            return ResponseEntity.ok(savedBooking);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi hệ thống: " + e.getMessage());
        }
    }

    /**
     * 3. API XEM LỊCH SỬ THEO USER ID
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Booking>> getHistoryByUserId(@PathVariable Long userId) {
        List<Booking> history = bookingRepository.findByUserIdOrderByBookingTimeDesc(userId);
        return ResponseEntity.ok(history);
    }

    /**
     * 4. API XEM LỊCH SỬ THEO TÊN
     */
    @GetMapping("/history/{name}")
    public ResponseEntity<List<Booking>> getHistoryByName(@PathVariable String name) {
        List<Booking> history = bookingRepository.findByCustomerName(name);
        history.sort((b1, b2) -> b2.getBookingTime().compareTo(b1.getBookingTime()));
        return ResponseEntity.ok(history);
    }
}