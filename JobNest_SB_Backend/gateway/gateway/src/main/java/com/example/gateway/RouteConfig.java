package com.example.gateway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RouteConfig {

    @Bean
    public RouteLocator routeLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("AUTHENTICATION", r -> r.path("/auth/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("http://localhost:8081"))
                .route("USERPROFILE", r -> r.path("/register/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("http://localhost:8082")) // Assuming Service B runs on port 8082
                .route("JOBSERVICE", r -> r.path("/jobs/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("http://localhost:8083"))
                                .route("BOOKMARKSERVICE", r -> r.path("/bookmark/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("http://localhost:8084"))
                .route("SPRING-AI", r -> r.path("/ai/**")
                        .filters(f -> f.stripPrefix(1))
                        .uri("http://localhost:8085"))
                .build();
    }

}
