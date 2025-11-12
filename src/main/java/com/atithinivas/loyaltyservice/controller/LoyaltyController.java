package com.atithinivas.loyaltyservice.controller;

import com.atithinivas.loyaltyservice.dto.*;
import com.atithinivas.loyaltyservice.exception.ResourceNotFoundException;
import com.atithinivas.loyaltyservice.service.LoyaltyService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/loyalty")
public class LoyaltyController {

    private final LoyaltyService svc;
    public LoyaltyController(LoyaltyService svc) { this.svc = svc; }

    // GET /api/v1/loyalty/{userId}
    @GetMapping("/{userId}")
    public ResponseEntity<AccountResponseDto> getAccount(@PathVariable int userId, @RequestHeader("X-Role") String role,
    		@RequestHeader("X-User-Id") int id) {
    	if("USER".equals(role)) {
    		return ResponseEntity.ok(svc.getAccount(userId));    		
    	}
    	throw new ResourceNotFoundException("Unauthorised User", HttpStatus.UNAUTHORIZED);
    }

    // GET /api/v1/loyalty/{userId}/balance
    @GetMapping("/{userId}/balance")
    public ResponseEntity<BalanceResponseDto> getBalance(@PathVariable int userId, @RequestHeader("X-Role") String role,
    		@RequestHeader("X-User-Id") int id) {
        if("USER".equals(role)) {
        	return ResponseEntity.ok(svc.getBalance(userId));        	
        }
        throw new ResourceNotFoundException("Unauthorized User ", HttpStatus.UNAUTHORIZED);
    }
    

    // GET /api/v1/loyalty/{userId}/txns
    @GetMapping("/{userId}/txns")
    public ResponseEntity<List<TxnResponseDto>> getHistory(@PathVariable int userId, @RequestHeader("X-Role") String role,
    		@RequestHeader("X-User-Id") int id) {
    	if("USER".equals(role)) {
    		return ResponseEntity.ok(svc.getHistory(userId));    		
    	}
    	throw new ResourceNotFoundException("Unauthorized User", HttpStatus.UNAUTHORIZED);
    }

    // POST /api/v1/loyalty/redeem
    @PostMapping("/redeem")
    public ResponseEntity<RedeemResponseDto> redeem(@RequestBody RedeemRequestDto req, @RequestHeader("X-Role") String role,
    		@RequestHeader("X-User-Id") int id) {
    	if("USER".equals(role)) {
    		return ResponseEntity.ok(svc.redeem(req));    		
    	}
    	throw new ResourceNotFoundException("Unauthorized User", HttpStatus.UNAUTHORIZED);
    }

    // POST /api/v1/loyalty/earn
    @PostMapping("/earn")
    public ResponseEntity<EarnResponseDto> earn(@RequestBody EarnRequestDto req, @RequestHeader("X-Role") String role,
    		@RequestHeader("X-User-Id") int id) {
    	if("USER".equals(role)) {
    		return ResponseEntity.ok(svc.earn(req));
    		
    	}
    	throw new ResourceNotFoundException("Unauthorized User", HttpStatus.UNAUTHORIZED);
    }

    // GET /api/v1/loyalty/config
    @GetMapping("/config")
    public ResponseEntity<ConfigDto> getConfig() {
        return ResponseEntity.ok(svc.getConfig());
    }

    // PATCH /api/v1/loyalty/config
    @PatchMapping("/config")
    public ResponseEntity<ConfigDto> updateConfig(@RequestBody ConfigDto config,@RequestHeader("X-Role") String role,
    		@RequestHeader("X-User-Id") int id) {
    	if("USER".equals(role)) {
    		return ResponseEntity.ok(svc.updateConfig(config));    		
    	}
    	throw new ResourceNotFoundException("Unauthorized User", HttpStatus.UNAUTHORIZED);
    }
}