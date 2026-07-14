package edu.testing.online.Repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import edu.testing.online.Models.MeterType;
import edu.testing.online.Models.Tariff;

@Repository
public interface TariffRepository extends JpaRepository<Tariff, Long> {
    
    List<Tariff> findByMeterType(MeterType meterType);
    
    @Query("SELECT t FROM Tariff t WHERE t.meterType = :meterType " +
           "AND t.validFrom <= :date " +
           "AND (t.validTo IS NULL OR t.validTo >= :date) " +
           "ORDER BY t.validFrom DESC LIMIT 1")
    Optional<Tariff> findActiveTariffByMeterTypeAndDate(
        @Param("meterType") MeterType meterType,
        @Param("date") LocalDate date
    );
    
    List<Tariff> findByValidFromGreaterThanEqual(LocalDate date);
}