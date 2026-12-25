package domain;

import java.util.Set;

/** Pusty zbiór jest poprawny i oznacza brak dopasowań. */
public record BlockedIpParameters(Set<IpAddress> addresses) implements RuleParameters {
    public BlockedIpParameters {
        addresses = Set.copyOf(addresses);
        if (addresses.size() > 1024) {
            throw new IllegalArgumentException("At most 1024 distinct IP addresses are allowed");
        }
    }
}
