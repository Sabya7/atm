package com.sabya.atm.presentation.rest;

import com.sabya.atm.application.command.AuthenticateCardCommand;
import com.sabya.atm.application.command.EndSessionCommand;
import com.sabya.atm.application.command.VerifyPINCommand;
import com.sabya.atm.application.commandhandler.AuthenticateCardCommandHandler;
import com.sabya.atm.application.commandhandler.EndSessionCommandHandler;
import com.sabya.atm.application.commandhandler.VerifyPINCommandHandler;
import com.sabya.atm.domain.authentication.Card;
import com.sabya.atm.domain.authentication.CardRepository;
import com.sabya.atm.domain.authentication.Session;
import com.sabya.atm.presentation.dto.AuthenticateCardRequest;
import com.sabya.atm.presentation.dto.AuthenticateCardResponse;
import com.sabya.atm.presentation.dto.EndSessionRequest;
import com.sabya.atm.presentation.dto.VerifyPINRequest;
import com.sabya.atm.presentation.dto.VerifyPINResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/atm")
@RequiredArgsConstructor
@Slf4j
public class AuthenticationController {
    
    private final AuthenticateCardCommandHandler authenticateCardCommandHandler;
    private final VerifyPINCommandHandler verifyPINCommandHandler;
    private final EndSessionCommandHandler endSessionCommandHandler;
    private final CardRepository cardRepository;
    
    
    @PostMapping("/card/insert")
    public ResponseEntity<AuthenticateCardResponse> authenticateCard(
        @Valid @RequestBody AuthenticateCardRequest request) {
        
        log.info("Card authentication request for card: {}", maskCardNumber(request.getCardNumber()));
        
        try {
            AuthenticateCardCommand command = new AuthenticateCardCommand(request.getCardNumber());
            Card card = authenticateCardCommandHandler.handle(command);
            

            cardRepository.save(card);
            
            AuthenticateCardResponse response = AuthenticateCardResponse.builder()
                .cardNumber(maskCardNumber(card.getCardNumber()))
                .accountNumber(card.getAccountNumber().getMasked())
                .isValid(true)
                .message("Card authenticated successfully")
                .build();
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Card authentication failed: {}", e.getMessage());
            
            AuthenticateCardResponse response = AuthenticateCardResponse.builder()
                .cardNumber(maskCardNumber(request.getCardNumber()))
                .isValid(false)
                .message(e.getMessage())
                .build();
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    
    @PostMapping("/pin/verify")
    public ResponseEntity<VerifyPINResponse> verifyPIN(
        @Valid @RequestBody VerifyPINRequest request) {
        
        log.info("PIN verification request for card: {}", maskCardNumber(request.getCardNumber()));
        
        try {
            VerifyPINCommand command = new VerifyPINCommand(request.getCardNumber(), request.getPin());
            Session session = verifyPINCommandHandler.handle(command);
            
            VerifyPINResponse response = VerifyPINResponse.builder()
                .sessionId(session.getSessionId())
                .verified(true)
                .message("PIN verified successfully. Session started.")
                .remainingAttempts(3)
                .build();
            
            return ResponseEntity.ok(response);
            
        } catch (com.sabya.atm.domain.common.exceptions.InvalidPINException e) {
            log.warn("PIN verification failed: {}", e.getMessage());
            
            VerifyPINResponse response = VerifyPINResponse.builder()
                .verified(false)
                .message(e.getMessage())
                .remainingAttempts(e.getRemainingAttempts())
                .build();
            
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            
        } catch (com.sabya.atm.domain.common.exceptions.CardRetainedException e) {
            log.error("Card retained: {}", e.getMessage());
            
            VerifyPINResponse response = VerifyPINResponse.builder()
                .verified(false)
                .message(e.getMessage())
                .remainingAttempts(0)
                .build();
            
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            
        } catch (Exception e) {
            log.error("PIN verification error: {}", e.getMessage());
            
            VerifyPINResponse response = VerifyPINResponse.builder()
                .verified(false)
                .message("PIN verification failed: " + e.getMessage())
                .remainingAttempts(0)
                .build();
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    
    @PostMapping("/session/end")
    public ResponseEntity<Map<String, Object>> endSession(
        @Valid @RequestBody EndSessionRequest request) {
        
        log.info("End session request for session: {}", request.getSessionId());
        
        try {
            EndSessionCommand command = new EndSessionCommand(request.getSessionId());
            endSessionCommandHandler.handle(command);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Session ended successfully. Please retrieve your card.");
            response.put("sessionId", request.getSessionId());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("End session error: {}", e.getMessage());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to end session: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
    
    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() <= 4) {
            return "****";
        }
        return "****" + cardNumber.substring(cardNumber.length() - 4);
    }
}

