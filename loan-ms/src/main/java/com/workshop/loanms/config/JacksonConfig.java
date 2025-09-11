package com.workshop.loanms.config;

import com.fasterxml.jackson.databind.Module;
import org.openapitools.jackson.nullable.JsonNullableModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonConfig {
    @Bean
    public Module jsonNullableModule() {          // devuelve el Module de Jackson
        return new JsonNullableModule();
    }
}
