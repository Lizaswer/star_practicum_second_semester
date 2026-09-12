package com.recruitspeakers.app.api;
import com.recruitspeakers.app.domain.Performance;
import com.recruitspeakers.app.service.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import java.util.*;
@RestController
@RequestMapping({"/api/performances","/performances"})
public class PerformanceController {
    private final PerformanceService service;
    private final VerificationService verification;
    public PerformanceController(PerformanceService service,VerificationService verification) {this.service=service;this.verification=verification;}
    @PostMapping
    public Map<String,Object> create(@RequestBody CreatePerformanceRequest r,@AuthenticationPrincipal Jwt jwt) {
        return service.dto(service.create(r,Long.valueOf(jwt.getSubject()),"SPEAKER".equalsIgnoreCase(jwt.getClaimAsString("role"))));
    }
    @GetMapping public List<Map<String,Object>> list() {return service.getAll().stream().map(service::dto).toList();}
    @GetMapping("/{id}") public Map<String,Object> get(@PathVariable Long id) {return service.dto(service.getById(id));}
    @PatchMapping("/{id}") public Map<String,Object> update(@PathVariable Long id,@RequestBody Map<String,Object> fields) {return service.dto(service.update(id,fields));}
    @PatchMapping("/{id}/status") public Map<String,Object> status(@PathVariable Long id,@RequestBody ChangePerformanceStatusRequest r,@AuthenticationPrincipal Jwt jwt) {
        String action=switch(r.status()==null?"":r.status()) {case "verified"->"confirm";case "rejected"->"reject";default->throw new IllegalArgumentException("Use creation fields for initial status; only verified/rejected are allowed here");};
        return service.dto(verification.verify(id,new VerifyPerformanceRequest(action,null,null,null),Long.valueOf(jwt.getSubject())));
    }
    @GetMapping("/by-token/{token}") public Map<String,Object> byToken(@PathVariable String token) {
        Performance x=service.byToken(token);Map<String,Object> m=new LinkedHashMap<>();m.put("id",x.getId());m.put("speaker_full_name",x.getFullName());m.put("title",x.getTitle());m.put("event_date",x.getEventDate());return m;
    }
}
