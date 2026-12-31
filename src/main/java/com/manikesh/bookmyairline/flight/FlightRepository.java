package com.manikesh.bookmyairline.flight;

import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FlightRepository extends JpaRepository<Flight, Long> {

    /** SELECT ... FOR UPDATE: a second booking for this flight waits until the first commits. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from Flight f where f.id = :id")
    Optional<Flight> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            select f from Flight f
            where f.origin = :origin and f.destination = :destination
              and (:maxPrice is null or f.price <= :maxPrice)
            order by f.departureTime
            """)
    List<Flight> search(@Param("origin") String origin,
                        @Param("destination") String destination,
                        @Param("maxPrice") BigDecimal maxPrice);
}
