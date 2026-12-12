package com.formation.springboot;

import org.springframework.stereotype.Service;

@Service
public class GreetingService {
    public String formatMessage(String name, String buildNumber) {
        String target = (name == null || name.isBlank()) ? "Jenkins" : name.trim();
        String build = (buildNumber == null || buildNumber.isBlank()) ? "local" : buildNumber.trim();
        return "Bonjour " + target + " (build #" + build + ")";
    }
}
