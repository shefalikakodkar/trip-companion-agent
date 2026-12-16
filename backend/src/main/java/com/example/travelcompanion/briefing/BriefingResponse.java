package com.example.travelcompanion.briefing;
import com.example.travelcompanion.domain.briefing.Briefing;
import java.time.Instant;import java.time.LocalDate;import java.util.UUID;
public record BriefingResponse(UUID id,LocalDate briefingDate,String content,String status,Instant generatedAt){public static BriefingResponse from(Briefing b){return new BriefingResponse(b.id(),b.briefingDate(),b.content(),b.status(),b.generatedAt());}}
