package domain;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BlockedIpParametersTest {
    @Test
    void emptyBlocklistIsValid() {
        assertTrue(new BlockedIpParameters(Set.of()).addresses().isEmpty());
    }

    @Test
    void copiesAddressesAndComparesByValue() {
        Set<IpAddress> input = new HashSet<>();
        input.add(IpAddress.parse("2001:db8::10"));
        input.add(IpAddress.parse("2001:0DB8:0:0:0:0:0:10"));
        input.add(IpAddress.parse("192.0.2.10"));
        BlockedIpParameters parameters = new BlockedIpParameters(input);
        input.clear();

        BlockedIpParameters expected = new BlockedIpParameters(Set.of(
                IpAddress.parse("192.0.2.10"), IpAddress.parse("2001:db8::10")));
        assertEquals(expected, parameters);
        assertEquals(expected.hashCode(), parameters.hashCode());
        assertThrows(UnsupportedOperationException.class, () -> parameters.addresses().clear());
    }

    @Test
    void acceptsUpTo1024DistinctAddresses() {
        Set<IpAddress> addresses = new HashSet<>();
        for (int i = 0; i < 1024; i++) {
            addresses.add(IpAddress.parse("2001:db8::" + Integer.toHexString(i)));
        }

        assertEquals(1024, new BlockedIpParameters(addresses).addresses().size());
        addresses.add(IpAddress.parse("192.0.2.1"));
        assertThrows(IllegalArgumentException.class, () -> new BlockedIpParameters(addresses));
    }

    @Test
    void rejectsNullSetAndElements() {
        Set<IpAddress> addresses = new HashSet<>();
        addresses.add(null);
        assertThrows(NullPointerException.class, () -> new BlockedIpParameters(addresses));
        assertThrows(NullPointerException.class, () -> new BlockedIpParameters(null));
    }
}
