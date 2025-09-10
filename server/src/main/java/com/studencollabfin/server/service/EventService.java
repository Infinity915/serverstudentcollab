package com.studencollabfin.server.service;

import com.studencollabfin.server.model.Event;
import com.studencollabfin.server.repository.EventRepository;
import com.studencollabfin.server.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventService {
    
    @Autowired
    private EventRepository eventRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private UserService userService;

    public Event createEvent(String organizerId, Event event) {
        userRepository.findById(organizerId)
            .orElseThrow(() -> new RuntimeException("User not found"));
            
        event.setOrganizedBy(organizerId);
        event.setStatus(Event.EventStatus.UPCOMING);
        Event savedEvent = eventRepository.save(event);
        
        // Award XP for creating an event
        userService.awardEventCreationXP(organizerId);
        
        return savedEvent;
    }

    public Event joinEvent(String eventId, String userId) {
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new RuntimeException("Event not found"));
            
        if (event.getParticipantIds() == null) {
            event.setParticipantIds(new java.util.ArrayList<>());
        }
        
        if (event.getParticipantIds().size() >= event.getMaxParticipants()) {
            throw new RuntimeException("Event is full");
        }
        
        if (!event.getParticipantIds().contains(userId)) {
            event.getParticipantIds().add(userId);
            // Award XP for joining an event
            userService.awardEventAttendanceXP(userId);
        }
        
        return eventRepository.save(event);
    }

    public List<Event> getUpcomingEvents(String collegeId) {
        return eventRepository.findByStartDateAfter(LocalDateTime.now());
    }

    public Event updateEventStatus(String eventId, Event.EventStatus status) {
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new RuntimeException("Event not found"));
            
        event.setStatus(status);
        return eventRepository.save(event);
    }

    public void deleteEvent(String eventId, String organizerId) {
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new RuntimeException("Event not found"));
            
        if (!event.getOrganizedBy().equals(organizerId)) {
            throw new RuntimeException("Not authorized to delete this event");
        }
        
        eventRepository.delete(event);
    }
}
