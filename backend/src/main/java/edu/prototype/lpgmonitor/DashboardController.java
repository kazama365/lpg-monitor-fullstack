package edu.prototype.lpgmonitor;

import java.time.Instant;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class DashboardController {
    private static final int ALERT_THRESHOLD_PPM = 1000;
    private final GasReadingRepository readings;
    private final String ingestKey;
    private final boolean production;

    public DashboardController(
            GasReadingRepository readings,
            @Value("${app.ingest-key:}") String ingestKey,
            Environment environment) {
        this.readings = readings;
        this.ingestKey = ingestKey;
        this.production = List.of(environment.getActiveProfiles()).contains("prod");
    }

    @GetMapping("/dashboard")
    public DashboardResponse dashboard() {
        var latest = readings.findTopByOrderByRecordedAtUtcDesc();
        var history = new ArrayList<>(readings.findTop1000ByOrderByRecordedAtUtcDesc());
        Collections.reverse(history);

        boolean demo = latest.map(GasReading::isDemo).orElse(true);
        int currentPpm = latest.map(GasReading::getGasPpm).orElse(128);
        String sensorStatus = demo ? "Demo online" : "Reading received";
        var historyPoints = history.stream()
                .map(item -> new ReadingPoint(item.getGasPpm(), item.getRecordedAtUtc()))
                .toList();

        return new DashboardResponse(
                demo,
                ALERT_THRESHOLD_PPM,
                currentPpm,
                sensorStatus,
                "Demo status",
                latest.map(GasReading::getRecordedAtUtc).orElse(null),
                historyPoints);
    }

    @GetMapping("/readings")
    public List<ReadingResponse> readings(@RequestParam(defaultValue = "24") int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 1000));
        return readings.findTop1000ByOrderByRecordedAtUtcDesc().stream()
                .limit(safeLimit)
                .map(item -> new ReadingResponse(item.getId(), item.getDeviceId(), item.getGasPpm(), item.getRecordedAtUtc(), item.getSource()))
                .toList();
    }

    @PostMapping("/readings")
    public ResponseEntity<ReadingResponse> addReading(
            @RequestBody ReadingRequest request,
            @RequestHeader(value = "X-Device-Key", required = false) String suppliedKey) {
        if (production && (ingestKey.isBlank() || suppliedKey == null ||
                !MessageDigest.isEqual(ingestKey.getBytes(StandardCharsets.UTF_8), suppliedKey.getBytes(StandardCharsets.UTF_8)))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Valid X-Device-Key header required for sensor uploads");
        }
        if (request.gasPpm() == null || request.gasPpm() < 0 || request.gasPpm() > 100_000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "gasPpm must be between 0 and 100000");
        }
        String deviceId = request.deviceId() == null || request.deviceId().isBlank()
                ? "sensor-pod"
                : request.deviceId().trim();
        Instant recordedAt = request.recordedAtUtc() == null ? Instant.now() : request.recordedAtUtc();
        GasReading saved = readings.save(new GasReading(deviceId, request.gasPpm(), recordedAt, "DEVICE"));
        return ResponseEntity.status(HttpStatus.CREATED).body(
                new ReadingResponse(saved.getId(), saved.getDeviceId(), saved.getGasPpm(), saved.getRecordedAtUtc(), saved.getSource()));
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "database", "H2");
    }

    public record DashboardResponse(
            boolean demoData,
            int alertThresholdPpm,
            int currentReadingPpm,
            String sensorPodStatus,
            String displayHubStatus,
            Instant lastUpdatedUtc,
            List<ReadingPoint> history) { }

    public record ReadingPoint(int gasPpm, Instant recordedAtUtc) { }

    public record ReadingRequest(String deviceId, Integer gasPpm, Instant recordedAtUtc) { }

    public record ReadingResponse(Long id, String deviceId, int gasPpm, Instant recordedAtUtc, String source) { }
}
