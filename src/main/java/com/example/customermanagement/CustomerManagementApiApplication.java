package com.example.customermanagement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CustomerManagementApiApplication {
    private static final Logger log = LoggerFactory.getLogger(CustomerManagementApiApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(CustomerManagementApiApplication.class, args);
        log.info("CustomerManagementApiApplication started successfully");
    }
}
