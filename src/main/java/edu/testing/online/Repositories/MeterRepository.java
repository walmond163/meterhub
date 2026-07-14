package edu.testing.online.Repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import edu.testing.online.Models.Meter;
import edu.testing.online.Models.MeterType;

@Repository
public interface MeterRepository extends JpaRepository<Meter, Long> {
    List<Meter> findByApartmentId(Long apartmentId);
    Optional<Meter> findByApartmentIdAndType(Long apartmentId, MeterType type);
    List<Meter> findByType(MeterType type);
}