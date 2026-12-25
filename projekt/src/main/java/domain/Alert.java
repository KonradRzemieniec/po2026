package domain;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Niezmienny stan alertu. Konstruktor pozwala odtworzyć zapisaną wersję z jej UUID i statusem. */
public record Alert(
        UUID id,
        DetectionKey key,
        String threatName,
        String description,
        Instant detectedAt,
        Severity severity,
        Optional<IpAddress> sourceIp,
        AlertStatus status
) {
    public Alert {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(key, "key");
        Detection.validateThreat(threatName, description);
        Objects.requireNonNull(detectedAt, "detectedAt");
        Objects.requireNonNull(severity, "severity");
        Objects.requireNonNull(sourceIp, "sourceIp");
        Objects.requireNonNull(status, "status");
    }

    /** Tworzy nowy alert z czasem analizy przekazanym przez wywołującego. */
    public static Alert from(Detection detection, Severity severity, Instant at) {
        Objects.requireNonNull(detection, "detection");
        return new Alert(UUID.randomUUID(), detection.key(), detection.threatName(), detection.description(),
                at, severity, detection.sourceIp(), AlertStatus.UNREVIEWED);
    }

    /** Zwraca przeanalizowany alert, zachowując jego tożsamość i wszystkie dane wykrycia. */
    public Alert asReviewed() {
        if (status == AlertStatus.REVIEWED) {
            return this;
        }
        return new Alert(id, key, threatName, description, detectedAt, severity, sourceIp, AlertStatus.REVIEWED);
    }
}
