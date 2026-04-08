package com.airline.ds;

import com.airline.model.City;
import com.airline.model.Flight;
import com.airline.model.RouteMode;
import com.airline.model.RouteResult;

import java.util.*;

/**
 * Directed weighted graph representing the airline network.
 *
 * Vertices = cities, stored in a list (index = city ID).
 * Edges    = flights, stored in an adjacency list where adjList[i] holds
 *            all outgoing flights from city i.
 *
 * Why adjacency list instead of adjacency matrix:
 *   - Airline networks are sparse (not every city pair has a direct flight).
 *   - Adjacency list uses O(V + E) space vs O(V^2) for a matrix.
 *   - Iterating neighbors in Dijkstra is O(degree) per vertex.
 *
 * This class also contains the Dijkstra implementation and path
 * reconstruction logic, since those operate directly on the graph internals.
 */
public class FlightGraph {

    private final List<City> cities = new ArrayList<>();
    private final Map<String, Integer> cityNameToIndex = new HashMap<>();
    private final List<List<Flight>> adjacencyList = new ArrayList<>();

    // Maps flightId -> [sourceIndex, positionInAdjList] for O(1) flight lookup
    private final Map<String, int[]> flightLocationMap = new HashMap<>();

    // -- City operations --

    public boolean addCity(String name) {
        return addCity(name, null, 0.0, 0.0);
    }

    public boolean addCity(String name, String iataCode, double latitude, double longitude) {
        if (name == null || name.isBlank() || cityNameToIndex.containsKey(name)) {
            return false;
        }
        int id = cities.size();
        cities.add(new City(id, name, iataCode, latitude, longitude));
        cityNameToIndex.put(name, id);
        adjacencyList.add(new ArrayList<>());
        return true;
    }

    public boolean hasCity(String name) {
        return cityNameToIndex.containsKey(name);
    }

    public String getCityName(int index) {
        if (index < 0 || index >= cities.size()) return null;
        return cities.get(index).getName();
    }

    public List<City> getCities() {
        return Collections.unmodifiableList(cities);
    }

    public City getCity(String name) {
        Integer index = cityNameToIndex.get(name);
        return index == null ? null : cities.get(index);
    }

    public int getCityCount() {
        return cities.size();
    }

    // -- Flight operations --

    public boolean addFlight(String flightId, String sourceName, String destName,
                             double cost, double distance, double duration, int seats) {
        if (flightId == null || flightId.isBlank() || flightLocationMap.containsKey(flightId)) {
            return false;
        }
        Integer srcIdx = cityNameToIndex.get(sourceName);
        Integer dstIdx = cityNameToIndex.get(destName);
        if (srcIdx == null || dstIdx == null) return false;

        City sourceCity = cities.get(srcIdx);
        City destinationCity = cities.get(dstIdx);

        Flight flight = new Flight(flightId, srcIdx, dstIdx,
                sourceName, destName,
                sourceCity.getIataCode(), destinationCity.getIataCode(),
                cost, distance, duration, seats);

        List<Flight> outgoing = adjacencyList.get(srcIdx);
        outgoing.add(flight);
        flightLocationMap.put(flightId, new int[]{srcIdx, outgoing.size() - 1});
        return true;
    }

    public boolean removeFlight(String flightId) {
        int[] loc = flightLocationMap.get(flightId);
        if (loc == null) return false;

        int srcIdx = loc[0];
        int edgeIdx = loc[1];
        List<Flight> outgoing = adjacencyList.get(srcIdx);

        outgoing.remove(edgeIdx);
        flightLocationMap.remove(flightId);

        // Re-index all flights after the removed one
        for (int i = edgeIdx; i < outgoing.size(); i++) {
            flightLocationMap.put(outgoing.get(i).getFlightId(), new int[]{srcIdx, i});
        }
        return true;
    }

    public Flight getFlightById(String flightId) {
        int[] loc = flightLocationMap.get(flightId);
        if (loc == null) return null;
        return adjacencyList.get(loc[0]).get(loc[1]);
    }

    public int getSeatAvailability(String flightId) {
        Flight f = getFlightById(flightId);
        return f == null ? -1 : f.getSeatsAvailable();
    }

    public boolean decrementSeat(String flightId) {
        Flight f = getFlightById(flightId);
        if (f == null || f.getSeatsAvailable() <= 0) return false;
        f.setSeatsAvailable(f.getSeatsAvailable() - 1);
        return true;
    }

    public boolean incrementSeat(String flightId) {
        Flight f = getFlightById(flightId);
        if (f == null) return false;
        f.setSeatsAvailable(f.getSeatsAvailable() + 1);
        return true;
    }

    public List<Flight> getAllFlights() {
        List<Flight> all = new ArrayList<>();
        for (List<Flight> bucket : adjacencyList) {
            all.addAll(bucket);
        }
        return all;
    }

    public int getFlightCount() {
        return flightLocationMap.size();
    }

    // -- Route finding (Dijkstra) --

    /**
     * Find the optimal route between two cities using Dijkstra's algorithm.
     *
     * @param sourceName      origin city
     * @param destinationName target city
     * @param mode            weight selector: CHEAPEST (cost), SHORTEST_DISTANCE, or FASTEST (duration)
     * @return RouteResult with the ordered flight sequence, city path, and totals
     */
    public RouteResult findRoute(String sourceName, String destinationName, RouteMode mode) {
        RouteResult empty = new RouteResult();

        Integer srcIdx = cityNameToIndex.get(sourceName);
        Integer dstIdx = cityNameToIndex.get(destinationName);
        if (srcIdx == null || dstIdx == null) return empty;

        if (srcIdx.equals(dstIdx)) {
            RouteResult same = new RouteResult();
            same.setFound(true);
            same.getCityPath().add(sourceName);
            return same;
        }

        return dijkstra(srcIdx, dstIdx, mode);
    }

    /**
     * Core Dijkstra implementation.
     *
     * Uses the custom MinHeap as the priority queue. For each city we track
     * the best-known weight (dist[]) and the predecessor step (which city we
     * came from and which flight we used). After reaching the destination, we
     * backtrack through the predecessor array to reconstruct the full path.
     *
     * Lazy deletion: when we pop a city whose recorded distance is already
     * better than what we popped, we skip it. This avoids the need for a
     * decrease-key operation and keeps the heap implementation simple.
     */
    private RouteResult dijkstra(int srcIdx, int dstIdx, RouteMode mode) {
        int n = cities.size();
        double[] dist = new double[n];
        int[] prevCity = new int[n];
        String[] prevFlight = new String[n];

        Arrays.fill(dist, Double.MAX_VALUE);
        Arrays.fill(prevCity, -1);

        dist[srcIdx] = 0.0;
        MinHeap heap = new MinHeap();
        heap.push(0.0, srcIdx);

        while (!heap.isEmpty()) {
            double[] top = heap.pop();
            double currentDist = top[0];
            int city = (int) top[1];

            if (currentDist > dist[city]) continue;   // stale entry
            if (city == dstIdx) break;                 // found destination

            for (Flight flight : adjacencyList.get(city)) {
                int next = flight.getDestination();
                double candidate = currentDist + edgeWeight(flight, mode);
                if (candidate < dist[next]) {
                    dist[next] = candidate;
                    prevCity[next] = city;
                    prevFlight[next] = flight.getFlightId();
                    heap.push(candidate, next);
                }
            }
        }

        // Unreachable
        RouteResult result = new RouteResult();
        if (dist[dstIdx] == Double.MAX_VALUE) return result;

        // Reconstruct path by walking predecessors backward
        List<String> flightIdsReversed = new ArrayList<>();
        int walk = dstIdx;
        while (walk != srcIdx) {
            if (prevCity[walk] == -1) return result;
            flightIdsReversed.add(prevFlight[walk]);
            walk = prevCity[walk];
        }
        Collections.reverse(flightIdsReversed);

        // Build ordered flight list and accumulate totals
        List<Flight> orderedFlights = new ArrayList<>();
        List<String> cityPath = new ArrayList<>();
        cityPath.add(cities.get(srcIdx).getName());

        double totalCost = 0, totalDistance = 0, totalDuration = 0;
        for (String fid : flightIdsReversed) {
            Flight f = getFlightById(fid);
            if (f == null) return result;
            orderedFlights.add(f);
            totalCost += f.getCost();
            totalDistance += f.getDistance();
            totalDuration += f.getDuration();
            cityPath.add(cities.get(f.getDestination()).getName());
        }

        result.setFound(true);
        result.setFlights(orderedFlights);
        result.setCityPath(cityPath);
        result.setTotalCost(totalCost);
        result.setTotalDistance(totalDistance);
        result.setTotalDuration(totalDuration);
        return result;
    }

    /** Select which flight attribute to use as the edge weight for Dijkstra. */
    private double edgeWeight(Flight flight, RouteMode mode) {
        return switch (mode) {
            case CHEAPEST -> flight.getCost();
            case SHORTEST_DISTANCE -> flight.getDistance();
            case FASTEST -> flight.getDuration();
        };
    }
}
