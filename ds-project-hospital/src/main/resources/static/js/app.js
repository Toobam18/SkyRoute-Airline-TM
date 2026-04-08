(function () {
"use strict";

if (window.__skyRoutePremiumLoaded) {
    return;
}
window.__skyRoutePremiumLoaded = true;

const BASE = "/api";

const MODE_LABELS = {
    CHEAPEST: "Cheapest",
    SHORTEST_DISTANCE: "Shortest",
    FASTEST: "Fastest"
};

const MODE_KEYS = {
    CHEAPEST: "cheapest",
    SHORTEST_DISTANCE: "shortestDistance",
    FASTEST: "fastest"
};

const KEY_TO_MODE = {
    cheapest: "CHEAPEST",
    shortestDistance: "SHORTEST_DISTANCE",
    fastest: "FASTEST"
};

const state = {
    globe: null,
    cityList: [],
    graphData: { nodes: [], edges: [] },
    citiesByName: new Map(),
    citiesById: new Map(),
    selectedMode: "CHEAPEST",
    routeComparison: null,
    selectedRouteKey: null
};

const elements = {};

const api = {
    async request(path, options = {}) {
        const response = await fetch(BASE + path, options);
        const data = await response.json();
        if (!response.ok) throw new Error(data.error || "Request failed");
        return data;
    },
    get(path) {
        return this.request(path);
    },
    post(path, body) {
        return this.request(path, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(body)
        });
    },
    del(path) {
        return this.request(path, { method: "DELETE" });
    }
};

function cacheElements() {
    elements.searchFrom = document.getElementById("search-from");
    elements.searchTo = document.getElementById("search-to");
    elements.searchHint = document.getElementById("search-hint");
    elements.searchButton = document.getElementById("btn-search");
    elements.selectedModeBadge = document.getElementById("selected-mode-badge");
    elements.resultsTitle = document.getElementById("results-title");
    elements.comparisonGrid = document.getElementById("comparison-grid");
    elements.detailShell = document.getElementById("detail-shell");
    elements.bookingsList = document.getElementById("bookings-list");
    elements.benchmarkResult = document.getElementById("benchmark-result");
    elements.confirmationContent = document.getElementById("confirmation-content");
    elements.toastContainer = document.getElementById("toast-container");
}

function toast(message, type = "info") {
    const toastElement = document.createElement("div");
    toastElement.className = `toast ${type}`;
    toastElement.textContent = message;
    elements.toastContainer.appendChild(toastElement);
    setTimeout(() => toastElement.remove(), 3200);
}

function formatMoney(value) {
    return `$${value.toFixed(0)}`;
}

function formatDistance(value) {
    return `${Math.round(value).toLocaleString()} km`;
}

function formatDuration(value) {
    const hours = Math.floor(value);
    const minutes = Math.round((value - hours) * 60);
    if (hours === 0) return `${minutes}m`;
    if (minutes === 0) return `${hours}h`;
    return `${hours}h ${minutes}m`;
}

function routeStops(route) {
    return Math.max(0, route.cityPath.length - 2);
}

function minSeats(route) {
    if (!route || !route.flights || route.flights.length === 0) return 0;
    return Math.min(...route.flights.map((flight) => flight.seatsAvailable));
}

function routeDescriptor(route) {
    if (!route.found) return "Unavailable";
    const stops = routeStops(route);
    return stops === 0 ? "Direct service" : `${stops} stop${stops > 1 ? "s" : ""}`;
}

function currentSource() {
    return elements.searchFrom.value;
}

function currentDestination() {
    return elements.searchTo.value;
}

function currentSelectedRoute() {
    return state.routeComparison?.[state.selectedRouteKey] || null;
}

function setMode(mode) {
    state.selectedMode = mode;
    document.querySelectorAll(".mode-btn").forEach((button) => {
        button.classList.toggle("active", button.dataset.mode === mode);
    });
    elements.selectedModeBadge.textContent = `Primary mode: ${MODE_LABELS[mode]}`;

    if (state.routeComparison) {
        const key = MODE_KEYS[mode];
        if (state.routeComparison[key]?.found) {
            selectRoute(key);
        }
    }
}

function openModal(id) {
    document.getElementById(id).classList.remove("hidden");
}

function closeModal(id) {
    document.getElementById(id).classList.add("hidden");
}

function buildCityMaps() {
    state.citiesById = new Map(state.graphData.nodes.map((node) => [node.id, node]));
    state.citiesByName = new Map(state.cityList.map((city) => [city.name, city]));
}

function cityLabel(city) {
    return `${city.name} (${city.iataCode || "N/A"})`;
}

function populateCitySelects() {
    const selectIds = ["search-from", "search-to", "admin-f-from", "admin-f-to"];
    selectIds.forEach((id) => {
        const select = document.getElementById(id);
        const previous = select.value;
        select.innerHTML = state.cityList.map((city) =>
            `<option value="${city.name}">${cityLabel(city)}</option>`
        ).join("");
        if (previous && state.cityList.some((city) => city.name === previous)) {
            select.value = previous;
        }
    });

    if (state.cityList.length > 1 && !elements.searchTo.value) {
        elements.searchTo.selectedIndex = 1;
    }
}

async function refreshCities() {
    state.cityList = await api.get("/cities");
    populateCitySelects();
    buildCityMaps();
}

async function refreshStats() {
    const stats = await api.get("/stats");
    document.getElementById("stat-cities").textContent = stats.cities;
    document.getElementById("stat-flights").textContent = stats.flights;
    document.getElementById("stat-bookings").textContent = stats.bookings;
}

function globeLabelHtml(city) {
    return `
        <div style="padding:6px 10px;border-radius:12px;background:rgba(7,12,24,0.92);border:1px solid rgba(255,255,255,0.08);color:#edf2f7;font-family:DM Sans,sans-serif;">
            <strong>${city.name}</strong><br>
            <span style="color:#e8b94a">${city.iataCode || "N/A"}</span>
        </div>
    `;
}

function initGlobe() {
    const globe = Globe()(document.getElementById("globe-container"))
        .globeImageUrl("https://unpkg.com/three-globe/example/img/earth-night.jpg")
        .backgroundImageUrl("https://unpkg.com/three-globe/example/img/night-sky.png")
        .backgroundColor("rgba(0,0,0,0)")
        .showAtmosphere(true)
        .atmosphereColor("#8fb8d8")
        .atmosphereAltitude(0.18)
        .arcLabel((arc) => `
            <strong>${arc.flightId}</strong><br>
            ${arc.sourceIata} to ${arc.destinationIata}<br>
            ${formatMoney(arc.cost)} · ${formatDistance(arc.distance)} · ${formatDuration(arc.duration)}
        `)
        .pointLabel(globeLabelHtml)
        .onPointClick((city) => handlePointSelection(city.name));

    const controls = globe.controls();
    controls.enableZoom = false;
    controls.autoRotate = true;
    controls.autoRotateSpeed = 0.35;
    globe.pointOfView({ lat: 20, lng: 15, altitude: 2.1 }, 0);

    state.globe = globe;
}

function computeArcData() {
    const highlightedIds = new Set((currentSelectedRoute()?.flights || []).map((flight) => flight.flightId));
    return state.graphData.edges.map((edge) => {
        const fromCity = state.citiesById.get(edge.from);
        const toCity = state.citiesById.get(edge.to);
        const highlighted = highlightedIds.has(edge.flightId);
        return {
            startLat: fromCity.lat,
            startLng: fromCity.lon,
            endLat: toCity.lat,
            endLng: toCity.lon,
            flightId: edge.flightId,
            sourceIata: edge.sourceIata,
            destinationIata: edge.destinationIata,
            cost: edge.cost,
            distance: edge.distance,
            duration: edge.duration,
            highlighted
        };
    });
}

function renderGlobe() {
    if (!state.globe) return;

    const selectedCities = new Set(currentSelectedRoute()?.cityPath || []);
    const points = state.cityList.map((city) => ({
        ...city,
        active: selectedCities.has(city.name)
    }));

    state.globe
        .pointsData(points)
        .pointLat("latitude")
        .pointLng("longitude")
        .pointColor((city) => city.active ? "#e8b94a" : "#8fb8d8")
        .pointAltitude((city) => city.active ? 0.12 : 0.05)
        .pointRadius((city) => city.active ? 0.28 : 0.18)
        .labelsData(points)
        .labelLat("latitude")
        .labelLng("longitude")
        .labelText((city) => city.iataCode || city.name)
        .labelColor((city) => city.active ? "#f7d781" : "#c9d4e3")
        .labelSize((city) => city.active ? 1.2 : 0.92)
        .labelDotRadius((city) => city.active ? 0.34 : 0.22)
        .labelAltitude((city) => city.active ? 0.16 : 0.1)
        .arcsData(computeArcData())
        .arcColor((arc) => arc.highlighted ? "#e8b94a" : "rgba(143,184,216,0.22)")
        .arcStroke((arc) => arc.highlighted ? 1.1 : 0.45)
        .arcAltitude((arc) => arc.highlighted ? 0.28 : 0.12)
        .arcDashLength((arc) => arc.highlighted ? 0.5 : 0.15)
        .arcDashGap((arc) => arc.highlighted ? 0.2 : 1.1)
        .arcDashAnimateTime((arc) => arc.highlighted ? 1400 : 0);

    focusGlobeOnSelection();
}

function focusGlobeOnSelection() {
    const route = currentSelectedRoute();
    if (!route || !route.found || !route.cityPath.length) return;

    const cities = route.cityPath
        .map((name) => state.citiesByName.get(name))
        .filter(Boolean);

    if (!cities.length) return;

    const lat = cities.reduce((sum, city) => sum + city.latitude, 0) / cities.length;
    const lng = cities.reduce((sum, city) => sum + city.longitude, 0) / cities.length;
    state.globe.pointOfView({ lat, lng, altitude: cities.length > 2 ? 1.7 : 1.45 }, 1200);
}

async function loadGraph() {
    state.graphData = await api.get("/graph");
    buildCityMaps();
    renderGlobe();
}

function handlePointSelection(cityName) {
    if (!elements.searchFrom.value || (elements.searchFrom.value && elements.searchTo.value)) {
        elements.searchFrom.value = cityName;
        elements.searchTo.value = "";
        elements.searchHint.textContent = `${cityName} selected as origin. Choose a destination to compare routes.`;
        return;
    }

    if (!elements.searchTo.value) {
        elements.searchTo.value = cityName;
        elements.searchHint.textContent = `Ready to compare routes from ${elements.searchFrom.value} to ${cityName}.`;
    }
}

function renderComparisonCards() {
    if (!state.routeComparison) {
        elements.comparisonGrid.innerHTML = `
            <div class="empty-state">
                <h4>Your route options will appear here.</h4>
                <p>SkyRoute will compare cost, duration, distance, stops, and seat availability in one place.</p>
            </div>
        `;
        return;
    }

    const routeEntries = Object.entries(state.routeComparison);
    const availableCount = routeEntries.filter(([, route]) => route.found).length;

    if (availableCount === 0) {
        elements.comparisonGrid.innerHTML = `
            <div class="empty-state">
                <h4>No route found.</h4>
                <p>The current network does not connect these two airports. Try another pairing.</p>
            </div>
        `;
        return;
    }

    elements.comparisonGrid.innerHTML = routeEntries.map(([key, route]) => {
        const mode = KEY_TO_MODE[key];
        const selected = state.selectedRouteKey === key;
        const headline = mode === "CHEAPEST"
            ? formatMoney(route.totalCost)
            : mode === "SHORTEST_DISTANCE"
                ? formatDistance(route.totalDistance)
                : formatDuration(route.totalDuration);

        return `
            <article class="comparison-card ${selected ? "selected" : ""}" data-route-key="${key}">
                <div class="comparison-top">
                    <div class="mode-name">${MODE_LABELS[mode]}</div>
                    <span class="route-tag">${route.found ? routeDescriptor(route) : "Unavailable"}</span>
                </div>
                <div class="comparison-main">
                    <strong>${route.found ? headline : "No route"}</strong>
                    <div class="route-line">
                        ${currentSource() || "Origin"} to ${currentDestination() || "Destination"}
                    </div>
                </div>
                <div class="comparison-meta">
                    <div>
                        <span>Total cost</span>
                        <strong>${route.found ? formatMoney(route.totalCost) : "-"}</strong>
                    </div>
                    <div>
                        <span>Total distance</span>
                        <strong>${route.found ? formatDistance(route.totalDistance) : "-"}</strong>
                    </div>
                    <div>
                        <span>Total duration</span>
                        <strong>${route.found ? formatDuration(route.totalDuration) : "-"}</strong>
                    </div>
                </div>
                <div class="comparison-meta">
                    <div>
                        <span>Stops</span>
                        <strong>${route.found ? routeStops(route) : "-"}</strong>
                    </div>
                    <div>
                        <span>Legs</span>
                        <strong>${route.found ? route.flights.length : "-"}</strong>
                    </div>
                    <div>
                        <span>Availability</span>
                        <strong>${route.found ? `${minSeats(route)} seats` : "-"}</strong>
                    </div>
                </div>
                <div class="card-actions">
                    <button class="secondary-btn" type="button" data-select-route="${key}" ${route.found ? "" : "disabled"}>
                        ${selected ? "Selected" : "Inspect route"}
                    </button>
                </div>
            </article>
        `;
    }).join("");
}

function renderRouteDetail() {
    const route = currentSelectedRoute();
    const routeMode = KEY_TO_MODE[state.selectedRouteKey];

    if (!route || !route.found) {
        elements.detailShell.innerHTML = `
            <div class="detail-empty">
                <h4>Select a route option to inspect the full journey.</h4>
                <p>Each itinerary includes stops, per-leg breakdown, total metrics, availability, and booking.</p>
            </div>
        `;
        return;
    }

    const availability = minSeats(route);
    const layoverCities = route.cityPath.slice(1, -1);
    const legsHtml = route.flights.map((flight, index) => `
        <article class="leg-card">
            <div class="leg-top">
                <div class="leg-route">
                    Leg ${index + 1}: ${flight.sourceIata || flight.sourceName} to ${flight.destinationIata || flight.destinationName}
                </div>
                <span class="leg-flight">${flight.flightId}</span>
            </div>
            <div class="leg-grid">
                <div>
                    <span>Route</span>
                    <strong>${flight.sourceName} to ${flight.destinationName}</strong>
                </div>
                <div>
                    <span>Cost</span>
                    <strong>${formatMoney(flight.cost)}</strong>
                </div>
                <div>
                    <span>Distance</span>
                    <strong>${formatDistance(flight.distance)}</strong>
                </div>
                <div>
                    <span>Duration</span>
                    <strong>${formatDuration(flight.duration)}</strong>
                </div>
                <div>
                    <span>Seats left</span>
                    <strong>${flight.seatsAvailable}</strong>
                </div>
            </div>
        </article>
    `).join("");

    elements.detailShell.innerHTML = `
        <section class="detail-panel">
            <div class="timeline-header">
                <div>
                    <p class="eyebrow">${MODE_LABELS[routeMode]} itinerary</p>
                    <h4>${currentSource()} to ${currentDestination()}</h4>
                </div>
                <div class="journey-badges">
                    <span class="journey-badge">${routeDescriptor(route)}</span>
                    <span class="journey-badge">${availability} seats available</span>
                    <span class="journey-badge">${route.flights.length} leg${route.flights.length > 1 ? "s" : ""}</span>
                    <span class="journey-badge">${layoverCities.length ? `Layovers: ${layoverCities.join(", ")}` : "Non-stop"}</span>
                </div>
            </div>

            <div class="leg-list">${legsHtml}</div>

            <div class="summary-strip">
                <div class="summary-item">
                    <span>Total cost</span>
                    <strong>${formatMoney(route.totalCost)}</strong>
                </div>
                <div class="summary-item">
                    <span>Total distance</span>
                    <strong>${formatDistance(route.totalDistance)}</strong>
                </div>
                <div class="summary-item">
                    <span>Total duration</span>
                    <strong>${formatDuration(route.totalDuration)}</strong>
                </div>
                <div class="summary-item">
                    <span>Stops</span>
                    <strong>${routeStops(route)}</strong>
                </div>
            </div>

            <div class="booking-cta">
                <div class="field">
                    <label for="book-passenger">Passenger name</label>
                    <input id="book-passenger" type="text" placeholder="Enter traveler name">
                </div>
                <div class="field">
                    <label for="book-priority">Booking Priority</label>
                    <select id="book-priority">
                        <option value="ECONOMY">Economy</option>
                        <option value="BUSINESS">Business</option>
                        <option value="VIP">VIP</option>
                    </select>
                </div>
                <div class="booking-availability">
                    Ready to book this route?<br>
                    <span class="availability-strong">
                        ${availability > 0
                            ? `${availability} seats remain across the full itinerary.`
                            : "No seats left — new bookings will join the priority waitlist."}
                        </span>
                </div>
                <button class="primary-btn" id="btn-book-route" type="button">
                    ${availability > 0 ? "Book This Route" : "Join Waitlist"}
                </button>
            </div>
        </section>
    `;
}

function selectRoute(routeKey) {
    state.selectedRouteKey = routeKey;
    renderComparisonCards();
    renderRouteDetail();
    renderGlobe();
}

function firstAvailableRouteKey() {
    const preferred = MODE_KEYS[state.selectedMode];
    if (state.routeComparison?.[preferred]?.found) return preferred;
    return Object.keys(state.routeComparison || {}).find((key) => state.routeComparison[key]?.found) || null;
}

async function performSearch() {
    const source = currentSource();
    const destination = currentDestination();

    if (!source || !destination) {
        toast("Choose both origin and destination.", "error");
        return;
    }

    if (source === destination) {
        toast("Origin and destination must be different.", "error");
        return;
    }

    elements.searchButton.disabled = true;
    elements.searchButton.textContent = "Searching...";

    try {
        state.routeComparison = await api.post("/routes/compare", { source, destination });
        state.selectedRouteKey = firstAvailableRouteKey();
        elements.resultsTitle.textContent = `Routes from ${source} to ${destination}`;
        elements.searchHint.textContent = "Compare the three optimization paths, then inspect the one you want to book.";
        renderComparisonCards();
        renderRouteDetail();
        renderGlobe();
    } catch (error) {
        toast(error.message, "error");
    } finally {
        elements.searchButton.disabled = false;
        elements.searchButton.textContent = "Search Routes";
    }
}

async function bookSelectedRoute() {
    const route = currentSelectedRoute();
    if (!route || !route.found) {
        toast("Select a valid route first.", "error");
        return;
    }

    const passengerInput = document.getElementById("book-passenger");
    const priorityInput = document.getElementById("book-priority");

    const passengerName = passengerInput.value.trim();
    const priority = priorityInput ? priorityInput.value : "ECONOMY";

    if (!passengerName) {
        toast("Enter a passenger name.", "error");
        return;
    }

    try {
        const booking = await api.post("/bookings", {
            passengerName,
            source: currentSource(),
            destination: currentDestination(),
            mode: KEY_TO_MODE[state.selectedRouteKey],
            priority
        });

        passengerInput.value = "";
        if (priorityInput) {
            priorityInput.value = "ECONOMY";
        }

        const isWaitlisted = booking.status === "WAITLISTED";

        toast(
            isWaitlisted
                ? `Added to waitlist: ${booking.bookingId}`
                : `Booking confirmed: ${booking.bookingId}`,
            isWaitlisted ? "info" : "success"
        );

        await refreshStats();
        await loadBookings();
        await loadGraph();
        await performSearch();
        showConfirmation(booking);
    } catch (error) {
        toast(error.message, "error");
    }
}

function showConfirmation(booking) {
    elements.confirmationContent.innerHTML = `
        <div class="confirmation-card">
            <div class="timeline-header">
                <div>
                    <p class="eyebrow">
                    ${booking.status === "WAITLISTED" ? "Waitlist entry" : "Reservation confirmed"} · ${booking.bookingId}
                    </p>
                    <h4>${booking.source} to ${booking.destination}</h4>
                </div>
                <div class="journey-badges">
                    <span class="journey-badge">${booking.passengerName}</span>
                    <span class="journey-badge">${booking.seatClass || "Economy"}</span>
                    <span class="journey-badge">${booking.status || "CONFIRMED"}</span>
                    <span class="journey-badge">${booking.routeFlightIds.length} leg${booking.routeFlightIds.length > 1 ? "s" : ""}</span>
                </div>
            </div>
            <div class="ticket-grid">
                <div>
                    <span>Total cost</span>
                    <strong>${formatMoney(booking.totalCost)}</strong>
                </div>
                <div>
                    <span>Total distance</span>
                    <strong>${formatDistance(booking.totalDistance)}</strong>
                </div>
                <div>
                    <span>Total duration</span>
                    <strong>${formatDuration(booking.totalDuration)}</strong>
                </div>
            </div>
            <div class="booking-meta" style="margin-top: 1rem;">
                ${booking.routeFlightIds.map((flightId) => `<span>${flightId}</span>`).join("")}
            </div>
        </div>
    `;
    openModal("confirmation-modal");
}

async function loadBookings() {
    const bookings = await api.get("/bookings");
    if (!bookings.length) {
        elements.bookingsList.innerHTML = `<p class="muted-copy">No bookings yet.</p>`;
        return;
    }

    elements.bookingsList.innerHTML = bookings.map((booking) => `
        <article class="booking-card">
            <div class="booking-card-top">
                <div>
                    <div class="booking-id">${booking.bookingId}</div>
                    <div class="booking-route">${booking.source} to ${booking.destination}</div>
                </div>
                <button class="ghost-btn" type="button" data-cancel-booking="${booking.bookingId}">Cancel</button>
            </div>
            <div class="muted-copy">
                ${booking.passengerName} · ${booking.status || "CONFIRMED"}
            </div>
            <div class="booking-meta">
                <span>${booking.seatClass || "Economy"}</span>
                <span>${formatMoney(booking.totalCost)}</span>
                <span>${formatDistance(booking.totalDistance)}</span>
                <span>${formatDuration(booking.totalDuration)}</span>
                <span>${booking.routeFlightIds.join(", ")}</span>
            </div>
        </article>
    `).join("");
}

async function cancelBooking(bookingId) {
    try {
        await api.del(`/bookings/${bookingId}`);
        toast(`Booking ${bookingId} canceled.`, "success");
        await refreshStats();
        await loadBookings();
        await loadGraph();
        if (state.routeComparison) await performSearch();
    } catch (error) {
        toast(error.message, "error");
    }
}

async function addCity() {
    const input = document.getElementById("admin-city-name");
    const name = input.value.trim();
    if (!name) {
        toast("Enter a city name.", "error");
        return;
    }

    try {
        await api.post("/cities", { name });
        input.value = "";
        toast(`City added: ${name}`, "success");
        await refreshCities();
        await loadGraph();
        await refreshStats();
    } catch (error) {
        toast(error.message, "error");
    }
}

async function addFlight() {
    const payload = {
        flightId: document.getElementById("admin-fid").value.trim(),
        source: document.getElementById("admin-f-from").value,
        destination: document.getElementById("admin-f-to").value,
        cost: Number(document.getElementById("admin-f-cost").value),
        distance: Number(document.getElementById("admin-f-dist").value),
        duration: Number(document.getElementById("admin-f-dur").value),
        seats: Number(document.getElementById("admin-f-seats").value)
    };

    if (
        !payload.flightId ||
        !payload.source ||
        !payload.destination ||
        payload.source === payload.destination ||
        [payload.cost, payload.distance, payload.duration, payload.seats].some((value) => Number.isNaN(value) || value <= 0)
    ) {
        toast("Fill every flight field.", "error");
        return;
    }

    try {
        await api.post("/flights", payload);
        ["admin-fid", "admin-f-cost", "admin-f-dist", "admin-f-dur", "admin-f-seats"].forEach((id) => {
            document.getElementById(id).value = "";
        });
        toast(`Flight added: ${payload.flightId}`, "success");
        await loadGraph();
        await refreshStats();
        if (state.routeComparison) await performSearch();
    } catch (error) {
        toast(error.message, "error");
    }
}

async function removeFlight() {
    const input = document.getElementById("admin-rm-fid");
    const flightId = input.value.trim();
    if (!flightId) {
        toast("Enter a flight ID.", "error");
        return;
    }

    try {
        await api.del(`/flights/${flightId}`);
        input.value = "";
        toast(`Flight removed: ${flightId}`, "success");
        await loadGraph();
        await refreshStats();
        if (state.routeComparison) await performSearch();
    } catch (error) {
        toast(error.message, "error");
    }
}

async function runBenchmark() {
    const button = document.getElementById("btn-benchmark");
    button.disabled = true;
    button.textContent = "Running...";
    try {
        const results = await api.post("/benchmark", {});
        elements.benchmarkResult.innerHTML = `
            <table class="bench-table">
                <thead>
                    <tr>
                        <th>Scale</th>
                        <th>Route Search</th>
                        <th>Flight Insert</th>
                        <th>Lookup</th>
                    </tr>
                </thead>
                <tbody>
                    ${results.map((result) => `
                        <tr>
                            <td>${result.scale}</td>
                            <td>${result.routeSearchMicros.toFixed(2)} µs</td>
                            <td>${result.flightInsertMicros.toFixed(2)} µs</td>
                            <td>${result.bookingLookupMicros.toFixed(2)} µs</td>
                        </tr>
                    `).join("")}
                </tbody>
            </table>
        `;
    } catch (error) {
        toast(error.message, "error");
    } finally {
        button.disabled = false;
        button.textContent = "Run Benchmark";
    }
}

function bindStaticEvents() {
    document.getElementById("btn-search").addEventListener("click", performSearch);
    document.getElementById("open-bookings").addEventListener("click", async () => {
        await loadBookings();
        openModal("bookings-modal");
    });
    document.getElementById("open-admin").addEventListener("click", () => openModal("admin-modal"));
    document.getElementById("btn-add-city").addEventListener("click", addCity);
    document.getElementById("btn-add-flight").addEventListener("click", addFlight);
    document.getElementById("btn-rm-flight").addEventListener("click", removeFlight);
    document.getElementById("btn-benchmark").addEventListener("click", runBenchmark);

    document.querySelectorAll(".mode-btn").forEach((button) => {
        button.addEventListener("click", () => setMode(button.dataset.mode));
    });

    document.addEventListener("click", (event) => {
        const closeId = event.target.getAttribute("data-close-modal");
        if (closeId) closeModal(closeId);

        const selectRouteKey = event.target.getAttribute("data-select-route");
        if (selectRouteKey) selectRoute(selectRouteKey);

        const cancelBookingId = event.target.getAttribute("data-cancel-booking");
        if (cancelBookingId) cancelBooking(cancelBookingId);

        if (event.target.id === "btn-book-route") {
            bookSelectedRoute();
        }
    });
}

async function initialize() {
    cacheElements();
    initGlobe();
    bindStaticEvents();
    setMode("CHEAPEST");

    try {
        await refreshCities();
        await loadGraph();
        await refreshStats();
    } catch (error) {
        toast(error.message, "error");
    }
}

document.addEventListener("DOMContentLoaded", initialize);

})();