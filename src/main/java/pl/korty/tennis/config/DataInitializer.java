package pl.korty.tennis.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import pl.korty.tennis.entity.User;
import pl.korty.tennis.repository.UserRepository;

/**
 * Tworzy konto administratora (i przykładowego użytkownika) przy pierwszym uruchomieniu,
 * gdy w bazie nie ma jeszcze żadnego użytkownika.
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            return;
        }

        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setFullName("Administrator");
        admin.setPhone("000000000");
        admin.setRole(User.Role.ADMIN);
        userRepository.save(admin);

        User user = new User();
        user.setUsername("user");
        user.setPassword(passwordEncoder.encode("user123"));
        user.setFullName("Jan Kowalski");
        user.setPhone("600123456");
        user.setRole(User.Role.USER);
        userRepository.save(user);
    }
}
