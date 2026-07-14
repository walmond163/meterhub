package edu.testing.online.Repositories;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import edu.testing.online.Models.Payment;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    List<Payment> findByFixedServiceIdOrderByPaymentDateDesc(Long fixedServiceId);
    
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p " +
           "WHERE p.fixedService.id = :serviceId " +
           "AND p.paymentDate BETWEEN :start AND :end")
    BigDecimal sumByServiceAndDateRange(@Param("serviceId") Long serviceId,
                                        @Param("start") LocalDate start,
                                        @Param("end") LocalDate end);
    
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p " +
           "WHERE p.fixedService.apartment.id = :apartmentId " +
           "AND p.paymentDate BETWEEN :start AND :end")
    BigDecimal sumByApartmentAndDateRange(@Param("apartmentId") Long apartmentId,
                                          @Param("start") LocalDate start,
                                          @Param("end") LocalDate end);
    
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p " +
           "WHERE p.fixedService.apartment.id = :apartmentId")
    BigDecimal sumAllByApartment(@Param("apartmentId") Long apartmentId);
    
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p " +
           "WHERE p.fixedService.id = :serviceId")
    BigDecimal sumAllByService(@Param("serviceId") Long serviceId);
}