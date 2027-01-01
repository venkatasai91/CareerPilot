package com.careerpilot.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class CareerpilotEurekaServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(CareerpilotEurekaServerApplication.class, args);
	}

}
