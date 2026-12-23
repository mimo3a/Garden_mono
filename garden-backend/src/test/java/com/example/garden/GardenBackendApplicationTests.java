package com.example.garden;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.garden.repository.SensorRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestDatabase.class)
class GardenBackendApplicationTests {

    @Autowired ApplicationContext context;
    @Autowired SensorRepository sensors;

    @Test
    void startsWithDatabaseAndWithoutBroker() {
        assertThat(sensors.count()).isZero();
        assertThat(context.getBeansOfType(MqttPahoMessageDrivenChannelAdapter.class)).isEmpty();
    }
}
