package com.example.garden.config;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.garden.TestDatabase;
import com.example.garden.model.AppUser;
import com.example.garden.model.Role;
import com.example.garden.model.Sensor;
import com.example.garden.repository.AppUserRepository;
import com.example.garden.repository.SensorRepository;
import com.example.garden.security.AppUserPrincipal;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestDatabase.class)
@Transactional
class SecurityConfigTest {

    @Autowired MockMvc mvc;
    @Autowired AppUserRepository users;
    @Autowired SensorRepository sensors;

    private AppUserPrincipal owner;
    private AppUserPrincipal stranger;
    private AppUserPrincipal admin;

    @BeforeEach
    void createData() {
        AppUser ownerUser = saveUser("owner@example.com", Role.USER);
        owner = AppUserPrincipal.from(ownerUser);
        stranger = AppUserPrincipal.from(saveUser("stranger@example.com", Role.USER));
        admin = AppUserPrincipal.from(saveUser("admin@example.com", Role.ADMIN));
        Sensor sensor = new Sensor();
        sensor.setDeviceId(7);
        sensor.setOwner(ownerUser);
        sensors.save(sensor);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/sensors", "/api/sensors/7/history", "/api/sensors/7/latest-temperature",
            "/api/auth/me", "/api/admin/invitations"})
    void anonymousCannotRead(String url) throws Exception {
        mvc.perform(get(url)).andExpect(status().isForbidden());
    }

    @Test
    void anonymousCannotWriteEvenWithCsrfToken() throws Exception {
        mvc.perform(withCsrf(rename())).andExpect(status().isForbidden());
        mvc.perform(withCsrf(delete("/api/sensors/7"))).andExpect(status().isForbidden());
    }

    @Test
    void anonymousCanReachCsrfAndLogin() throws Exception {
        mvc.perform(get("/api/auth/csrf")).andExpect(status().isOk())
                .andExpect(jsonPath("$.headerName").value("X-XSRF-TOKEN"));
        // 401 comes from the controller: the request passed the security filters without a token.
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nobody@example.com\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void changesWithoutCsrfTokenAreRejected() throws Exception {
        mvc.perform(rename().with(user(owner))).andExpect(status().isForbidden());
        mvc.perform(delete("/api/sensors/7").with(user(owner))).andExpect(status().isForbidden());
        mvc.perform(post("/api/auth/logout").with(user(owner))).andExpect(status().isForbidden());
        mvc.perform(createInvitation().with(user(admin))).andExpect(status().isForbidden());
    }

    @Test
    void csrfHeaderMustMatchCookie() throws Exception {
        mvc.perform(rename().with(user(owner))
                        .cookie(new Cookie("XSRF-TOKEN", "one")).header("X-XSRF-TOKEN", "two"))
                .andExpect(status().isForbidden());
    }

    @Test
    void ownerCanChangeSensorWithCsrfToken() throws Exception {
        mvc.perform(withCsrf(rename()).with(user(owner))).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Roses"));
    }

    @Test
    void strangerCannotUseSomeoneElsesSensor() throws Exception {
        mvc.perform(get("/api/sensors/7/history").with(user(stranger))).andExpect(status().isForbidden());
        mvc.perform(withCsrf(rename()).with(user(stranger))).andExpect(status().isForbidden());
    }

    @Test
    void onlyAdminCanCreateInvitations() throws Exception {
        mvc.perform(withCsrf(createInvitation()).with(user(owner))).andExpect(status().isForbidden());
        // 400 comes from the controller: the administrator passed the role check.
        mvc.perform(withCsrf(createInvitation()).with(user(admin))).andExpect(status().isBadRequest());
    }

    private static MockHttpServletRequestBuilder rename() {
        return put("/api/sensors/7").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Roses\"}");
    }

    private static MockHttpServletRequestBuilder createInvitation() {
        return post("/api/admin/invitations").contentType(MediaType.APPLICATION_JSON).content("{}");
    }

    /** Sends the raw cookie value in the header, exactly as the frontend does. */
    private static MockHttpServletRequestBuilder withCsrf(MockHttpServletRequestBuilder request) {
        return request.cookie(new Cookie("XSRF-TOKEN", "test-token")).header("X-XSRF-TOKEN", "test-token");
    }

    private AppUser saveUser(String email, Role role) {
        AppUser user = new AppUser();
        user.setEmail(email);
        user.setPasswordHash("not-used");
        user.setRole(role);
        return users.save(user);
    }
}
