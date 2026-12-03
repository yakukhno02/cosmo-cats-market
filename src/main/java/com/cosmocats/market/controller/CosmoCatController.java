package com.cosmocats.market.controller;

import com.cosmocats.market.service.CosmoCatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cosmo-cats")
@RequiredArgsConstructor
public class CosmoCatController {

    private final CosmoCatService cosmoCatService;

    @GetMapping
    public ResponseEntity<List<String>> getCosmoCats() {
        return ResponseEntity.ok(cosmoCatService.getCosmoCats());
    }
}
