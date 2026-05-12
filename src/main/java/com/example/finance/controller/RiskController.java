package com.example.finance.controller;

import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/risk")
public class RiskController {

    private static final Map<String, Double> VOLATILITY = Map.of(
        "AAPL", 0.22, "TSLA", 0.55, "BABA", 0.40,
        "600519", 0.25, "000001", 0.28, "BTC", 0.75
    );

    private static final Map<Double, Double> Z_SCORES = Map.of(
        0.90, 1.282, 0.95, 1.645, 0.99, 2.326
    );

    private static final Map<String, String> SECTOR = Map.of(
        "AAPL", "科技", "TSLA", "新能源汽车", "BABA", "电商/科技",
        "600519", "消费/白酒", "000001", "金融/银行", "BTC", "加密货币"
    );

    @PostMapping("/var")
    public Map<String, Object> calculateVar(@RequestBody Map<String, Object> body) {
        String symbol       = ((String) body.get("symbol")).toUpperCase();
        double positionValue= ((Number) body.get("position_value")).doubleValue();
        double confidence   = body.containsKey("confidence")
                              ? ((Number) body.get("confidence")).doubleValue() : 0.95;
        int holdingDays     = body.containsKey("holding_days")
                              ? ((Number) body.get("holding_days")).intValue() : 1;

        double vol   = VOLATILITY.getOrDefault(symbol, 0.30);
        double z     = Z_SCORES.getOrDefault(confidence, 1.645);
        double daily = vol / Math.sqrt(252);
        double var   = Math.round(positionValue * z * daily * Math.sqrt(holdingDays) * 100) / 100.0;

        return Map.of(
            "symbol",            symbol,
            "position_value",    positionValue,
            "confidence",        confidence,
            "holding_days",      holdingDays,
            "var",               var,
            "var_pct",           Math.round(var / positionValue * 10000) / 100.0,
            "annual_volatility", vol
        );
    }

    @PostMapping("/exposure")
    public Map<String, Object> exposure(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        var holdings = (List<Map<String, Object>>) body.get("holdings");

        double total = holdings.stream()
                               .mapToDouble(h -> ((Number) h.getOrDefault("value", 0)).doubleValue())
                               .sum();

        var sectorMap = new LinkedHashMap<String, Double>();
        for (var h : holdings) {
            String sym    = ((String) h.getOrDefault("symbol", "")).toUpperCase();
            String sector = SECTOR.getOrDefault(sym, "其他");
            double value  = ((Number) h.getOrDefault("value", 0)).doubleValue();
            sectorMap.merge(sector, value, Double::sum);
        }

        double finalTotal = total;
        var distribution = sectorMap.entrySet().stream()
            .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
            .map(e -> Map.of(
                "sector",     e.getKey(),
                "value",      Math.round(e.getValue() * 100) / 100.0,
                "weight_pct", finalTotal > 0
                              ? Math.round(e.getValue() / finalTotal * 10000) / 100.0 : 0.0
            ))
            .toList();

        return Map.of("total_value", Math.round(total * 100) / 100.0,
                      "distribution", distribution);
    }
}
