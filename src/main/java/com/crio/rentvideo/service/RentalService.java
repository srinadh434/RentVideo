package com.crio.rentvideo.service;

import com.crio.rentvideo.entity.AppUser;
import com.crio.rentvideo.entity.Rental;
import com.crio.rentvideo.entity.Video;
import com.crio.rentvideo.exception.ResourceNotFoundException;
import com.crio.rentvideo.repository.RentalRepository;
import com.crio.rentvideo.repository.UserRepository;
import com.crio.rentvideo.repository.VideoRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.crio.rentvideo.dto.RentalResponse;
import com.crio.rentvideo.dto.RentalHistoryResponse;
import java.util.List;

import java.time.LocalDateTime;

@Service
public class RentalService {

    private static final int MAX_ACTIVE_RENTALS = 2;

    private final RentalRepository rentalRepository;
    private final UserRepository userRepository;
    private final VideoRepository videoRepository;

    public RentalService(
            RentalRepository rentalRepository,
            UserRepository userRepository,
            VideoRepository videoRepository) {
        this.rentalRepository = rentalRepository;
        this.userRepository = userRepository;
        this.videoRepository = videoRepository;
    }

    @Transactional
    public RentalResponse rentVideo(Long videoId, Authentication authentication) {

        AppUser user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        Video video = videoRepository.findById(videoId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Video not found"));

        if (rentalRepository.countByUserAndReturnedAtIsNull(user)
                >= MAX_ACTIVE_RENTALS) {
            throw new IllegalArgumentException(
                    "Maximum of 2 active rentals allowed");
        }

        if (!video.isAvailable()) {
            throw new IllegalArgumentException("Video is not available");
        }

        Rental rental = new Rental();
        rental.setUser(user);
        rental.setVideo(video);
        rental.setRentedAt(LocalDateTime.now());

        video.setAvailable(false);
        videoRepository.save(video);

        Rental savedRental = rentalRepository.save(rental);

        return new RentalResponse(
                savedRental.getId(),
                video.getId(),
                video.getTitle(),
                savedRental.getRentedAt(),
                savedRental.getReturnedAt()
        );    }

    @Transactional(readOnly = true)
    public List<RentalHistoryResponse> getRentalHistory(
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        List<Rental> rentals;

        if (isAdmin) {
            rentals = rentalRepository.findAllByOrderByRentedAtDesc();
        } else {
            AppUser user = userRepository.findByEmail(authentication.getName())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("User not found"));

            rentals = rentalRepository.findByUserOrderByRentedAtDesc(user);
        }

        return rentals.stream()
                .map(rental -> new RentalHistoryResponse(
                        rental.getId(),
                        rental.getUser().getEmail(),
                        rental.getVideo().getId(),
                        rental.getVideo().getTitle(),
                        rental.getRentedAt(),
                        rental.getReturnedAt(),
                        rental.getReturnedAt() == null ? "ACTIVE" : "RETURNED"
                ))
                .toList();
    }

    @Transactional
    public RentalResponse returnVideo(Long rentalId, Authentication authentication) {

        AppUser user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Rental not found"));

        if (!rental.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException(
                    "You cannot return another user's rental");
        }

        if (rental.getReturnedAt() != null) {
            throw new IllegalArgumentException(
                    "Video has already been returned");
        }

        rental.setReturnedAt(LocalDateTime.now());

        Video video = rental.getVideo();
        video.setAvailable(true);

        videoRepository.save(video);

        Rental savedRental = rentalRepository.save(rental);

        return new RentalResponse(
                savedRental.getId(),
                video.getId(),
                video.getTitle(),
                savedRental.getRentedAt(),
                savedRental.getReturnedAt()
        );    }
}


//eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiJjdXN0b21lcjFAZXhhbXBsZS5jb20iLCJpYXQiOjE3OTU3MjYzNTMsImV4cCI6MTc5NTcyOTk1M30.aXbiJofI2kdKpaCkIkgEG-p1ewBQXY7IDdDyHXvdblZLNLiBuLAp8JDf48sshIve


//eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiJhZG1pbkByZW50dmlkZW8uY29tIiwiaWF0IjoxNzk1NzI2NDc4LCJleHAiOjE3OTU3MzAwNzh9.51hV9vryf7-NmYcyCFUQa0QzIhNzT01pOjsy72bUeeNfF-WuGLDS5-yBRFilgLbh