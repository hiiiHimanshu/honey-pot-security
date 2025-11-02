package com.example.honeypot.repository;

import com.example.honeypot.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findAllByTimestampAfterOrderByTimestampAsc(Instant since);
}
