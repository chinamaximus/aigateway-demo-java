package com.example.finance.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/market")
public class MarketController {

    private static final Map<String, Map<String, Object>> PRICES = Map.of(
        "AAPL",   Map.of("name", "Apple Inc.",   "price", 189.30, "currency", "USD"),
        "TSLA",   Map.of("name", "Tesla Inc.",    "price", 177.50, "currency", "USD"),
        "BABA",   Map.of("name", "Alibaba Group", "price",  82.10, "currency", "USD"),
        "600519", Map.of("name", "贵州茅台",       "price", 1680.0, "currency", "CNY"),
        "000001", Map.of("name", "平安银行",        "price",  10.85, "currency", "CNY"),
        "BTC",    Map.of("name", "Bitcoin",        "price", 62400.0,"currency", "USD")
    );

    private static final Map<String, Double> RATES =
        Map.of("USD", 1.0, "CNY", 7.24, "EUR", 0.92, "JPY", 154.5, "HKD", 7.82);

    @GetMapping("/quote/{symbol}")
    public ResponseEntity<?> quote(@PathVariable String symbol) {
        var base = PRICES.get(symbol.toUpperCase());
        if (base == null) return ResponseEntity.notFound().build();

        double basePrice = ((Number) base.get("price")).doubleValue();
        double fluctuation = (Math.random() * 0.04) - 0.02;
        double price = Math.round(basePrice * (1 + fluctuation) * 100.0) / 100.0;
        double change = Math.round((price - basePrice) * 100.0) / 100.0;

        return ResponseEntity.ok(Map.of(
            "symbol",     symbol.toUpperCase(),
            "name",       base.get("name"),
            "price",      price,
            "change",     change,
            "change_pct", Math.round(fluctuation * 10000.0) / 100.0,
            "currency",   base.get("currency"),
            "timestamp",  Instant.now().getEpochSecond()
        ));
    }

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        return Map.of(
            "indices", List.of(
                Map.of("name", "上证指数", "value", 3142.5,  "change_pct",  0.35),
                Map.of("name", "深证成指", "value", 9876.3,  "change_pct",  0.48),
                Map.of("name", "纳斯达克", "value", 17845.1, "change_pct", -0.12),
                Map.of("name", "标普500",  "value", 5278.2,  "change_pct",  0.07)
            ),
            "timestamp", Instant.now().getEpochSecond()
        );
    }

    @PostMapping("/currency/convert")
    public ResponseEntity<?> convert(@RequestBody Map<String, Object> body) {
        String from = ((String) body.get("from_currency")).toUpperCase();
        String to   = ((String) body.get("to_currency")).toUpperCase();
        double amount = ((Number) body.get("amount")).doubleValue();

        if (!RATES.containsKey(from) || !RATES.containsKey(to))
            return ResponseEntity.badRequest().body(Map.of("error", "Unsupported currency"));

        double usd = amount / RATES.get(from);
        double result = Math.round(usd * RATES.get(to) * 10000.0) / 10000.0;
        double rate   = Math.round(RATES.get(to) / RATES.get(from) * 1000000.0) / 1000000.0;

        return ResponseEntity.ok(Map.of(
            "from", from, "to", to, "amount", amount, "result", result, "rate", rate
        ));
    }
}
