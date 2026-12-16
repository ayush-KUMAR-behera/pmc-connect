package com.pmc;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.data.web.config.EnableSpringDataWebSupport.PageSerializationMode;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@EnableSpringDataWebSupport(
	    pageSerializationMode = PageSerializationMode.VIA_DTO
	)
@SpringBootApplication
public class PmcBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(PmcBackendApplication.class, args);
		System.out.println("Belive");
	}

}
