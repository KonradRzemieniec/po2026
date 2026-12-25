package domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class DetectionTest {
    private final DetectionKey key = DetectionKey.of(new RuleId("blocked-ip"), List.of(UUID.randomUUID()));

    @Test
    void detectionMayLackSourceWhenOnlyDestinationIsKnown() {
        Detection detection = new Detection(key, "Blocked IP", "Destination matched", Optional.empty());

        assertEquals(key, detection.key());
        assertTrue(detection.sourceIp().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  "})
    void requiresMeaningfulThreatDetails(String blank) {
        assertThrows(IllegalArgumentException.class, () -> new Detection(key, blank, "Details", Optional.empty()));
        assertThrows(IllegalArgumentException.class, () -> new Detection(key, "Threat", blank, Optional.empty()));
    }

    @Test
    void rejectsNullComponents() {
        assertThrows(NullPointerException.class, () -> new Detection(null, "Threat", "Details", Optional.empty()));
        assertThrows(NullPointerException.class, () -> new Detection(key, null, "Details", Optional.empty()));
        assertThrows(NullPointerException.class, () -> new Detection(key, "Threat", null, Optional.empty()));
        assertThrows(NullPointerException.class, () -> new Detection(key, "Threat", "Details", null));
    }
}
