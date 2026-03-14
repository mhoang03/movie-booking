package com.datve.ticket_booking.controller;

import com.datve.ticket_booking.entity.Seat;
import com.datve.ticket_booking.entity.Showtime;
import com.datve.ticket_booking.repository.MovieRepository;
import com.datve.ticket_booking.repository.SeatRepository;
import com.datve.ticket_booking.repository.ShowtimeRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/showtimes")
@CrossOrigin("*")
public class ShowtimeController {

    private final ShowtimeRepository showtimeRepository;
    private final SeatRepository seatRepository;
    private final MovieRepository movieRepository;

    // Viết Constructor tay để không phụ thuộc vào Lombok
    public ShowtimeController(ShowtimeRepository showtimeRepository,
                              SeatRepository seatRepository,
                              MovieRepository movieRepository) {
        this.showtimeRepository = showtimeRepository;
        this.seatRepository = seatRepository;
        this.movieRepository = movieRepository;
    }

    // 1. Lấy tất cả suất chiếu
    @GetMapping
    public List<Showtime> getAllShowtimes() {
        return showtimeRepository.findAll();
    }

    // 2. Lấy suất chiếu theo Movie ID
    @GetMapping("/movie/{movieId}")
    public List<Showtime> getShowtimesByMovie(@PathVariable Long movieId) {
        return showtimeRepository.findByMovieId(movieId);
    }

    // 3. Lấy chi tiết 1 suất chiếu (Để đổ dữ liệu vào form Edit)
    @GetMapping("/{id}")
    public ResponseEntity<Showtime> getShowtimeById(@PathVariable Long id) {
        return showtimeRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 4. Thêm mới suất chiếu & TỰ ĐỘNG TẠO 40 GHẾ
    @PostMapping
    @Transactional
    public ResponseEntity<?> createShowtime(@RequestBody Showtime showtime) {
        if (showtime.getMovie() == null || !movieRepository.existsById(showtime.getMovie().getId())) {
            return ResponseEntity.badRequest().body("Lỗi: Phim không tồn tại!");
        }

        Showtime savedShowtime = showtimeRepository.save(showtime);

        String[] rows = {"A", "B", "C", "D"};
        for (String row : rows) {
            for (int i = 1; i <= 10; i++) {
                Seat seat = new Seat();
                seat.setSeatNumber(row + i);
                seat.setIsBooked(false);
                seat.setShowtime(savedShowtime);
                seatRepository.save(seat);
            }
        }
        return ResponseEntity.ok(savedShowtime);
    }

    /**
     * 5. CẬP NHẬT SUẤT CHIẾU (Chức năng EDIT mới)
     */
    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<?> updateShowtime(@PathVariable Long id, @RequestBody Showtime details) {
        return showtimeRepository.findById(id).map(showtime -> {
            showtime.setRoomName(details.getRoomName());
            showtime.setStartTime(details.getStartTime());
            showtime.setTicketPrice(details.getTicketPrice());
            // Lưu ý: Không cập nhật lại List<Seat> ở đây để tránh mất dữ liệu ghế đã đặt
            Showtime updated = showtimeRepository.save(showtime);
            return ResponseEntity.ok(updated);
        }).orElse(ResponseEntity.notFound().build());
    }

    // 6. Xóa suất chiếu
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> deleteShowtime(@PathVariable Long id) {
        if (!showtimeRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        showtimeRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}