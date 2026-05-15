package org.example.city_analytics;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class CameraEvent {
    public String cameraId;
    public String location;
    public String type; // speed, traffic, surveillance
    public String details;
    public String timestamp;

    public CameraEvent() {}

    public CameraEvent(String cameraId, String location, String type) {
        this.cameraId = cameraId;
        this.location = location;
        this.type = type;
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }
}