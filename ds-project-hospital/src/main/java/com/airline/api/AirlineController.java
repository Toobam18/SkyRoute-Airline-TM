package com.airline.api;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.airline.benchmark.PerformanceBenchmark;
import com.airline.model.Booking;
import com.airline.model.City;
import com.airline.model.Flight;
import com.airline.model.RouteMode;
import com.airline.model.RouteResult;
import com.airline.service.AirlineService;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class AirlineController {

    private final AirlineService service;

    public AirlineController(AirlineService service) {
        this.service = service;
    }

    // -- Cities --

    @GetMapping("/cities")
    public List<City> getCities() {
        return service.getCities();
    }

    @PostMapping("/cities")
    public ResponseEntity<?> addCity(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        if (name == null || name.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "City name is required"));
        }
        boolean ok = service.addCity(name);
        if (!ok) return ResponseEntity.badRequest().body(Map.of("error", "City already exists or invalid name"));
        return ResponseEntity.ok(Map.of("message", "City added", "name", name));
    }

    // -- Flights --

    @GetMapping("/flights")
    public List<Flight> getFlights() {
        return service.getFlights();
    }

    @PostMapping("/flights")
    public ResponseEntity<?> addFlight(@RequestBody Map<String, Object> body) {
        try {
            String id   = (String) body.get("flightId");
            String src   = (String) body.get("source");
            String dst   = (String) body.get("destination");
            double cost  = ((Number) body.get("cost")).doubleValue();
            double dist  = ((Number) body.get("distance")).doubleValue();
            double dur   = ((Number) body.get("duration")).doubleValue();
            int seats    = ((Number) body.get("seats")).intValue();

            boolean ok = service.addFlight(id, src, dst, cost, dist, dur, seats);
            if (!ok) return ResponseEntity.badRequest().body(Map.of("error", "Could not add flight"));
            return ResponseEntity.ok(Map.of("message", "Flight added"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid flight data"));
        }
    }

    @DeleteMapping("/flights/{id}")
    public ResponseEntity<?> removeFlight(@PathVariable String id) {
        boolean ok = service.removeFlight(id);
        if (!ok) return ResponseEntity.status(404).body(Map.of("error", "Flight not found"));
        return ResponseEntity.ok(Map.of("message", "Flight removed"));
    }

    @GetMapping("/flights/{id}/seats")
    public ResponseEntity<?> flightSeats(@PathVariable String id) {
        int seats = service.checkFlightAvailability(id);
        if (seats < 0) return ResponseEntity.status(404).body(Map.of("error", "Flight not found"));
        return ResponseEntity.ok(Map.of("flightId", id, "seatsAvailable", seats));
    }

    // -- Routes --

    @PostMapping("/routes/search")
    public ResponseEntity<?> searchRoute(@RequestBody Map<String, String> body) {
        String src  = body.get("source");
        String dst  = body.get("destination");
        String mode = body.getOrDefault("mode", "CHEAPEST");

        if (src == null || dst == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Source and destination required"));
        }
        RouteResult result = service.searchRoute(src, dst, RouteMode.valueOf(mode));
        return ResponseEntity.ok(result);
    }

    @PostMapping("/routes/compare")
    public ResponseEntity<?> compareRoutes(@RequestBody Map<String, String> body) {
        String src = body.get("source");
        String dst = body.get("destination");
        if (src == null || dst == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Source and destination required"));
        }
        return ResponseEntity.ok(service.compareRoutes(src, dst));
    }

    @PostMapping("/routes/availability")
    public ResponseEntity<?> routeAvailability(@RequestBody Map<String, String> body) {
        String src  = body.get("source");
        String dst  = body.get("destination");
        String mode = body.getOrDefault("mode", "CHEAPEST");

        int seats = service.checkRouteAvailability(src, dst, RouteMode.valueOf(mode));
        return ResponseEntity.ok(Map.of("minSeats", seats, "bookable", seats > 0));
    }

    // -- Bookings --

    @GetMapping("/bookings")
    public List<Booking> getBookings() {
        return service.getBookings();
    }

    @PostMapping("/bookings")
public ResponseEntity<?> bookRoute(@RequestBody Map<String, String> body) {
    String passenger = body.get("passengerName");
    String src       = body.get("source");
    String dst       = body.get("destination");
    String mode      = body.getOrDefault("mode", "CHEAPEST");
    String priority  = body.getOrDefault("priority", "ECONOMY");

    if (passenger == null || src == null || dst == null) {
        return ResponseEntity.badRequest().body(Map.of("error", "Missing required fields"));
    }

    Booking booking = service.bookRoute(
        passenger,
        src,
        dst,
        RouteMode.valueOf(mode),
        priority
    );

    if (booking == null) {
        return ResponseEntity.badRequest().body(Map.of("error", "Booking failed — no route or no seats"));
    }
    return ResponseEntity.ok(booking);
}

    @DeleteMapping("/bookings/{id}")
public ResponseEntity<?> cancelBooking(@PathVariable String id) {
    boolean ok = service.cancelBooking(id);
    if (!ok) {
        return ResponseEntity.status(404).body(Map.of("error", "Booking not found"));
    }
    return ResponseEntity.ok(Map.of("message", "Booking canceled, seats restored"));
}

    // -- Graph data for visualization --

    @GetMapping("/graph")
    public Map<String, Object> getGraphData() {
        List<Map<String, Object>> nodes = new ArrayList<>();
        for (City city : service.getCities()) {
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("id", city.getId());
            node.put("label", city.getName());
            node.put("name", city.getName());
            node.put("iataCode", city.getIataCode());
            node.put("lat", city.getLatitude());
            node.put("lon", city.getLongitude());
            nodes.add(node);
        }

        List<Map<String, Object>> edges = new ArrayList<>();
        for (Flight f : service.getFlights()) {
            Map<String, Object> edge = new LinkedHashMap<>();
            edge.put("from", f.getSource());
            edge.put("to", f.getDestination());
            edge.put("flightId", f.getFlightId());
            edge.put("sourceName", f.getSourceName());
            edge.put("destinationName", f.getDestinationName());
            edge.put("sourceIata", f.getSourceIata());
            edge.put("destinationIata", f.getDestinationIata());
            edge.put("cost", f.getCost());
            edge.put("distance", f.getDistance());
            edge.put("duration", f.getDuration());
            edge.put("seats", f.getSeatsAvailable());
            edges.add(edge);
        }

        return Map.of("nodes", nodes, "edges", edges);
    }

    // -- Benchmark --

    @PostMapping("/benchmark")
    public List<PerformanceBenchmark.Result> runBenchmark() {
        return PerformanceBenchmark.runBenchmark();
    }

    // -- Stats --

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        return Map.of(
            "cities", service.getCities().size(),
            "flights", service.getFlights().size(),
            "bookings", service.getBookingCount()
        );
    }
}
