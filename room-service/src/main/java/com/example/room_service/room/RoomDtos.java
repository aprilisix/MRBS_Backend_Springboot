package com.example.room_service.room;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Instant;

public class RoomDtos {

    @Data
    public static class RoomResponse {
        private Long id;
        private String name;
        private String desc;
        private Integer capacity;
        private String image;
        private RoomStatus status;
        private Boolean isActive;
        private Instant createdAt;
        private Instant updatedAt;
    }

    @Data
    public static class CreateRoomRequest {
        @NotBlank private String name;
        private String desc;
        @NotNull private Integer capacity;

        private String image;        // ถ้าเป็น multipart จะให้ controller set จากไฟล์
        private RoomStatus status;   // optional
        private Boolean isActive;    // optional
    }

    @Data
    public static class UpdateRoomRequest {
        private String name;
        private String desc;
        private Integer capacity;
        private String image;
        private RoomStatus status;
        private Boolean isActive;
    }
}
