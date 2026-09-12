package com.recruitspeakers.app.api;
import com.recruitspeakers.app.service.*;
import com.recruitspeakers.app.repository.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@RestController
@RequestMapping({"/speakers","/api/speakers"})
public class SpeakerController {
    private final SpeakerService service; private final DashboardService dashboard; private final SpeakerRepository repo;
    public SpeakerController(SpeakerService service,DashboardService dashboard,SpeakerRepository repo) {this.service=service;this.dashboard=dashboard;this.repo=repo;}
    @GetMapping public List<SpeakerCardDto> list(@RequestParam(required=false) String city,@RequestParam(required=false) String topic,
        @RequestParam(required=false) Boolean regionMoscow,@RequestParam(required=false) Double minNps,
        @RequestParam(required=false) Boolean potential,@RequestParam(required=false) Boolean promotionCandidate) {
        if(potential!=null && promotionCandidate!=null && !potential.equals(promotionCandidate))throw new IllegalArgumentException("Conflicting filters");
        return dashboard.cards(city,topic,regionMoscow,minNps,potential==null?promotionCandidate:potential);
    }
    @GetMapping("/{id}") public SpeakerCardDto get(@PathVariable Long id) {return dashboard.cards(null,null,null,null,null).stream().filter(s->s.id().equals(id)).findFirst().orElseThrow(()->new NoSuchElementException("Speaker not found"));}
    @PostMapping public SpeakerCardDto create(@RequestBody CreateSpeakerRequest r) {
        var s=service.createSpeaker(r.userId(),r.city(),r.position(),0,null,null,false);return get(s.getId());
    }
    @PatchMapping("/{id}") @Transactional public SpeakerCardDto update(@PathVariable Long id,@RequestBody Map<String,Object> fields) {
        var s=service.getById(id);
        for(var e:fields.entrySet()) {
            if("isVerified".equals(e.getKey())) {if(!(e.getValue() instanceof Boolean))throw new IllegalArgumentException("isVerified must be boolean");s.setIsVerified((Boolean)e.getValue());continue;}
            if(e.getValue()!=null && !(e.getValue() instanceof String))throw new IllegalArgumentException("Expected text");
            String v=(String)e.getValue();PerformanceService.bounded(v,e.getKey(),255);
            switch(e.getKey()) {case "city"->s.setCity(v);case "position"->s.setPosition(v);case "sberId"->s.setSberId(v==null || v.isBlank()?null:v.trim());default->throw new IllegalArgumentException("Field cannot be edited: "+e.getKey());}
        }
        repo.save(s);return get(id);
    }
    @DeleteMapping("/{id}") public void delete(@PathVariable Long id) {service.delete(id);}
}
