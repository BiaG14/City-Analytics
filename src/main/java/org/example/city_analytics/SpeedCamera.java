package org.example.city_analytics;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;

import java.util.Random;

public class SpeedCamera {
    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.out.println("Args: <cameraId> <location>");
            return;
        }

        String cameraId = args[0];
        String location = args[1];
        String tag = "event.speed";
        ObjectMapper mapper = new ObjectMapper();
        Random random = new Random();

        try (Connection conn = RabbitMQUtils.getConnection();
             Channel channel = conn.createChannel()) {

            channel.exchangeDeclare(RabbitMQUtils.EXCHANGE_NAME, "topic");

            for (int i = 0; i < 10; i++) {
                float speed = 30 + random.nextFloat() * 40;

                if (speed > 50.0) {
                    CameraEvent event = new CameraEvent(cameraId, location, "speed_detected");
                    event.details= String.format("Speed %.2f ",speed);
                    String jsonMessage = mapper.writeValueAsString(event);

                    channel.basicPublish(RabbitMQUtils.EXCHANGE_NAME, tag, null, jsonMessage.getBytes("UTF-8"));

                    System.out.println("Speed Event: " + jsonMessage);
                }
                Thread.sleep(2000); // delay between readings
            }
        }
    }
}
