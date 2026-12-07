
JAIME ANTONIO MENDINGUARIN
Precious Jewel Caspe Raguindin
Dharlene Bawenta Bugarin

# LPG Watch full-stack prototype

This version keeps the dashboard in C# and moves reading storage to a Java API:

- **Frontend:** .NET 10 Blazor WebAssembly. The C# UI runs in the browser.
- **Backend:** Java 17 with Spring Boot 4.1.1 REST endpoints.
- **Database:** file-backed H2 database. Saved readings remain after the Java service restarts.

The dashboard uses sample readings until the sensor pod posts actual readings to the API. The alert test changes only the display; it does not operate the detector or buzzer.

## Run locally

Install the .NET 10 SDK, JDK 17 or newer, and Maven 3.6.3 or newer.

1. In a terminal, go to `backend` and start the Java service:

   ```powershell
   cd backend
   mvn spring-boot:run
   ```

2. In a second terminal, go to `frontend` and start the C# dashboard with the HTTP profile:

   ```powershell
   cd frontend
   dotnet run --launch-profile http
   ```

3. Open `http://localhost:5146` in a browser.

The backend seeds 24 sample readings when the database is empty. H2 stores its file under `backend/data/lpgwatch`. The development database console is at `http://localhost:8080/h2-console`; use JDBC URL `jdbc:h2:file:./data/lpgwatch;DB_CLOSE_ON_EXIT=FALSE`, user `sa`, and a blank password. Keep the console local; it is for development only.

## Put the site online

The root `Dockerfile` builds the C# frontend and Java API together. Spring Boot serves both from one web service, so the deployed site uses one URL and does not need cross-origin setup.

1. Create a GitHub repository and upload the contents of this `lpg-monitor-fullstack` folder. Make sure `Dockerfile`, `backend`, and `frontend` are at the repository root.
2. Create a Render account, choose **New → Web Service**, connect the repository, and select **Docker**. Deploy it. Render provides an HTTPS `onrender.com` address you can use to try the site before buying a domain.
3. To keep sensor readings across restarts and deployments, attach a Render persistent disk mounted at `/app/data`. Render persistent disks require a paid web service; without one, the H2 file may be lost when the service restarts or redeploys.
4. Set a long random value for the `LPG_INGEST_KEY` environment variable in Render before the ESP32 uploads readings. The production profile disables the H2 console and requires this key in the `X-Device-Key` header for `POST /api/readings`.
5. For a custom address, register a domain through a registrar such as [Cloudflare Registrar](https://www.cloudflare.com/products/registrar/). Domain registration is separate from hosting. Add the domain under the Render service's **Settings → Custom Domains**, then follow the DNS records Render shows. Render provisions HTTPS for a custom domain.

Check the registrar's current registration and renewal prices for the exact domain ending you want. For a classroom demonstration, try the free Render address first and add a paid domain later if you still want one.

## API for the ESP32 sensor pod

- `GET /api/dashboard` — current value, device labels, and chart history.
- `GET /api/readings?limit=24` — stored readings.
- `POST /api/readings` — add a sensor reading.
- `GET /api/health` — service and database status.

Example request body for `POST /api/readings`:

```json
{
  "deviceId": "sensor-pod",
  "gasPpm": 128,
  "recordedAtUtc": "2026-10-04T08:30:00Z"
}
```

`recordedAtUtc` may be omitted; the Java API then uses its current time. For ESP32 integration over Wi-Fi, the sensor must send the request to the computer's reachable LAN address, such as `http://<computer-ip>:8080/api/readings`. `localhost` only works for software running on the same computer. In the online production profile, include the `X-Device-Key` header with the `LPG_INGEST_KEY` value configured in the host.

## Notes

- The example alert point is a placeholder. Set and calibrate thresholds for the actual sensor and firmware before relying on readings.
- The dashboard and API are a school-project prototype, not a certified LPG safety system.
- `../lpg-monitor-dashboard.html` is the earlier visual-only mockup. This folder contains the C# and Java implementation source.
