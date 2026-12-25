# gocomet
GoComet DAW is a high-performance, real-time ride-hailing orchestration system designed to handle massive scale and sub-second driver matching. The project bridges the gap between high-frequency GPS telemetry and transactional ride lifecycles.


High-Level Backend Flow
The system operates on two distinct loops: the Telemetry Loop and the Match Loop.

A. The Telemetry Loop (Ingestion)
Driver App sends a POST/Socket update with lat, lng.

Controller receives data and passes it to DriverService.

Redis executes GEOADD drivers <lng> <lat> <driverId>.

Performance Note: This avoids MySQL writes entirely for movement, allowing us to hit that 200k/sec target.

B. The Match Loop (Orchestration)
Rider requests a ride via RideController.

Spring Boot saves the "REQUESTED" ride to MySQL.

Service queries Redis using GEORADIUS to find drivers within X km.

Virtual Threads handle the matching logic asynchronously so the API remains responsive.

Once a driver is found, the system updates the status in MySQL and pushes a notification via WebSockets.


Concurrency & Scalability Strategy
Virtual Threads (Project Loom): Since matching involves "waiting" (waiting for Redis, waiting for MySQL, waiting for driver response), Virtual Threads allow the CPU to switch to other tasks instead of sitting idle, effectively letting a single server handle thousands of concurrent matches.

Optimistic Locking: We use the @Version annotation on the Ride entity. If two drivers click "Accept" at the exact same millisecond, the database will only allow the first one to succeed, preventing "ghost" bookings.

Database Partitioning: As the rides table grows into the millions, we can partition by created_at or city_id to keep index lookups fast.

Tech Stack & Tools
Framework: Spring Boot 3.4 (Java 21).



Security: Spring Security + JWT (for Rider/Driver authentication).

Data Access: Spring Data JPA + Spring Data Redis.

Messaging: WebSocket with STOMP protocol.

Monitoring: New Relic Micrometer integration.

<img width="1752" height="2336" alt="Gemini_Generated_Image_j700dyj700dyj700 (6)" src="https://github.com/user-attachments/assets/a92769dd-16c0-4c60-9f11-4f3023a0d3a9" />

