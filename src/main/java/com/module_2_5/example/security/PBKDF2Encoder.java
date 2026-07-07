package com.module_2_5.example.security;

import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class PBKDF2Encoder implements PasswordEncoder {

    private static final String SECRET_KEY_INSTANCE = "PBKDF2WithHmacSHA512";

    @Value("${jwt.password.encoder.secret}")
    private String secret;
    @Value("${jwt.password.encoder.iterations}")
    private Integer iteration;
    @Value("${jwt.password.encoder.key-length}")
    private Integer keyLength;

    @Override
    public @Nullable String encode(@Nullable CharSequence rawPassword) {
        try {

            PBEKeySpec pbeKeySpec = new PBEKeySpec(rawPassword.toString().toCharArray(),
                    secret.getBytes(), iteration, keyLength);

            byte[] result = SecretKeyFactory
                    .getInstance(SECRET_KEY_INSTANCE)
                    .generateSecret(pbeKeySpec)
                    .getEncoded();
            return Base64.getEncoder().encodeToString(result);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean matches(@Nullable CharSequence rawPassword, @Nullable String encodedPassword) {
        return Objects.equals(encode(rawPassword), encodedPassword);
    }
}
