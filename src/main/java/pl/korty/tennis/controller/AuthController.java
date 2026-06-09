package pl.korty.tennis.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.korty.tennis.entity.User;
import pl.korty.tennis.security.JwtCookieFilter;
import pl.korty.tennis.security.JwtService;
import pl.korty.tennis.service.UserService;

@Controller
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService, UserService userService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginForm() {
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpServletResponse response,
                        Model model) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password));

            String role = auth.getAuthorities().stream().findFirst()
                    .map(a -> a.getAuthority().replace("ROLE_", ""))
                    .orElse(User.Role.USER.name());

            String token = jwtService.generateToken(auth.getName(), role);
            response.addHeader("Set-Cookie", buildCookie(token, jwtService.getExpirationMs() / 1000).toString());

            return User.Role.ADMIN.name().equals(role) ? "redirect:/" : "redirect:/reservations/calendar";
        } catch (BadCredentialsException e) {
            model.addAttribute("error", "Nieprawidłowy login lub hasło");
            return "auth/login";
        }
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("user") User user, BindingResult result,
                           RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "auth/register";
        }
        try {
            userService.register(user);
            ra.addFlashAttribute("registered", true);
            return "redirect:/login?registered";
        } catch (IllegalArgumentException e) {
            result.rejectValue("username", "duplicate", e.getMessage());
            return "auth/register";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpServletResponse response) {
        response.addHeader("Set-Cookie", buildCookie("", 0).toString());
        return "redirect:/login?logout";
    }

    private ResponseCookie buildCookie(String value, long maxAgeSeconds) {
        return ResponseCookie.from(JwtCookieFilter.COOKIE_NAME, value)
                .httpOnly(true)
                .path("/")
                .maxAge(maxAgeSeconds)
                .sameSite("Lax")
                .build();
    }
}
