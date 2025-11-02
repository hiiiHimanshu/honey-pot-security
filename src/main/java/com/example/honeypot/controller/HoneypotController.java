package com.example.honeypot.controller;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.honeypot.model.Event;
import com.example.honeypot.repository.EventRepository;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class HoneypotController {

    @Autowired
    private EventRepository eventRepository;

    @GetMapping("/api/dashboard")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getDashboardData() {
        // Get recent events for dashboard
        List<Event> recentEvents = eventRepository.findAll(
            PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "timestamp"))
        ).getContent();
        
        Map<String, Object> response = new HashMap<>();
        response.put("recentEvents", recentEvents);
        response.put("totalEvents", eventRepository.count());
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/auth/login")
    @ResponseBody
    public ResponseEntity<String> login(@RequestParam(required=false) String username,
                                        @RequestParam(required=false) String password,
                                        HttpServletRequest req) {
        Event e = Event.fromRequest(req);
        // Note: payload already set by fromRequest with query string
        eventRepository.save(e);
        return ResponseEntity.status(401).body("Login failed: invalid credentials");
    }

    @GetMapping("/api/search")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> search(@RequestParam(required=false) String q,
                                                      HttpServletRequest req) {
        Event e = Event.fromRequest(req);
        // Note: payload already set by fromRequest with query string
        eventRepository.save(e);
        Map<String, Object> body = new HashMap<>();
        body.put("results", Collections.emptyList());
        body.put("note", "no results found");
        return ResponseEntity.ok(body);
    }
}
