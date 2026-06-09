package pl.korty.tennis.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import pl.korty.tennis.entity.Court;
import pl.korty.tennis.entity.Reservation;
import pl.korty.tennis.entity.User;
import pl.korty.tennis.security.CustomUserDetailsService;
import pl.korty.tennis.security.JwtService;
import pl.korty.tennis.security.SecurityConfig;
import pl.korty.tennis.service.CourtService;
import pl.korty.tennis.service.ReservationService;
import pl.korty.tennis.service.UserService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReservationController.class)
@Import(SecurityConfig.class)
@WithMockUser(username = "admin", roles = "ADMIN")
@DisplayName("ReservationController — testy MVC")
class ReservationControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    ReservationService reservationService;

    @MockBean
    CourtService courtService;

    @MockBean
    UserService userService;

    @MockBean
    JwtService jwtService;

    @MockBean
    CustomUserDetailsService userDetailsService;

    private Court sampleCourt() {
        Court c = new Court();
        c.setId(1L);
        c.setName("Kort 1");
        c.setSurface(Court.Surface.CLAY);
        c.setPricePerHour(new BigDecimal("60.00"));
        c.setActive(true);
        return c;
    }

    private User adminUser() {
        User u = new User();
        u.setId(1L);
        u.setUsername("admin");
        u.setFullName("Administrator");
        u.setPhone("000000000");
        u.setRole(User.Role.ADMIN);
        return u;
    }

    private Reservation sampleReservation() {
        Reservation r = new Reservation();
        r.setId(1L);
        r.setCourt(sampleCourt());
        r.setUser(adminUser());
        r.setPlayerName("Jan Kowalski");
        r.setPhone("600123456");
        r.setDate(LocalDate.now().plusDays(1));
        r.setStartTime(LocalTime.of(10, 0));
        r.setEndTime(LocalTime.of(12, 0));
        r.setTotalPrice(new BigDecimal("120.00"));
        r.setStatus(Reservation.Status.ACTIVE);
        return r;
    }

    @BeforeEach
    void setUp() {
        when(userService.currentUser()).thenReturn(adminUser());
    }

    // ── GET /reservations ─────────────────────────────────────────

    @Test
    @DisplayName("GET /reservations (admin) zwraca 200 i wszystkie rezerwacje")
    void list_returns200() throws Exception {
        when(reservationService.findAll()).thenReturn(List.of(sampleReservation()));

        mockMvc.perform(get("/reservations"))
                .andExpect(status().isOk())
                .andExpect(view().name("reservations/list"))
                .andExpect(model().attributeExists("reservations"));
    }

    // ── GET /reservations/new ─────────────────────────────────────

    @Test
    @DisplayName("GET /reservations/new zwraca formularz z listą kortów")
    void newForm_returnsFormWithCourts() throws Exception {
        when(courtService.findActive()).thenReturn(List.of(sampleCourt()));

        mockMvc.perform(get("/reservations/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("reservations/form"))
                .andExpect(model().attributeExists("reservation", "courts", "today"));
    }

    @Test
    @DisplayName("GET /reservations/new?courtId=1 prewybraje kort w formularzu")
    void newForm_withCourtId_preselectsCourt() throws Exception {
        when(courtService.findActive()).thenReturn(List.of(sampleCourt()));

        mockMvc.perform(get("/reservations/new").param("courtId", "1"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("reservation",
                        hasProperty("court", hasProperty("id", is(1L)))));
    }

    // ── POST /reservations/save ───────────────────────────────────

    @Test
    @DisplayName("POST /reservations/save z poprawnymi danymi przekierowuje do /reservations")
    void save_validData_redirects() throws Exception {
        when(reservationService.save(any())).thenReturn(sampleReservation());

        mockMvc.perform(post("/reservations/save")
                        .param("court.id", "1")
                        .param("date", LocalDate.now().plusDays(1).toString())
                        .param("startTime", "10:00")
                        .param("endTime", "12:00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/reservations"));
    }

    @Test
    @DisplayName("POST /reservations/save gdy serwis rzuca wyjątek (kolizja) wraca do formularza z błędem")
    void save_serviceThrowsConflict_returnsFormWithError() throws Exception {
        when(courtService.findActive()).thenReturn(List.of(sampleCourt()));
        when(reservationService.save(any()))
                .thenThrow(new IllegalArgumentException("Wybrany termin jest już zajęty"));

        mockMvc.perform(post("/reservations/save")
                        .param("court.id", "1")
                        .param("date", LocalDate.now().plusDays(1).toString())
                        .param("startTime", "10:00")
                        .param("endTime", "12:00"))
                .andExpect(status().isOk())
                .andExpect(view().name("reservations/form"))
                .andExpect(model().attribute("error", containsString("zajęty")));
    }

    // ── POST /reservations/{id}/cancel ────────────────────────────

    @Test
    @DisplayName("POST /reservations/1/cancel (admin) wywołuje serwis i przekierowuje")
    void cancel_callsServiceAndRedirects() throws Exception {
        when(reservationService.findById(1L)).thenReturn(sampleReservation());

        mockMvc.perform(post("/reservations/1/cancel"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/reservations"));

        verify(reservationService).cancel(1L);
    }

    // ── GET /reservations/calendar ────────────────────────────────

    @Test
    @DisplayName("GET /reservations/calendar bez daty używa dnia bieżącego")
    void calendar_noDate_usesToday() throws Exception {
        when(courtService.findActive()).thenReturn(List.of(sampleCourt()));
        when(reservationService.findByDate(any())).thenReturn(List.of());

        mockMvc.perform(get("/reservations/calendar"))
                .andExpect(status().isOk())
                .andExpect(view().name("reservations/calendar"))
                .andExpect(model().attribute("selectedDate", LocalDate.now()))
                .andExpect(model().attributeExists("slotsByCourt"));
    }

    @Test
    @DisplayName("GET /reservations/calendar?date=... używa podanej daty i ustawia prev/next")
    void calendar_withDate_usesGivenDate() throws Exception {
        LocalDate date = LocalDate.of(2026, 7, 15);
        when(courtService.findActive()).thenReturn(List.of(sampleCourt()));
        when(reservationService.findByDate(date)).thenReturn(List.of());

        mockMvc.perform(get("/reservations/calendar").param("date", "2026-07-15"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("selectedDate", date))
                .andExpect(model().attribute("prevDate", date.minusDays(1)))
                .andExpect(model().attribute("nextDate", date.plusDays(1)))
                .andExpect(model().attributeExists("slotsByCourt"));
    }
}
