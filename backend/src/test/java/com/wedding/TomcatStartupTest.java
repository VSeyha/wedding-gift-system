package com.wedding;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class TomcatStartupTest {

    @Autowired
    private ServletWebServerApplicationContext webServerContext;

    @Test
    @DisplayName("Embedded Tomcat starts cleanly without filter/JPA startup dependency errors")
    void embeddedTomcatStartsCleanly() {
        assertThat(webServerContext.getWebServer()).isNotNull();
        assertThat(webServerContext.getWebServer().getPort()).isGreaterThan(0);
    }
}
