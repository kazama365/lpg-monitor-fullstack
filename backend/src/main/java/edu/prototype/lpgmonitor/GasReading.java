package edu.prototype.lpgmonitor;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "gas_readings")
public class GasReading {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String deviceId;

    @Column(nullable = false)
    private int gasPpm;

    private Double temperatureC;
    private Double humidityPct;
    private Instant environmentSampledAtUtc;

    @Column(nullable = false)
    private Instant recordedAtUtc;

    @Column(nullable = false, length = 16)
    private String source;

    protected GasReading() { }

    public GasReading(String deviceId, int gasPpm, Instant recordedAtUtc, String source) {
        this(deviceId, gasPpm, recordedAtUtc, source, null, null, null);
    }

    public GasReading(String deviceId, int gasPpm, Instant recordedAtUtc, String source,
                      Double temperatureC, Double humidityPct, Instant environmentSampledAtUtc) {
        this.deviceId = deviceId;
        this.gasPpm = gasPpm;
        this.recordedAtUtc = recordedAtUtc;
        this.source = source;
        this.temperatureC = temperatureC;
        this.humidityPct = humidityPct;
        this.environmentSampledAtUtc = environmentSampledAtUtc;
    }

    public Long getId() { return id; }
    public String getDeviceId() { return deviceId; }
    public int getGasPpm() { return gasPpm; }
    public Double getTemperatureC() { return temperatureC; }
    public Double getHumidityPct() { return humidityPct; }
    public Instant getEnvironmentSampledAtUtc() { return environmentSampledAtUtc; }
    public Instant getRecordedAtUtc() { return recordedAtUtc; }
    public String getSource() { return source; }
    public boolean isDemo() { return "DEMO".equals(source); }
}
