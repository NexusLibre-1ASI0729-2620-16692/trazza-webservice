# Trazza GPS Simulator

Static page that sends GPS points to a trip of the Trazza web service, as the carrier's phone (`PHONE`) or as the simulated IoT device of the truck (`IOT`). It uses `POST /api/v1/trips/{tripId}/tracking-points`.

## Use

1. Start the web service (`./mvnw spring-boot:run`, port 8080).
2. Open `tools/gps-simulator/index.html` in the browser.
3. Sign in with a carrier account. The token stays only in memory.
4. Pick a trip that is picked up or in transit, the source and the interval, and press **Iniciar**.
5. Tick **Desviar unos 3 km** to move the points away from the route and get a deviation alert.

The web service must allow the page origin in `CORS_ALLOWED_ORIGINS` (the default `*` allows it).
