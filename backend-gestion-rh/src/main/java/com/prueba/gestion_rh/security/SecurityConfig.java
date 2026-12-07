package com.prueba.gestion_rh.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableGlobalMethodSecurity(prePostEnabled = true)
@EnableConfigurationProperties(SecurityProperties.class)
public class SecurityConfig {

	@Bean
	SecurityFilterChain filterChain(HttpSecurity http, SecurityProperties props) throws Exception {
	    http
	        .csrf(csrf -> csrf.disable())
	        .authorizeRequests(requests -> requests
	            .antMatchers(props.permitAllArray()).permitAll()
	            .antMatchers(props.employeesPath()).hasRole(props.employeesRole())
	            .anyRequest().authenticated())
	        .oauth2ResourceServer(server -> server
	            .jwt().jwtAuthenticationConverter(jwtAuthenticationConverter()));
	    return http.build();
	}

    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter granted = new JwtGrantedAuthoritiesConverter();
        granted.setAuthoritiesClaimName(SecurityConstants.ROLES_CLAIM);
        granted.setAuthorityPrefix(SecurityConstants.ROLE_PREFIX);
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(granted);
        return converter;
    }
}