package pl.korty.tennis.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

@Entity
public class Court {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nazwa jest wymagana")
    @Size(max = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Nawierzchnia jest wymagana")
    private Surface surface;

    private boolean indoor;

    @NotNull(message = "Cena jest wymagana")
    @DecimalMin(value = "1.00", message = "Minimalna cena to 1 zł")
    @Column(precision = 8, scale = 2)
    private BigDecimal pricePerHour;

    private boolean active = true;

    @OneToMany(mappedBy = "court", cascade = CascadeType.ALL)
    private List<Reservation> reservations;

    public enum Surface {
        CLAY("Mączka"),
        HARD("Twarda"),
        GRASS("Trawa"),
        CARPET("Dywan");

        private final String label;
        Surface(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Surface getSurface() { return surface; }
    public void setSurface(Surface surface) { this.surface = surface; }

    public boolean isIndoor() { return indoor; }
    public void setIndoor(boolean indoor) { this.indoor = indoor; }

    public BigDecimal getPricePerHour() { return pricePerHour; }
    public void setPricePerHour(BigDecimal pricePerHour) { this.pricePerHour = pricePerHour; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public List<Reservation> getReservations() { return reservations; }
    public void setReservations(List<Reservation> reservations) { this.reservations = reservations; }
}
