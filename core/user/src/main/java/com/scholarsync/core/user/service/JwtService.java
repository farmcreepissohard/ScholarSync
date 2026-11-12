package com.scholarsync.core.user.service;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;

import com.scholarsync.core.user.dto.server.TokenPayload;
import com.scholarsync.core.user.error.ErrorCode;
import com.scholarsync.core.user.error.exceptions.BaseException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final JwtDecoder jwtDecoder;

    public String generateAccessToken(UUID userId, UUID sessionId) {
        Instant now = Instant.now();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(userId.toString())
                .claim("sid", sessionId.toString())
                .claim("typ", "access")
                .issuedAt(now)
                .expiresAt(now.plus(15, ChronoUnit.MINUTES))
                .build();

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public String generateRefreshToken(UUID userId, UUID tokenId, UUID sessionId, OffsetDateTime expiredAt) {
        Instant now = Instant.now();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(userId.toString())
                .id(tokenId.toString())
                .claim("sid", sessionId.toString())
                .claim("typ", "refresh")
                .issuedAt(now)
                .expiresAt(expiredAt.toInstant())
                .build();

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public TokenPayload verifyRefreshToken(String refreshToken) {
        Jwt jwt = jwtDecoder.decode(refreshToken);

        try {
            if (jwt.getClaim("typ").equals("refresh")) {
                throw new BaseException(ErrorCode.BAD_REFRESH);
            }

            return new TokenPayload(UUID.fromString(jwt.getId()), UUID.fromString(jwt.getSubject()),
                    UUID.fromString(jwt.getClaimAsString("sid")));

        } catch (JwtException | IllegalArgumentException ex) {
            throw new BaseException(ErrorCode.BAD_REFRESH);
        }
    }

}
