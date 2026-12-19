package com.example.claims.auth;

import jakarta.servlet.DispatcherType;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder encoder,

            @Value("${CLAIMANT_PASSWORD:claimant-demo}")
            String claimantPassword,

            @Value("${OFFICER_PASSWORD:officer-demo}")
            String officerPassword
    ) {

        return new InMemoryUserDetailsManager(

                User.withUsername("claimant@example.com")
                        .password(encoder.encode(claimantPassword))
                        .roles("CLAIMANT")
                        .build(),

                User.withUsername("claimant2@example.com")
                        .password(encoder.encode(claimantPassword))
                        .roles("CLAIMANT")
                        .build(),

                User.withUsername("officer@example.com")
                        .password(encoder.encode(officerPassword))
                        .roles("STAFF")
                        .build(),

                User.withUsername("officer2@example.com")
                        .password(encoder.encode(officerPassword))
                        .roles("STAFF")
                        .build()
        );
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
                // Simplified configuration for local API demonstration.
                .csrf(AbstractHttpConfigurer::disable)

                // Do not create authentication sessions.
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                // Define access permissions.
                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()

                        .requestMatchers("/api/health")
                        .permitAll()

                        .requestMatchers("/api/auth/me")
                        .authenticated()

                        .requestMatchers("/api/staff/**")
                        .hasRole("STAFF")

                        .requestMatchers(
                                "/api/claims",
                                "/api/claims/**"
                        )
                        .hasRole("CLAIMANT")

                        .anyRequest()
                        .denyAll()
                )

                .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}