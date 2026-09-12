package com.recruitspeakers.app.service;
import com.recruitspeakers.app.api.VerifyPerformanceRequest;
import com.recruitspeakers.app.domain.*;
import com.recruitspeakers.app.repository.*;
import com.recruitspeakers.app.error.ConflictException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.StreamSupport;
@Service
public class VerificationService {
    private final MatchCandidateRepository candidates;
    private final PerformanceRepository repo;
    private final UserRepository users;
    private final SpeakerRepository speakers;
    private final PerformanceService performances;
    public VerificationService(MatchCandidateRepository candidates, PerformanceRepository repo, UserRepository users,
                               SpeakerRepository speakers, PerformanceService performances) {
        this.candidates=candidates;this.repo=repo;this.users=users;this.speakers=speakers;this.performances=performances;
    }
    public List<Map<String,Object>> getVerificationQueue() {
        return performances.getAll().stream().filter(x->PerformanceStatusTransition.isPending(x.getStatus()))
            .sorted(Comparator.comparing(Performance::getId)).map(x->{
                Map<String,Object> m=performances.dto(x);
                if(x.getFullName()==null) m.put("full_name",x.getFullNameHint());
                var pending=candidates.findByPerformanceIdOrderByScoreDesc(x.getId()).stream().filter(c->"pending".equals(c.getStatus())).toList();
                m.put("match_score",pending.isEmpty()?null:pending.get(0).getScore()/100.0);
                m.put("candidates",pending.stream().map(this::candidateDto).toList());return m;
            }).toList();
    }
    public Map<String,Object> candidateDto(MatchCandidate c) {
        Map<String,Object> m=new LinkedHashMap<>();
        Long id=speakers.findByUserId(c.getSpeakerId()).stream().findFirst().map(Speaker::getId).orElse(null);
        m.put("id",c.getId());m.put("performance_id",c.getPerformanceId());m.put("speaker_id",id);
        m.put("full_name",users.findById(c.getSpeakerId()).map(User::getName).orElse(null));
        m.put("score",c.getScore()/100.0);m.put("status",c.getStatus());return m;
    }
    @Transactional
    public Performance verify(Long id,VerifyPerformanceRequest r,Long reviewerId) {
        if(reviewerId==null || !users.existsById(reviewerId)) throw new NoSuchElementException("Reviewer not found");
        Performance x=performances.lock(id); // Serializes matching, editing and competing decisions.
        String action=r.resolvedAction();
        String target="confirm".equals(action)?"verified":"rejected";
        PerformanceStatusTransition.require(x.getStatus(),target);
        var all=candidates.findByPerformanceIdOrderByScoreDesc(id);
        Long chosenCandidate=null;
        if("confirm".equals(action)) {
            if(r.matchCandidateId()!=null && r.speakerId()!=null) throw new IllegalArgumentException("Choose either match_candidate_id or speaker_id");
            Long userId=null;
            if(r.matchCandidateId()!=null) {
                MatchCandidate c=all.stream().filter(v->v.getId().equals(r.matchCandidateId())).findFirst()
                    .orElseThrow(()->new IllegalArgumentException("Candidate does not belong to this performance"));
                if(!"pending".equals(c.getStatus())) throw new ConflictException("Candidate already reviewed");
                userId=c.getSpeakerId();chosenCandidate=c.getId();
            } else if(r.speakerId()!=null) {
                userId=speakers.findById(r.speakerId()).orElseThrow(()->new NoSuchElementException("Speaker not found")).getUserId();
            } else if(x.getSpeakerId()!=null) {
                userId=x.getSpeakerId();
            } else {
                // Never pick the first fuzzy candidate. Exact unique name may be confirmed by a reviewer.
                String name=x.getFullName()!=null?x.getFullName():x.getFullNameHint();
                var exact=users.findByRole("SPEAKER").stream().filter(u->normalize(u.getName()).equals(normalize(name)))
                    .filter(u->!speakers.findByUserId(u.getId()).isEmpty()).toList();
                if(exact.size()!=1) throw new ConflictException("Select speaker_id or match_candidate_id: identity is missing or ambiguous");
                userId=exact.get(0).getId();
            }
            if(speakers.findByUserId(userId).isEmpty()) throw new ConflictException("Speaker profile is missing");
            User user=users.findById(userId).orElseThrow(()->new NoSuchElementException("Speaker user not found"));
            if(!"SPEAKER".equalsIgnoreCase(user.getRole())) throw new ConflictException("Selected user is not a speaker");
            x.setSpeakerId(userId);x.setFullName(user.getName());
            if(chosenCandidate==null) {
                Long selectedUserId=userId;
                chosenCandidate=all.stream().filter(c->"pending".equals(c.getStatus()) && c.getSpeakerId().equals(selectedUserId)).map(MatchCandidate::getId).findFirst().orElse(null);
            }
        } else if(r.matchCandidateId()!=null || r.speakerId()!=null) {
            throw new IllegalArgumentException("Reject rejects the whole performance; omit candidate and speaker IDs");
        }
        x.setStatus(target);repo.save(x);
        for(MatchCandidate c:all) if("pending".equals(c.getStatus())) {
            c.setStatus(c.getId().equals(chosenCandidate)?"confirmed":"rejected");c.setReviewedBy(reviewerId);c.setReviewedAt(LocalDateTime.now());candidates.save(c);
        }
        return x;
    }
    private String normalize(String x) { return x==null?"":x.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+"," "); }
}
