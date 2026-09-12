package com.recruitspeakers.app.service;
import com.recruitspeakers.app.api.CreatePerformanceRequest;
import com.recruitspeakers.app.domain.*;
import com.recruitspeakers.app.repository.*;
import com.recruitspeakers.app.error.ConflictException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.time.*;
import java.net.URI;
import java.util.stream.StreamSupport;

@Service
public class PerformanceService {
    private final PerformanceRepository repo;
    private final SpeakerRepository speakers;
    private final UserRepository users;
    private final ConferenceRepository conferences;
    private final MatchingService matching;
    public PerformanceService(PerformanceRepository repo, SpeakerRepository speakers, UserRepository users,
                              ConferenceRepository conferences, MatchingService matching) {
        this.repo=repo; this.speakers=speakers; this.users=users; this.conferences=conferences; this.matching=matching;
    }
    @Transactional
    public Performance create(CreatePerformanceRequest r, Long actorId, boolean speakerRole) {
        String source = r.source() == null ? "manual" : r.source();
        if (!Set.of("bot","qr","parser","manual").contains(source)) throw new IllegalArgumentException("Invalid source");
        String title=required(r.title(), "title",255);
        validateUrl(r.sourceUrl());
        validateVenue(r.venueType());
        bounded(r.city(),"city",255); bounded(r.fullName(),"full_name",255); bounded(r.fullNameHint(),"full_name_hint",255);
        if ("parser".equals(source) && Boolean.TRUE.equals(r.reportedBySelf())) throw new IllegalArgumentException("Parser cannot self-report");
        if (speakerRole && ("parser".equals(source) || !Boolean.TRUE.equals(r.reportedBySelf())))
            throw new IllegalArgumentException("SPEAKER can only create a self-report");
        Performance x=new Performance();
        x.setTitle(title); x.setSource(source); x.setSourceUrl(r.sourceUrl());
        x.setFullName(r.fullName()); x.setFullNameHint(r.fullNameHint());
        x.setCity(r.city()); x.setVenueType(r.venueType()); x.setEventDate(r.eventDate());
        if (r.conferenceId()!=null) {
            Conference c=conferences.findById(r.conferenceId()).orElseThrow(()->new NoSuchElementException("Conference not found"));
            x.setConferenceId(c.getId());
            if(x.getCity()==null) x.setCity(c.getLocation());
            if(x.getVenueType()==null) x.setVenueType(c.getVenueType());
            if(x.getEventDate()==null) x.setEventDate(c.getStartDate());
        }
        if(r.speakerId()!=null) {
            Speaker s=speakers.findById(r.speakerId()).orElseThrow(()->new NoSuchElementException("Speaker not found"));
            if(speakerRole && !s.getUserId().equals(actorId)) throw new IllegalArgumentException("Cannot report for another speaker");
            if("parser".equals(source)) throw new IllegalArgumentException("Parser must not attach speaker_id");
            x.setSpeakerId(s.getUserId()); // Legacy DB stores users.id. API always uses speakers.id.
            if(x.getFullName()==null) x.setFullName(users.findById(s.getUserId()).orElseThrow().getName());
        }
        if(speakerRole) {
            if(speakers.findByUserId(actorId).isEmpty()) throw new ConflictException("Speaker profile is missing");
            x.setSpeakerId(actorId); x.setFullName(users.findById(actorId).orElseThrow().getName());
        }
        if("parser".equals(source)) required(x.getFullNameHint(),"full_name_hint",255);
        else required(x.getFullName(),"full_name",255);
        if("bot".equals(source)) {
            required(x.getCity(),"city",255); required(x.getVenueType(),"venue_type",50);
            if(x.getEventDate()==null) throw new IllegalArgumentException("event_date is required for bot");
        }
        x.setStatus("parser".equals(source) ? "parsed_unverified" : Boolean.TRUE.equals(r.reportedBySelf()) ? "self_reported" : "pending_verification");
        x.setCreatedAt(LocalDateTime.now()); x.setQrToken(UUID.randomUUID().toString());
        x=repo.save(x);
        if("parser".equals(source)) matching.match(new com.recruitspeakers.app.api.MatchRequest(x.getId(),x.getFullNameHint()));
        return x;
    }
    public Performance getById(Long id) { return repo.findById(id).orElseThrow(()->new NoSuchElementException("Performance not found: "+id)); }
    public Performance lock(Long id) { return repo.findByIdForUpdate(id).orElseThrow(()->new NoSuchElementException("Performance not found: "+id)); }
    public List<Performance> getAll() { return StreamSupport.stream(repo.findAll().spliterator(),false).toList(); }
    public Performance byToken(String token) {
        Performance x=repo.findByQrToken(token).orElseThrow(()->new NoSuchElementException("QR token not found"));
        if(!"verified".equals(x.getStatus())) throw new NoSuchElementException("QR is available only for verified performances");
        return x;
    }
    @Transactional
    public Performance update(Long id, Map<String,Object> fields) {
        Performance x=lock(id);
        if(!PerformanceStatusTransition.isPending(x.getStatus())) throw new ConflictException("Only pending performances may be edited");
        for(var e:fields.entrySet()) {
            Object value=e.getValue();
            if(value!=null && !(value instanceof String)) throw new IllegalArgumentException(e.getKey()+" must be text or null");
            String v=(String)value;
            switch(e.getKey()) {
                case "city" -> { bounded(v,"city",255); x.setCity(v); }
                case "title" -> x.setTitle(required(v,"title",255));
                case "event_date" -> {
                    try { x.setEventDate(v==null?null:LocalDate.parse(v)); }
                    catch(java.time.format.DateTimeParseException ex) { throw new IllegalArgumentException("event_date must be YYYY-MM-DD"); }
                }
                case "venue_type" -> { validateVenue(v); x.setVenueType(v); }
                case "source_url" -> { validateUrl(v); x.setSourceUrl(v); }
                default -> throw new IllegalArgumentException("Field cannot be edited: "+e.getKey());
            }
        }
        return repo.save(x);
    }
    public Map<String,Object> dto(Performance x) {
        Map<String,Object> m=new LinkedHashMap<>();
        Long profileId=x.getSpeakerId()==null?null:speakers.findByUserId(x.getSpeakerId()).stream().findFirst().map(Speaker::getId).orElse(null);
        m.put("id",x.getId());m.put("speaker_id",profileId);m.put("conference_id",x.getConferenceId());
        m.put("full_name",x.getFullName());m.put("full_name_hint",x.getFullNameHint());m.put("title",x.getTitle());
        m.put("event_date",x.getEventDate());m.put("city",x.getCity());m.put("venue_type",x.getVenueType());
        m.put("source",x.getSource());m.put("source_url",x.getSourceUrl());m.put("status",x.getStatus());
        m.put("qr_token",x.getQrToken());m.put("created_at",x.getCreatedAt());return m;
    }
    public static String required(String value,String field,int max) {
        if(value==null || value.isBlank()) throw new IllegalArgumentException(field+" is required");
        bounded(value,field,max);return value.trim();
    }
    public static void bounded(String value,String field,int max) { if(value!=null && value.length()>max) throw new IllegalArgumentException(field+" is too long"); }
    public static void validateVenue(String value) { if(value!=null && !Set.of("internal","external").contains(value)) throw new IllegalArgumentException("venue_type must be internal or external"); }
    public static void validateUrl(String value) {
        if(value==null) return;
        bounded(value,"source_url",1000);
        try { URI u=URI.create(value); if(!Set.of("http","https").contains(u.getScheme()) || u.getHost()==null) throw new IllegalArgumentException(); }
        catch(RuntimeException ex) { throw new IllegalArgumentException("URL must be an absolute http/https address"); }
    }
}
