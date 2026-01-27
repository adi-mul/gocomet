package com.backend.gocomet.repository;

import com.backend.gocomet.entity.Ride;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RideRepository extends JpaRepository<Ride, String> {

    List<Ride> findByRiderIdAndStatusNot(String riderId, String status);

    List<Ride> findByDriverIdAndStatus(String driverId, String status);
}
