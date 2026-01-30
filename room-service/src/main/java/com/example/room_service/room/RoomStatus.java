package com.example.room_service.room;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum RoomStatus {
    available,
    booked,
    in_use;

    @JsonCreator
    public static RoomStatus from(String v) {
        if (v == null) return null;
        String s = v.trim().toLowerCase();

        // รองรับค่าภาษาไทย
        if (s.equals("ว่าง")) return available;
        if (s.equals("มีการจอง")) return booked;
        if (s.equals("มีการใช้งาน")) return in_use;

        // รองรับอังกฤษ
        try {
            return RoomStatus.valueOf(s);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid RoomStatus: " + v);
        }
    }

    @JsonValue
    public String toJson() {
        // ส่งกลับเป็นอังกฤษ
        return this.name();
    }
}
