package pl.korty.tennis.security;

import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

@DisplayName("JwtService — testy jednostkowe")
class JwtServiceTest {

    private static final String SECRET = "test-secret-key-do-testow-jednostkowych-1234567890-abcd";

    @Test
    @DisplayName("generuje token, który da się sparsować i odczytać username oraz rolę")
    void generateAndParse_roundTrip() {
        JwtService service = new JwtService(SECRET, 3_600_000);

        String token = service.generateToken("jan", "ADMIN");

        assertThat(service.extractUsername(token)).isEqualTo("jan");
        assertThat(service.parse(token).get("role", String.class)).isEqualTo("ADMIN");
    }

    @Test
    @DisplayName("wygasły token rzuca ExpiredJwtException")
    void expiredToken_throws() {
        JwtService service = new JwtService(SECRET, -1_000);

        String token = service.generateToken("jan", "USER");

        assertThatThrownBy(() -> service.parse(token))
                .isInstanceOf(ExpiredJwtException.class);
    }
}
