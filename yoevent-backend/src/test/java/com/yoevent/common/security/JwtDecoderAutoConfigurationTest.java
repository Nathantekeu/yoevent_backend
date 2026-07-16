package com.yoevent.common.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class JwtDecoderAutoConfigurationTest {

    @Test
    public void testDecoderInitializationWithJwks() throws Exception {
        JwtDecoderAutoConfiguration config = new JwtDecoderAutoConfiguration();
        JwtDecoder decoder = config.yoeventJwtDecoder(
                null, 
                "defaultSecretKeyWithAtLeast256BitsLength1234567890", 
                "https://kernel-core.yowyob.com/.well-known/jwks.json"
        );
        assertNotNull(decoder);
    }
}
