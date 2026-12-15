package com.example.travelcompanion.briefing;

import com.example.travelcompanion.trip.Trip;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "briefings")
public class Briefing {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;
    @Column(nullable = false)
    private LocalDate briefingDate;
    @Column(nullable = false, length = 12000)
    private String content;
    @Column(nullable = false)
    private String status = "PLACEHOLDER";
    @Column(nullable = false)
    private Instant generatedAt = Instant.now();

    protected Briefing() {}
    public Briefing(Trip trip, LocalDate date, String content, String status) {
        this.trip = trip; this.briefingDate = date; this.content = content; this.status = status;
    }
    public UUID getId() { return id; }
    public LocalDate getBriefingDate() { return briefingDate; }
    public String getContent() { return content; }
    public String getStatus() { return status; }
    public Instant getGeneratedAt() { return generatedAt; }
}
