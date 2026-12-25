package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class RuleIdTest {
    @Test
    void preservesExactIdentifier() {
        RuleId id = new RuleId("failed-login");
        RuleId copy = new RuleId("failed-login");

        assertEquals("failed-login", id.value());
        assertEquals(id, copy);
        assertEquals(id.hashCode(), copy.hashCode());
        assertNotEquals(id, new RuleId("FAILED-LOGIN"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "\t\n", " failed-login", "failed-login "})
    void rejectsBlankOrPaddedIdentifiers(String value) {
        assertThrows(IllegalArgumentException.class, () -> new RuleId(value));
    }

    @Test
    void rejectsNull() {
        assertThrows(NullPointerException.class, () -> new RuleId(null));
    }
}
