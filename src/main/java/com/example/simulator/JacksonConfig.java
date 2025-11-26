package com.example.simulator;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class JacksonConfig {

    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        // The @JsonTypeInfo annotations on the model classes are sufficient.
        // The global default typing was conflicting with it.
        return new ObjectMapper();
    }
}
