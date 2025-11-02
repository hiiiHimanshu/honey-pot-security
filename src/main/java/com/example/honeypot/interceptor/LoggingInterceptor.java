package com.example.honeypot.interceptor;

import com.example.honeypot.model.Event;
import com.example.honeypot.repository.EventRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoggingInterceptor implements HandlerInterceptor {

    @Autowired
    private EventRepository eventRepository;

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, @Nullable Exception ex) {
        try {
            Event e = Event.fromRequest(request);
            e.setPath(request.getRequestURI());
            e.setStatus(response.getStatus());
            // basic heuristic: quick risk scoring
            String payload = e.getPayload() == null ? "" : e.getPayload().toLowerCase();
            int risk = 0;
            if (payload.contains(" or '1'='1") || payload.contains("or 1=1")) risk += 50;
            if (payload.contains("<script>") || payload.contains("%3cscript%3e")) risk += 20;
            if (request.getRequestURI().contains("admin")) risk += 15;
            e.setRisk(risk);
            eventRepository.save(e);
        } catch (Exception ignored) {
        }
    }
}
