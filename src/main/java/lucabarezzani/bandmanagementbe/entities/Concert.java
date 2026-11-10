package lucabarezzani.bandmanagementbe.entities;

import java.time.Instant;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lucabarezzani.bandmanagementbe.utils.enums.UniformEnum;
import lucabarezzani.bandmanagementbe.utils.enums.SiaeStatusEnum;

@Entity 
@Table (name = "concerts")
@PrimaryKeyJoinColumn(name = "concert_id")
public class Concert extends Event {

    @Column(name = "siae_status", nullable = false)
    @Enumerated (EnumType.STRING)
    private SiaeStatusEnum siaeStatus;

    @Column(nullable = false)
    @Enumerated (EnumType.STRING)
    private List<UniformEnum> uniform;

    @OneToMany (mappedBy = "concert")
    @OrderBy ("position")
    private List<ConcertPiece> pieces;

    public Concert(){
        super();
    }

    public Concert(String title, Instant startsAt, Instant meetingTime, String location, Double latitude,
            Double longitude, Boolean outdoor, String notes, User createdBy, SiaeStatusEnum siaeStatus,
            List<UniformEnum> uniform) {
        super(title, startsAt, meetingTime, location, latitude, longitude, outdoor, notes, createdBy);
        this.siaeStatus = siaeStatus;
        this.uniform = uniform;
    }

    public Concert(SiaeStatusEnum siaeStatus, List<UniformEnum> uniform) {
        this.siaeStatus = siaeStatus;
        this.uniform = uniform;
    }

    public SiaeStatusEnum getSiaeStatus() {
        return siaeStatus;
    }

    public void setSiaeStatus(SiaeStatusEnum siaeStatus) {
        this.siaeStatus = siaeStatus;
    }

    public List<UniformEnum> getUniform() {
        return uniform;
    }

    public void setUniform(List<UniformEnum> uniform) {
        this.uniform = uniform;
    }

    @Override
    public String toString() {
        return "Concert [" + super.toString() + ", siaeStatus=" + siaeStatus + ", uniform=" + uniform + "]";
    }

}
