package domain;

import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class WindowParametersTest {
    @ParameterizedTest
    @CsvSource({"2,1", "5,60", "10,30", "1000,3600"})
    void acceptsWholeSecondsAndInclusiveLimits(int threshold, int seconds) {
        WindowParameters parameters = new WindowParameters(threshold, Duration.ofSeconds(seconds));
        WindowParameters copy = new WindowParameters(threshold, Duration.ofMillis(seconds * 1000L));

        assertEquals(parameters, copy);
        assertEquals(parameters.hashCode(), copy.hashCode());
        assertEquals(threshold, parameters.threshold());
        assertEquals(seconds, parameters.window().getSeconds());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 1001, Integer.MAX_VALUE})
    void rejectsInvalidThreshold(int threshold) {
        assertThrows(IllegalArgumentException.class, () -> new WindowParameters(threshold, Duration.ofSeconds(60)));
    }

    @ParameterizedTest
    @ValueSource(longs = {-1, 0, 3601, Long.MAX_VALUE})
    void rejectsOutOfRangeSeconds(long seconds) {
        assertThrows(IllegalArgumentException.class, () -> new WindowParameters(2, Duration.ofSeconds(seconds)));
    }

    @Test
    void rejectsFractionalAndMissingWindow() {
        assertThrows(IllegalArgumentException.class, () -> new WindowParameters(5, Duration.ofSeconds(1, 1)));
        assertThrows(NullPointerException.class, () -> new WindowParameters(5, null));
    }
}
