package com.airline.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;

import com.airline.ds.FlightGraph;
import com.airline.model.Booking;
import com.airline.model.City;
import com.airline.model.Flight;
import com.airline.model.RouteMode;
import com.airline.model.RouteResult;

/**
 * Central coordinator — sits between the UI layers (CLI / API) and the
 * graph data structure. Manages bookings, seeds sample data, and
 * enforces the validate-then-commit booking rule.
 *
 * No framework annotations: this class is plain Java so the CLI and
 * the Spring Boot API can both use it without coupling.
 */
public class AirlineService {

    private record AirportSeed(String name, String iata, double latitude, double longitude) {}

    private final FlightGraph graph;
    private final Map<String, Booking> bookings;
    private final PriorityQueue<Booking> waitlist;
    private int nextBookingId;

    public AirlineService() {
        this.graph = new FlightGraph();
        this.bookings = new LinkedHashMap<>();
        this.waitlist = new PriorityQueue<>(
            Comparator.comparingInt(Booking::getPriorityLevel).reversed()
        );
        this.nextBookingId = 1;
    }

    // -- Seed data --

    public void seedData() {
        List<AirportSeed> airports = List.of(
                new AirportSeed("Dubai", "DXB", 25.2532, 55.3657),
                new AirportSeed("London Heathrow", "LHR", 51.4700, -0.4543),
                new AirportSeed("New York JFK", "JFK", 40.6413, -73.7781),
                new AirportSeed("Tokyo Narita", "NRT", 35.7720, 140.3929),
                new AirportSeed("Singapore Changi", "SIN", 1.3644, 103.9915),
                new AirportSeed("Paris CDG", "CDG", 49.0097, 2.5479),
                new AirportSeed("Sydney", "SYD", -33.9399, 151.1753),
                new AirportSeed("Istanbul", "IST", 41.2753, 28.7519),
                new AirportSeed("Riyadh", "RUH", 24.9576, 46.6988),
                new AirportSeed("Doha", "DOH", 25.2731, 51.6080),
                new AirportSeed("Hong Kong", "HKG", 22.3080, 113.9185),
                new AirportSeed("Los Angeles", "LAX", 33.9416, -118.4085),
                new AirportSeed("Frankfurt", "FRA", 50.0379, 8.5622),
                new AirportSeed("Bangkok", "BKK", 13.6900, 100.7501),
                new AirportSeed("Cairo", "CAI", 30.1219, 31.4056),
                new AirportSeed("Mumbai", "BOM", 19.0896, 72.8656),
                new AirportSeed("Sao Paulo", "GRU", -23.4356, -46.4731),
                new AirportSeed("Toronto", "YYZ", 43.6777, -79.6248),
                new AirportSeed("Johannesburg", "JNB", -26.1367, 28.2410),
                new AirportSeed("Kuala Lumpur", "KUL", 2.7456, 101.7072),
                new AirportSeed("Lahore", "LHE", 31.5216, 74.4036),
                new AirportSeed("Sanaa", "SAH", 15.4763, 44.2197),
                new AirportSeed("Karachi", "KHI", 24.9065, 67.1608),
                new AirportSeed("Islamabad", "ISB", 33.5490, 72.8257),
                new AirportSeed("Jeddah", "JED", 21.6702, 39.1525),
                new AirportSeed("Amman", "AMM", 31.7226, 35.9932),
                new AirportSeed("Kuwait City", "KWI", 29.2266, 47.9689),
                new AirportSeed("Abu Dhabi", "AUH", 24.4330, 54.6511),
                new AirportSeed("Muscat", "MCT", 23.5933, 58.2844),
                new AirportSeed("Medina", "MED", 24.5534, 39.7051),
                new AirportSeed("Delhi", "DEL", 28.5562, 77.1000),
                new AirportSeed("Colombo", "CMB", 7.1808, 79.8841),
                new AirportSeed("Seoul", "ICN", 37.4602, 126.4407),
                new AirportSeed("Beijing", "PEK", 40.0799, 116.6031),
                new AirportSeed("Shanghai", "PVG", 31.1443, 121.8083),
                new AirportSeed("Osaka", "KIX", 34.4347, 135.2440),
                new AirportSeed("Manila", "MNL", 14.5086, 121.0198),
                new AirportSeed("Jakarta", "CGK", -6.1256, 106.6559),
                new AirportSeed("Ho Chi Minh City", "SGN", 10.8188, 106.6519),
                new AirportSeed("Amsterdam", "AMS", 52.3105, 4.7683),
                new AirportSeed("Madrid", "MAD", 40.4983, -3.5676),
                new AirportSeed("Barcelona", "BCN", 41.2974, 2.0833),
                new AirportSeed("Zurich", "ZRH", 47.4581, 8.5555),
                new AirportSeed("Vienna", "VIE", 48.1103, 16.5697),
                new AirportSeed("Montreal", "YUL", 45.4706, -73.7408),
                new AirportSeed("Vancouver", "YVR", 49.1967, -123.1815),
                new AirportSeed("San Francisco", "SFO", 37.6213, -122.3790),
                new AirportSeed("Miami", "MIA", 25.7959, -80.2870),
                new AirportSeed("Mexico City", "MEX", 19.4361, -99.0719),
                new AirportSeed("Auckland", "AKL", -37.0082, 174.7850),
                new AirportSeed("Melbourne", "MEL", -37.6690, 144.8410),
                new AirportSeed("Nairobi", "NBO", -1.3192, 36.9278),
                new AirportSeed("Casablanca", "CMN", 33.3675, -7.5899),
                new AirportSeed("Addis Ababa", "ADD", 8.9779, 38.7993),
                new AirportSeed("Chicago", "ORD", 41.9742, -87.9073)
);

        for (AirportSeed airport : airports) {
            graph.addCity(airport.name(), airport.iata(), airport.latitude(), airport.longitude());
        }

        addRoundTrip("SR101", "SR102", "Dubai", "Doha", 120, 380, 1.0, 28);
        addRoundTrip("SR103", "SR104", "Dubai", "Istanbul", 320, 3020, 4.75, 26);
        addRoundTrip("SR105", "SR106", "Dubai", "London Heathrow", 760, 5500, 7.6, 18);
        addRoundTrip("SR107", "SR108", "Dubai", "Mumbai", 210, 1920, 3.1, 30);
        addRoundTrip("SR109", "SR110", "Dubai", "Singapore Changi", 520, 5840, 7.2, 22);
        addRoundTrip("SR111", "SR112", "Dubai", "Cairo", 290, 2420, 3.9, 24);
        addRoundTrip("SR113", "SR114", "Dubai", "Riyadh", 140, 870, 1.9, 20);
        addRoundTrip("SR115", "SR116", "Doha", "London Heathrow", 640, 5240, 7.4, 24);
        addRoundTrip("SR117", "SR118", "Doha", "Cairo", 240, 2060, 3.3, 20);
        addRoundTrip("SR119", "SR120", "Doha", "Singapore Changi", 540, 6200, 7.7, 20);
        addRoundTrip("SR121", "SR122", "Cairo", "Istanbul", 180, 1240, 2.3, 18);
        addRoundTrip("SR123", "SR124", "Istanbul", "London Heathrow", 240, 2520, 4.0, 18);
        addRoundTrip("SR125", "SR126", "Istanbul", "Frankfurt", 220, 1860, 3.0, 18);
        addRoundTrip("SR127", "SR128", "Frankfurt", "Paris CDG", 120, 450, 1.2, 18);
        addRoundTrip("SR129", "SR130", "Paris CDG", "London Heathrow", 95, 340, 1.15, 18);
        addRoundTrip("SR131", "SR132", "London Heathrow", "New York JFK", 760, 5540, 7.9, 22);
        addRoundTrip("SR133", "SR134", "New York JFK", "Toronto", 120, 590, 1.6, 18);
        addRoundTrip("SR135", "SR136", "Toronto", "Los Angeles", 330, 3490, 5.0, 18);
        addRoundTrip("SR137", "SR138", "Los Angeles", "Tokyo Narita", 780, 8750, 11.2, 20);
        addRoundTrip("SR139", "SR140", "Tokyo Narita", "Hong Kong", 290, 2960, 4.5, 18);
        addRoundTrip("SR141", "SR142", "Hong Kong", "Singapore Changi", 250, 2560, 3.8, 18);
        addRoundTrip("SR143", "SR144", "Singapore Changi", "Kuala Lumpur", 70, 300, 1.0, 24);
        addRoundTrip("SR145", "SR146", "Singapore Changi", "Bangkok", 160, 1430, 2.4, 22);
        addRoundTrip("SR147", "SR148", "Bangkok", "Hong Kong", 180, 1690, 2.8, 20);
        addRoundTrip("SR149", "SR150", "Bangkok", "Mumbai", 250, 3000, 4.3, 18);
        addRoundTrip("SR151", "SR152", "Mumbai", "Doha", 230, 2290, 3.7, 20);
        addRoundTrip("SR153", "SR154", "Mumbai", "Singapore Changi", 300, 3920, 5.5, 18);
        addRoundTrip("SR155", "SR156", "Kuala Lumpur", "Sydney", 520, 6580, 8.3, 20);
        addRoundTrip("SR157", "SR158", "Singapore Changi", "Sydney", 610, 6300, 8.0, 20);
        addRoundTrip("SR159", "SR160", "Johannesburg", "Doha", 610, 6240, 8.2, 18);
        addRoundTrip("SR161", "SR162", "Johannesburg", "Sao Paulo", 690, 7420, 9.5, 16);
        addRoundTrip("SR163", "SR164", "Sao Paulo", "New York JFK", 720, 7680, 9.9, 16);
        addRoundTrip("SR165", "SR166", "Sao Paulo", "London Heathrow", 810, 9500, 11.7, 16);
        addRoundTrip("SR167", "SR168", "New York JFK", "Los Angeles", 360, 3980, 6.1, 22);
        addRoundTrip("SR169", "SR170", "Riyadh", "Istanbul", 250, 2390, 4.1, 18);
        addRoundTrip("SR171", "SR172", "Riyadh", "Cairo", 190, 1620, 2.8, 18);
        addRoundTrip("SR173", "SR174", "Frankfurt", "New York JFK", 690, 6190, 8.6, 18);
        addRoundTrip("SR175", "SR176", "Kuala Lumpur", "Hong Kong", 240, 2550, 3.8, 18);
        addRoundTrip("SR177", "SR178", "Toronto", "London Heathrow", 670, 5710, 7.5, 18);
        addRoundTrip("SR179", "SR180", "Istanbul", "New York JFK", 710, 8060, 10.5, 18);
        addRoundTrip("SR181", "SR182", "Cairo", "Frankfurt", 210, 2890, 4.2, 18);
        addRoundTrip("SR183", "SR184", "Hong Kong", "London Heathrow", 760, 9630, 12.4, 16);
        addRoundTrip("SR185", "SR186", "Dubai", "Hong Kong", 480, 5960, 7.4, 20);
        addRoundTrip("SR187", "SR188", "Doha", "Bangkok", 420, 5290, 6.6, 18);
        addRoundTrip("SR189", "SR190", "Dubai", "Abu Dhabi", 90, 140, 0.9, 28);
        addRoundTrip("SR191", "SR192", "Dubai", "Muscat", 130, 340, 1.1, 24);
        addRoundTrip("SR193", "SR194", "Dubai", "Kuwait City", 170, 860, 1.8, 22);
        addRoundTrip("SR195", "SR196", "Dubai", "Amman", 220, 2020, 3.3, 20);
        addRoundTrip("SR197", "SR198", "Dubai", "Jeddah", 180, 1700, 2.9, 22);

        addRoundTrip("SR199", "SR200", "Doha", "Abu Dhabi", 160, 330, 1.1, 22);
        addRoundTrip("SR201", "SR202", "Doha", "Muscat", 170, 700, 1.6, 20);
        addRoundTrip("SR203", "SR204", "Doha", "Kuwait City", 180, 570, 1.4, 20);
        addRoundTrip("SR205", "SR206", "Doha", "Amman", 230, 1680, 2.8, 18);
        addRoundTrip("SR207", "SR208", "Doha", "Jeddah", 210, 1320, 2.5, 18);

        addRoundTrip("SR209", "SR210", "Riyadh", "Jeddah", 120, 850, 1.8, 24);
        addRoundTrip("SR211", "SR212", "Riyadh", "Medina", 130, 720, 1.5, 20);
        addRoundTrip("SR213", "SR214", "Jeddah", "Cairo", 180, 1220, 2.1, 20);
        addRoundTrip("SR215", "SR216", "Amman", "Cairo", 160, 470, 1.3, 18);
        addRoundTrip("SR217", "SR218", "Kuwait City", "Cairo", 200, 1580, 2.6, 18);

        addRoundTrip("SR219", "SR220", "Mumbai", "Delhi", 110, 1140, 2.1, 22);
        addRoundTrip("SR221", "SR222", "Delhi", "Lahore", 95, 430, 1.2, 18);
        addRoundTrip("SR223", "SR224", "Lahore", "Karachi", 120, 1030, 1.9, 20);
        addRoundTrip("SR225", "SR226", "Karachi", "Doha", 240, 1570, 2.4, 20);
        addRoundTrip("SR227", "SR228", "Karachi", "Dubai", 210, 1180, 2.0, 22);
        addRoundTrip("SR229", "SR230", "Islamabad", "Dubai", 260, 1910, 3.0, 18);
        addRoundTrip("SR231", "SR232", "Islamabad", "Doha", 250, 1820, 2.9, 18);
        addRoundTrip("SR233", "SR234", "Lahore", "Dubai", 280, 1990, 3.2, 18);
        addRoundTrip("SR235", "SR236", "Lahore", "Jeddah", 300, 3650, 5.0, 18);
        addRoundTrip("SR237", "SR238", "Lahore", "Muscat", 260, 1930, 3.1, 18);

        addRoundTrip("SR239", "SR240", "Sanaa", "Jeddah", 170, 850, 1.8, 16);
        addRoundTrip("SR241", "SR242", "Sanaa", "Cairo", 220, 1950, 3.0, 16);
        addRoundTrip("SR243", "SR244", "Sanaa", "Amman", 230, 2030, 3.2, 14);
        addRoundTrip("SR245", "SR246", "Sanaa", "Dubai", 260, 1950, 3.1, 14);

        addRoundTrip("SR247", "SR248", "Delhi", "Singapore Changi", 340, 4160, 5.6, 20);
        addRoundTrip("SR249", "SR250", "Delhi", "Bangkok", 260, 2940, 4.1, 18);
        addRoundTrip("SR251", "SR252", "Delhi", "Colombo", 220, 2420, 3.5, 18);
        addRoundTrip("SR253", "SR254", "Colombo", "Singapore Changi", 210, 2750, 4.0, 18);

        addRoundTrip("SR255", "SR256", "Hong Kong", "Seoul", 220, 2070, 3.5, 18);
        addRoundTrip("SR257", "SR258", "Seoul", "Tokyo Narita", 180, 1260, 2.3, 20);
        addRoundTrip("SR259", "SR260", "Hong Kong", "Shanghai", 230, 1230, 2.4, 18);
        addRoundTrip("SR261", "SR262", "Shanghai", "Tokyo Narita", 250, 1780, 2.9, 18);
        addRoundTrip("SR263", "SR264", "Singapore Changi", "Jakarta", 130, 880, 1.8, 22);
        addRoundTrip("SR265", "SR266", "Singapore Changi", "Manila", 210, 2390, 3.7, 20);
        addRoundTrip("SR267", "SR268", "Singapore Changi", "Ho Chi Minh City", 120, 1100, 2.0, 22);
        addRoundTrip("SR269", "SR270", "Osaka", "Tokyo Narita", 110, 490, 1.2, 18);

        addRoundTrip("SR271", "SR272", "Frankfurt", "Amsterdam", 120, 370, 1.1, 18);
        addRoundTrip("SR273", "SR274", "Amsterdam", "London Heathrow", 110, 370, 1.1, 18);
        addRoundTrip("SR275", "SR276", "Frankfurt", "Zurich", 130, 290, 1.0, 18);
        addRoundTrip("SR277", "SR278", "Zurich", "Vienna", 140, 590, 1.3, 18);
        addRoundTrip("SR279", "SR280", "Paris CDG", "Madrid", 170, 1060, 2.0, 18);
        addRoundTrip("SR281", "SR282", "Madrid", "Barcelona", 90, 500, 1.2, 20);
        addRoundTrip("SR283", "SR284", "Amsterdam", "New York JFK", 720, 5860, 8.0, 20);
        addRoundTrip("SR285", "SR286", "Madrid", "Sao Paulo", 790, 8380, 10.4, 16);

        addRoundTrip("SR287", "SR288", "Toronto", "Montreal", 95, 500, 1.2, 20);
        addRoundTrip("SR289", "SR290", "Toronto", "Vancouver", 290, 3360, 4.9, 20);
        addRoundTrip("SR291", "SR292", "Vancouver", "Los Angeles", 180, 1730, 2.7, 18);
        addRoundTrip("SR293", "SR294", "Los Angeles", "San Francisco", 95, 560, 1.2, 18);
        addRoundTrip("SR295", "SR296", "New York JFK", "Miami", 180, 1760, 2.9, 20);
        addRoundTrip("SR297", "SR298", "Miami", "Mexico City", 240, 2050, 3.4, 18);
        addRoundTrip("SR299", "SR300", "Chicago", "Toronto", 130, 700, 1.5, 18);

        addRoundTrip("SR301", "SR302", "Sydney", "Melbourne", 110, 710, 1.5, 22);
        addRoundTrip("SR303", "SR304", "Sydney", "Auckland", 280, 2160, 3.1, 18);
        addRoundTrip("SR305", "SR306", "Melbourne", "Singapore Changi", 540, 6050, 7.7, 18);

        addRoundTrip("SR307", "SR308", "Johannesburg", "Nairobi", 310, 2920, 4.0, 18);
        addRoundTrip("SR309", "SR310", "Nairobi", "Dubai", 420, 3550, 5.0, 18);
        addRoundTrip("SR311", "SR312", "Cairo", "Casablanca", 240, 3590, 4.8, 18);
        addRoundTrip("SR313", "SR314", "Addis Ababa", "Dubai", 330, 2520, 3.8, 18);
        addRoundTrip("SR315", "SR316", "Addis Ababa", "Nairobi", 140, 1160, 1.9, 18);
    }   

    // -- Delegated graph operations --

    public boolean addCity(String name) {
        return graph.addCity(name, generateIataCode(name), generateLatitude(name), generateLongitude(name));
    }

    public boolean addFlight(String id, String src, String dst,
                             double cost, double dist, double dur, int seats) {
        return graph.addFlight(id, src, dst, cost, dist, dur, seats);
    }

    public boolean removeFlight(String id) {
        return graph.removeFlight(id);
    }

    public List<City> getCities() {
        return graph.getCities();
    }

    public List<Flight> getFlights() {
        return graph.getAllFlights();
    }

    public FlightGraph getGraph() {
        return graph;
    }

    // -- Route search --

    public RouteResult searchRoute(String source, String destination, RouteMode mode) {
        return graph.findRoute(source, destination, mode);
    }

    public Map<String, RouteResult> compareRoutes(String source, String destination) {
        Map<String, RouteResult> results = new LinkedHashMap<>();
        results.put("cheapest", searchRoute(source, destination, RouteMode.CHEAPEST));
        results.put("shortestDistance", searchRoute(source, destination, RouteMode.SHORTEST_DISTANCE));
        results.put("fastest", searchRoute(source, destination, RouteMode.FASTEST));
        return results;
    }

    // -- Availability --

    public int checkFlightAvailability(String flightId) {
        return graph.getSeatAvailability(flightId);
    }

    public int checkRouteAvailability(String source, String destination, RouteMode mode) {
        RouteResult route = graph.findRoute(source, destination, mode);
        if (!route.isFound() || route.getFlights().isEmpty()) return -1;

        int min = Integer.MAX_VALUE;
        for (Flight f : route.getFlights()) {
            min = Math.min(min, f.getSeatsAvailable());
        }
        return min;
    }

    // -- Booking helpers --

    private int priorityFromSeatClass(String seatClass) {
        if (seatClass == null) return 1;
        return switch (seatClass.trim().toUpperCase(Locale.ROOT)) {
            case "VIP" -> 3;
            case "BUSINESS" -> 2;
            default -> 1;
        };
    }

    private String normalizeSeatClass(String seatClass) {
        if (seatClass == null) return "Economy";
        return switch (seatClass.trim().toUpperCase(Locale.ROOT)) {
            case "VIP" -> "VIP";
            case "BUSINESS" -> "Business";
            default -> "Economy";
        };
    }

    private boolean routeHasSeats(RouteResult route) {
        for (Flight seg : route.getFlights()) {
            if (seg.getSeatsAvailable() <= 0) return false;
        }
        return true;
    }

    private Booking createBookingRecord(String passengerName, String source, String destination,
                                        RouteResult route, String seatClass) {
        Booking booking = new Booking();
        booking.setBookingId("B" + (nextBookingId++));
        booking.setPassengerName(passengerName);
        booking.setSource(source);
        booking.setDestination(destination);
        
        double baseCost = route.getTotalCost();

        double multiplier = switch (seatClass.trim().toUpperCase(Locale.ROOT)) {
            case "VIP" -> 2.0;
            case "BUSINESS" -> 1.5;
            default -> 1.0; // Economy
        };

        booking.setTotalCost(baseCost * multiplier);
        booking.setTotalDistance(route.getTotalDistance());
        booking.setTotalDuration(route.getTotalDuration());
        booking.setSeatClass(normalizeSeatClass(seatClass));
        booking.setPriorityLevel(priorityFromSeatClass(seatClass));
        booking.setStatus("CONFIRMED");

        List<String> ids = new ArrayList<>();
        for (Flight f : route.getFlights()) {
            ids.add(f.getFlightId());
        }
        booking.setRouteFlightIds(ids);

        return booking;
    }

    private void promoteWaitlistedBookings() {
        if (waitlist.isEmpty()) return;

        List<Booking> deferred = new ArrayList<>();

        while (!waitlist.isEmpty()) {
            Booking candidate = waitlist.poll();

            RouteResult route = graph.findRoute(
                candidate.getSource(),
                candidate.getDestination(),
                RouteMode.CHEAPEST
            );

            if (!route.isFound() || route.getFlights().isEmpty()) {
                continue;
            }

            if (routeHasSeats(route)) {
                for (Flight seg : route.getFlights()) {
                    graph.decrementSeat(seg.getFlightId());
                }

                candidate.setTotalCost(route.getTotalCost());
                candidate.setTotalDistance(route.getTotalDistance());
                candidate.setTotalDuration(route.getTotalDuration());

                List<String> ids = new ArrayList<>();
                for (Flight f : route.getFlights()) {
                    ids.add(f.getFlightId());
                }
                candidate.setRouteFlightIds(ids);

                candidate.setStatus("CONFIRMED");
                bookings.put(candidate.getBookingId(), candidate);
                break;
            } else {
                deferred.add(candidate);
            }
        }

        waitlist.addAll(deferred);
    }

    // -- Booking --

    public Booking bookRoute(String passengerName, String source, String destination,
                             RouteMode mode, String seatClass) {
        if (passengerName == null || passengerName.isBlank()) return null;

        RouteResult route = graph.findRoute(source, destination, mode);
        if (!route.isFound() || route.getFlights().isEmpty()) return null;

        Booking booking = createBookingRecord(passengerName, source, destination, route, seatClass);

        if (!routeHasSeats(route)) {
            booking.setStatus("WAITLISTED");
            waitlist.offer(booking);
            return booking;
        }

        for (Flight seg : route.getFlights()) {
            graph.decrementSeat(seg.getFlightId());
        }

        bookings.put(booking.getBookingId(), booking);
        return booking;
    }

    public boolean cancelBooking(String bookingId) {
        Booking b = bookings.get(bookingId);
        if (b == null) return false;

        for (String fid : b.getRouteFlightIds()) {
            graph.incrementSeat(fid);
        }

        bookings.remove(bookingId);
        promoteWaitlistedBookings();
        return true;
    }

    public List<Booking> getBookings() {
    List<Booking> all = new ArrayList<>(bookings.values());
    all.addAll(waitlist); // 👈 THIS LINE IS THE KEY
    return all;
}

    public Booking getBookingById(String id) {
        return bookings.get(id);
    }

    public int getBookingCount() {
        return bookings.size();
    }

    private void addRoundTrip(String outboundId, String inboundId, String source, String destination,
                              double cost, double distance, double duration, int seats) {
        graph.addFlight(outboundId, source, destination, cost, distance, duration, seats);
        graph.addFlight(inboundId, destination, source, roundTripCost(cost), distance,
                roundTripDuration(duration), seats - 2);
    }

    private double roundTripCost(double baseCost) {
        return Math.max(70, Math.round(baseCost * 0.97));
    }

    private double roundTripDuration(double baseDuration) {
        return Math.max(1.0, Math.round(baseDuration * 0.98 * 100.0) / 100.0);
    }

    private String generateIataCode(String name) {
        if (name == null) return "NEW";
        String lettersOnly = name.replaceAll("[^A-Za-z]", "").toUpperCase(Locale.ROOT);
        if (lettersOnly.length() >= 3) return lettersOnly.substring(0, 3);
        return (lettersOnly + "XXX").substring(0, 3);
    }

    private double generateLatitude(String name) {
        int hash = Math.abs(Objects.hash(name, "lat"));
        return -55.0 + (hash % 11000) / 100.0;
    }

    private double generateLongitude(String name) {
        int hash = Math.abs(Objects.hash(name, "lon"));
        return -170.0 + (hash % 34000) / 100.0;
    }
}