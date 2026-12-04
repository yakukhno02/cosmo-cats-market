package com.cosmocats.market.service;

import com.cosmocats.market.featuretoggle.FeatureToggles;
import com.cosmocats.market.featuretoggle.annotation.FeatureToggle;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CosmoCatService {

    @FeatureToggle(FeatureToggles.COSMO_CATS)
    public List<String> getCosmoCats() {
        return List.of("Astro Whiskers", "Nebula Purr", "Quantum Mitten");
    }
}
