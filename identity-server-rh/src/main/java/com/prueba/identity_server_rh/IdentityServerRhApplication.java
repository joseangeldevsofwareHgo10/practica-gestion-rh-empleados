package com.prueba.identity_server_rh;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class IdentityServerRhApplication {

	public static void main(String[] args) {
		SpringApplication.run(IdentityServerRhApplication.class, args);
	}

}
