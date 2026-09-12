package com.recruitspeakers.app.service;
import com.recruitspeakers.app.api.*;
import com.recruitspeakers.app.domain.*;
import com.recruitspeakers.app.repository.*;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.StreamSupport;
@Service
public class DashboardService {
    private final SpeakerRepository speakers; private final UserRepository users; private final SpeakerTopicRepository topics;
    private final PerformanceRepository performances; private final EvaluationRepository evaluations; private final NpsRatingRepository nps;
    public DashboardService(SpeakerRepository speakers,UserRepository users,SpeakerTopicRepository topics,
                            PerformanceRepository performances,EvaluationRepository evaluations,NpsRatingRepository nps) {
        this.speakers=speakers;this.users=users;this.topics=topics;this.performances=performances;this.evaluations=evaluations;this.nps=nps;
    }
    private <T> List<T> list(Iterable<T> items) {return StreamSupport.stream(items.spliterator(),false).toList();}
    private List<Performance> verified() {return list(performances.findAll()).stream().filter(p->"verified".equals(p.getStatus())).toList();}
    public List<SpeakerCardDto> cards(String city,String topic,Boolean moscow,Double minNps,Boolean potential) {
        var ps=verified();var es=list(evaluations.findAll());var ns=list(nps.findAll());var ts=list(topics.findAll());
        Map<Long,User> us=new HashMap<>();users.findAll().forEach(u->us.put(u.getId(),u));
        List<SpeakerCardDto> result=new ArrayList<>();
        for(Speaker s:speakers.findAll()) {
            User u=us.get(s.getUserId());if(u==null)continue;
            var speakerTopics=ts.stream().filter(t->s.getId().equals(t.getSpeakerId())).map(SpeakerTopic::getTopic).distinct().sorted().toList();
            var selected=ps.stream().filter(x->s.getUserId().equals(x.getSpeakerId())).toList();
            Set<Long> ids=new HashSet<>();selected.forEach(x->ids.add(x.getId()));
            var ee=es.stream().filter(x->ids.contains(x.getPerformanceId())).toList();
            var nn=ns.stream().filter(x->ids.contains(x.getPerformanceId())).toList();
            Double avgE=ee.isEmpty()?null:ee.stream().mapToDouble(this::evaluationAverage).average().orElse(0);
            Double avgN=nn.isEmpty()?null:nn.stream().mapToInt(NpsRating::getScore).average().orElse(0);
            boolean pot=ee.stream().anyMatch(x->Boolean.TRUE.equals(x.getRecommend()));
            boolean isMoscow="Москва".equalsIgnoreCase(s.getCity()==null?"":s.getCity().trim());
            if(city!=null && (s.getCity()==null || !city.trim().equalsIgnoreCase(s.getCity().trim())))continue;
            if(topic!=null && speakerTopics.stream().noneMatch(t->t.equalsIgnoreCase(topic)))continue;
            if(moscow!=null && moscow!=isMoscow)continue;
            if(minNps!=null && (avgN==null || avgN<minNps))continue;
            if(potential!=null && potential!=pot)continue;
            result.add(new SpeakerCardDto(s.getId(),u.getId(),u.getName(),u.getName(),u.getEmail(),s.getSberId(),Boolean.TRUE.equals(s.getIsVerified()),
                s.getCity(),s.getPosition(),speakerTopics,isMoscow,(int)selected.stream().filter(x->"external".equals(x.getVenueType())).count(),
                round(avgN),pot,pot,round(overall(avgE,avgN)),s.getCreatedAt()));
        }
        result.sort(Comparator.comparing(SpeakerCardDto::id));return result;
    }
    public List<DashboardRatingDto> getRating() {return getRating(null,null,null,null);}
    public List<DashboardRatingDto> getRating(String city,String topic,Boolean regionMoscow,Double minRating) {
        var ps=verified();var es=list(evaluations.findAll());var ns=list(nps.findAll());List<DashboardRatingDto> result=new ArrayList<>();
        for(var s:cards(city,topic,regionMoscow,null,null)) {
            Set<Long> ids=new HashSet<>();ps.stream().filter(x->s.userId().equals(x.getSpeakerId())).forEach(x->ids.add(x.getId()));
            var ee=es.stream().filter(x->ids.contains(x.getPerformanceId())).toList();
            var nn=ns.stream().filter(x->ids.contains(x.getPerformanceId())).toList();
            Double e=ee.isEmpty()?null:ee.stream().mapToDouble(this::evaluationAverage).average().orElse(0);
            Double n=nn.isEmpty()?null:nn.stream().mapToInt(NpsRating::getScore).average().orElse(0);
            Double rating=round(overall(e,n));if(minRating!=null && (rating==null || rating<minRating))continue;
            result.add(new DashboardRatingDto(s.id(),s.name(),(long)ids.size(),round(e),round(n),rating));
        }
        result.sort(Comparator.comparing(DashboardRatingDto::overallRating,Comparator.nullsLast(Comparator.reverseOrder())).thenComparing(DashboardRatingDto::speakerId));return result;
    }
    public List<DashboardCandidateDto> getCandidates() {
        Map<Long,DashboardRatingDto> ratings=new HashMap<>();getRating().forEach(x->ratings.put(x.speakerId(),x));
        List<DashboardCandidateDto> result=new ArrayList<>();
        for(var s:cards(null,null,null,null,true)) {var r=ratings.get(s.id());result.add(new DashboardCandidateDto(s.id(),s.name(),s.city(),s.position(),true,true,r.performancesCount(),r.averageEvaluationScore(),r.averageNpsScore(),r.overallRating()));}
        result.sort(Comparator.comparing(DashboardCandidateDto::overallRating,Comparator.nullsLast(Comparator.reverseOrder())).thenComparing(DashboardCandidateDto::speakerId));return result;
    }
    public List<DashboardBlindSpotDto> getBlindSpots() {
        var ps=verified();Map<String,Long> cities=new TreeMap<>(String.CASE_INSENSITIVE_ORDER), topicCounts=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for(var s:cards(null,null,null,null,null)) {
            long count=ps.stream().filter(x->s.userId().equals(x.getSpeakerId())).count();
            if(s.city()!=null && !s.city().isBlank())cities.merge(s.city().trim(),count,Long::sum);
            s.topics().forEach(t->topicCounts.merge(t,count,Long::sum));
        }
        List<DashboardBlindSpotDto> result=new ArrayList<>();
        cities.forEach((k,v)->{if(v<2)result.add(new DashboardBlindSpotDto("city",k,v));});
        topicCounts.forEach((k,v)->{if(v<2)result.add(new DashboardBlindSpotDto("topic",k,v));});
        result.sort(Comparator.comparing(DashboardBlindSpotDto::performancesCount).thenComparing(DashboardBlindSpotDto::type).thenComparing(DashboardBlindSpotDto::value));return result;
    }
    private double evaluationAverage(Evaluation e) {return (e.getScoreStructure()+e.getScoreExpertise()+e.getScoreDelivery()+e.getScoreAudience()+e.getScoreMaterials())/5.0;}
    private Double overall(Double e,Double n) {if(e==null) return n; if(n==null) return e*2; return (e*2+n)/2;}
    private Double round(Double v) {return v==null?null:Math.round(v*100.0)/100.0;}
}
