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
public class Rehearsals extends Event {
    
    @Column (name = "service_type")
    @Enumerated (EnumType.STRING)
    private SectionEnum serviceType;

    public Rehearsals() {
        super();
    }

    public Rehearsals(String title, Instant startsAt, Instant meetingTime, String location, Double latitude,
            Double longitude, Boolean outdoor, String notes, User createdBy, SectionEnum serviceType) {
        super(title, startsAt, meetingTime, location, latitude, longitude, outdoor, notes, createdBy);
        this.serviceType = serviceType;
    }

    public Rehearsals(SectionEnum serviceType) {
        this.serviceType = serviceType;
    }

    public SectionEnum getServiceType() {
        return serviceType;
    }

    public void setServiceType(SectionEnum serviceType) {
        this.serviceType = serviceType;
    }

    @Override
    public String toString() {
        return "Rehearsals [" + super.toString() + ", serviceType=" + serviceType + "]";
    }
}
