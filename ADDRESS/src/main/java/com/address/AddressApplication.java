package com.address;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class AddressApplication {

	public static void main(String[] args) {
//        System.setProperty("eureka.client.serviceUrl.defaultZone", "http://localhost:8761/eureka");
//      System.setProperty("eureka.instance.prefer-ip-address", "true");
        System.setProperty("eureka.instance.instance-id","${spring.cloud.client.ip-address}:${spring.application.name}:${server.port}");
        System.setProperty("eureka.instance.hostname", "${spring.cloud.client.ip-address}");
		SpringApplication.run(AddressApplication.class, args);
	}

}
