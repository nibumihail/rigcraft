package com.rigcraft.dto;

import java.math.BigDecimal;

public record BuildMetrics(
        BigDecimal totalCost,
        BigDecimal profit,
        BigDecimal marginPercent,
        int totalTdpWatts,
        int recommendedPsuWatts
) {
}