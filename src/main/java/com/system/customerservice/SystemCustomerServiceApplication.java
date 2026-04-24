package com.system.customerservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class SystemCustomerServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(SystemCustomerServiceApplication.class, args);
	}

}
