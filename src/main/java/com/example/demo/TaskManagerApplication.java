package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TaskManagerApplication {

    public static void main(String[] args) {

        SpringApplication.run(TaskManagerApplication.class, args);

        openBrowser();
    }

    private static void openBrowser() {

        try {
            new ProcessBuilder(
                "rundll32",
                "url.dll,FileProtocolHandler",
                "http://localhost:8080/"
            ).start();

        } catch (Exception e) {
            System.out.println("Unable to open browser automatically.");
        }
    }
}