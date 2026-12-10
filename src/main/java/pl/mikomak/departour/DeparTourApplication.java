package pl.mikomak.departour;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@OpenAPIDefinition(info = @Info(title = "DeparTour API", version = "1.0.0"))
public class DeparTourApplication {

    public static void main(String[] args) {
        SpringApplication.run(DeparTourApplication.class, args);
    }

}
