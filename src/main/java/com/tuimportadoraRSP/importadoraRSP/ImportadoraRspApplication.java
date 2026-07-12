package com.tuimportadoraRSP.importadoraRSP;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class ImportadoraRspApplication {

	public static void main(String[] args) {
		SpringApplication.run(ImportadoraRspApplication.class, args);
	}
}
