package com.recruitspeakers.app.api;
import java.util.List;
public record SpeakerCardDto(Long id,Long userId,String name,String fullName,String email,String sberId,Boolean isVerified,
    String city,String position,List<String> topics,Boolean regionMoscow,Integer externalTalksCount,
    Double nps,Boolean potential,Boolean promotionCandidate,Double rating,java.time.LocalDateTime createdAt) {}
