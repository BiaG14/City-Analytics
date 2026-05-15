package org.example.city_analytics;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;

import java.util.Random;

public class PublicSurveillanceCamera {
    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.out.println("Args: <cameraId> <location>");
            return;
        }
        String[] issues={"Throwing garbage on the street", "Stealing", "Loud noises", "Aggressive behaviour"};
        Random random = new Random();
        ObjectMapper mapper = new ObjectMapper();
        String cameraId = args[0];
        String location = args[1];
        String tag = "event.surveillance";

        try (Connection conn = RabbitMQUtils.getConnection();
             Channel channel = conn.createChannel()) {

            channel.exchangeDeclare(RabbitMQUtils.EXCHANGE_NAME, "topic");

            for (int i = 0; i < 4; i++) {
                CameraEvent event = new CameraEvent(cameraId, location, "surveillance_detected");
                event.details=issues[random.nextInt(issues.length)];
                String jsonMessage = mapper.writeValueAsString(event);

                channel.basicPublish(RabbitMQUtils.EXCHANGE_NAME, tag, null, jsonMessage.getBytes("UTF-8"));
                System.out.println("Surveillance Event: " + jsonMessage);
                try{
                    Thread.sleep(2500);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }
    }
}
