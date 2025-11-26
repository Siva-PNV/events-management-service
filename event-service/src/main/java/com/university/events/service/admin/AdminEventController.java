package com.university.events.service.admin;

import com.university.events.service.event.Event;
import com.university.events.service.event.EventService;
import jakarta.validation.Valid;
import com.university.events.service.admin.dto.AdminEventRequest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/events")
@CrossOrigin(value = "http://localhost:4200", allowCredentials = "true")
public class AdminEventController {

    private final EventService service;

    public AdminEventController(EventService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> createEventJson(@RequestBody AdminEventRequest req) {
        // parse date (accept 'YYYY-MM-DD' or 'YYYY-MM-DD HH:MM:SS')
        String dateStr = req.getEventDate();
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("eventDate is required");
        }
        try {
            LocalDateTime ld;
            if (dateStr.contains(" ")) {
                ld = LocalDateTime.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            } else {
                ld = LocalDate.parse(dateStr).atStartOfDay();
            }
            LocalDateTime createdAt = null;
            String createdAtStr = req.getCreatedAt();
            if (createdAtStr != null && !createdAtStr.trim().isEmpty()) {
                if (createdAtStr.contains(" ")) {
                    createdAt = LocalDateTime.parse(createdAtStr, java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                } else {
                    createdAt = LocalDate.parse(createdAtStr).atStartOfDay();
                }
            }
            Event event = new Event();
            event.setEventTitle(req.getEventTitle());
            event.setEventDate(ld);
            event.setLocation(req.getLocation());
            event.setDetails(req.getDetails());
            if (createdAt != null) event.setCreatedAt(createdAt);
            System.out.println("Creating event: " + event.getEventTitle() + " on " + event.getCreatedAt());
            service.create(event);
            return ResponseEntity.ok().build();
        } catch (DateTimeParseException ex) {
            return ResponseEntity.badRequest().body("Invalid date format, expected YYYY-MM-DD");
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> editEvent(@PathVariable Long id, @Valid @RequestBody AdminEventRequest req){
        Event existingEvent = service.getById(id);
        if (existingEvent == null) {
            return ResponseEntity.notFound().build();
        }
        // parse date
        String dateStr = req.getEventDate();
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("eventDate is required");
        }
        try {
            LocalDateTime ld;
            if (dateStr.contains(" ")) {
                ld = LocalDateTime.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            } else {
                ld = LocalDate.parse(dateStr).atStartOfDay();
            }
            LocalDateTime createdAt = null;
            String createdAtStr = req.getCreatedAt();
            if (createdAtStr != null && !createdAtStr.trim().isEmpty()) {
                if (createdAtStr.contains(" ")) {
                    createdAt = LocalDateTime.parse(createdAtStr, java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                } else {
                    createdAt = LocalDate.parse(createdAtStr).atStartOfDay();
                }
            }
            existingEvent.setEventTitle(req.getEventTitle());
            existingEvent.setEventDate(ld);
            existingEvent.setLocation(req.getLocation());
            existingEvent.setDetails(req.getDetails());
            existingEvent.setCreatedAt(createdAt);
            service.update(existingEvent);
            return ResponseEntity.ok().build();
        } catch (DateTimeParseException ex) {
            return ResponseEntity.badRequest().body("Invalid date format, expected YYYY-MM-DD");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEvent(@PathVariable Long id) {
        Event existingEvent = service.getById(id);
        if (existingEvent == null) {
            return ResponseEntity.notFound().build();
        }
        service.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
