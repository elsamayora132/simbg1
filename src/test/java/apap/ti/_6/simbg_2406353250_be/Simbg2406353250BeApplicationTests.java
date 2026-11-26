package apap.ti._6.simbg_2406353250_be;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:simbg_test;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "jwt.secret=01234567890123456789012345678901",
        "api.key=test-api-key",
        "mbg1.base-url=http://localhost:9001",
        "mbg2.base-url=http://localhost:9002",
        "mbg3.base-url=http://localhost:9003",
        "mbg4.base-url=http://localhost:9004",
        "mbg5.base-url=http://localhost:9005"
})
class Simbg2406353250BeApplicationTests {

    @Test
    void contextLoads() {
        // Memastikan Spring Application Context berhasil dimuat.
    }
}