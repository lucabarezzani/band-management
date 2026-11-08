package lucabarezzani.bandmanagementbe.entities;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lucabarezzani.bandmanagementbe.utils.SectionEnum;

@Entity
@Table(name = "instruments") 
public class Instrument {
    @Id
    @GeneratedValue 
    private UUID id;

    @Column(nullable = false, unique = true, length =30)
    private String name;

    @Column (nullable = false)
    @Enumerated (EnumType.STRING)
    private SectionEnum section;
}
