package com.logistics.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

import java.io.BufferedReader;
import java.io.InputStreamReader;

@SpringBootApplication
@EnableDiscoveryClient
public class NotificationServiceApplication {

    public static void main(String[] args) {
        ensureRabbitMqIsRunning();
        SpringApplication.run(NotificationServiceApplication.class, args);
    }

    private static void ensureRabbitMqIsRunning() {
        try {
            // Check if container exists and is running
            Process checkProcess = Runtime.getRuntime().exec("docker inspect -f {{.State.Running}} rabbitmq");
            BufferedReader reader = new BufferedReader(new InputStreamReader(checkProcess.getInputStream()));
            String status = reader.readLine();
            checkProcess.waitFor();

            if ("true".equals(status)) {
                System.out.println("[OK] RabbitMQ is already running in Docker.");
                return;
            }

            if ("false".equals(status)) {
                System.out.println("[WARN] RabbitMQ container exists but is stopped. Starting it now...");
                Process startProcess = Runtime.getRuntime().exec("docker start rabbitmq");
                startProcess.waitFor();
                System.out.println("[OK] RabbitMQ started successfully.");
            } else {
                System.out.println("[WARN] RabbitMQ container not found. Creating and starting a new one...");
                Process createProcess = Runtime.getRuntime().exec("docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management");
                createProcess.waitFor();
                System.out.println("[OK] RabbitMQ created and started successfully.");
            }

            // Give RabbitMQ a few seconds to fully initialize before Spring AMQP tries to connect
            Thread.sleep(5000);

        } catch (Exception e) {
            System.err.println("[ERROR] Failed to automatically start RabbitMQ: " + e.getMessage());
        }
    }

}
