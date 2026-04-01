package com.gradelabs.config;

import com.gradelabs.repository.D1Client;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Files;
import java.nio.file.Paths;

@Configuration
public class SchemaInitializer {

    @Bean
    ApplicationRunner loadSchema(D1Client d1Client) {
        return args -> {
            String schema = Files.readString(Paths.get("src/main/resources/db/schema.sql"));
            String[] statements = schema.split(";");

            for (String sql : statements) {
                if (!sql.trim().isEmpty()) {
                    try {
                        d1Client.executeSchemaStatement(sql.trim() + ";");
                    } catch (Exception e) {
                        System.err.println("Failed to execute: " + sql);
                        e.printStackTrace();
                    }
                }
            }
        };
    }
}
