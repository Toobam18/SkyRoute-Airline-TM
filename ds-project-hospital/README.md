# SkyRoute — Airline Reservation System

**New here?** Open **[PREVIEW.md](PREVIEW.md)** for step-by-step “how to run the preview in Cursor” and a simple test checklist.

A fullstack airline reservation system built as a **Data Structures** course project. Models cities and flights as a directed weighted graph, uses **Dijkstra's algorithm** with a **custom min-heap** to find optimal routes, and manages bookings with seat validation.

## Features

- **Graph-based flight network** — cities as vertices, flights as directed edges (adjacency list)
- **Dijkstra route search** — three optimization modes: cheapest (cost), shortest distance, fastest (duration)
- **Custom binary min-heap** — built from scratch, powers Dijkstra's priority queue
- **Booking management** — validate-then-commit pattern ensures no partial bookings
- **Cancellation** — restores seat counts on every flight segment
- **Interactive web UI** — dark-theme dashboard with live graph visualization (vis.js)
- **REST API** — Spring Boot backend serving JSON endpoints
- **CLI mode** — standalone terminal interface for demo/presentation
- **Performance benchmarks** — measures Dijkstra, insertion, and lookup at increasing graph sizes

## Tech Stack

| Layer       | Technology                  |
|-------------|-----------------------------|
| Core DS     | Pure Java (no frameworks)   |
| API         | Spring Boot 3.2             |
| Frontend    | Vanilla HTML/CSS/JS + vis.js|
| Build       | Maven                       |

## Prerequisites

- **JDK 17+** (download from [adoptium.net](https://adoptium.net))
- **Maven 3.8+** (download from [maven.apache.org](https://maven.apache.org/download.cgi))

Verify installation:
```bash
java -version
mvn -version
```

> **No Maven?** This project includes a Maven Wrapper (`mvnw.cmd`). Use `.\mvnw.cmd` anywhere you'd type `mvn` and it will download Maven automatically.

## Quick Start

### Web App (API + Frontend)

```bash
mvn spring-boot:run
# or without Maven installed:
.\mvnw.cmd spring-boot:run
```

Open **http://localhost:8080** in your browser.

### CLI Mode

Run the `CliMain` class directly from your IDE, or:

```bash
mvn compile exec:java -Dexec.mainClass="com.airline.cli.CliMain"
```

### Build JAR

```bash
mvn clean package -DskipTests
java -jar target/airline-reservation-system-1.0.0.jar
```

## Project Structure

```
src/main/java/com/airline/
├── model/                  Pure data classes
│   ├── City.java           Vertex in the graph
│   ├── Flight.java         Directed edge with cost/distance/duration/seats
│   ├── Booking.java        Reservation record
│   ├── RouteResult.java    Dijkstra output container
│   └── RouteMode.java      Enum: CHEAPEST, SHORTEST_DISTANCE, FASTEST
├── ds/                     Core data structures
│   ├── MinHeap.java        Custom binary min-heap (priority queue)
│   └── FlightGraph.java    Adjacency list graph + Dijkstra + path reconstruction
├── service/
│   └── AirlineService.java Coordinator: booking, cancellation, seed data
├── api/                    Spring Boot layer (only package with framework deps)
│   ├── Application.java    Entry point
│   └── AirlineController.java  REST endpoints
├── cli/
│   └── CliMain.java        Terminal interface
└── benchmark/
    └── PerformanceBenchmark.java  Timing harness

src/main/resources/
├── static/                 Frontend (served by Spring Boot)
│   ├── index.html
│   ├── css/style.css
│   └── js/app.js
└── application.properties
```

## Data Structures & Algorithms

### Graph (Adjacency List)

Cities are vertices stored in a `List<City>`. Each city index maps to a bucket in `List<List<Flight>>` holding its outgoing flights. A `HashMap<String, Integer>` provides O(1) city name → index lookup.

**Why adjacency list**: Airline networks are sparse — most city pairs don't have direct flights. An adjacency matrix would waste O(V²) space; the list uses O(V + E).

### Custom Min-Heap

`MinHeap.java` implements a binary min-heap backed by an `ArrayList<double[]>`. Each entry is `[weight, cityIndex]`. Operations:
- `push` — append + bubble up — O(log n)
- `pop` — swap root with last + bubble down — O(log n)
- `peek` — O(1)

**Why custom**: Demonstrates understanding of heap internals. The standard `PriorityQueue` is a black box; our implementation shows the parent/child index math and the sift operations.

### Dijkstra's Algorithm

Single-source shortest-path algorithm. We run it with three different weight functions:
- **CHEAPEST** → `flight.cost`
- **SHORTEST_DISTANCE** → `flight.distance`
- **FASTEST** → `flight.duration`

Uses lazy deletion: when a stale (worse) entry is popped, it's discarded. This avoids needing a decrease-key operation.

### Path Reconstruction

During Dijkstra, each city records its predecessor city and the flight used to reach it. After the destination is settled, we walk backward from destination to source, then reverse the list.

### HashMap (Booking Store)

Bookings are stored in a `LinkedHashMap<String, Booking>`. O(1) lookup by booking ID. LinkedHashMap preserves insertion order for display.

## Seed Data

8 Saudi cities: Riyadh, Jeddah, Dammam, Medina, Abha, Tabuk, Hail, Jazan  
18 directed flights forming a connected network with varying costs, distances, and durations.

## API Endpoints

| Method | Path                     | Description              |
|--------|--------------------------|--------------------------|
| GET    | `/api/cities`            | List all cities          |
| POST   | `/api/cities`            | Add a city               |
| GET    | `/api/flights`           | List all flights         |
| POST   | `/api/flights`           | Add a flight             |
| DELETE | `/api/flights/{id}`      | Remove a flight          |
| GET    | `/api/flights/{id}/seats`| Check seat availability  |
| POST   | `/api/routes/search`     | Find optimal route       |
| POST   | `/api/routes/availability`| Check route bookability |
| GET    | `/api/bookings`          | List all bookings        |
| POST   | `/api/bookings`          | Book a route             |
| DELETE | `/api/bookings/{id}`     | Cancel a booking         |
| GET    | `/api/graph`             | Graph data for vis.js    |
| POST   | `/api/benchmark`         | Run performance tests    |
| GET    | `/api/stats`             | City/flight/booking counts|

## Benchmarks

The benchmark module generates random graphs at three scales and measures average microseconds per operation:

| Scale               | Route Search | Flight Insert | Booking Lookup |
|---------------------|-------------|--------------|----------------|
| 10 cities / 20 flights | ~low µs  | ~low µs      | ~sub-µs        |
| 50 cities / 200 flights | ~medium µs | ~low µs   | ~sub-µs        |
| 100 cities / 500 flights | ~higher µs | ~low µs  | ~sub-µs        |

Run via the web UI (Benchmark tab) or CLI (option 3).
