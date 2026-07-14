package edu.testing.online.Repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import edu.testing.online.Models.Reading;

@Repository
public interface ReadingRepository extends JpaRepository<Reading, Long> {
    
    List<Reading> findByMeterIdOrderByReadingDateDesc(Long meterId);
    
    Optional<Reading> findFirstByMeterIdOrderByReadingDateDescIdDesc(Long meterId);
    
    List<Reading> findByMeterIdAndReadingDateBetween(Long meterId, LocalDate start, LocalDate end);
    
    @Query("SELECT r FROM Reading r WHERE r.meter.id = :meterId " +
           "AND (r.readingDate < :date OR (r.readingDate = :date AND r.id < :currentId)) " +
           "ORDER BY r.readingDate DESC, r.id DESC")
    List<Reading> findPreviousReadings(@Param("meterId") Long meterId, 
                                       @Param("date") LocalDate date,
                                       @Param("currentId") Long currentId);
    
    @Query("SELECT r FROM Reading r WHERE r.meter.id = :meterId " +
           "AND (r.readingDate > :date OR (r.readingDate = :date AND r.id > :currentId)) " +
           "ORDER BY r.readingDate ASC, r.id ASC")
    List<Reading> findReadingsAfterDate(@Param("meterId") Long meterId, 
                                        @Param("date") LocalDate date,
                                        @Param("currentId") Long currentId);
}