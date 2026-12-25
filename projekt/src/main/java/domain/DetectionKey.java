package domain;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Tożsamość wykrycia zależy od reguły i zbioru zdarzeń, niezależnie od kolejności ich odczytu. */
public record DetectionKey(RuleId ruleId, List<UUID> eventIds) {
    public DetectionKey {
        Objects.requireNonNull(ruleId, "ruleId");
        // Naturalny porządek UUID porównuje liczby ze znakiem i różni się od porządku tekstowego.
        eventIds = List.copyOf(eventIds).stream()
                .distinct()
                .sorted(Comparator.comparing(UUID::toString))
                .toList();
        if (eventIds.isEmpty()) {
            throw new IllegalArgumentException("A detection requires at least one event");
        }
    }

    /** Przyjmuje co najmniej jeden identyfikator i pomija powtórzenia. */
    public static DetectionKey of(RuleId ruleId, Collection<UUID> ids) {
        return new DetectionKey(ruleId, List.copyOf(ids));
    }
}
