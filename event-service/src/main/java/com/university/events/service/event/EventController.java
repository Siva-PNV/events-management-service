package com.university.events.service.event;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/events")
@CrossOrigin(value = "http://localhost:4200", allowCredentials = "true")
public class EventController {
    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    @GetMapping
    public List<Event> all() {
        return service.listAll();
    }

    @GetMapping("/upcoming")
    public List<Event> upcoming() {
        return service.listUpcoming();
    }

    @GetMapping("/past-events")
    public List<Event> pastEvents() {
        return service.getPastEvents();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Event create(@Validated @RequestBody Event event) {
        return service.create(event);
    }
}
