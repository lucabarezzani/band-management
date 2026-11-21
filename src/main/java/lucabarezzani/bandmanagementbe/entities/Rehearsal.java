package lucabarezzani.bandmanagementbe.entities;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lucabarezzani.bandmanagementbe.utils.enums.SectionEnum;

@Entity 
@Table(name = "rehearsals")
@PrimaryKeyJoinColumn (name = "rehearsals_id")
public class Rehearsal extends Event {
    
    @Column (name = "section")
    @Enumerated (EnumType.STRING)
    private SectionEnum section;

    public Rehearsal() {
        super();
    }

    public Rehearsal(String title, Instant startsAt, Instant meetingTime, String location, Double latitude,
            Double longitude, Boolean outdoor, String notes, User createdBy, SectionEnum section) {
        super(title, startsAt, meetingTime, location, latitude, longitude, outdoor, notes, createdBy);
        this.section = section;
    }

    public Rehearsal(SectionEnum section) {
        this.section = section;
    }

    public SectionEnum getSection() {
        return section;
    }

    public void setSection(SectionEnum section) {
        this.section = section;
    }

    @Override
    public String toString() {
        return "Rehearsal [" + super.toString() + ", section=" + section + "]";
    }
}
