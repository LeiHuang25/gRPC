package com.hotelbooking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.WebApplicationType;

@SpringBootApplication
public class HotelGrpcApplication {

    public static void main(String[] args) {
        new SpringApplicationBuilder(HotelGrpcApplication.class)
            .web(WebApplicationType.NONE) 
            .run(args);
        
        System.out.println("gRPC Server dans le port 9090 ...");
    }
}