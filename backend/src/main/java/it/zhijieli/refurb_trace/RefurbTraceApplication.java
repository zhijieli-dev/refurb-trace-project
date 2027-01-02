package it.zhijieli.refurb_trace;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class RefurbTraceApplication {

	public static void main(String[] args) {
		SpringApplication.run(RefurbTraceApplication.class, args);
	}

}
