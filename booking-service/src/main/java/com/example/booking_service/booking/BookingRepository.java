package com.example.booking_service.booking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByRoomIdAndDateAndStatusNot(
            Long roomId,
            LocalDate date,
            BookingStatus status
    );

    @Query("""
        select b from Booking b
        where b.roomId = :roomId
          and b.date = :date
          and b.status <> com.example.booking_service.booking.BookingStatus.canceled
          and not (
                :end <= b.startTime
             or :start >= b.endTime
          )
    """)
    List<Booking> findOverlappingBookings(
            @Param("roomId") Long roomId,
            @Param("date") LocalDate date,
            @Param("start") LocalTime start,
            @Param("end") LocalTime end
    );
}
