package domain;

import java.util.Objects;

/** Ustawienia jednej reguły. Zgodność typu parametrów z regułą sprawdza polityka konfiguracji. */
public record RuleConfiguration(
        RuleId ruleId,
        boolean enabled,
        Severity severity,
        RuleParameters parameters
) {
    public RuleConfiguration {
        Objects.requireNonNull(ruleId, "ruleId");
        Objects.requireNonNull(severity, "severity");
        Objects.requireNonNull(parameters, "parameters");
    }
}
