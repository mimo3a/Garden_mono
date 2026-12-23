package com.example.garden.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.garden.TestDatabase;
import com.example.garden.model.AppUser;
import com.example.garden.model.Role;
import com.example.garden.model.Sensor;
import com.example.garden.repository.AppUserRepository;
import com.example.garden.repository.SensorRepository;
import com.example.garden.security.AppUserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
@Import({TestDatabase.class, SensorAccessService.class})
class SensorAccessServiceTest {

    private static final int OWNED = 1;
    private static final int OTHER = 2;
    private static final int UNASSIGNED = 3;
    private static final int UNKNOWN = 99;

    @Autowired SensorAccessService access;
    @Autowired AppUserRepository users;
    @Autowired SensorRepository sensors;

    private AppUserPrincipal owner;
    private AppUserPrincipal admin;

    @BeforeEach
    void createData() {
        AppUser ownerUser = saveUser("owner@example.com", Role.USER);
        owner = AppUserPrincipal.from(ownerUser);
        admin = AppUserPrincipal.from(saveUser("admin@example.com", Role.ADMIN));
        saveSensor(OWNED, ownerUser);
        saveSensor(OTHER, saveUser("other@example.com", Role.USER));
        saveSensor(UNASSIGNED, null);
    }

    @Test
    void userSeesOnlyOwnSensors() {
        assertThat(access.visibleTo(owner)).extracting(Sensor::getDeviceId).containsExactly(OWNED);
    }

    @Test
    void adminSeesAllSensors() {
        assertThat(access.visibleTo(admin)).extracting(Sensor::getDeviceId)
                .containsExactlyInAnyOrder(OWNED, OTHER, UNASSIGNED);
    }

    @Test
    void userGetsOwnSensor() {
        assertThat(access.requireAccess(OWNED, owner).getDeviceId()).isEqualTo(OWNED);
    }

    @Test
    void userIsDeniedAnyOtherSensor() {
        for (int deviceId : new int[] {OTHER, UNASSIGNED, UNKNOWN}) {
            assertThatThrownBy(() -> access.requireAccess(deviceId, owner))
                    .as("device %d", deviceId).isInstanceOf(AccessDeniedException.class);
        }
    }

    @Test
    void adminGetsAnySensor() {
        assertThat(access.requireAccess(OTHER, admin).getDeviceId()).isEqualTo(OTHER);
        assertThat(access.requireAccess(UNASSIGNED, admin).getDeviceId()).isEqualTo(UNASSIGNED);
    }

    @Test
    void adminGetsErrorForUnknownSensor() {
        assertThatThrownBy(() -> access.requireAccess(UNKNOWN, admin))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Sensor not found");
    }

    private AppUser saveUser(String email, Role role) {
        AppUser user = new AppUser();
        user.setEmail(email);
        user.setPasswordHash("not-used");
        user.setRole(role);
        return users.save(user);
    }

    private void saveSensor(int deviceId, AppUser owner) {
        Sensor sensor = new Sensor();
        sensor.setDeviceId(deviceId);
        sensor.setOwner(owner);
        sensors.save(sensor);
    }
}
