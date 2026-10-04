package edu.prototype.lpgmonitor;

import java.time.Duration;
import java.time.Instant;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DemoDataSeeder {
    @Bean
    CommandLineRunner seedDemoReadings(GasReadingRepository readings) {
        return args -> {
            if (readings.count() > 0) return;

            int[] samplePpm = {
                116, 122, 118, 132, 126, 138, 131, 124,
                142, 135, 129, 151, 146, 139, 158, 149,
                144, 162, 154, 147, 169, 153, 142, 128
            };
            Instant now = Instant.now();
            for (int index = 0; index < samplePpm.length; index++) {
                Instant recordedAt = now.minus(Duration.ofHours(samplePpm.length - index - 1L));
                readings.save(new GasReading("sensor-pod", samplePpm[index], recordedAt, "DEMO"));
            }
        };
    }
}
