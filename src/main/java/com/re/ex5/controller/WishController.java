package com.re.ex5.controller;

import com.re.ex5.dto.CreateItemRequest;
import com.re.ex5.exception.ApiError;
import com.re.ex5.model.Item;
import com.re.ex5.model.WishHistory;
import com.re.ex5.service.WishService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wishes")
public class WishController {

    private final WishService wishService;

    public WishController(WishService wishService) {
        this.wishService = wishService;
    }

    @PostMapping("/items")
    public ResponseEntity<?> createItem(@RequestBody CreateItemRequest req) {
        Item created = wishService.createItem(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/items/{id}/status")
    public ResponseEntity<?> toggleItem(@PathVariable("id") Long id) {
        Item updated = wishService.toggleItem(id);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/lucky")
    public ResponseEntity<?> getLucky() {
        Map<String, Object> res = wishService.getLucky();
        return ResponseEntity.ok(res);
    }

    @GetMapping("/history")
    public ResponseEntity<List<WishHistory>> getHistory() {
        return ResponseEntity.ok(wishService.getHistory());
    }
}

