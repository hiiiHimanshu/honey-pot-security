package com.example.honeypot.controller;

import com.example.honeypot.model.Event;
import com.example.honeypot.repository.EventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/events")
public class EventApiController {

    @Autowired
    private EventRepository eventRepository;

    @GetMapping
    public List<Event> recentEvents(@RequestParam(defaultValue = "25") int limit) {
        int pageSize = Math.min(Math.max(limit, 1), 200);
        PageRequest page = PageRequest.of(0, pageSize, Sort.by(Sort.Direction.DESC, "timestamp"));
        return eventRepository.findAll(page).getContent();
    }

    @GetMapping("/stats")
    public Map<String, Object> eventStats(@RequestParam(defaultValue = "3600") long windowSeconds) {
        long window = Math.min(Math.max(windowSeconds, 60), 86400);
        Instant since = Instant.now().minusSeconds(window);
        List<Event> events = eventRepository.findAllByTimestampAfterOrderByTimestampAsc(since);

        Map<Instant, List<Event>> grouped = new LinkedHashMap<>();
        for (Event event : events) {
            Instant timestamp = event.getTimestamp();
            if (timestamp == null) {
                continue;
            }
            Instant bucketStart = timestamp.truncatedTo(ChronoUnit.MINUTES);
            grouped.computeIfAbsent(bucketStart, k -> new ArrayList<>()).add(event);
        }

        List<Map<String, Object>> buckets = grouped.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    List<Event> bucketEvents = entry.getValue();
                    Map<String, Object> bucket = new HashMap<>();
                    bucket.put("start", entry.getKey());
                    bucket.put("count", bucketEvents.size());
                    bucket.put("maxRisk", bucketEvents.stream()
                            .map(Event::getRisk)
                            .filter(risk -> risk != null)
                            .max(Comparator.naturalOrder())
                            .orElse(0));
                    Map<String, Long> pathCounts = bucketEvents.stream()
                            .collect(Collectors.groupingBy(Event::getPath, Collectors.counting()));
                    bucket.put("paths", pathCounts);
                    return bucket;
                })
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("totalEvents", events.size());
        response.put("windowSeconds", window);
        response.put("generatedAt", Instant.now());
        response.put("buckets", buckets);
        return response;
    }
}
