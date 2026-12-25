package domain;

import java.time.Instant;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class EventTest {
    private final UUID id = UUID.randomUUID();
    private final Instant time = Instant.parse("2026-12-25T10:00:00.123456789Z");
    private final Optional<IpAddress> source = Optional.of(IpAddress.parse("192.0.2.10"));
    private final Optional<IpAddress> destination = Optional.of(IpAddress.parse("2001:db8::1"));

    @ParameterizedTest
    @EnumSource(LoginOutcome.class)
    void loginRetainsOutcomeAndSource(LoginOutcome outcome) {
        Event login = new Event(id, EventKind.LOGIN, "sshd", Optional.of(time), Optional.of("SSH login"),
                Optional.of(outcome), source, Optional.empty(), OptionalInt.empty());

        assertEquals(id, login.id());
        assertEquals(EventKind.LOGIN, login.kind());
        assertEquals("sshd", login.logSource());
        assertEquals(Optional.of(time), login.occurredAt());
        assertEquals(Optional.of("SSH login"), login.description());
        assertEquals(Optional.of(outcome), login.loginOutcome());
        assertEquals(source, login.sourceIp());
        assertTrue(login.destinationPort().isEmpty());
    }

    @ParameterizedTest
    @EnumSource(EventKind.class)
    void historyAllowsMissingOptionalData(EventKind kind) {
        Event event = new Event(id, kind, "host", Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), OptionalInt.empty());

        assertTrue(event.occurredAt().isEmpty());
        assertTrue(event.description().isEmpty());
        assertTrue(event.loginOutcome().isEmpty());
        assertTrue(event.sourceIp().isEmpty());
        assertTrue(event.destinationIp().isEmpty());
        assertTrue(event.destinationPort().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 443, 65535})
    void connectionRetainsBothAddressesAndPort(int port) {
        Event event = connection(port);
        assertEquals(source, event.sourceIp());
        assertEquals(destination, event.destinationIp());
        assertEquals(port, event.destinationPort().orElseThrow());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 65536, Integer.MAX_VALUE})
    void rejectsPortsOutsideRange(int port) {
        assertThrows(IllegalArgumentException.class, () -> connection(port));
    }

    private Event connection(int port) {
        return new Event(id, EventKind.CONNECTION, "ufw", Optional.of(time), Optional.empty(),
                Optional.empty(), source, destination, OptionalInt.of(port));
    }

    @ParameterizedTest
    @EnumSource(value = EventKind.class, names = {"OTHER", "CONNECTION"})
    void rejectsLoginOutcomeForOtherKinds(EventKind kind) {
        assertThrows(IllegalArgumentException.class, () -> new Event(id, kind, "host", Optional.of(time),
                Optional.empty(), Optional.of(LoginOutcome.FAILURE), source, Optional.empty(), OptionalInt.empty()));
    }

    @ParameterizedTest
    @EnumSource(value = EventKind.class, names = {"OTHER", "LOGIN"})
    void rejectsDestinationPortOutsideConnection(EventKind kind) {
        assertThrows(IllegalArgumentException.class, () -> new Event(id, kind, "host", Optional.of(time),
                Optional.empty(), Optional.empty(), source, Optional.empty(), OptionalInt.of(22)));
    }

    @Test
    void rejectsBlankText() {
        assertThrows(IllegalArgumentException.class, () -> new Event(id, EventKind.OTHER, " ", Optional.empty(),
                Optional.empty(), Optional.empty(), source, destination, OptionalInt.empty()));
        assertThrows(IllegalArgumentException.class, () -> new Event(id, EventKind.OTHER, "host", Optional.empty(),
                Optional.of(""), Optional.empty(), source, destination, OptionalInt.empty()));
    }

    @Test
    void rejectsNullInsteadOfRequiredValuesOrOptionalContainers() {
        assertThrows(NullPointerException.class, () -> new Event(null, EventKind.OTHER, "host", Optional.empty(),
                Optional.empty(), Optional.empty(), source, destination, OptionalInt.empty()));
        assertThrows(NullPointerException.class, () -> new Event(id, null, "host", Optional.empty(),
                Optional.empty(), Optional.empty(), source, destination, OptionalInt.empty()));
        assertThrows(NullPointerException.class, () -> new Event(id, EventKind.OTHER, null, Optional.empty(),
                Optional.empty(), Optional.empty(), source, destination, OptionalInt.empty()));
        assertThrows(NullPointerException.class, () -> new Event(id, EventKind.OTHER, "host", null,
                Optional.empty(), Optional.empty(), source, destination, OptionalInt.empty()));
        assertThrows(NullPointerException.class, () -> new Event(id, EventKind.OTHER, "host", Optional.empty(),
                Optional.empty(), Optional.empty(), source, destination, null));
    }
}
