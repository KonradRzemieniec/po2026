package domain;

import java.time.Duration;
import java.util.Objects;

/** Próg i okno czasowe wspólne dla reguł sekwencyjnych. */
public record WindowParameters(int threshold, Duration window) implements RuleParameters {
    public WindowParameters {
        Objects.requireNonNull(window, "window");
        if (threshold < 2 || threshold > 1000) {
            throw new IllegalArgumentException("Threshold must be between 2 and 1000");
        }
        if (window.getNano() != 0 || window.getSeconds() < 1 || window.getSeconds() > 3600) {
            throw new IllegalArgumentException("Window must span 1 to 3600 whole seconds");
        }
    }
}
