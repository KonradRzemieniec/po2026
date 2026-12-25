package domain;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DetectionKeyTest {
    private final RuleId rule = new RuleId("failed-login");
    private final UUID first = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private final UUID second = UUID.fromString("00000000-0000-0000-8000-000000000000");
    private final UUID last = UUID.fromString("ffffffff-ffff-ffff-ffff-ffffffffffff");

    @Test
    void sortsCanonicalTextEvenWhenEitherHalfOfUuidHasSignBitSet() {
        DetectionKey key = DetectionKey.of(rule, List.of(last, first, second, first));
        DetectionKey other = new DetectionKey(rule, List.of(second, second, last, first));

        assertEquals(List.of(first, second, last), key.eventIds());
        assertEquals(key, other);
        assertEquals(key.hashCode(), other.hashCode());
        assertEquals(key, DetectionKey.of(rule, Set.of(first, second, last)));
    }

    @Test
    void singleEventIsEnoughAndRuleAndEventBothAffectIdentity() {
        DetectionKey key = DetectionKey.of(rule, List.of(first, first));

        assertEquals(List.of(first), key.eventIds());
        assertNotEquals(key, DetectionKey.of(new RuleId("blocked-ip"), List.of(first)));
        assertNotEquals(key, DetectionKey.of(rule, List.of(second)));
    }

    @Test
    void keepsAnImmutableSnapshot() {
        List<UUID> input = new ArrayList<>(List.of(last, first));
        DetectionKey key = new DetectionKey(rule, input);

        assertEquals(List.of(last, first), input);
        input.clear();
        assertEquals(List.of(first, last), key.eventIds());
        assertThrows(UnsupportedOperationException.class, () -> key.eventIds().add(second));
    }

    @Test
    void rejectsEmptyOrMissingIdentifiers() {
        assertThrows(IllegalArgumentException.class, () -> DetectionKey.of(rule, Set.of()));
        assertThrows(IllegalArgumentException.class, () -> new DetectionKey(rule, List.of()));
        assertThrows(NullPointerException.class, () -> DetectionKey.of(null, List.of(first)));
        assertThrows(NullPointerException.class, () -> DetectionKey.of(rule, null));
        assertThrows(NullPointerException.class, () -> new DetectionKey(rule, Arrays.asList(first, null)));
    }
}
