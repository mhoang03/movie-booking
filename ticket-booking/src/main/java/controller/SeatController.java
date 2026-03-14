package com.datve.ticket_booking.controller;

import com.datve.ticket_booking.entity.Booking;
import com.datve.ticket_booking.entity.Seat;
import com.datve.ticket_booking.entity.Showtime;
import com.datve.ticket_booking.repository.BookingRepository;
import com.datve.ticket_booking.repository.SeatRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/seats")
@CrossOrigin(origins = "*")
public class SeatController {

    private final SeatRepository seatRepository;
    private final BookingRepository bookingRepository;

    // Viết Constructor tay để nộp bài không bị lỗi Lombok
    public SeatController(SeatRepository seatRepository, BookingRepository bookingRepository) {
        this.seatRepository = seatRepository;
        this.bookingRepository = bookingRepository;
    }

    /**
     * 1. Lấy danh sách ghế theo ID suất chiếu
     */
    @GetMapping("/showtime/{showtimeId}")
    public ResponseEntity<List<Seat>> getSeatsByShowtime(@PathVariable Long showtimeId) {
        List<Seat> seats = seatRepository.findByShowtimeId(showtimeId);
        return ResponseEntity.ok(seats);
    }

    /**
     * 2. API Đặt ghế & Trả về Hóa đơn
     */
    @PutMapping("/book/{seatId}")
    @Transactional
    public ResponseEntity<?> bookSeat(
            @PathVariable Long seatId,
            @RequestParam String name,
            @RequestParam String phone) {

        Optional<Seat> seatOptional = seatRepository.findById(seatId);
        if (seatOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Lỗi: Không tìm thấy ghế!");
        }

        Seat seat = seatOptional.get();
        if (Boolean.TRUE.equals(seat.getIsBooked())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Ghế này đã có người đặt!");
        }

        // 1. Cập nhật trạng thái ghế
        seat.setIsBooked(true);
        seatRepository.save(seat);

        // 2. Tạo bản ghi Booking
        Booking booking = new Booking();
        booking.setCustomerName(name);
        booking.setCustomerPhone(phone);
        booking.setBookingTime(LocalDateTime.now());
        booking.setSeat(seat);
        Booking savedBooking = bookingRepository.save(booking);

        // 3. Lấy thông tin suất chiếu để làm hóa đơn
        Showtime st = seat.getShowtime();

        // 4. Đóng gói thông tin Hóa đơn trả về JSON
        Map<String, Object> invoice = new HashMap<>();
        invoice.put("bookingId", savedBooking.getId());
        invoice.put("customerName", name);
        invoice.put("customerPhone", phone);
        invoice.put("movieTitle", st.getMovie().getTitle());
        invoice.put("roomName", st.getRoomName());
        invoice.put("seatNumber", seat.getSeatNumber());
        invoice.put("startTime", st.getStartTime());
        invoice.put("price", st.getTicketPrice());
        invoice.put("bookingTime", savedBooking.getBookingTime());

        return ResponseEntity.ok(invoice);
    }

    /**
     * 3. Lấy toàn bộ đơn hàng (Dùng cho trang Admin)
     */
    @GetMapping("/bookings")
    public ResponseEntity<List<Booking>> getAllBookings() {
        return ResponseEntity.ok(bookingRepository.findAll());
    }
}