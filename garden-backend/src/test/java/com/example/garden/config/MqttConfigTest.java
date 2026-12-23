package com.example.garden.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.example.garden.service.MqttMessageHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;

class MqttConfigTest {

    // The adapter is created but not started: starting and stopping it without a broker takes 30 seconds.
    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(MqttConfig.class)
            .withBean(MqttMessageHandler.class, () -> mock(MqttMessageHandler.class))
            .withBean(DoNotStartAdapter.class)
            .withPropertyValues("mqtt.username=test", "mqtt.password=test");

    @Test
    void subscribesToMeasurementsByDefault() {
        runner.run(context -> assertThat(context.getBean(MqttPahoMessageDrivenChannelAdapter.class).getTopic())
                .containsExactly("smartgarden/+/data"));
    }

    @Test
    void doesNotSubscribeWhenDisabled() {
        runner.withPropertyValues("mqtt.enabled=false")
                .run(context -> assertThat(context).hasNotFailed()
                        .doesNotHaveBean(MqttPahoMessageDrivenChannelAdapter.class));
    }

    static class DoNotStartAdapter implements BeanPostProcessor {
        @Override
        public Object postProcessBeforeInitialization(Object bean, String name) {
            if (bean instanceof MqttPahoMessageDrivenChannelAdapter adapter) adapter.setAutoStartup(false);
            return bean;
        }
    }
}
