package com.kodama.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class KodamaAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(KodamaAiApplication.class, args);
    }
}
