package org.example.city_analytics;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;

import java.util.Random;

public class TrafficCamera {
    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.out.println("Args: <cameraId> <location>");
            return;
        }

        String cameraId = args[0];
        String location = args[1];
        String[] types={"Light Traffic", "Moderate Congestion", "Heavy Traffic", "Gridlock"};
        String tag = "event.traffic";
        ObjectMapper mapper = new ObjectMapper();
        Random random = new Random();
        try (Connection conn = RabbitMQUtils.getConnection();
             Channel channel = conn.createChannel()) {

            channel.exchangeDeclare(RabbitMQUtils.EXCHANGE_NAME, "topic");

            for (int i = 0; i < 5; i++) {
                CameraEvent event = new CameraEvent(cameraId, location, "traffic_congestion");
                event.details=types[random.nextInt(types.length)];
                String jsonMessage = mapper.writeValueAsString(event);

                channel.basicPublish(RabbitMQUtils.EXCHANGE_NAME, tag, null, jsonMessage.getBytes("UTF-8"));

                System.out.println("Traffic Event: " + jsonMessage);

                try {
                    Thread.sleep(3000);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }
    }
}
