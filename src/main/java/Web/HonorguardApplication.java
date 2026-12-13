package Web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Starts the web server. The console game is still started from Main. */
@SpringBootApplication
public class HonorguardApplication {
    public static void main(String[] args) {
        SpringApplication.run(HonorguardApplication.class, args);
    }
}
