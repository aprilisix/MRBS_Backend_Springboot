package com.example.booking_service.booking;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService svc;

    public BookingController(BookingService svc) {
        this.svc = svc;
    }

    /* =======================
       GET ALL
    ======================= */
    @GetMapping
    public ResponseEntity<?> list() {
        return ResponseEntity.ok(svc.listAll());
    }

    /* =======================
       GET ONE
    ======================= */
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(svc.get(id));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(404)
                    .body(Map.of("message", "Booking not found"));
        }
    }

    /* =======================
       CREATE
    ======================= */
    @PostMapping
    public ResponseEntity<?> create(
            @Valid @RequestBody BookingDtos.CreateBookingRequest req
    ) {
        try {
            return ResponseEntity.status(201).body(svc.create(req));
        } catch (RuntimeException ex) {

            String msg = ex.getMessage();

            if ("TIME_OVERLAP".equals(msg)) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "ช่วงเวลานี้ถูกจองแล้ว"));
            }

            if ("INVALID_TIME_RANGE".equals(msg)) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "ช่วงเวลาไม่ถูกต้อง"));
            }

            return ResponseEntity.badRequest()
                    .body(Map.of("message", msg));
        }
    }

    /* =======================
       UPDATE STATUS (admin)
    ======================= */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody BookingDtos.UpdateBookingStatusRequest req
    ) {
        try {
            return ResponseEntity.ok(
                    svc.updateStatus(id, req.getStatus())
            );
        } catch (RuntimeException ex) {
            return ResponseEntity.status(404)
                    .body(Map.of("message", "Booking not found"));
        }
    }

    /* =======================
       DELETE
    ======================= */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            svc.delete(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException ex) {
            return ResponseEntity.status(404)
                    .body(Map.of("message", "Booking not found"));
        }
    }
}
