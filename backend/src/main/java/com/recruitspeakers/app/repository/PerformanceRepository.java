package com.recruitspeakers.app.repository;
import com.recruitspeakers.app.domain.Performance;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
public interface PerformanceRepository extends CrudRepository<Performance, Long> {
    Optional<Performance> findByQrToken(String qrToken);
    @Query("SELECT * FROM performances WHERE id = :id FOR UPDATE")
    Optional<Performance> findByIdForUpdate(@Param("id") Long id);
}
