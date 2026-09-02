package archmap.com.architecturemap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ArchitectureMapApplication {

    public static void main(String[] args) {
        SpringApplication.run(ArchitectureMapApplication.class, args);
    }

}
