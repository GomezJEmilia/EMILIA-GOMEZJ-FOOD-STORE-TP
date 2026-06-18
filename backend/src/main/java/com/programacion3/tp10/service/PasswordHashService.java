package com.programacion3.tp10.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PasswordHashService {

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public String encode(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    public boolean matches(
            String rawPassword,
            String encodedPassword) {

        if (rawPassword == null || encodedPassword == null) {
            return false;
        }

        try {
            return passwordEncoder.matches(
                    rawPassword,
                    encodedPassword
            );
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
