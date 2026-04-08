package com.airline.benchmark;

import com.airline.ds.FlightGraph;
import com.airline.model.RouteMode;
import com.airline.model.RouteResult;

import java.util.*;

/**
 * Measures performance of core operations at increasing graph sizes.
 * Returns structured results so the API can send them to the frontend
 * and the CLI can print them to the console.
 */
public class PerformanceBenchmark {

    public static class Result {
        private String scale;
        private double routeSearchMicros;
        private double flightInsertMicros;
        private double bookingLookupMicros;

        public Result() {}
        public Result(String scale, double search, double insert, double lookup) {
            this.scale = scale;
            this.routeSearchMicros = search;
            this.flightInsertMicros = insert;
            this.bookingLookupMicros = lookup;
        }

        public String getScale() { return scale; }
        public void setScale(String s) { this.scale = s; }
        public double getRouteSearchMicros() { return routeSearchMicros; }
        public void setRouteSearchMicros(double v) { this.routeSearchMicros = v; }
        public double getFlightInsertMicros() { return flightInsertMicros; }
        public void setFlightInsertMicros(double v) { this.flightInsertMicros = v; }
        public double getBookingLookupMicros() { return bookingLookupMicros; }
        public void setBookingLookupMicros(double v) { this.bookingLookupMicros = v; }
    }

    private static final int[][] SCALES = {
        {10, 20},
        {50, 200},
        {100, 500},
    };

    public static List<Result> runBenchmark() {
        Random rng = new Random(42);
        List<Result> results = new ArrayList<>();

        for (int[] scale : SCALES) {
            int cityCount = scale[0];
            int flightCount = scale[1];
            String label = cityCount + " cities / " + flightCount + " flights";

            double insertMicros = benchFlightInsertion(cityCount, flightCount, rng);
            FlightGraph graph = buildRandomGraph(cityCount, flightCount, rng);
            double searchMicros = benchRouteSearch(graph, cityCount, rng);
            double lookupMicros = benchBookingLookup(flightCount);

            results.add(new Result(label, searchMicros, insertMicros, lookupMicros));
        }
        return results;
    }

    /** Convenience method for CLI: runs benchmark and prints a table. */
    public static void run() {
        System.out.println("\nPerformance Benchmark (average microseconds per operation)");
        System.out.printf("%-28s %-18s %-18s %-18s%n",
                "Scale", "Route Search", "Flight Insert", "Booking Lookup");

        for (Result r : runBenchmark()) {
            System.out.printf("%-28s %-18.2f %-18.2f %-18.2f%n",
                    r.scale, r.routeSearchMicros, r.flightInsertMicros, r.bookingLookupMicros);
        }
    }

    // -- Internal helpers --

    private static FlightGraph buildRandomGraph(int cities, int flights, Random rng) {
        FlightGraph g = new FlightGraph();
        for (int i = 0; i < cities; i++) g.addCity("C" + i);

        int added = 0;
        while (added < flights) {
            int s = rng.nextInt(cities);
            int d = rng.nextInt(cities);
            if (s == d) continue;
            String id = "RF" + s + "_" + d + "_" + added;
            if (g.addFlight(id, "C" + s, "C" + d,
                    80 + rng.nextDouble() * 820,
                    150 + rng.nextDouble() * 3350,
                    0.5 + rng.nextDouble() * 5.0,
                    5 + rng.nextInt(26))) {
                added++;
            }
        }
        return g;
    }

    private static double benchRouteSearch(FlightGraph graph, int cities, Random rng) {
        int runs = 100;
        long start = System.nanoTime();
        for (int i = 0; i < runs; i++) {
            int s = rng.nextInt(cities), d = rng.nextInt(cities);
            while (d == s) d = rng.nextInt(cities);
            graph.findRoute("C" + s, "C" + d, RouteMode.CHEAPEST);
        }
        long elapsed = System.nanoTime() - start;
        return elapsed / 1000.0 / runs;
    }

    private static double benchFlightInsertion(int cities, int flights, Random rng) {
        FlightGraph g = new FlightGraph();
        for (int i = 0; i < cities; i++) g.addCity("C" + i);

        long start = System.nanoTime();
        int added = 0;
        while (added < flights) {
            int s = rng.nextInt(cities), d = rng.nextInt(cities);
            if (s == d) continue;
            String id = "IF" + s + "_" + d + "_" + added;
            if (g.addFlight(id, "C" + s, "C" + d,
                    100 + rng.nextDouble() * 900,
                    100 + rng.nextDouble() * 4000,
                    0.3 + rng.nextDouble() * 6.0,
                    5 + rng.nextInt(31))) {
                added++;
            }
        }
        long elapsed = System.nanoTime() - start;
        return elapsed / 1000.0 / flights;
    }

    private static double benchBookingLookup(int count) {
        Map<String, Integer> map = new HashMap<>(count * 2);
        for (int i = 0; i < count; i++) map.put("B" + i, i);

        long start = System.nanoTime();
        int found = 0;
        for (int i = 0; i < count; i++) {
            if (map.containsKey("B" + i)) found++;
        }
        long elapsed = System.nanoTime() - start;
        // prevent dead-code elimination
        if (found < 0) System.out.println(found);
        return elapsed / 1000.0 / count;
    }
}
