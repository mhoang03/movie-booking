package com.datve.ticket_booking.entity;

// THÊM CÁC DÒNG IMPORT NÀY ĐỂ FIX LỖI "CANNOT FIND SYMBOL"
import com.datve.ticket_booking.entity.Movie;
import com.datve.ticket_booking.entity.Seat;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "showtimes")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Showtime {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "movie_id", nullable = false)
    @JsonIgnoreProperties({"showtimes", "description"})
    private Movie movie;

    @Column(nullable = false)
    private String roomName;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private Double ticketPrice;

    @OneToMany(mappedBy = "showtime", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties("showtime")
    private List<Seat> seats;

    // Hàm getter tường minh để đảm bảo Controller luôn gọi được kể cả khi Lombok chưa load xong
    public Movie getMovie() {
        return this.movie;
    }
}