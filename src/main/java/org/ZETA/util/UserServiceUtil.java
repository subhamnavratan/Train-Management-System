package org.ZETA.util;


import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class UserServiceUtil {

    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // Hash a plain password
    public static String hashPassword(String plainPassword) {
        return encoder.encode(plainPassword);
    }

    // Check if a plain password matches the hashed password
    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        return encoder.matches(plainPassword, hashedPassword);
    }
}
