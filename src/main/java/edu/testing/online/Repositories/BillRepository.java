package edu.testing.online.Repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import edu.testing.online.Models.Bill;
import edu.testing.online.Models.User;

@Repository
public interface BillRepository extends JpaRepository<Bill, Long> {
    List<Bill> findByUserOrderByDueDateAsc(User user);
    List<Bill> findByProviderId(Long providerId);
    List<Bill> findByUserAndStatus(User user, Bill.BillStatus status);
}