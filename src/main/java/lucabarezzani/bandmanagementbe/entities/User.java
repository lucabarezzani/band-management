package lucabarezzani.bandmanagementbe.entities;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lucabarezzani.bandmanagementbe.utils.enums.ApplicationRoleEnum;

@Entity 
@Table (name = "users")
public class User implements UserDetails {

    @Id
    @GeneratedValue 
    @Column (name = "user_id")
    private UUID id;

    @Column (nullable = false, length = 30, unique = true) // divido username da email perché la mail può essere condivisa (utenti vecchi che non hanno una mail)
    private String username;

    @Column (nullable = false, length = 100)
    private String email;

    @Column (nullable = false, length = 100)
    private String password;

    @Column (nullable = false, name = "first_name", length = 50) // 50 per gestire doppi nomi
    private String firstName;

    @Column (nullable = false, name = "last_name", length = 50) // 50 per gestire doppi cognomi
    private String lastName;

    @Column (nullable = true, length = 15) // prefisso internazionale + numero
    private String phone;

    @Column (nullable = true, name = "avatar_url") // nullable perché prevedo di poterla caricare successivamente
    private String avatarUrl;

    @Column (nullable = true, name = "avatar_public_id") // nullable perché prevedo di poterla caricare successivamente
    private String avatarPublicId;

    @Column (nullable = false, name = "registered_at")
    @CreationTimestamp 
    private Instant registeredAt;

    @Column(name = "updated_at")
    @UpdateTimestamp 
    private Instant updatedAt;

    @Column(nullable = false)
    @Enumerated (EnumType.STRING)
    private ApplicationRoleEnum role;

    @Column (nullable = false)
    private Boolean active;

    @ManyToOne (fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn (nullable = true, name = "instrument_id") // nullable perché un utente potrebbe non suonare (vedi il maestro o l'admin)
    private Instrument instrument;

    @Column (name = "section_order")
    private Integer sectionOrder;


    public User() {}

    public User(String email, String password, String firstName, String lastName, String phone,
            String avatarUrl, String avatarPublicId, ApplicationRoleEnum role, Boolean active,
            Instrument instrument, int sectionOrder) {
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.avatarUrl = avatarUrl;
        this.avatarPublicId = avatarPublicId;
        this.role = role;
        this.active = active;
        this.instrument = instrument;
        this.sectionOrder = sectionOrder;
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public String getAvatarPublicId() {
        return avatarPublicId;
    }

    public void setAvatarPublicId(String avatarPublicId) {
        this.avatarPublicId = avatarPublicId;
    }

    public Instant getRegisteredAt() {
        return registeredAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public ApplicationRoleEnum getRole() {
        return role;
    }

    public void setRole(ApplicationRoleEnum role) {
        this.role = role;
    }

    public Boolean getActive() {
        return active;
    }


    public void setActive(Boolean active) {
        this.active = active;
    }

    public Instrument getInstrument() {
        return instrument;
    }

    public Integer getSectionOrder() {
        return sectionOrder;
    }

    public void assignInstrument(Instrument instrument, Integer sectionOrder) {
        this.instrument = instrument;
        this.sectionOrder = (instrument == null) ? null : sectionOrder;
    }

    public void changeSectionOrder(Integer sectionOrder) throws RuntimeException {
        if (this.instrument == null) throw new RuntimeException("Changing the order to an user that has no instrument associated is not permitted");
        this.sectionOrder  = sectionOrder;
    }

    @Override 
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public String toString() {
        return "User [id=" + id + ", email=" + email + ", username=" + username +", firstName=" + firstName
                + ", lastName=" + lastName + ", phone=" + phone + ", avatarUrl=" + avatarUrl + ", avatarPublicId="
                + avatarPublicId + ", registeredAt=" + registeredAt + ", updatedAt=" + updatedAt + ", role=" + role
                + ", active=" + active + ", sectionOrder=" + sectionOrder + "]";
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override 
    public boolean isEnabled() {
        return Boolean.TRUE.equals(active);
    }
}
