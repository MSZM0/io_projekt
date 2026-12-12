package pl.put.poznan.sqc.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Klasa startowa aplikacji Scenario Quality Checker (Spring Boot).
 */
@SpringBootApplication(scanBasePackages = {"pl.put.poznan.sqc"})
public class ScenarioQualityCheckerApplication {

    /**
     * Uruchamia aplikację.
     *
     * @param args argumenty wiersza poleceń
     */
    public static void main(String[] args) {
        SpringApplication.run(ScenarioQualityCheckerApplication.class, args);
    }
}
