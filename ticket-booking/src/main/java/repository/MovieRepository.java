package com.datve.ticket_booking.repository;

import com.datve.ticket_booking.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {

    // 1. Tìm kiếm phim theo tên hoặc thể loại (Không phân biệt hoa thường)
    // Giúp chức năng filter ở trang chủ index.html chạy mượt hơn
    @Query("SELECT m FROM Movie m WHERE " +
            "LOWER(m.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(m.genre) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Movie> searchMovies(@Param("keyword") String keyword);

    // 2. Kiểm tra xem phim có tồn tại theo tên không (Để Admin tránh thêm trùng)
    boolean existsByTitle(String title);
}