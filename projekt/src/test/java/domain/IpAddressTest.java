package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class IpAddressTest {
    @ParameterizedTest
    @ValueSource(strings = {"0.0.0.0", "192.0.2.10", "255.255.255.255", "::", "::1",
            "2001:db8::", "ffff:ffff:ffff:ffff:ffff:ffff:ffff:ffff", "2001:db8::192.0.2.1"})
    void normalizedValueCanBeReadAgain(String literal) {
        IpAddress address = IpAddress.parse(literal);
        assertEquals(address, IpAddress.parse(address.value()));
    }

    @Test
    void equivalentIpv6SpellingsHaveTheSameValueAndHashCode() {
        IpAddress shortForm = IpAddress.parse("2001:db8::10");
        IpAddress expanded = new IpAddress("2001:0DB8:0000:0000:0000:0000:0000:0010");

        assertEquals(shortForm, expanded);
        assertEquals(shortForm.hashCode(), expanded.hashCode());
        assertNotEquals(shortForm, IpAddress.parse("2001:db8::11"));
    }

    @Test
    void mappedIpv6MatchesItsIpv4Address() {
        assertEquals(IpAddress.parse("192.0.2.10"), IpAddress.parse("::ffff:c000:20a"));
        assertEquals(IpAddress.parse("192.0.2.10"), IpAddress.parse("::ffff:192.0.2.10"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "localhost", "example.org", "127.1", "2130706433",
            "010.0.0.1", "192.0.2.256", "192.0.2.-1", "192.0.2.1/24", "192.0.2.1:22",
            "192.0.2.1 ", " 192.0.2.1", "192..2.1", "192.0.2.1.1", "１２７.0.0.1",
            "2001:db8::/32", "[::1]", "fe80::1%1", "fe80::1%eth0", "2001:db8::1::2",
            "1:2:3:4:5:6:7:8:9", "1:2:3:4:5:6:7", "00000::", ":::1", "2001:xyz::",
            "::ffff:192.0.2.256", "::ffff:192.0.02.1"})
    void rejectsAnythingOutsideTheLiteralSyntax(String text) {
        assertThrows(IllegalArgumentException.class, () -> IpAddress.parse(text));
        assertThrows(IllegalArgumentException.class, () -> new IpAddress(text));
    }

    @Test
    void rejectsNull() {
        assertThrows(NullPointerException.class, () -> IpAddress.parse(null));
    }
}
