package com.example.room_service.room;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class RoomService {

    private final RoomRepository repo;

    public RoomService(RoomRepository repo) {
        this.repo = repo;
    }

    private RoomDtos.RoomResponse toRes(Room r) {
        RoomDtos.RoomResponse out = new RoomDtos.RoomResponse();
        out.setId(r.getId());
        out.setName(r.getName());
        out.setDesc(r.getDesc());
        out.setCapacity(r.getCapacity());
        out.setImage(r.getImage());
        out.setStatus(r.getStatus());
        out.setIsActive(r.getIsActive());
        out.setCreatedAt(r.getCreatedAt());
        out.setUpdatedAt(r.getUpdatedAt());
        return out;
    }

    // all=1 เอาทั้งหมด / ไม่ส่ง all เอาเฉพาะ active
    public List<RoomDtos.RoomResponse> list(Integer all) {
        List<Room> rooms = (all != null && all == 1)
                ? repo.findAll()
                : repo.findByIsActiveTrue();


        log.debug("List rooms all={} -> {} items", all, rooms.size());

        return rooms.stream().map(this::toRes).toList();
    }

    public RoomDtos.RoomResponse get(Long id) {
        Room r = repo.findById(id).orElseThrow(() -> {
            log.warn("Get room not found id={}", id);
            return new RuntimeException("NOT_FOUND");
        });
        return toRes(r);
    }

    public RoomDtos.RoomResponse create(RoomDtos.CreateRoomRequest req) {
        RoomStatus status = (req.getStatus() == null) ? RoomStatus.available : req.getStatus();
        Boolean isActive = (req.getIsActive() == null) ? Boolean.TRUE : req.getIsActive();

        Room r = Room.builder()
                .name(req.getName().trim())
                .desc(req.getDesc())
                .capacity(req.getCapacity())
                .image(req.getImage())
                .status(status)
                .isActive(isActive)
                .build();

        r = repo.save(r);

        log.info("Create room id={} name='{}' capacity={} status={} active={}",
                r.getId(), r.getName(), r.getCapacity(), r.getStatus(), r.getIsActive());

        return toRes(r);
    }

    public RoomDtos.RoomResponse update(Long id, RoomDtos.UpdateRoomRequest req) {
        Room r = repo.findById(id).orElseThrow(() -> {
            log.warn("Update room not found id={}", id);
            return new RuntimeException("NOT_FOUND");
        });

        boolean changed = false;

        if (req.getName() != null) { r.setName(req.getName().trim()); changed = true; }
        if (req.getDesc() != null) { r.setDesc(req.getDesc()); changed = true; }
        if (req.getCapacity() != null) { r.setCapacity(req.getCapacity()); changed = true; }
        if (req.getStatus() != null) { r.setStatus(req.getStatus()); changed = true; }
        if (req.getIsActive() != null) { r.setIsActive(req.getIsActive()); changed = true; }
        if (req.getImage() != null) { r.setImage(req.getImage()); changed = true; }

        if (!changed) {
            log.info("Update room id={} called but no fields changed", id);
        }

        r = repo.save(r);

        log.info("Update room id={} name='{}' capacity={} status={} active={}",
                r.getId(), r.getName(), r.getCapacity(), r.getStatus(), r.getIsActive());

        return toRes(r);
    }

    public void delete(Long id) {
        if (!repo.existsById(id)) {
            log.warn("Delete room not found id={}", id);
            throw new RuntimeException("NOT_FOUND");
        }

        repo.deleteById(id);

        // destructive action -> warn
        log.warn("Delete room id={}", id);
    }
}
