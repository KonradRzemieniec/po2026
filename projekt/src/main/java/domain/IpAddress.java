package domain;

import java.net.InetAddress;
import java.util.Objects;
import java.util.regex.Pattern;

/** Adres porównywany według wartości liczbowej, w ujednoliconym zapisie JDK. */
public record IpAddress(String value) {
    private static final String OCTET = "(?:0|[1-9][0-9]{0,2})";
    private static final String IPV4 = OCTET + "(?:\\." + OCTET + "){3}";
    // Ograniczamy składnię przed sprawdzeniem zakresów i kompresji przez JDK.
    private static final Pattern LITERAL = Pattern.compile(
            IPV4 + "|(?:[0-9a-fA-F]{0,4}:){1,8}(?:[0-9a-fA-F]{0,4}|" + IPV4 + ")");

    public IpAddress {
        Objects.requireNonNull(value, "value");
        if (!LITERAL.matcher(value).matches()) {
            throw new IllegalArgumentException("Expected an IPv4 or IPv6 literal");
        }
        try {
            value = InetAddress.ofLiteral(value).getHostAddress();
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid IP address");
        }
    }

    /** Przyjmuje pojedynczy literał IPv4 lub IPv6 bez prefiksu CIDR i strefy, bez odpytywania DNS. */
    public static IpAddress parse(String text) {
        return new IpAddress(text);
    }
}
