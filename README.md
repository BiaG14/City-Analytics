# Real-Time Smart City Monitoring System

City Analytihcs UrbanPulse is a distributed system designed to monitor urban dynamics in real-time. Using a microservices-inspired architecture, the project simulates various smart sensors (Traffic, Speed, Surveillance) that communicate via RabbitMQ to provide a centralized command center for city authorities.

## Key Features

- Real-time Visualization: A JavaFX-based dashboard with an interactive map of Timișoara featuring pulsing hotspots for live events.

- Event-Driven Architecture: Decoupled communication between sensors and monitoring units using RabbitMQ (Topic Exchange).

- Multi-Agent Response: Specialized modules for different authorities:

- Traffic Police: Receives automated speed violation alerts.

- Local Police: Monitors public safety incidents (theft, aggressive behavior).

- Navigation App: Real-time traffic congestion updates.

- Analytics Dashboard: Live statistics on city-wide incidents and identification of "hotspot" neighborhoods.

- JSON Communication: Structured data exchange using Jackson Databind.

# Tech Stack

- Language: Java 23

- UI Framework: JavaFX 21

- Messaging Broker: RabbitMQ

- Data Format: JSON (Jackson)

- Build Tool: Maven

- Concurrency: Java Multithreading (Platform.runLater for UI thread safety)

# Architecture

The system follows a Publisher-Subscriber pattern:

1. Sensors (Publishers): Independent processes that generate and send JSON-formatted events to a specific RabbitMQ Topic Exchange.

2. Monitoring Units (Subscribers): Consumers that filter messages based on routing keys (e.g., event.speed, event.traffic).

3. Command Center (UI): Consumes all events (event.#) to update the map and analytics in real-time.

# How to Run

- Ensure RabbitMQ is running on your machine.

- Clone the repository.

- Run CitySimulation.java to launch the entire ecosystem (Dashboard + Sensors) automatically.

- Navigate between the Live Map and Statistics tabs to explore the city status.

# Live Preview

| Live Monitoring Map | Real-Time Analytics |
| :---: | :---: |
| <img src="Screenshots/map.gif" width="450"> | <img src="Screenshots/statistics.gif" width="450"> |
