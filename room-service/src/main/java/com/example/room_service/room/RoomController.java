package com.example.room_service.room;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.*;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService svc;
    private final String uploadDir;

    public RoomController(
            RoomService svc,
            @Value("${app.upload.dir:uploads}") String uploadDir
    ) {
        this.svc = svc;
        this.uploadDir = uploadDir;
    }

    @GetMapping
    public ResponseEntity<?> list(@RequestParam(value = "all", required = false) Integer all) {
        // ใช้ all (กัน warning: Parameter 'all' is never used)
        return ResponseEntity.ok(svc.list(all));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(svc.get(id));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(404).body(Map.of("message", "Room not found"));
        }
    }

    /* =========================
       CREATE (JSON)
    ========================= */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> createJson(@Valid @RequestBody RoomDtos.CreateRoomRequest req) {
        return ResponseEntity.status(201).body(svc.create(req));
    }

    /* =========================
       CREATE (MULTIPART)
       - ส่ง FormData: data(JSON) + file
    ========================= */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> createMultipart(
            @Valid @RequestPart("data") RoomDtos.CreateRoomRequest req,
            @RequestPart(value = "file", required = false) MultipartFile file
    ) throws Exception {

        if (file != null && !file.isEmpty()) {
            req.setImage(saveRoomImage(file));
        }

        return ResponseEntity.status(201).body(svc.create(req));
    }

    /* =========================
       UPDATE (JSON)
    ========================= */
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updateJson(
            @PathVariable Long id,
            @RequestBody RoomDtos.UpdateRoomRequest req
    ) {
        try {
            return ResponseEntity.ok(svc.update(id, req));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(404).body(Map.of("message", "Room not found"));
        }
    }

    /* =========================
       UPDATE (MULTIPART)
    ========================= */
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateMultipart(
            @PathVariable Long id,
            @RequestPart("data") RoomDtos.UpdateRoomRequest req,
            @RequestPart(value = "file", required = false) MultipartFile file
    ) throws Exception {

        if (file != null && !file.isEmpty()) {
            req.setImage(saveRoomImage(file));
        }

        try {
            return ResponseEntity.ok(svc.update(id, req));
        } catch (RuntimeException ex) {
            return ResponseEntity.status(404).body(Map.of("message", "Room not found"));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            svc.delete(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException ex) {
            return ResponseEntity.status(404).body(Map.of("message", "Room not found"));
        }
    }

    private String saveRoomImage(MultipartFile file) throws Exception {
        String ext = StringUtils.getFilenameExtension(file.getOriginalFilename());
        String filename = UUID.randomUUID() + (ext != null ? "." + ext : "");

        Path dir = Paths.get(uploadDir, "rooms");
        Files.createDirectories(dir);

        Path target = dir.resolve(filename);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        // path ที่เก็บใน DB (ให้ FE ใช้ beBase + /uploads/...)
        return "/uploads/rooms/" + filename;
    }
}
