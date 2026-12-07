package com.prueba.identity_server_rh.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import com.prueba.identity_server_rh.config.SecurityAuthProperties;

@Configuration
@EnableConfigurationProperties(SecurityAuthProperties.class)
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, SecurityAuthProperties props) throws Exception {
        String[] publicPaths = props.permitAllPaths().toArray(String[]::new);
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(management ->
                management.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeRequests(requests -> requests
                .antMatchers(publicPaths).permitAll()
                .anyRequest().authenticated());
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder(SecurityAuthProperties props) {
        return new BCryptPasswordEncoder(props.bcryptStrength());
    }

    @Bean
    UserDetailsService users(PasswordEncoder encoder, SecurityAuthProperties props) {

        UserDetails user = User.withUsername(props.user().username())
                .password(encoder.encode(props.user().password()))
                .roles(Role.RH_USER.name())
                .build();
        return new InMemoryUserDetailsManager(user);
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}