package pl.korty.tennis.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "app_user")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Login jest wymagany")
    @Size(max = 100)
    @Column(unique = true, nullable = false)
    private String username;

    @NotBlank(message = "Hasło jest wymagane")
    @Column(nullable = false)
    private String password;

    @NotBlank(message = "Imię i nazwisko jest wymagane")
    @Size(max = 150)
    private String fullName;

    @NotBlank(message = "Telefon jest wymagany")
    @Pattern(regexp = "\\d{9}", message = "Telefon musi mieć 9 cyfr")
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.USER;

    private boolean enabled = true;

    public enum Role {
        USER("Użytkownik"),
        ADMIN("Administrator");

        private final String label;
        Role(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}
