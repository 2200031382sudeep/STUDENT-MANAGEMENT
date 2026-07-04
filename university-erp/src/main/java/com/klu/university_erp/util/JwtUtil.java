package com.klu.university_erp.util;

import org.springframework.stereotype.Component;

@Component
public class JwtUtil {

    public String generateToken(String username) {

        return "JWT_" + username + "_" +
                System.currentTimeMillis();
    }
}