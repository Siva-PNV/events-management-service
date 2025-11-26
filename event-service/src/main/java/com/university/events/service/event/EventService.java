package com.university.events.service.event;

import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EventService {
    private final EventRepository repository;

    public EventService(EventRepository repository) {
        this.repository = repository;
    }

    public Event create(Event event) {
        if (event.getCreatedAt() == null) {
            event.setCreatedAt(java.time.LocalDateTime.now());
        }
        return repository.save(event);
    }

    public List<Event> listAll() {
        return repository.findAll();
    }

    public List<Event> listUpcoming() {
        //get upcoming events by event date/time greater than or equal to now
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        List<Event> events= repository.findByEventDateGreaterThanEqualOrderByEventDateAsc(now);
        System.out.println("event-->"+events);
        return events;
    }

    public Event getById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public List<Event> getPastEvents() {
//        LocalDate date = LocalDate.now();
        //get past events by filtering the events with event date less than today
        return repository.findAll().stream()
            .filter(event -> event.getEventDate().isBefore(java.time.LocalDateTime.now()))
                .collect(Collectors.toList());
    }

    public void update(Event existingEvent) {
         repository.save(existingEvent);
    }

    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}
