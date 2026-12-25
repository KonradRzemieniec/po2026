package domain;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;

/** Znormalizowane zdarzenie. Historia może zawierać zdarzenia bez czasu lub danych sieciowych. */
public record Event(
        UUID id,
        EventKind kind,
        String logSource,
        Optional<Instant> occurredAt,
        Optional<String> description,
        Optional<LoginOutcome> loginOutcome,
        Optional<IpAddress> sourceIp,
        Optional<IpAddress> destinationIp,
        OptionalInt destinationPort
) {
    public Event {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(logSource, "logSource");
        Objects.requireNonNull(occurredAt, "occurredAt");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(loginOutcome, "loginOutcome");
        Objects.requireNonNull(sourceIp, "sourceIp");
        Objects.requireNonNull(destinationIp, "destinationIp");
        Objects.requireNonNull(destinationPort, "destinationPort");

        if (logSource.isBlank()) {
            throw new IllegalArgumentException("Log source must not be blank");
        }
        if (description.isPresent() && description.get().isBlank()) {
            throw new IllegalArgumentException("Event description must not be blank when present");
        }
        if (loginOutcome.isPresent() && kind != EventKind.LOGIN) {
            throw new IllegalArgumentException("Only a login can have a login outcome");
        }
        if (destinationPort.isPresent()) {
            int port = destinationPort.getAsInt();
            if (kind != EventKind.CONNECTION || port < 1 || port > 65535) {
                throw new IllegalArgumentException("Destination port requires a connection and a value from 1 to 65535");
            }
        }
    }
}
