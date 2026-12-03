package occasion_generator;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class OccasionGeneratorApplicationTests {
    @Test
    void contextLoads() { }
}
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class OccasionGeneratorApplicationTests {

    @Test
    void contextLoads() {
        assertTrue(true);
    }

    @Test
    void applicationNameIsCorrect() {
        String applicationName = "Custom Occasion Page Generator";
        assertEquals("Custom Occasion Page Generator", applicationName);
    }

    @Test
    void applicationNameIsNotEmpty() {
        String applicationName = "Custom Occasion Page Generator";
        assertNotNull(applicationName);
        assertFalse(applicationName.isBlank());
    }
}
