package org.ZETA.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // NOTE: UserDetailsService and PasswordEncoder are kept for /signup and /login,
    // and for the still-protected ADMIN routes.

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("adminpass"))
                .roles("ADMIN")
                .build();

        UserDetails user = User.builder()
                .username("user")
                .password(passwordEncoder.encode("userpass"))
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(admin, user);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        // ---------------- PUBLIC ACCESS (Permit All) ----------------
                        // Login, Signup, Search, and View Seats are public
                        .requestMatchers("/api/users/signup", "/api/users/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/trains/search", "/api/trains/*/seats").permitAll()

                        // FIX: User actions (fetch, book, cancel) are now PUBLIC
                        .requestMatchers(HttpMethod.POST, "/api/users/trains/book-seat").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/users/{userId}/bookings").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/api/users/{userId}/bookings/{ticketId}").permitAll()


                        // ---------------- ADMIN Role Required (STILL PROTECTED) ----------------
                        // Train CRUD operations remain protected
                        .requestMatchers(
                                "/api/trains/add",
                                "/api/trains/delete/{trainId}",
                                "/api/trains/update/{trainId}"
                        ).hasRole("ADMIN")

                        // ---------------- FALLBACK ----------------
                        // All other paths (especially ADMIN paths) must still be authenticated
                        .anyRequest().authenticated()
                )
                // We keep httpBasic() enabled for the ADMIN routes
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}