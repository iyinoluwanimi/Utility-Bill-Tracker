package com.friendlyNeighbours.utils;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil {

    private static final String HASH_ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String DELIMITER = ":";
    private static final int SALT_LENGTH_BYTES = 16;
    private static final int ITERATION_COUNT = 65_536;
    private static final int KEY_LENGTH_BITS = 256;

    public static String hash(String plainTextPassword) {
        byte[] salt = generateSalt();
        byte[] hashedPassword = deriveHash(plainTextPassword, salt);

        String encodedSalt = encodeToBase64(salt);
        String encodedHash = encodeToBase64(hashedPassword);

        return encodedSalt + DELIMITER + encodedHash;
    }

    public static boolean matches(String plainTextPassword, String storedPasswordHash) {
        String[] passwordParts = storedPasswordHash.split(DELIMITER);
        String encodedSalt = passwordParts[0];
        String expectedEncodedHash = passwordParts[1];

        byte[] salt = decodeFromBase64(encodedSalt);
        byte[] actualHashedPassword = deriveHash(plainTextPassword, salt);
        String actualEncodedHash = encodeToBase64(actualHashedPassword);

        return actualEncodedHash.equals(expectedEncodedHash);
    }

    private static byte[] generateSalt() {
        byte[] salt = new byte[SALT_LENGTH_BYTES];
        new SecureRandom().nextBytes(salt);
        return salt;
    }

    private static byte[] deriveHash(String plainTextPassword, byte[] salt) {
        try {
            PBEKeySpec keySpecification = new PBEKeySpec(
                    plainTextPassword.toCharArray(),
                    salt,
                    ITERATION_COUNT,
                    KEY_LENGTH_BITS
            );
            SecretKeyFactory keyFactory = SecretKeyFactory.getInstance(HASH_ALGORITHM);
            return keyFactory.generateSecret(keySpecification).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException exception) {
            throw new IllegalStateException("Error while hashing password", exception);
        }
    }

    private static String encodeToBase64(byte[] rawBytes) {
        return Base64.getEncoder().encodeToString(rawBytes);
    }

    private static byte[] decodeFromBase64(String base64Text) {
        return Base64.getDecoder().decode(base64Text);
    }
}
