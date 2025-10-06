package com.jobportalapp.JobService;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient
@SpringBootApplication
public class JobsServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(JobsServiceApplication.class, args);
    }
}
