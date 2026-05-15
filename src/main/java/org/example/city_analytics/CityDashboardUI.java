package org.example.city_analytics;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.DeliverCallback;
import javafx.animation.ScaleTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class CityDashboardUI extends Application {

    private AnchorPane root;
    private final Map<String, Hotspot> hotspots = new HashMap<>();
    private final VBox liveFeed = new VBox(5);
    private final Label speedStats = new Label("Total Speed Fines: 0");
    private final Label surveillanceStats = new Label("Total Public Surveillance Fines: 0");
    private VBox policeBox;
    private VBox localBox;
    private VBox navBox;

    private int totalSpeed = 0;
    private int totalSurveillance = 0;

    @Override
    public void start(Stage primaryStage) {

        TabPane tabPane = new TabPane();

        Tab mapTab = new Tab("Live map");
        mapTab.setClosable(false);

        HBox mapContent = new HBox(15);
        mapContent.setStyle("-fx-background-color: #2c3e50; -fx-padding: 10;");
        root = new AnchorPane();

        Image mapImg = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/Timisoara_map.png")));
        ImageView mapView = new ImageView(mapImg);
        mapView.setPreserveRatio(true);
        mapView.setFitWidth(800);

        root.getChildren().add(mapView);

        setupHotspot("Cetate", 0.48, 0.45);
        setupHotspot("Iosefin", 0.30, 0.65);
        setupHotspot("Complex", 0.60, 0.55);
        setupHotspot("Fabric", 0.70, 0.40);
        setupHotspot("Sagului", 0.25, 0.85);
        setupHotspot("Aradului", 0.40, 0.15);



        liveFeed.setPrefWidth(350);
        liveFeed.setStyle("-fx-background-color: #1a1a1a; -fx-padding: 10;");
        Label feedTitle = new Label("LIVE UPDATES");
        feedTitle.setTextFill(Color.CYAN);
        liveFeed.getChildren().add(feedTitle);

        mapContent.getChildren().addAll(root, liveFeed);
        mapTab.setContent(mapContent);

        // --- TAB 2: STATISTICS ---
        Tab statsTab = new Tab("Statistics");
        statsTab.setClosable(false);

        VBox statsLayout = new VBox(20);
        statsLayout.setStyle("-fx-padding: 20; -fx-background-color: #ecf0f1;");

        Label globalStatsLabel = new Label("Synthesis of the city");
        globalStatsLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        speedStats.setStyle("-fx-font-size: 16px;");
        surveillanceStats.setStyle("-fx-font-size: 16px;");

        HBox unitsBox = new HBox(15);
        policeBox = createUnitBox("Traffic Police (Speed)", "#e74c3c");
        localBox = createUnitBox("Local Police (Surveillance)", "#2980b9");
        navBox = createUnitBox("Navigation App (Traffic)", "#27ae60");

        unitsBox.getChildren().addAll(policeBox, localBox, navBox);
        statsLayout.getChildren().addAll(globalStatsLabel, speedStats, surveillanceStats, unitsBox);
        statsTab.setContent(statsLayout);

        tabPane.getTabs().addAll(mapTab, statsTab);

        Thread rabbitThread = new Thread(this::initRabbitMQ);
        rabbitThread.setDaemon(true);
        rabbitThread.start();

        Scene scene = new Scene(tabPane, 1200, 850);
        primaryStage.setTitle("Timisoara Smart City Surveillance Dashboard");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createUnitBox(String title, String color) {
        VBox box = new VBox(5);
        box.setPrefWidth(350);
        Label lbl = new Label(title);
        lbl.setStyle("-fx-text-fill: white; -fx-background-color: " + color + "; -fx-padding: 5;");
        box.getChildren().add(lbl);
        box.setStyle("-fx-border-color: lightgray; -fx-padding: 5;");
        return box;
    }

    private void setupHotspot(String name, double xPct, double yPct) {
        Hotspot h = new Hotspot(name);
        hotspots.put(name, h);

        AnchorPane.setLeftAnchor(h, xPct * 800);
        AnchorPane.setTopAnchor(h, yPct * 750);

        root.getChildren().add(h);
    }

    private void initRabbitMQ() {
        try {
            Connection connection = RabbitMQUtils.getConnection();
            Channel channel = connection.createChannel();

            channel.exchangeDeclare(RabbitMQUtils.EXCHANGE_NAME, BuiltinExchangeType.TOPIC);
            String queueName = channel.queueDeclare().getQueue();
            channel.queueBind(queueName, RabbitMQUtils.EXCHANGE_NAME, "event.#");

            ObjectMapper mapper = new ObjectMapper();

            DeliverCallback deliverCallback = (consumerTag, delivery) -> {
                String message = new String(delivery.getBody(), StandardCharsets.UTF_8);

                try {

                    CameraEvent event = mapper.readValue(message, CameraEvent.class);
                    String location = event.location;

                    Platform.runLater(() -> {
                        Hotspot h = hotspots.get(location);
                        if (h != null) h.registerEvent(event.type);

                        Label logEntry = new Label("[" + event.timestamp + "] " + event.location + ": " + event.type);
                        logEntry.setTextFill(Color.LIGHTGRAY);
                        liveFeed.getChildren().add(1, logEntry);
                        if (liveFeed.getChildren().size() > 15) liveFeed.getChildren().remove(15);

                        if (event.type.contains("speed")) {
                            totalSpeed++;
                            speedStats.setText("Total Speed Events: " + totalSpeed);
                            addLogToUnit(policeBox, event);
                        } else if (event.type.contains("surveillance")) {
                            totalSurveillance++;
                            surveillanceStats.setText("Total Surveillance Events: " + totalSurveillance);
                            addLogToUnit(localBox, event);
                        } else if (event.type.contains("traffic")) {
                            addLogToUnit(navBox, event);
                        }
                    });
                } catch (Exception e) {
                    System.err.println("Dashboard error: Could not parse JSON. Message was: " + message);
                }
            };
            channel.basicConsume(queueName, true, deliverCallback, consumerTag -> {});
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addLogToUnit(VBox box, CameraEvent event) {
        Label l = new Label(event.timestamp + " - " + event.location + ": " + event.details);
        l.setStyle("-fx-font-size: 11px;");
        box.getChildren().add(1, l); // Adaugă sub titlu
        if (box.getChildren().size() > 10) box.getChildren().remove(10); // Păstrează doar ultimele 10
    }

    public static void main(String[] args) {
        launch(args);
    }

    class Hotspot extends StackPane {
        private final Circle circle;
        private int eventCount = 0;
        private final Label label;

        public Hotspot(String name) {
            this.circle = new Circle(10, Color.web("#3498db", 0.6)); // Albastru transparent default
            this.circle.setStroke(Color.WHITE);
            this.circle.setStrokeWidth(2);

            this.label = new Label(name);
            this.label.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-background-color: rgba(0,0,0,0.5);");
            this.label.setTranslateY(-20);

            this.getChildren().addAll(circle, label);
        }

        public void registerEvent(String type) {
            eventCount++;

            if (eventCount > 10) circle.setFill(Color.web("#e74c3c", 0.8)); // Rosu
            else if (eventCount > 5) circle.setFill(Color.web("#e67e22", 0.8)); // Portocaliu
            else circle.setFill(Color.web("#f1c40f", 0.8)); // Galben

            ScaleTransition st = new ScaleTransition(Duration.millis(300), this);
            st.setByX(0.5);
            st.setByY(0.5);
            st.setCycleCount(2);
            st.setAutoReverse(true);
            st.play();
        }
    }
}