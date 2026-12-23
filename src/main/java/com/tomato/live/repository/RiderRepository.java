package com.tomato.live.repository;

import com.tomato.live.domain.Rider;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface RiderRepository extends JpaRepository<Rider, UUID> {
    List<Rider> findByStatus(Rider.Status status);
}
