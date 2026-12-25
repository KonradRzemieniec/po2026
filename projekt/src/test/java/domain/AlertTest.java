package domain;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AlertTest {
    private final Instant at = Instant.parse("2026-12-25T10:15:30.123456789Z");
    private final DetectionKey key = DetectionKey.of(new RuleId("blocked-ip"), List.of(UUID.randomUUID()));
    private final Detection detection = new Detection(key, "Blocked IP", "Source matched",
            Optional.of(IpAddress.parse("192.0.2.10")));

    @Test
    void newAlertUsesAnalysisTimeAndCopiesDetectionDetails() {
        Alert alert = Alert.from(detection, Severity.CRITICAL, at);

        assertNotEquals(alert.id(), Alert.from(detection, Severity.CRITICAL, at).id());
        assertEquals(key, alert.key());
        assertEquals(detection.threatName(), alert.threatName());
        assertEquals(detection.description(), alert.description());
        assertEquals(detection.sourceIp(), alert.sourceIp());
        assertEquals(at, alert.detectedAt());
        assertEquals(Severity.CRITICAL, alert.severity());
        assertEquals(AlertStatus.UNREVIEWED, alert.status());
    }

    @Test
    void reviewChangesOnlyStatusAndIsIdempotent() {
        Alert original = Alert.from(detection, Severity.HIGH, at);
        Alert reviewed = original.asReviewed();

        assertEquals(AlertStatus.UNREVIEWED, original.status());
        assertEquals(new Alert(original.id(), key, detection.threatName(), detection.description(),
                at, Severity.HIGH, detection.sourceIp(), AlertStatus.REVIEWED), reviewed);
        assertEquals(reviewed, reviewed.asReviewed());
    }

    @Test
    void preservesAbsentSource() {
        Detection missingSource = new Detection(key, "Blocked IP", "Destination matched", Optional.empty());
        assertTrue(Alert.from(missingSource, Severity.HIGH, at).asReviewed().sourceIp().isEmpty());
    }

    @Test
    void factoryRejectsMissingInputs() {
        assertThrows(NullPointerException.class, () -> Alert.from(null, Severity.HIGH, at));
        assertThrows(NullPointerException.class, () -> Alert.from(detection, null, at));
        assertThrows(NullPointerException.class, () -> Alert.from(detection, Severity.HIGH, null));
    }

    @Test
    void restoredAlertMustAlsoBeValid() {
        UUID id = UUID.randomUUID();
        assertThrows(IllegalArgumentException.class, () -> new Alert(id, key, " ", "Details",
                at, Severity.HIGH, Optional.empty(), AlertStatus.REVIEWED));
        assertThrows(IllegalArgumentException.class, () -> new Alert(id, key, "Threat", "",
                at, Severity.HIGH, Optional.empty(), AlertStatus.REVIEWED));
        assertThrows(NullPointerException.class, () -> new Alert(null, key, "Threat", "Details",
                at, Severity.HIGH, Optional.empty(), AlertStatus.REVIEWED));
        assertThrows(NullPointerException.class, () -> new Alert(id, null, "Threat", "Details",
                at, Severity.HIGH, Optional.empty(), AlertStatus.REVIEWED));
        assertThrows(NullPointerException.class, () -> new Alert(id, key, "Threat", "Details",
                at, Severity.HIGH, Optional.empty(), null));
        assertThrows(NullPointerException.class, () -> new Alert(id, key, "Threat", "Details",
                at, Severity.HIGH, null, AlertStatus.REVIEWED));
    }
}
