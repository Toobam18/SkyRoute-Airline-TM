package com.airline.cli;

import com.airline.benchmark.PerformanceBenchmark;
import com.airline.model.*;
import com.airline.service.AirlineService;

import java.util.List;
import java.util.Scanner;

/**
 * Standalone CLI entry point. Runs the airline system in a terminal with
 * interactive menus — no web server needed.
 */
public class CliMain {

    private static final AirlineService service = new AirlineService();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        service.seedData();
        System.out.println("=== SkyRoute — Airline Reservation System (CLI) ===\n");

        boolean running = true;
        while (running) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. Admin Menu");
            System.out.println("2. Customer Menu");
            System.out.println("3. Run Performance Benchmark");
            System.out.println("4. Show Cities");
            System.out.println("5. Show Flights");
            System.out.println("0. Exit");
            System.out.print("Choice: ");

            int choice = readInt();
            switch (choice) {
                case 1 -> adminMenu();
                case 2 -> customerMenu();
                case 3 -> PerformanceBenchmark.run();
                case 4 -> printCities();
                case 5 -> printFlights();
                case 0 -> running = false;
                default -> System.out.println("Invalid choice.");
            }
        }
        System.out.println("Goodbye.");
    }

    // -- Admin --

    private static void adminMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- Admin Menu ---");
            System.out.println("1. Add City");
            System.out.println("2. Add Flight");
            System.out.println("3. Remove Flight");
            System.out.println("4. Display Cities");
            System.out.println("5. Display Flights");
            System.out.println("6. Display Bookings");
            System.out.println("0. Back");
            System.out.print("Choice: ");

            switch (readInt()) {
                case 1 -> {
                    System.out.print("City name: ");
                    String name = scanner.nextLine().trim();
                    System.out.println(service.addCity(name) ? "City added." : "Could not add city.");
                }
                case 2 -> {
                    System.out.print("Flight ID: ");
                    String id = scanner.nextLine().trim();
                    System.out.print("Source city: ");
                    String src = scanner.nextLine().trim();
                    System.out.print("Destination city: ");
                    String dst = scanner.nextLine().trim();
                    System.out.print("Cost: ");
                    double cost = readDouble();
                    System.out.print("Distance: ");
                    double dist = readDouble();
                    System.out.print("Duration (hours): ");
                    double dur = readDouble();
                    System.out.print("Seats: ");
                    int seats = readInt();
                    System.out.println(service.addFlight(id, src, dst, cost, dist, dur, seats)
                            ? "Flight added." : "Could not add flight.");
                }
                case 3 -> {
                    System.out.print("Flight ID to remove: ");
                    String id = scanner.nextLine().trim();
                    System.out.println(service.removeFlight(id) ? "Flight removed." : "Flight not found.");
                }
                case 4 -> printCities();
                case 5 -> printFlights();
                case 6 -> printBookings();
                case 0 -> running = false;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // -- Customer --

    private static void customerMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- Customer Menu ---");
            System.out.println("1. Search Route");
            System.out.println("2. Book Route");
            System.out.println("3. Cancel Booking");
            System.out.println("4. Check Flight Availability");
            System.out.println("5. Check Route Availability");
            System.out.println("0. Back");
            System.out.print("Choice: ");

            switch (readInt()) {
                case 1 -> {
                    String[] sd = readSourceDest();
                    RouteMode mode = readMode();
                    RouteResult r = service.searchRoute(sd[0], sd[1], mode);
                    printRoute(r, mode);
                }
                case 2 -> {
                    System.out.print("Passenger name: ");
                    String name = scanner.nextLine().trim();
                    String[] sd = readSourceDest();
                    RouteMode mode = readMode();
                    Booking b = service.bookRoute(name, sd[0], sd[1], mode);
                    if (b != null) {
                        System.out.println("Booking confirmed: " + b.getBookingId());
                    } else {
                        System.out.println("Booking failed (no route or no seats).");
                    }
                }
                case 3 -> {
                    System.out.print("Booking ID: ");
                    String id = scanner.nextLine().trim();
                    System.out.println(service.cancelBooking(id)
                            ? "Booking canceled, seats restored." : "Booking not found.");
                }
                case 4 -> {
                    System.out.print("Flight ID: ");
                    String id = scanner.nextLine().trim();
                    int seats = service.checkFlightAvailability(id);
                    if (seats < 0) System.out.println("Flight not found.");
                    else System.out.println("Seats available: " + seats);
                }
                case 5 -> {
                    String[] sd = readSourceDest();
                    RouteMode mode = readMode();
                    int seats = service.checkRouteAvailability(sd[0], sd[1], mode);
                    if (seats < 0) System.out.println("No valid route.");
                    else System.out.println("Min seats across route: " + seats);
                }
                case 0 -> running = false;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // -- Helpers --

    private static String[] readSourceDest() {
        System.out.print("Source city: ");
        String src = scanner.nextLine().trim();
        System.out.print("Destination city: ");
        String dst = scanner.nextLine().trim();
        return new String[]{src, dst};
    }

    private static RouteMode readMode() {
        System.out.println("Route mode: 1=Cheapest  2=Shortest Distance  3=Fastest");
        System.out.print("Choice: ");
        int m = readInt();
        return switch (m) {
            case 2 -> RouteMode.SHORTEST_DISTANCE;
            case 3 -> RouteMode.FASTEST;
            default -> RouteMode.CHEAPEST;
        };
    }

    private static void printRoute(RouteResult r, RouteMode mode) {
        if (!r.isFound()) {
            System.out.println("No route found.");
            return;
        }
        System.out.println(modeLabel(mode) + " route:");
        System.out.println("  Path: " + String.join(" -> ", r.getCityPath()));
        List<String> ids = new java.util.ArrayList<>();
        for (Flight f : r.getFlights()) ids.add(f.getFlightId());
        System.out.println("  Flights: " + String.join(", ", ids));
        System.out.printf("  Cost: %.2f | Distance: %.2f | Duration: %.2f hrs%n",
                r.getTotalCost(), r.getTotalDistance(), r.getTotalDuration());
    }

    private static void printCities() {
        System.out.println("Cities:");
        for (City c : service.getCities()) System.out.println("  " + c);
    }

    private static void printFlights() {
        System.out.println("Flights:");
        for (Flight f : service.getFlights()) {
            System.out.printf("  %s: %s -> %s | Cost %.0f | Dist %.0f | Dur %.2fh | Seats %d%n",
                    f.getFlightId(), f.getSourceName(), f.getDestinationName(),
                    f.getCost(), f.getDistance(), f.getDuration(), f.getSeatsAvailable());
        }
    }

    private static void printBookings() {
        List<Booking> list = service.getBookings();
        if (list.isEmpty()) { System.out.println("No bookings."); return; }
        for (Booking b : list) {
            System.out.printf("  %s | %s | %s -> %s | Flights: %s | Cost %.2f%n",
                    b.getBookingId(), b.getPassengerName(), b.getSource(), b.getDestination(),
                    String.join(",", b.getRouteFlightIds()), b.getTotalCost());
        }
    }

    private static String modeLabel(RouteMode m) {
        return switch (m) {
            case CHEAPEST -> "Cheapest";
            case SHORTEST_DISTANCE -> "Shortest distance";
            case FASTEST -> "Fastest";
        };
    }

    private static int readInt() {
        try { String line = scanner.nextLine().trim(); return Integer.parseInt(line); }
        catch (Exception e) { return -1; }
    }

    private static double readDouble() {
        try { String line = scanner.nextLine().trim(); return Double.parseDouble(line); }
        catch (Exception e) { return 0; }
    }
}
