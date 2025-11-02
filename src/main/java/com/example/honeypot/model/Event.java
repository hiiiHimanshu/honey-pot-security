package com.example.honeypot.model;

import jakarta.persistence.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;

import java.time.Instant;

@Entity
@Table(name = "events")
@Data
public class Event {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Instant timestamp;
    private String ip;
    private String userAgent;
    private String method;
    private String path;
    @Column(length = 2000)
    private String payload;
    private Integer status;
    private Integer risk;

    public static Event fromRequest(HttpServletRequest req) {
        Event e = new Event();
        e.setTimestamp(Instant.now());
        String ip = req.getRemoteAddr();
        e.setIp(ip);
        String ua = req.getHeader("User-Agent");
        e.setUserAgent(ua==null? "unknown" : ua);
        e.setMethod(req.getMethod());
        String qs = req.getQueryString();
        e.setPayload(qs == null ? "" : qs);
        e.setRisk(0);
        return e;
    }
}
