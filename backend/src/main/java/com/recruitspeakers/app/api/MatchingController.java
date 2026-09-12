package com.recruitspeakers.app.api;
import com.recruitspeakers.app.service.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController
@RequestMapping("/api/matching")
public class MatchingController {
    private final MatchingService matching; private final VerificationService verification;
    public MatchingController(MatchingService matching,VerificationService verification) {this.matching=matching;this.verification=verification;}
    @PostMapping public List<Map<String,Object>> match(@RequestBody MatchRequest r) {return matching.match(r).stream().map(verification::candidateDto).toList();}
    @GetMapping("/performance/{id}") public List<Map<String,Object>> candidates(@PathVariable Long id) {return matching.getCandidates(id).stream().map(verification::candidateDto).toList();}
    @GetMapping("/candidates/{id}") public Map<String,Object> get(@PathVariable Long id) {return verification.candidateDto(matching.getById(id));}
}
