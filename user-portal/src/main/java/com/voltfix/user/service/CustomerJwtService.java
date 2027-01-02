package com.voltfix.user.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

@Service
public class CustomerJwtService {
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();
    private final byte[] secret;
    private final ObjectMapper objectMapper;

    public CustomerJwtService(@Value("${voltfix.jwt.secret}") String secret, ObjectMapper objectMapper) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        if (this.secret.length < 32) throw new IllegalStateException("VOLTFIX_JWT_SECRET must contain at least 32 bytes.");
        this.objectMapper = objectMapper;
    }

    public String issue(Long customerId) {
        long now = Instant.now().getEpochSecond();
        try {
            String header = ENCODER.encodeToString(objectMapper.writeValueAsBytes(Map.of("alg", "HS256", "typ", "JWT")));
            String payload = ENCODER.encodeToString(objectMapper.writeValueAsBytes(Map.of("sub", customerId.toString(), "iat", now, "exp", now + 43200)));
            String content = header + "." + payload;
            return content + "." + ENCODER.encodeToString(sign(content));
        } catch (Exception ex) {
            throw new IllegalStateException("Could not create the customer access token.");
        }
    }

    public Long customerId(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) return null;
        try {
            String[] parts = authorization.substring(7).split("\\.");
            if (parts.length != 3) return null;
            byte[] expected = sign(parts[0] + "." + parts[1]);
            if (!MessageDigest.isEqual(expected, DECODER.decode(parts[2]))) return null;
            JsonNode payload = objectMapper.readTree(DECODER.decode(parts[1]));
            if (!"HS256".equals(objectMapper.readTree(DECODER.decode(parts[0])).path("alg").asText())) return null;
            if (payload.path("exp").asLong(0) <= Instant.now().getEpochSecond()) return null;
            return Long.valueOf(payload.path("sub").asText());
        } catch (Exception ex) {
            return null;
        }
    }

    private byte[] sign(String content) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret, "HmacSHA256"));
        return mac.doFinal(content.getBytes(StandardCharsets.US_ASCII));
    }
}
