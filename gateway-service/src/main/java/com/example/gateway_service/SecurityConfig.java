package com.example.gateway_service;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

        @Bean
        SecurityWebFilterChain springSecurityFilterChain(
                        ServerHttpSecurity http) {

                return http
                                .csrf(ServerHttpSecurity.CsrfSpec::disable)

                                .authorizeExchange(exchanges -> exchanges

                                                .pathMatchers(
                                                                "/actuator/**",
                                                                "/public/**",
                                                                "/api/users/**",
                                                                "/api/partners/**",
                                                                "/api/shipments/tracking/**",
                                                                "/api/tracking/**",
                                                        "/admin/**")
                                                .permitAll()

                                                

                                                .anyExchange()
                                                .authenticated())

                                .oauth2ResourceServer(oauth -> oauth.jwt(Customizer.withDefaults()))

                                .build();

        }

        @Bean
        JwtAuthenticationConverter jwtAuthenticationConverter() {

                JwtAuthenticationConverter converter = new JwtAuthenticationConverter();

                converter.setJwtGrantedAuthoritiesConverter(
                                new KeycloakRoleConverter());

                return converter;
        }
}