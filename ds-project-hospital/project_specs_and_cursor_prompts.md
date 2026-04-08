# Airline Reservation System — Merged Requirements Specification

## 1. Overview

A simplified Airline Reservation System for a Data Structures course project. The system simulates an airline route and reservation platform by modeling cities and flights as a graph, finding the best routes between cities, managing seat bookings, showing available flights, and computing cheapest, shortest-distance, or fastest paths.

This merged specification combines the stronger feature breakdown from the attached airline project document with the cleaner requirements structure from the earlier markdown version.

## 2. General Goal

The goal is to build a working mini airline system that can:

* model cities and flights
* find best routes between cities
* manage seat bookings
* show available flights
* compute cheapest, shortest, or fastest paths

This is effectively a route planner plus reservation system.

## 3. Primary Users

* **Customer**: searches routes, checks availability, books seats, cancels bookings
* **Admin**: adds cities, adds/removes flights, manages seat counts, views bookings

## 4. Core Functional Requirements

### 4.1 City Management

The system shall:

* add a city
* display all cities
* search for a city by name
* prevent duplicate city insertion where appropriate

### 4.2 Flight Route Management

The system shall:

* add a flight route between two cities
* remove a flight route
* display all direct flights
* store for each flight:

  * flight ID
  * source city
  * destination city
  * cost
  * distance
  * duration
  * seats available

### 4.3 Route Search

The system shall:

* allow user to select source city and destination city
* compute the **cheapest route** using cost as edge weight
* compute the **shortest-distance route** using distance as edge weight
* compute the **fastest route** using duration as edge weight
* display the ordered route path as a city/flight sequence
* display total cost, total distance, and/or total duration depending on mode
* clearly show when no valid route exists

### 4.4 Booking Management

The system shall:

* allow a user to book a seat on a chosen route
* check seat availability before booking
* decrement seat count after successful booking
* create a booking record containing:

  * booking ID
  * passenger name
  * source
  * destination
  * selected route
  * total cost
  * total distance
  * total duration
  * seat class (optional)
  * priority level (optional)

### 4.5 Cancellation Management

The system shall:

* allow a booking to be canceled using booking ID
* restore seat availability after cancellation
* reject cancellation if booking ID does not exist

### 4.6 Availability Checking

The system shall:

* display remaining seats for direct flights
* allow the user to inspect whether a full route is bookable

### 4.7 Priority Booking Queue (Optional Strong Version)

The system may:

* manage premium or urgent bookings in a priority queue
* order booking requests by customer level or time
* display queue state

This feature is optional and should only be implemented if the core graph and booking logic are already correct.

### 4.8 Save and Load (Optional Strong Version)

The system may:

* save cities, flights, and bookings to files
* load saved data and reconstruct the graph and booking records

This is a polish feature, not part of the minimum safe scope.

## 5. Data Structures and Why They Are Used

### 5.1 Graph

Used to represent the airline network.

* **Vertices** = cities
* **Edges** = flights

Why:
Flights connect one city to another, so the network is naturally modeled as a graph.

### 5.2 Adjacency List

Used to store graph edges efficiently.

Why:
This is better than an adjacency matrix for sparse flight networks and is easier to scale for performance tests.

### 5.3 Priority Queue / Heap

Used for:

* selecting the next best node in Dijkstra’s algorithm
* optionally managing premium/priority bookings

Why:
Dijkstra repeatedly needs the currently best candidate node, and a priority queue improves this process.

### 5.4 Hash Map / Hash Table

Used for:

* mapping city names to indices
* storing flight records by ID
* storing booking records by booking ID

Why:
Fast lookup is needed for search, validation, and booking operations.

### 5.5 Vector / List

Used for:

* city storage
* adjacency list contents
* route segment output
* bookings list for display

## 6. Algorithms

### 6.1 Dijkstra’s Algorithm

The system shall use Dijkstra’s algorithm to compute:

* cheapest route
* shortest-distance route
* fastest route

Different route modes use different edge weights:

* cost for cheapest route
* distance for shortest-distance route
* duration for fastest route

### 6.2 Path Reconstruction

The system shall store predecessor information during Dijkstra execution and reconstruct the final path after the algorithm finishes.

Why:
Without path reconstruction, the system can output only total cost/distance/time but not the actual sequence of cities or flights.

## 7. Scope Levels

### 7.1 Minimum Version

The minimum acceptable version should include:

* add city
* add flight
* display graph / display direct flights
* cheapest route
* shortest-distance route
* show route path
* book seat
* availability check
* menu

### 7.2 Strong Final Version

A stronger final version may include:

* fastest route
* cancel booking
* priority booking queue
* save/load from files

## 8. Suggested Class / File Design

### Files

* `City.h`
* `Flight.h`
* `Graph.h` / `Graph.cpp`
* `Booking.h`
* `PriorityQueue.h` / `PriorityQueue.cpp` (optional separate implementation)
* `AirlineSystem.h` / `AirlineSystem.cpp`
* `main.cpp`

### Classes

#### City

Fields:

* id
* name

#### Flight

Fields:

* flightId
* source
* destination
* cost
* distance
* duration
* seatsAvailable

#### Booking

Fields:

* bookingID
* passengerName
* source
* destination
* route
* totalCost
* totalDistance
* totalDuration
* seatClass
* priorityLevel

#### Graph

Responsibilities:

* add city
* add flight
* remove flight
* display graph
* display direct flights
* run Dijkstra by cost
* run Dijkstra by distance
* run Dijkstra by time
* reconstruct path

#### PriorityQueue

Responsibilities:

* support Dijkstra internally
* optionally manage booking priority queue

#### AirlineSystem

Responsibilities:

* coordinate city/flight management
* search routes
* manage booking/canceling
* check availability
* save/load
* control menu interactions

## 9. User Stories

* As a customer, I want to search from one city to another so I can see available routes.
* As a customer, I want to choose cheapest, shortest-distance, or fastest route so I can optimize my trip.
* As a customer, I want to book only when seats are available so my reservation is valid.
* As a customer, I want to cancel a booking so seat availability updates correctly.
* As an admin, I want to add cities and flights so I can build the airline network.
* As an admin, I want to inspect all flights and bookings so I can manage the system.

## 10. Acceptance Criteria

The project is acceptable if:

* cities can be added and displayed correctly
* flights can be added and displayed correctly
* route search returns valid cheapest and shortest-distance paths
* fastest route works if implemented
* actual route path is shown, not just total values
* booking succeeds only when seats are available
* booking reduces seat count correctly
* cancellation restores seat count correctly
* missing routes and invalid booking IDs show clear error messages
* the system compiles and runs without errors

## 11. Functional Test Cases

### Route Tests

* search direct route
* search multi-leg route
* search route where no path exists
* search cheapest route
* search shortest-distance route
* search fastest route if implemented

### Booking Tests

* book a valid route
* book a route where one segment has no seats
* check availability before and after booking
* cancel an existing booking
* cancel a non-existing booking

### Input / Edge Tests

* duplicate city addition
* invalid city name search
* duplicate flight ID
* empty graph search
* same source and destination
* disconnected graph

## 12. Performance Evaluation Plan

The report should include charts/graphs for performance using increasing input sizes.

Suggested benchmark sizes:

* 10 cities / 20 flights
* 50 cities / 200 flights
* 100 cities / 500 flights

Suggested metrics:

* route search time
* booking lookup time
* flight insertion time
* route reconstruction time

## 13. Technical Risks

* incorrect Dijkstra implementation
* wrong path reconstruction
* inconsistent seat updates across route segments
* over-scoping with too many advanced features
* confusion between graph logic and booking logic

## 14. Team Division Suggestion (3 People)

### Person 1 — Graph Core

* city model
* flight model
* adjacency list
* add/remove/display graph

### Person 2 — Algorithms

* Dijkstra by cost
* Dijkstra by distance
* Dijkstra by time
* path reconstruction
* route correctness testing

### Person 3 — Reservation Layer

* booking system
* cancellation
* availability check
* menu
* optional save/load or priority queue

### Shared Work

* integration debugging
* performance chart generation
* report writing
* presentation preparation

## 15. Realistic Recommendation

This project is impressive and has strong algorithm content, real-world relevance, and good GitHub/resume value.

However, it is also hard and has more opportunities for bugs than the hospital system. The safest strong scope is:

* graph with cities and flights
* cheapest path
* shortest-distance path
* show actual route
* seat booking
* availability check
* optional cancellation if time allows

The strongest advice is to build the minimum version first, confirm it works, and only then add the stronger features.
