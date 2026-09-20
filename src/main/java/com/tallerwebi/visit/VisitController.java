package com.tallerwebi.visit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/visits")
public class VisitController {

    private final VisitService visitService;

    @Autowired
    public VisitController(VisitService visitService) {
        this.visitService = visitService;
    }

    @PostMapping
    public ResponseEntity<Visit> recordVisit(@AuthenticationPrincipal Jwt jwt, @RequestBody Visit visit) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        Visit recorded = visitService.recordVisit(visit, email);
        return ResponseEntity.ok(recorded);
    }

    @GetMapping
    public ResponseEntity<List<Visit>> getVisits(@AuthenticationPrincipal Jwt jwt) {
        String email = jwt != null ? jwt.getClaimAsString("email") : null;
        List<Visit> list = visitService.getCustomerVisits(email);
        return ResponseEntity.ok(list);
    }
}
