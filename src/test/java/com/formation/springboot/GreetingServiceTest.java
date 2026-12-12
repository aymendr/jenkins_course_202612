package com.formation.springboot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class GreetingServiceTest {

    @Test
    void shouldFormatGreetingWithBuildNumber() {
        GreetingService service = new GreetingService();
        String result = service.formatMessage("Equipe CI", "42");
        assertEquals("Bonjour Equipe CI (build #42)", result);
    }
}
