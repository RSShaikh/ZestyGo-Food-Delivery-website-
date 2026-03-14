package com.example.demo;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource())) // enable CORS
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//            .authorizeHttpRequests(auth -> auth
//                .requestMatchers("/api/auth/**").permitAll()
//                .requestMatchers("/api/restaurants/**", "/api/menu/**", "/api/orders/**").hasRole("ADMIN")
//                .anyRequest().authenticated()
            .authorizeHttpRequests(auth -> auth
//            	    .requestMatchers("/api/auth/**").permitAll()
//
//            	    // Customers can view
//            	    
//            	    .requestMatchers(HttpMethod.GET, "/api/restaurants/**", "/api/menu/**").hasAnyRole("USER", "ADMIN")
//            	    .requestMatchers(HttpMethod.POST, "/api/orders/**").hasRole("USER")
//
//            	    // Admins can manage
//            	    .requestMatchers(HttpMethod.POST, "/api/restaurants/**", "/api/menu/**").hasRole("ADMIN")
//            	    .requestMatchers(HttpMethod.PUT, "/api/restaurants/**", "/api/menu/**").hasRole("ADMIN")
//            	    .requestMatchers(HttpMethod.DELETE, "/api/restaurants/**", "/api/menu/**").hasRole("ADMIN")
//
//            	    .anyRequest().authenticated()
            		// Public endpoints 
            		.requestMatchers("/api/auth/**").permitAll() 
            		.requestMatchers("/payment/verify").permitAll()
            		.requestMatchers("/api/contact").permitAll()
            		.requestMatchers(HttpMethod.GET, "/api/restaurants/**", "/api/menu/**").permitAll() 
            		// Customer endpoints 
            		.requestMatchers(HttpMethod.POST, "/api/orders/**").hasRole("USER") 
         
            		.requestMatchers("/api/cart/**").hasRole("USER") 
            		// Admin endpoints 
            		.requestMatchers("/api/users/**").hasRole("ADMIN")
            		.requestMatchers(HttpMethod.POST, "/api/restaurants/**", "/api/menu/**").hasRole("ADMIN") 
            		.requestMatchers(HttpMethod.PUT, "/api/restaurants/**", "/api/menu/**").hasRole("ADMIN") 
            		.requestMatchers(HttpMethod.DELETE, "/api/restaurants/**", "/api/menu/**").hasRole("ADMIN")
            		
            		// Delivery endpoints
            		.requestMatchers(HttpMethod.POST, "/api/deliveries/assign").hasRole("ADMIN") // ✅ only admin can assign 
            		.requestMatchers(HttpMethod.PUT, "/api/deliveries/*/status").hasAnyRole("ADMIN","DELIVERY") // ✅ delivery person updates status 
            		.requestMatchers(HttpMethod.GET, "/api/deliveries/person/**").hasRole("DELIVERY") // delivery person sees their orders 
            		.requestMatchers(HttpMethod.GET, "/api/deliveries/order/**").hasAnyRole("ADMIN","DELIVERY") // admin or delivery can check
            		
            		// Everything else requires authentication 
            		.anyRequest().authenticated()
            	)

            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:3000")); // allow React frontend
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
