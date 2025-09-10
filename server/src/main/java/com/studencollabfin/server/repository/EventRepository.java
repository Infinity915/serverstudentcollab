package com.studencollabfin.server.repository;

import com.studencollabfin.server.model.Event;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends MongoRepository<Event, String> {
    List<Event> findByCollegeId(String collegeId);
    List<Event> findByStartDateAfter(LocalDateTime date);
    List<Event> findByParticipantIdsContaining(String userId);
    List<Event> findByTypeAndStatus(Event.EventType type, Event.EventStatus status);
    
    @Query("{ 'startDate': { $gte: ?0, $lte: ?1 } }")
    List<Event> findEventsBetweenDates(LocalDateTime start, LocalDateTime end);
}
