package com.example.finance.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/portfolio")
public class PortfolioController {

    private static final Map<String, Double> PRICES = Map.of(
        "AAPL", 189.30, "TSLA", 177.50, "BABA", 82.10,
        "600519", 1680.0, "000001", 10.85, "BTC", 62400.0
    );

    // 内存持久化，演示用
    private final Map<String, List<Map<String, Object>>> db = new ConcurrentHashMap<>(Map.of(
        "user001", new ArrayList<>(List.of(
            new HashMap<>(Map.of("symbol", "AAPL",   "shares", 10.0,  "avg_cost", 175.0,   "currency", "USD")),
            new HashMap<>(Map.of("symbol", "600519", "shares", 2.0,   "avg_cost", 1600.0,  "currency", "CNY")),
            new HashMap<>(Map.of("symbol", "BTC",    "shares", 0.5,   "avg_cost", 58000.0, "currency", "USD"))
        ))
    ));

    @GetMapping("/{userId}")
    public Map<String, Object> getPortfolio(@PathVariable String userId) {
        var holdings = db.getOrDefault(userId, List.of());
        var items = new ArrayList<Map<String, Object>>();
        double total = 0;

        for (var h : holdings) {
            String symbol = (String) h.get("symbol");
            double curPrice = PRICES.getOrDefault(symbol, (Double) h.get("avg_cost"));
            double shares   = ((Number) h.get("shares")).doubleValue();
            double avgCost  = ((Number) h.get("avg_cost")).doubleValue();
            double value    = Math.round(curPrice * shares * 100) / 100.0;
            double pnl      = Math.round((curPrice - avgCost) * shares * 100) / 100.0;
            double pnlPct   = Math.round((curPrice - avgCost) / avgCost * 10000) / 100.0;

            var item = new LinkedHashMap<>(h);
            item.put("current_price", curPrice);
            item.put("value", value);
            item.put("pnl", pnl);
            item.put("pnl_pct", pnlPct);
            items.add(item);
            total += value;
        }
        return Map.of("user_id", userId, "holdings", items,
                      "total_value", Math.round(total * 100) / 100.0, "count", items.size());
    }

    @PostMapping("/{userId}/trade")
    public ResponseEntity<?> trade(@PathVariable String userId,
                                   @RequestBody Map<String, Object> body) {
        String symbol = ((String) body.get("symbol")).toUpperCase();
        double shares = ((Number) body.get("shares")).doubleValue();
        double price  = ((Number) body.get("price")).doubleValue();
        String action = (String) body.get("action");

        var holdings = db.computeIfAbsent(userId, k -> new ArrayList<>());
        var pos = holdings.stream()
                          .filter(h -> symbol.equals(h.get("symbol")))
                          .findFirst().orElse(null);

        if ("buy".equals(action)) {
            if (pos != null) {
                double oldShares = ((Number) pos.get("shares")).doubleValue();
                double oldCost   = ((Number) pos.get("avg_cost")).doubleValue();
                double newShares = Math.round((oldShares + shares) * 10000) / 10000.0;
                double newCost   = (oldCost * oldShares + price * shares) / newShares;
                pos.put("shares", newShares);
                pos.put("avg_cost", Math.round(newCost * 10000) / 10000.0);
            } else {
                holdings.add(new HashMap<>(Map.of("symbol", symbol, "shares", shares,
                                                  "avg_cost", price, "currency", "USD")));
            }
            return ResponseEntity.ok(Map.of("result", "bought", "symbol", symbol,
                                            "shares", shares, "price", price));
        }

        if ("sell".equals(action)) {
            if (pos == null) return ResponseEntity.badRequest().body(Map.of("error", "No position"));
            double held = ((Number) pos.get("shares")).doubleValue();
            if (held < shares) return ResponseEntity.badRequest().body(Map.of("error", "Insufficient shares"));
            double remaining = Math.round((held - shares) * 10000) / 10000.0;
            if (remaining == 0) holdings.remove(pos);
            else pos.put("shares", remaining);
            return ResponseEntity.ok(Map.of("result", "sold", "symbol", symbol,
                                            "shares", shares, "price", price));
        }

        return ResponseEntity.badRequest().body(Map.of("error", "action must be buy or sell"));
    }
}
