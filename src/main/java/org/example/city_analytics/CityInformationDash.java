package org.example.city_analytics;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.DeliverCallback;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class CityInformationDash {

    private static int numberOfSpeedFines = 0;
    private static int numberOfLocalFines = 0;
    private static final Map<String, Integer> finesPerLoc = new HashMap<>();
    private static final ObjectMapper mapper = new ObjectMapper();

    public static void main(String[] args) throws Exception {
        String name = "CityDashboard";

        String tag1="event.speed";
        String tag2="event.surveillance";

        try (Connection conn = RabbitMQUtils.getConnection();
             Channel channel = conn.createChannel()) {

            channel.exchangeDeclare(RabbitMQUtils.EXCHANGE_NAME, "topic");
            String queueName = channel.queueDeclare().getQueue();
            channel.queueBind(queueName, RabbitMQUtils.EXCHANGE_NAME, tag1);
            channel.queueBind(queueName, RabbitMQUtils.EXCHANGE_NAME, tag2);
            System.out.println(name + " listening for tags: " + tag1 + ", " +tag2);


            DeliverCallback deliverCallback = (consumerTag, delivery) -> {
                String jsonMessage = new String(delivery.getBody(), StandardCharsets.UTF_8);
                String routingKey = delivery.getEnvelope().getRoutingKey();

                try {
                    CameraEvent event = mapper.readValue(jsonMessage, CameraEvent.class);
                    String location = event.location;

                    finesPerLoc.put(location, finesPerLoc.getOrDefault(location, 0) + 1);

                    if (routingKey.equals("event.speed")) {
                        numberOfSpeedFines++;
                    } else if (routingKey.equals("event.surveillance")) {
                        numberOfLocalFines++;
                    }
                    printDashboard();
                } catch (Exception e) {
                    System.err.println("Error processing message: " + e.getMessage());
                }

                printDashboard();
            };

            channel.basicConsume(queueName, true, deliverCallback, consumerTag -> { });

            System.out.println(name + " is running. Press Ctrl+C to exit.");
            while (true) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e){
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    private static void printDashboard() {
        System.out.println("Total Speed Fines: " + numberOfSpeedFines);
        System.out.println("Total Local Fines: " + numberOfLocalFines);

        int maxFines = -1;
        for (int count : finesPerLoc.values()) {
            if (count > maxFines) maxFines = count;
        }

        System.out.print("Most dangerous neighborhoods: ");
        if (maxFines > 0) {
            for (Map.Entry<String, Integer> entry : finesPerLoc.entrySet()) {
                if (entry.getValue() == maxFines) {
                    System.out.print(entry.getKey() + " (" + entry.getValue() + " incidents) ");
                }
            }
            System.out.println();
        } else {
            System.out.println("None yet.");
        }

    }
}