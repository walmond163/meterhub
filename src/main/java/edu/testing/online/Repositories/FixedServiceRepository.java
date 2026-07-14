package edu.testing.online.Repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import edu.testing.online.Models.FixedService;

@Repository
public interface FixedServiceRepository extends JpaRepository<FixedService, Long> {
    
    List<FixedService> findByApartmentId(Long apartmentId);
    
    @Query("SELECT f FROM FixedService f WHERE f.apartment.id = :apartmentId " +
           "AND f.serviceType = :serviceType " +
           "AND f.validFrom <= :date " +
           "AND (f.validTo IS NULL OR f.validTo >= :date) " +
           "ORDER BY f.validFrom DESC")
    Optional<FixedService> findActiveService(@Param("apartmentId") Long apartmentId,
                                             @Param("serviceType") FixedService.FixedServiceType serviceType,
                                             @Param("date") LocalDate date);
}