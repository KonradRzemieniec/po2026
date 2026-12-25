package domain;

import java.util.Objects;

/** Stały identyfikator reguły, niezależny od jej nazwy i ustawień. */
public record RuleId(String value) {
    public RuleId {
        Objects.requireNonNull(value, "value");
        if (value.isBlank() || !value.equals(value.strip())) {
            throw new IllegalArgumentException("Rule ID must be non-blank without surrounding whitespace");
        }
    }
}
