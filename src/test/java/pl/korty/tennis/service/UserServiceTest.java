package pl.korty.tennis.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import pl.korty.tennis.entity.User;
import pl.korty.tennis.repository.UserRepository;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService — testy jednostkowe")
class UserServiceTest {

    @Mock
    UserRepository userRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    UserService userService;

    User newUser;

    @BeforeEach
    void setUp() {
        newUser = new User();
        newUser.setUsername("jan");
        newUser.setPassword("plain123");
        newUser.setFullName("Jan Kowalski");
        newUser.setPhone("600123456");
    }

    @Test
    @DisplayName("register hashuje hasło i ustawia rolę USER")
    void register_hashesPasswordAndSetsRole() {
        when(userRepository.existsByUsername("jan")).thenReturn(false);
        when(passwordEncoder.encode("plain123")).thenReturn("HASHED");
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        User saved = userService.register(newUser);

        assertThat(saved.getPassword()).isEqualTo("HASHED");
        assertThat(saved.getRole()).isEqualTo(User.Role.USER);
        assertThat(saved.isEnabled()).isTrue();
        verify(userRepository).save(newUser);
    }

    @Test
    @DisplayName("register rzuca wyjątek gdy login jest zajęty")
    void register_throwsOnDuplicateUsername() {
        when(userRepository.existsByUsername("jan")).thenReturn(true);

        assertThatThrownBy(() -> userService.register(newUser))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("zajęty");

        verify(userRepository, never()).save(any());
    }
}
