# SkyRoute — Project Report

## What We Built

SkyRoute is a fullstack airline reservation system that lets users search for flight routes between cities, book seats, cancel bookings, and manage the airline network. The core logic is built entirely in Java using fundamental data structures.

### The Problem

Given a network of cities connected by flights (each with a cost, distance, and duration), find the best route between any two cities and allow passengers to book seats on that route.

### What It Does

1. **Stores cities and flights as a graph** — each city is a node, each flight is a directed edge carrying cost, distance, duration, and seat count.

2. **Finds optimal routes using Dijkstra's algorithm** — the user picks what to optimize:
   - Cheapest route (minimize total cost)
   - Shortest route (minimize total distance)
   - Fastest route (minimize total flight hours)

3. **Handles multi-leg routes** — if there's no direct flight from A to B, Dijkstra finds the best combination of connecting flights.

4. **Manages bookings with seat validation** — before confirming a booking, the system checks that every flight segment has available seats. Seats are only decremented after all segments pass the check (no partial bookings).

5. **Supports cancellation** — canceling a booking restores the seat count on every flight that was part of the route.

6. **Provides a web dashboard** — an interactive graph visualization shows the airline network. When you search for a route, the path lights up on the graph. Bookings, admin actions, and benchmarks are all accessible from the same interface.

7. **Includes a CLI** — a terminal-based menu system for all the same operations, useful for demo/presentation purposes.

8. **Benchmarks performance** — generates random graphs of increasing size and times how long Dijkstra, flight insertion, and booking lookup take.

---

## Data Structures Used

### 1. Graph with Adjacency List

**What it is**: A list of lists. `adjacencyList[i]` contains all flights departing from city `i`.

**Why we used it**: The airline network is sparse — not every city pair has a direct flight. An adjacency matrix would waste memory with mostly zeros. The adjacency list only stores edges that actually exist, using O(V + E) space.

**Where in code**: `FlightGraph.java` — the `adjacencyList` field and the `addCity`/`addFlight`/`removeFlight` methods.

### 2. Custom Binary Min-Heap (Priority Queue)

**What it is**: A complete binary tree stored in an array where each parent is smaller than its children. The minimum element is always at position 0.

**Why we used it**: Dijkstra's algorithm needs to repeatedly find the city with the smallest tentative distance. A min-heap does this in O(log n) instead of O(n). We built it from scratch to demonstrate understanding of the data structure.

**Operations**:
- `push(weight, city)` — add to end, bubble up — O(log n)
- `pop()` — remove root, move last to root, bubble down — O(log n)
- `peek()` — just return position 0 — O(1)

**Where in code**: `MinHeap.java` — the `bubbleUp` and `bubbleDown` methods are the core logic.

### 3. HashMap

**What it is**: A hash-based key-value store providing O(1) average-case lookups.

**Why we used it**: We need fast lookups in several places:
- City name → city index (for graph operations)
- Flight ID → flight location in the adjacency list (for seat updates)
- Booking ID → booking record (for cancellation)

**Where in code**: `FlightGraph.java` uses `cityNameToIndex` and `flightLocationMap`. `AirlineService.java` uses a `LinkedHashMap` for bookings.

### 4. ArrayList (Dynamic Array)

**What it is**: A resizable array that grows automatically.

**Why we used it**: Used for the city list, each adjacency list bucket, the heap's internal storage, route segment output, and many other ordered collections. Provides O(1) random access and amortized O(1) append.

---

## Algorithm: Dijkstra's Shortest Path

### How It Works

1. Start at the source city. Set its distance to 0, all others to infinity.
2. Push the source into the min-heap.
3. Repeat until the heap is empty or we reach the destination:
   a. Pop the city with the smallest distance.
   b. If we already found a better path to this city, skip it (lazy deletion).
   c. For each outgoing flight from this city, calculate the tentative distance through this city.
   d. If it's better than the previously known distance, update and push to the heap.
4. After reaching the destination, reconstruct the path by following predecessor pointers backward.

### Three Modes, One Algorithm

The only difference between the three modes is which flight attribute is used as the edge weight:
- `CHEAPEST` → `flight.getCost()`
- `SHORTEST_DISTANCE` → `flight.getDistance()`
- `FASTEST` → `flight.getDuration()`

This is handled by the `edgeWeight()` method and a `RouteMode` enum. No code duplication.

### Path Reconstruction

During Dijkstra, each city stores:
- Which city it was reached from (`prevCity[]`)
- Which flight was used (`prevFlight[]`)

After the algorithm finishes, we walk from destination back to source through these pointers, collect the flight IDs, then reverse the list to get the path in the correct order.

### Complexity

- Time: O((V + E) log V) where V = cities, E = flights
- Space: O(V + E)

---

## Architecture

The project has a clean layered structure:

**Model layer** (City, Flight, Booking, RouteResult, RouteMode) — pure data classes with no logic.

**Data structure layer** (MinHeap, FlightGraph) — the core algorithms. No framework dependencies. This is the part that matters for the DS course.

**Service layer** (AirlineService) — coordinates between the graph and the booking store. Implements the validate-then-commit booking pattern.

**API layer** (Application, AirlineController) — thin Spring Boot wrapper that exposes the service as REST endpoints. The only package that imports Spring.

**CLI layer** (CliMain) — standalone terminal interface that uses the service directly.

**Frontend** — vanilla HTML/CSS/JavaScript with vis.js for the interactive graph. No build tools, no npm — just static files served by Spring Boot.

---

## Design Decisions

| Decision | Reasoning |
|----------|-----------|
| Directed graph | Flights are one-way. A round trip is two separate edges. This matches reality. |
| Custom min-heap (not Java's PriorityQueue) | Shows we understand the data structure, not just the API. High academic value. |
| HashMap from Java standard library | The course focus is graphs and Dijkstra, not hash table internals. Using the standard library here is practical. |
| Lazy deletion in Dijkstra | Avoids implementing a decrease-key operation on the heap. Simpler code, same asymptotic complexity. |
| Validate-then-commit booking | Check all segments have seats before decrementing any. Prevents the system from getting into an inconsistent state. |
| Spring Boot for API | Industry-standard framework. Adds resume value without complicating the core logic. |
| Vanilla frontend (no React/npm) | Zero build complexity. Just open the browser. The vis.js library is loaded from CDN. |

---

## What We Would Do Next

If we had more time, these are realistic enhancements:

1. **Persistent storage** — save cities, flights, and bookings to files (or a database) so data survives restarts.

2. **Priority booking queue** — manage premium passengers using a second priority queue data structure, ordering by customer tier or booking urgency.

3. **Seat classes** — implement Economy/Business/First class with separate seat pools and pricing.

4. **A* search** — add heuristic-guided search using geographic coordinates for potentially faster pathfinding on very large graphs.

5. **Real-time graph editing** — drag cities on the map to reposition, add flights by drawing edges visually.

6. **Export benchmark charts** — generate actual graphs/charts from the performance data instead of just a text table.

7. **Unit tests** — JUnit test suite verifying Dijkstra correctness, booking edge cases, and heap invariants.

8. **Docker deployment** — containerize the app for one-command deployment anywhere.

---

## How to Run

```bash
# Web app (opens at http://localhost:8080)
mvn spring-boot:run

# CLI mode
mvn compile exec:java -Dexec.mainClass="com.airline.cli.CliMain"

# Build standalone JAR
mvn clean package -DskipTests
java -jar target/airline-reservation-system-1.0.0.jar
```

Prerequisites: JDK 17+, Maven 3.8+.
