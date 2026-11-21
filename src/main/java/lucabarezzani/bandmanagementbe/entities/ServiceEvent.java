package lucabarezzani.bandmanagementbe.entities;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lucabarezzani.bandmanagementbe.utils.enums.ServiceStatusEnum;
import lucabarezzani.bandmanagementbe.utils.enums.ServiceTypeEnum;
import lucabarezzani.bandmanagementbe.utils.enums.UniformEnum;

@Entity
@Table (name = "services")
@PrimaryKeyJoinColumn(name = "event_id")
public class ServiceEvent extends Event {
    
    @Column (nullable = false, name = "service_type")
    @Enumerated (EnumType.STRING)
    private ServiceTypeEnum serviceType;

    @Column(nullable = false)
    private int quorum;

    @Column(nullable = false, name = "response_deadline")
    private Instant responseDeadline;

    @Column (nullable = false)
    @Enumerated (EnumType.STRING)
    private ServiceStatusEnum status;

    @Column (nullable = false)
    @Enumerated (EnumType.STRING)
    private UniformEnum uniform;

    public ServiceEvent(){
        super();
    }

    public ServiceEvent(ServiceTypeEnum serviceType, int quorum, Instant responseDeadline, ServiceStatusEnum status,
            UniformEnum uniform) {
        this.serviceType = serviceType;
        this.quorum = quorum;
        this.responseDeadline = responseDeadline;
        this.status = status;
        this.uniform = uniform;
    }

    public ServiceEvent(String title, Instant startsAt, Instant meetingTime, String location, Double latitude,
            Double longitude, Boolean outdoor, String notes, User createdBy, ServiceTypeEnum serviceType, int quorum,
            Instant responseDeadline, ServiceStatusEnum status, UniformEnum uniform) {
        super(title, startsAt, meetingTime, location, latitude, longitude, outdoor, notes, createdBy);
        this.serviceType = serviceType;
        this.quorum = quorum;
        this.responseDeadline = responseDeadline;
        this.status = status;
        this.uniform = uniform;
    }

    public ServiceTypeEnum getServiceType() {
        return serviceType;
    }

    public void setServiceType(ServiceTypeEnum serviceType) {
        this.serviceType = serviceType;
    }

    public int getQuorum() {
        return quorum;
    }

    public void setQuorum(int quorum) {
        this.quorum = quorum;
    }

    public Instant getResponseDeadline() {
        return responseDeadline;
    }

    public void setResponseDeadline(Instant responseDeadline) {
        this.responseDeadline = responseDeadline;
    }

    public ServiceStatusEnum getStatus() {
        return status;
    }

    public void setStatus(ServiceStatusEnum status) {
        this.status = status;
    }

    public UniformEnum getUniform() {
        return uniform;
    }

    public void setUniform(UniformEnum uniform) {
        this.uniform = uniform;
    }

    @Override
    public String toString() {
        return "Service [" + super.toString() + ", serviceType=" + serviceType + ", quorum=" + quorum + ", responseDeadline=" + responseDeadline
                + ", status=" + status + ", uniform=" + uniform + "]";
    }

}
