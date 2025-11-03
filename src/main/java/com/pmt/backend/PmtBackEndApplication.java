package com.pmt.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class PmtBackEndApplication {

	public static void main(String[] args) {
		SpringApplication.run(PmtBackEndApplication.class, args);
	}
}
