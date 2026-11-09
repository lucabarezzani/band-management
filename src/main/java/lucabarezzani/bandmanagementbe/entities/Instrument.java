package lucabarezzani.bandmanagementbe.entities;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lucabarezzani.bandmanagementbe.utils.enums.SectionEnum;

@Entity
@Table(name = "instruments") 
public class Instrument {
    @Id
    @GeneratedValue
    @Column(name = "instrument_id")
    private UUID id;

    @Column(nullable = false, unique = true, length =30)
    private String name;

    @Column (nullable = false)
    @Enumerated (EnumType.STRING)
    private SectionEnum section;

    
    public Instrument() {}

    public Instrument(String name, SectionEnum section) {
        this.name = name;
        this.section = section;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public SectionEnum getSection() {
        return section;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setSection(SectionEnum section) {
        this.section = section;
    }

    @Override
    public String toString() {
        return "Instrument [id=" + id + ", name=" + name + ", section=" + section + "]";
    }
}
