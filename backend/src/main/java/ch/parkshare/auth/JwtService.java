package ch.parkshare.auth;

import ch.parkshare.benutzer.Benutzer;
import java.time.Clock;
import java.time.Instant;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final JwtEncoder encoder;
    private final JwtProperties properties;
    private final Clock clock;

    public JwtService(JwtEncoder encoder, JwtProperties properties, Clock clock) {
        this.encoder = encoder;
        this.properties = properties;
        this.clock = clock;
    }

    public String erstelleToken(Benutzer benutzer) {
        Instant jetzt = clock.instant();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("parkshare")
                .issuedAt(jetzt)
                .expiresAt(jetzt.plus(properties.gueltigkeit()))
                .subject(benutzer.getId().toString())
                .claim("email", benutzer.getEmail())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
