package com.crio.rentvideo.controller;

import com.crio.rentvideo.dto.RentalResponse;
import com.crio.rentvideo.service.RentalService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.crio.rentvideo.dto.RentalHistoryResponse;
import java.util.List;

@RestController
@RequestMapping("/api/rentals")
public class RentalController {

    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @PostMapping("/rent/{videoId}")
    public ResponseEntity<RentalResponse> rentVideo(
            @PathVariable Long videoId,
            Authentication authentication) {

        RentalResponse response =
                rentalService.rentVideo(videoId, authentication);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/return/{rentalId}")
    public ResponseEntity<RentalResponse> returnVideo(
            @PathVariable Long rentalId,
            Authentication authentication) {

        RentalResponse response =
                rentalService.returnVideo(rentalId, authentication);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<RentalHistoryResponse>> getRentalHistory(
            Authentication authentication) {

        return ResponseEntity.ok(
                rentalService.getRentalHistory(authentication)
        );
    }
}