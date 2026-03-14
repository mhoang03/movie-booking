package com.datve.ticket_booking.repository;

import com.datve.ticket_booking.entity.Showtime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {

    // THÊM DÒNG NÀY VÀO:
    // Spring Boot sẽ tự hiểu là tìm trong bảng showtimes cột movie_id
    List<Showtime> findByMovieId(Long movieId);

}