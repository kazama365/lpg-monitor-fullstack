package edu.prototype.lpgmonitor;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GasReadingRepository extends JpaRepository<GasReading, Long> {
    Optional<GasReading> findTopByOrderByRecordedAtUtcDesc();
    List<GasReading> findTop1000ByOrderByRecordedAtUtcDesc();
}
