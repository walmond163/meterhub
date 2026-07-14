package edu.testing.online.Repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import edu.testing.online.Models.User;
import edu.testing.online.Models.UtilityProvider;

@Repository
public interface UtilityProviderRepository extends JpaRepository<UtilityProvider, Long> {
    List<UtilityProvider> findByUser(User user);
    List<UtilityProvider> findByApartmentId(Long apartmentId);
}