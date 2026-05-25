package com.mediexp.mediexp;

import com.mediexp.mediexp.config.OpenAiProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(OpenAiProperties.class)
public class MediexpApplication {

    public static void main(String[] args) {
        SpringApplication.run(MediexpApplication.class, args);
    }
}
