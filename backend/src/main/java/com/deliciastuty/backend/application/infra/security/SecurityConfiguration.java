package com.deliciastuty.backend.application.infra.security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfiguration {
    @Value("${CORS_ALLOWED_ORIGIN}")
    private String cors_allowed_origin;

    private final SecurityFilter securityFilter;

    // substitui a tela de login padrao do spring para a logica de autenticacao q eu criei
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.POST, "/v1/auth/register").permitAll()
                        .requestMatchers(HttpMethod.POST, "/v1/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/v1/auth/login").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/v1/auth/mfa/setup").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/v1/auth/mfa/confirm").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/v1/auth/login/mfa/challenge").permitAll()
                        .requestMatchers(HttpMethod.POST, "/v1/auth/mfa/recovery").permitAll()
                        .requestMatchers(HttpMethod.POST, "/v1/auth/mfa/disable").hasAnyRole("USER", "ADMIN")

                        .requestMatchers(HttpMethod.POST, "/v1/address").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/v1/address/*").hasAnyRole("USER", "ADMIN")

                        .requestMatchers(HttpMethod.POST, "/v1/product").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/v1/product").permitAll()
                        .requestMatchers(HttpMethod.GET, "/v1/product/*").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/v1/product/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/v1/product/*/image").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.POST, "/v1/order").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/v1/order/*").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/v1/order/*/advance-status").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.POST, "/v1/cart/*").hasAnyRole("USER", "ADMIN")

                        .requestMatchers(HttpMethod.GET, "/v1/dashboard").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.POST, "/v1/webhooks/payment").permitAll()

                        //documentacao do swagger
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/swagger-ui.html"
                        ).permitAll()

                        .anyRequest().authenticated()
                )
                .addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    // configuracao simples do cors
    @Bean
    public UrlBasedCorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cors = new CorsConfiguration();
        cors.addAllowedOrigin(cors_allowed_origin);
        cors.addAllowedMethod("*");
        cors.addAllowedHeader("*");
        cors.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cors); // aplica para todas as rotas da API
        return source;
    }

    // metodo para o controller poder puxar as infos do authenticationManager
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    // instancia o encoder de senha
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
