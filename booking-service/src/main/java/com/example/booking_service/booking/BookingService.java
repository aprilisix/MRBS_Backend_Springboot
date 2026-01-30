package com.example.booking_service.booking;

import com.example.booking_service.user.UserClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@Transactional
public class BookingService {

    private final BookingRepository repo;
    private final UserClient userClient;

    public BookingService(BookingRepository repo, UserClient userClient) {
        this.repo = repo;
        this.userClient = userClient;
    }

    private BookingDtos.BookingResponse toRes(
            Booking b,
            Map<Long, UserClient.UserSummary> userCache
    ) {
        BookingDtos.BookingResponse out = new BookingDtos.BookingResponse();

        out.setId(b.getId());
        out.setRoomId(b.getRoomId());
        out.setUserId(b.getUserId());

        out.setPurpose(b.getPurpose());
        out.setDate(b.getDate().toString());
        out.setTime(b.getStartTime() + " - " + b.getEndTime());
        out.setStatus(b.getStatus());

        out.setCreatedAt(b.getCreatedAt());
        out.setUpdatedAt(b.getUpdatedAt());

        try {
            UserClient.UserSummary user = userCache.get(b.getUserId());
            if (user == null) {
                user = userClient.getUserById(b.getUserId());
                if (user != null) userCache.put(b.getUserId(), user);
            }

            if (user != null) {
                out.setName(user.name());
                out.setEmail(user.email());
                out.setPhone(user.phone());
            }
        } catch (Exception ex) {
            log.warn("Fetch user failed: userId={} reason={}", b.getUserId(), ex.toString());
        }

        return out;
    }

    private BookingDtos.BookingResponse toRes(Booking b) {
        return toRes(b, new HashMap<>());
    }

    public List<BookingDtos.BookingResponse> listAll() {
        List<Booking> list = repo.findAll();
        Map<Long, UserClient.UserSummary> userCache = new HashMap<>();
        return list.stream().map(b -> toRes(b, userCache)).toList();
    }

    public BookingDtos.BookingResponse get(Long id) {
        Booking b = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("BOOKING_NOT_FOUND"));
        return toRes(b);
    }

    public BookingDtos.BookingResponse create(BookingDtos.CreateBookingRequest req) {
        // 1) เอา email จาก JWT
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            throw new RuntimeException("UNAUTHORIZED");
        }
        String email = auth.getName();

        // 2) ไปดึง user จาก user-service (internal by-email)
        UserClient.UserSummary me;
        try {
            me = userClient.getByEmail(email);
        } catch (Exception ex) {
            log.warn("Fetch user(by-email) failed: email={} reason={}", email, ex.toString());
            throw new RuntimeException("USER_SERVICE_ERROR");
        }
        if (me == null || me.id() == null) {
            throw new RuntimeException("USER_NOT_FOUND");
        }

        LocalDate date = LocalDate.parse(req.getDate());
        LocalTime start = LocalTime.parse(req.getStart());
        LocalTime end = LocalTime.parse(req.getEnd());

        if (!end.isAfter(start)) {
            throw new RuntimeException("INVALID_TIME_RANGE");
        }

        boolean overlap = !repo.findOverlappingBookings(
                req.getRoomId(),
                date,
                start,
                end
        ).isEmpty();

        if (overlap) {
            throw new RuntimeException("TIME_OVERLAP");
        }

        Booking booking = Booking.builder()
                .roomId(req.getRoomId())
                .userId(me.id()) // เอามาจาก JWT->email->internal user-service
                .date(date)
                .startTime(start)
                .endTime(end)
                .purpose(req.getPurpose())
                .status(BookingStatus.waiting)
                .build();

        booking = repo.save(booking);

        log.info("Create booking id={} userId={} roomId={} date={} {}-{} status={}",
                booking.getId(),
                booking.getUserId(),
                booking.getRoomId(),
                booking.getDate(),
                booking.getStartTime(),
                booking.getEndTime(),
                booking.getStatus()
        );

        return toRes(booking);
    }

    public BookingDtos.BookingResponse updateStatus(Long id, BookingStatus status) {
        Booking b = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("BOOKING_NOT_FOUND"));

        b.setStatus(status);
        b = repo.save(b);

        log.info("Update booking status id={} -> {}", b.getId(), b.getStatus());
        return toRes(b);
    }

    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new RuntimeException("BOOKING_NOT_FOUND");
        }
        repo.deleteById(id);
        log.warn("Delete booking id={}", id);
    }
}
