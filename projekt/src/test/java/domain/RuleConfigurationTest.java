package domain;

import java.time.Duration;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

class RuleConfigurationTest {
    private final RuleId ruleId = new RuleId("failed-login");
    private final RuleParameters window = new WindowParameters(5, Duration.ofSeconds(60));

    @ParameterizedTest
    @EnumSource(Severity.class)
    void disabledRuleRetainsAllSettings(Severity severity) {
        RuleConfiguration configuration = new RuleConfiguration(ruleId, false, severity, window);

        assertFalse(configuration.enabled());
        assertEquals(ruleId, configuration.ruleId());
        assertEquals(severity, configuration.severity());
        assertEquals(window, configuration.parameters());
        assertNotEquals(configuration, new RuleConfiguration(ruleId, true, severity, window));
    }

    @Test
    void supportsAddressParameters() {
        RuleParameters addresses = new BlockedIpParameters(Set.of(IpAddress.parse("192.0.2.10")));
        RuleConfiguration configuration = new RuleConfiguration(new RuleId("blocked-ip"), true, Severity.HIGH, addresses);

        assertTrue(configuration.enabled());
        assertEquals(addresses, configuration.parameters());
    }

    @Test
    void requiresCompleteSettingsEvenWhenDisabled() {
        assertThrows(NullPointerException.class, () -> new RuleConfiguration(null, false, Severity.HIGH, window));
        assertThrows(NullPointerException.class, () -> new RuleConfiguration(ruleId, false, null, window));
        assertThrows(NullPointerException.class, () -> new RuleConfiguration(ruleId, false, Severity.HIGH, null));
    }
}
