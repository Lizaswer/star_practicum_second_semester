package com.recruitspeakers.app;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@org.springframework.test.context.ActiveProfiles("test")
@SpringBootTest(properties="spring.config.import=")
@AutoConfigureMockMvc
class ApiSecurityIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    // ============================================================
    // PUBLIC HEALTH
    // ============================================================

    @Test
    void healthShouldBePublic() throws Exception {

        mockMvc.perform(
                        get("/health")
                )
                .andExpect(
                        status().isOk()
                );
    }

    // ============================================================
    // DASHBOARD WITHOUT JWT
    // ============================================================

    @Test
    void dashboardRatingWithoutJwtShouldReturn401()
            throws Exception {

        mockMvc.perform(
                        get("/api/dashboard/rating")
                )
                .andExpect(
                        status().isUnauthorized()
                );
    }

    // ============================================================
    // DASHBOARD AS SPEAKER
    // ============================================================

    @Test
    void dashboardRatingAsSpeakerShouldReturn403()
            throws Exception {

        mockMvc.perform(
                        get("/api/dashboard/rating")
                                .with(
                                        jwt().authorities(
                                                new SimpleGrantedAuthority(
                                                        "ROLE_SPEAKER"
                                                )
                                        )
                                )
                )
                .andExpect(
                        status().isForbidden()
                );
    }

    // ============================================================
    // DASHBOARD AS DEVREL
    // ============================================================

    @Test
    void dashboardRatingAsDevrelShouldReturn200()
            throws Exception {

        mockMvc.perform(
                        get("/api/dashboard/rating")
                                .with(
                                        jwt().authorities(
                                                new SimpleGrantedAuthority(
                                                        "ROLE_DEVREL"
                                                )
                                        )
                                )
                                .accept(
                                        MediaType.APPLICATION_JSON
                                )
                )
                .andExpect(
                        status().isOk()
                )
                .andExpect(
                        content().contentTypeCompatibleWith(
                                MediaType.APPLICATION_JSON
                        )
                );
    }

    // ============================================================
    // SPEAKERS GET AS SPEAKER
    // ============================================================

    @Test
    void speakersGetAsSpeakerShouldReturn200()
            throws Exception {

        mockMvc.perform(
                        get("/speakers")
                                .with(
                                        jwt().authorities(
                                                new SimpleGrantedAuthority(
                                                        "ROLE_SPEAKER"
                                                )
                                        )
                                )
                                .accept(
                                        MediaType.APPLICATION_JSON
                                )
                )
                .andExpect(
                        status().isOk()
                )
                .andExpect(
                        content().contentTypeCompatibleWith(
                                MediaType.APPLICATION_JSON
                        )
                );
    }

    // ============================================================
    // SPEAKERS POST AS SPEAKER
    // ============================================================

    @Test
    void speakersPostAsSpeakerShouldReturn403()
            throws Exception {

        mockMvc.perform(
                        post("/speakers")
                                .with(
                                        jwt().authorities(
                                                new SimpleGrantedAuthority(
                                                        "ROLE_SPEAKER"
                                                )
                                        )
                                )
                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )
                                .content(
                                        """
                                        {
                                          "userId": 1,
                                          "city": "Moscow",
                                          "position": "Java Developer",
                                          "externalTalksCount": 1,
                                          "nps": 8.0,
                                          "potential": "HIGH",
                                          "promotionCandidate": false
                                        }
                                        """
                                )
                )
                .andExpect(
                        status().isForbidden()
                );
    }

    // ============================================================
    // SPEAKERS DELETE AS SPEAKER
    // ============================================================

    @Test
    void speakersDeleteAsSpeakerShouldReturn403()
            throws Exception {

        mockMvc.perform(
                        delete("/speakers/1")
                                .with(
                                        jwt().authorities(
                                                new SimpleGrantedAuthority(
                                                        "ROLE_SPEAKER"
                                                )
                                        )
                                )
                )
                .andExpect(
                        status().isForbidden()
                );
    }

    // ============================================================
    // SPEAKERS POST AS DEVREL
    //
    // Проверяем, что роль DEVREL проходит Security.
    //
    // Используем заведомо несуществующий userId,
    // поэтому реальная запись Speaker в БД не создаётся.
    //
    // После прохождения Security запрос попадает в Controller /
    // Service, где несуществующий пользователь даёт 404.
    // ============================================================

    @Test
    void speakersPostAsDevrelShouldPassSecurity()
            throws Exception {

        mockMvc.perform(
                        post("/speakers")
                                .with(
                                        jwt().authorities(
                                                new SimpleGrantedAuthority(
                                                        "ROLE_DEVREL"
                                                )
                                        )
                                )
                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )
                                .content(
                                        """
                                        {
                                          "userId": 999999999,
                                          "city": "Test City",
                                          "position": "Test Position",
                                          "externalTalksCount": 0,
                                          "nps": 0.0,
                                          "potential": "LOW",
                                          "promotionCandidate": false
                                        }
                                        """
                                )
                )
                .andExpect(
                        status().isNotFound()
                );
    }
}