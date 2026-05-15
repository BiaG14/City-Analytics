
//Traffic Police
package org.example.city_analytics;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.DeliverCallback;

import java.nio.charset.StandardCharsets;

public class TrafficPolice {
    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            System.out.println("Argument: <name>");
            return;
        }

        String name = args[0];
        String tag = "event.speed";

        ObjectMapper mapper = new ObjectMapper();

        try (Connection conn = RabbitMQUtils.getConnection();
             Channel channel = conn.createChannel()) {

            channel.exchangeDeclare(RabbitMQUtils.EXCHANGE_NAME, "topic");

            String queueName = channel.queueDeclare().getQueue();
            channel.queueBind(queueName, RabbitMQUtils.EXCHANGE_NAME, tag);
            System.out.println(name + " listening for tag: " + tag);


            DeliverCallback deliverCallback = (consumerTag, delivery) -> {
                String jsonMessage = new String(delivery.getBody(), StandardCharsets.UTF_8);
                String key=delivery.getEnvelope().getRoutingKey();
                try{
                    CameraEvent event = mapper.readValue(jsonMessage, CameraEvent.class);
                    String location = event.location;
                    String details=event.details;
                    System.out.println("Traffic Police detected speed "+details+" in "+location);
                }catch(Exception e){
                    System.err.println("Error processing message: " + e.getMessage());
                }


            };

            //register the handler as Callback with the channel when messages from queueName arrive
            channel.basicConsume(queueName, true, deliverCallback, consumerTag -> { });

            // keep the program running (forever)
            System.out.println(name + " is running. Press Ctrl+C to exit.");
            while (true) {
                try{
                    Thread.sleep(1000);
                } catch (InterruptedException e){
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            }
        }

}
