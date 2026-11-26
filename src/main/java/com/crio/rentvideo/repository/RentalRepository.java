package com.crio.rentvideo.repository;

import com.crio.rentvideo.entity.AppUser;
import com.crio.rentvideo.entity.Rental;
import com.crio.rentvideo.entity.Video;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RentalRepository extends JpaRepository<Rental, Long> {

    long countByUserAndReturnedAtIsNull(AppUser user);

    Optional<Rental> findByUserAndVideoAndReturnedAtIsNull(
            AppUser user,
            Video video
    );

    List<Rental> findByUserOrderByRentedAtDesc(AppUser user);

    List<Rental> findAllByOrderByRentedAtDesc();
}