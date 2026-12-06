package lt.vgtu.konspektai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.modulith.Modulithic;
import org.springframework.scheduling.annotation.EnableScheduling;

@Modulithic(systemName = "Konspektai", sharedModules = "shared")
@SpringBootApplication
@EnableScheduling
public class KonspektaiApplication {

    public static void main(String[] args) {
        SpringApplication.run(KonspektaiApplication.class, args);
    }
}
