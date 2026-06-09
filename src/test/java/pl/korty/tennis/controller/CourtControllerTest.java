package pl.korty.tennis.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import pl.korty.tennis.entity.Court;
import pl.korty.tennis.security.CustomUserDetailsService;
import pl.korty.tennis.security.JwtService;
import pl.korty.tennis.security.SecurityConfig;
import pl.korty.tennis.service.CourtService;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CourtController.class)
@Import(SecurityConfig.class)
@WithMockUser(roles = "ADMIN")
@DisplayName("CourtController — testy MVC")
class CourtControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    CourtService courtService;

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

    // ── GET /courts ───────────────────────────────────────────────

    @Test
    @DisplayName("GET /courts zwraca status 200 i szablon courts/list")
    void list_returns200() throws Exception {
        when(courtService.findAll()).thenReturn(List.of(sampleCourt()));

        mockMvc.perform(get("/courts"))
                .andExpect(status().isOk())
                .andExpect(view().name("courts/list"))
                .andExpect(model().attributeExists("courts"));
    }

    @Test
    @DisplayName("GET /courts przekazuje listę kortów do modelu")
    void list_passesCourtsToModel() throws Exception {
        when(courtService.findAll()).thenReturn(List.of(sampleCourt()));

        mockMvc.perform(get("/courts"))
                .andExpect(model().attribute("courts", hasSize(1)));
    }

    // ── GET /courts/new ───────────────────────────────────────────

    @Test
    @DisplayName("GET /courts/new zwraca formularz z pustym kortem")
    void newForm_returnsForm() throws Exception {
        mockMvc.perform(get("/courts/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("courts/form"))
                .andExpect(model().attributeExists("court", "surfaces"));
    }

    // ── GET /courts/{id}/edit ─────────────────────────────────────

    @Test
    @DisplayName("GET /courts/1/edit zwraca formularz z danymi kortu")
    void editForm_returnsFormWithCourt() throws Exception {
        when(courtService.findById(1L)).thenReturn(sampleCourt());

        mockMvc.perform(get("/courts/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("courts/form"))
                .andExpect(model().attribute("court",
                        hasProperty("name", is("Kort 1"))));
    }

    // ── POST /courts/save ─────────────────────────────────────────

    @Test
    @DisplayName("POST /courts/save z poprawnymi danymi przekierowuje do /courts")
    void save_validData_redirects() throws Exception {
        when(courtService.save(any())).thenReturn(sampleCourt());

        mockMvc.perform(post("/courts/save")
                        .param("name", "Kort 1")
                        .param("surface", "CLAY")
                        .param("pricePerHour", "60.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/courts"));
    }

    @Test
    @DisplayName("POST /courts/save z brakującą nazwą wraca do formularza z błędem")
    void save_missingName_returnsForm() throws Exception {
        mockMvc.perform(post("/courts/save")
                        .param("name", "")
                        .param("surface", "CLAY")
                        .param("pricePerHour", "60.00"))
                .andExpect(status().isOk())
                .andExpect(view().name("courts/form"))
                .andExpect(model().attributeHasFieldErrors("court", "name"));
    }

    @Test
    @DisplayName("POST /courts/save bez nawierzchni wraca do formularza z błędem")
    void save_missingSurface_returnsForm() throws Exception {
        mockMvc.perform(post("/courts/save")
                        .param("name", "Kort 1")
                        .param("pricePerHour", "60.00"))
                .andExpect(status().isOk())
                .andExpect(view().name("courts/form"))
                .andExpect(model().attributeHasFieldErrors("court", "surface"));
    }

    @Test
    @DisplayName("POST /courts/save z ceną zero wraca do formularza z błędem")
    void save_zeroPriceReturnsForm() throws Exception {
        mockMvc.perform(post("/courts/save")
                        .param("name", "Kort 1")
                        .param("surface", "CLAY")
                        .param("pricePerHour", "0.00"))
                .andExpect(status().isOk())
                .andExpect(view().name("courts/form"))
                .andExpect(model().attributeHasFieldErrors("court", "pricePerHour"));
    }

    // ── POST /courts/{id}/toggle ──────────────────────────────────

    @Test
    @DisplayName("POST /courts/1/toggle wywołuje serwis i przekierowuje")
    void toggle_callsServiceAndRedirects() throws Exception {
        mockMvc.perform(post("/courts/1/toggle"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/courts"));

        verify(courtService).toggleActive(1L);
    }

    // ── POST /courts/{id}/delete ──────────────────────────────────

    @Test
    @DisplayName("POST /courts/1/delete wywołuje serwis i przekierowuje")
    void delete_callsServiceAndRedirects() throws Exception {
        mockMvc.perform(post("/courts/1/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/courts"));

        verify(courtService).delete(1L);
    }

    @Test
    @DisplayName("POST /courts/1/delete z wyjątkiem z serwisu przekierowuje z błędem")
    void delete_serviceThrows_redirectsWithError() throws Exception {
        doThrow(new RuntimeException("Ma rezerwacje")).when(courtService).delete(1L);

        mockMvc.perform(post("/courts/1/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/courts"))
                .andExpect(flash().attributeExists("error"));
    }
}
