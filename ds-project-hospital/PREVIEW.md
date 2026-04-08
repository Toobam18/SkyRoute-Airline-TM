# SkyRoute — Preview guide (beginner-friendly)

There is **no “preview” without the server running** first. The website talks to Java on your computer at `http://localhost:8080`. After the server starts once, you can refresh the page anytime while that window stays open.

---

## Before you start (one-time checks)

1. **Java 17+** must be installed.
   - Open a terminal in Cursor: **Terminal → New Terminal** (or `` Ctrl+` ``).
   - Type: `java -version`
   - You should see something like `openjdk version "17"` or higher.
   - If it fails: install [Temurin JDK 17](https://adoptium.net/) and restart Cursor.

2. **Internet** on first run — Maven downloads libraries (Spring Boot, etc.). Allow a few minutes the first time.

---

## Easiest way: double-click (Windows)

1. In File Explorer, open your project folder:  
   `ds-project-hospital`
2. Open the **`scripts`** folder.
3. **Double-click** `run-preview.bat`
4. A black window opens. **Leave it open.**
5. Wait until you see a line like: **`Started Application in ...`**
6. Open your browser and go to: **http://localhost:8080**
7. To stop: click the terminal window and press **Ctrl+C**, or close the window.

---

## From inside Cursor (recommended for you)

### Step A — Start the server

1. Open this project in Cursor (**File → Open Folder** → choose `ds-project-hospital`).
2. Open the terminal: **Terminal → New Terminal** (or `` Ctrl+` ``).
3. Make sure the terminal’s folder is the project root (you should see `ds-project-hospital` in the path).
4. Run exactly:

   ```text
   .\mvnw.cmd spring-boot:run
   ```

5. **First run:** wait until downloads finish. When you see **`Started Application`** in the log, the server is ready.

### Step B — Open the preview

Pick **one** of these:

- **Browser:** In Chrome/Edge, type in the address bar: **http://localhost:8080**
- **Cursor Simple Browser:** Press **Ctrl+Shift+P** → type **Simple Browser: Show** → Enter → type **http://localhost:8080** → Enter

### Step C — Run again later

- If the server is **already running** in a terminal, you **do not** need to start it again. Just open **http://localhost:8080** again.
- If you closed the terminal or stopped the server, run **Step A** again.

### Optional: use a Cursor task

1. Press **Ctrl+Shift+P**
2. Type **Tasks: Run Task**
3. Choose **SkyRoute: Start server (open http://localhost:8080)**
4. When the log shows **Started Application**, run task **SkyRoute: Open preview in browser** (or open the URL manually).

---

## If something goes wrong

| Symptom | What to try |
|--------|--------------|
| `java` not found | Install JDK 17, restart Cursor, run `java -version` again |
| Port `8080` already in use | Close another app using 8080, or change `server.port` in `src/main/resources/application.properties` |
| Page won’t load | Confirm the terminal still shows the server running and you used **http://localhost:8080** (not `https`) |
| Very slow first time | Normal — Maven is downloading dependencies |
| **“Invalid response” / HTTP 400** in Cursor’s built-in browser; terminal shows **Request header is too large** | Restart the server after pulling the latest `application.properties` (we raise header limits). Or use **Chrome/Edge** at `http://localhost:8080` instead of Simple Browser — Cursor sometimes sends huge cookie headers. |

### If you still see “header too large”

1. Stop the server (**Ctrl+C** in the terminal).
2. Start again: `.\mvnw.cmd spring-boot:run`
3. Open the site in **Chrome or Edge** (not the editor’s Simple Browser tab).

---

## Quick test checklist (copy and tick)

Use this after the server shows **Started Application**, with **http://localhost:8080** open.

1. **Page loads** — You see the SkyRoute title, sidebar, and a map/network of cities (not a blank page or error).
2. **Numbers** — Top bar shows **8 cities**, **18 flights**, **0 bookings** (before you book anything).
3. **Route search** — Pick two different cities (e.g. Riyadh → Jeddah), choose **Cheapest**, click **Search Route**. You see a path, costs, and the graph highlights a route.
4. **Book** — Enter a name, click **Book This Route**. Top bar **bookings** goes to **1** (or more if you book again).
5. **Bookings tab** — Open **Bookings**; your booking appears and **Cancel** works (bookings count goes down).
6. **Admin** — **Admin** tab: try **Add City** with a new name; **Flights** count may change if you add a flight (optional).
7. **Benchmark** — **Benchmark** tab: **Run Benchmark** shows a small table with timings (no crash).

If all 7 pass, your preview and core app are working end-to-end.
