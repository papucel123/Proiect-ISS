package ro.iss.speedrun;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punct de intrare in aplicatie.
 * Spring Boot detecteaza automat toate componentele (@Service, @Repository, @Controller).
 */
@SpringBootApplication
public class SpeedrunApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpeedrunApplication.class, args);
    }
}
