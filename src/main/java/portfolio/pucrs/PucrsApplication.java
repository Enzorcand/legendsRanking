package portfolio.pucrs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PucrsApplication {

    public static void main(String[] args) {
        SpringApplication.run(PucrsApplication.class, args);
    }

}
