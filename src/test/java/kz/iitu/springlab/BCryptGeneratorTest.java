
package kz.iitu.springlab;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class BCryptGeneratorTest {

    @Test
    void generateHashes() {
        var encoder = new BCryptPasswordEncoder(10);

        System.out.println("USER_HASH=" + encoder.encode("user123"));
        System.out.println("ADMIN_HASH=" + encoder.encode("admin123"));
        System.out.println("SECOND_USER_HASH=" + encoder.encode("user123"));
    }
}
