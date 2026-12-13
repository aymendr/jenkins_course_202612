package com.example.webapp;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HelloControllerTest {

    @Mock
    private GreetingService greetingService;

    @InjectMocks
    private HelloController controller;

    @Test
    void helloShouldDelegateToGreetingService() {
        String expectedBuild = System.getenv("BUILD_NUMBER");
        when(greetingService.formatMessage("Aymen", expectedBuild))
                .thenReturn("Hello Aymen");

        String result = controller.hello("Aymen");

        assertEquals("Hello Aymen", result);
        verify(greetingService).formatMessage("Aymen", expectedBuild);
    }
}
