package com.pastasluciana.mvcjavaweb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MvcjavawebApplication {

	public static void main(String[] args) {
		SpringApplication.run(MvcjavawebApplication.class, args);
	}

}
