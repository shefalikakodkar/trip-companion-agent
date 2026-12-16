package com.example.travelcompanion.domain.briefing;
import org.junit.jupiter.api.Test;import java.time.LocalDate;import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
class BriefingTest {
 @Test void placeholderCanBeMarkedReadyAndContentCanBeReplaced(){var b=Briefing.createPlaceholder(UUID.randomUUID(),LocalDate.of(2027,5,10),"Draft");b.replaceContent("Complete briefing");b.markReady();assertEquals("READY",b.status());assertEquals("Complete briefing",b.content());}
 @Test void cannotMarkEmptyBriefingReady(){var b=Briefing.createPlaceholder(UUID.randomUUID(),LocalDate.of(2027,5,10),"Draft");assertThrows(IllegalArgumentException.class,()->b.replaceContent(" "));}
}
