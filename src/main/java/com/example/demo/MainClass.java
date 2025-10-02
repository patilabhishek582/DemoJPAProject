package com.example.demo;

import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MainClass {
    public static void main(String[] args) {
        //implement run method from SpringApplication class
        org.springframework.boot.SpringApplication.run(MainClass.class, args);
    }
}
