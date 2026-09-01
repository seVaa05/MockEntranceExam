package rs.ac.bg.fon.backend.security;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .httpBasic(httpBasic -> httpBasic.disable())
                .formLogin(formLogin -> formLogin.disable())
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((request, response, authException) ->
                                response.sendError(HttpServletResponse.SC_UNAUTHORIZED))
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                response.sendError(HttpServletResponse.SC_FORBIDDEN))
                )
                .sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth->auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/candidates").permitAll()
                        // allow frontend that posts to /candidates (no /api prefix) during registration
                        .requestMatchers(HttpMethod.POST, "/candidates").permitAll()
                        // explicitly allow verification link endpoint without auth (all methods)
                        .requestMatchers("/api/auth/verify-email").permitAll()
                        // allow exchange of one-time verification code without auth
                        .requestMatchers(HttpMethod.POST, "/api/auth/exchange-verification-code").permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/terms/candidate-counts").hasRole("ADMINISTRATOR")
                        .requestMatchers(HttpMethod.GET, "/api/terms/candidates.pdf").hasRole("ADMINISTRATOR")
                        .requestMatchers(HttpMethod.GET, "/api/terms", "/api/terms/**").hasAnyRole("CANDIDATE", "ADMINISTRATOR")
                        .requestMatchers(HttpMethod.POST, "/api/terms").hasRole("ADMINISTRATOR")
                        .requestMatchers(HttpMethod.PUT, "/api/terms/**").hasRole("ADMINISTRATOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/terms/**").hasRole("ADMINISTRATOR")

                        .requestMatchers(HttpMethod.POST, "/api/registrations").hasRole("CANDIDATE")
                        .requestMatchers(HttpMethod.POST, "/api/registrations/with-items").hasRole("CANDIDATE")
                        .requestMatchers(HttpMethod.POST, "/api/registrations/*/approve").hasRole("ADMINISTRATOR")
                        .requestMatchers(HttpMethod.GET, "/api/registrations").hasRole("ADMINISTRATOR")
                        .requestMatchers(HttpMethod.GET, "/api/registrations/my").hasRole("CANDIDATE")
                        .requestMatchers(HttpMethod.GET, "/api/registrations/**").hasAnyRole("CANDIDATE", "ADMINISTRATOR")
                        .requestMatchers(HttpMethod.PUT, "/api/registrations/**").hasRole("ADMINISTRATOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/registrations/**").hasRole("CANDIDATE")

                        .requestMatchers(HttpMethod.POST, "/api/registration-items").hasRole("CANDIDATE")
                        .requestMatchers(HttpMethod.GET, "/api/registration-items/registration/**").hasAnyRole("CANDIDATE", "ADMINISTRATOR")
                        .requestMatchers("/api/registration-items", "/api/registration-items/**").hasRole("ADMINISTRATOR")

                        .requestMatchers(HttpMethod.POST, "/api/payments/*/simulate-success").hasRole("CANDIDATE")
                        .requestMatchers("/api/payments", "/api/payments/**").hasRole("ADMINISTRATOR")
                        .requestMatchers("/api/administrators", "/api/administrators/**").hasRole("ADMINISTRATOR")
                        .requestMatchers("/api/candidates", "/api/candidates/**").hasRole("ADMINISTRATOR")
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

}
