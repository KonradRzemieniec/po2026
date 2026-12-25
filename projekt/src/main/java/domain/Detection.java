package domain;

import java.util.Objects;
import java.util.Optional;

/** Wynik dopasowania reguły przed nadaniem alertowi ważności i czasu wykrycia. */
public record Detection(
        DetectionKey key,
        String threatName,
        String description,
        Optional<IpAddress> sourceIp
) {
    public Detection {
        Objects.requireNonNull(key, "key");
        validateThreat(threatName, description);
        Objects.requireNonNull(sourceIp, "sourceIp");
    }

    static void validateThreat(String threatName, String description) {
        Objects.requireNonNull(threatName, "threatName");
        Objects.requireNonNull(description, "description");
        if (threatName.isBlank() || description.isBlank()) {
            throw new IllegalArgumentException("Threat name and description must not be blank");
        }
    }
}
