package com.example.userlab;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class PasswordHashTest {

    @Test
    void makeHashForLab() {
        String p = System.getenv("LAB_PASSWORD");
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hash = encoder.encode(p == null ? "111111" : p);
        System.out.println("LAB_HASH=" + hash);
        System.out.println("MATCH=" + encoder.matches(p == null ? "111111" : p, hash));
    }
}
