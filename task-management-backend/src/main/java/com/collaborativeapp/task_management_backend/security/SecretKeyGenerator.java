package com.collaborativeapp.task_management_backend.security;

import java.security.SecureRandom;
import java.util.Base64;

public class SecretKeyGenerator {

    public static void main(String[] args) {
        // Define the key length in bytes (32 bytes = 256 bits for HS256)
        int keyLengthBytes = 32;

        // Generate a secure random byte array
        SecureRandom secureRandom = new SecureRandom();
        byte[] keyBytes = new byte[keyLengthBytes];
        secureRandom.nextBytes(keyBytes);

        // Encode the byte array as a Base64 string
        String base64SecretKey = Base64.getEncoder().encodeToString(keyBytes);

        // Print the generated key
        System.out.println("Generated JWT Secret Key (Base64 Encoded):");
        System.out.println(base64SecretKey);
    }
}