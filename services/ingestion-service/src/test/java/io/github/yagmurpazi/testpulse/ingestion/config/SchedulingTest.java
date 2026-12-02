package io.github.yagmurpazi.testpulse.ingestion.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.task.TaskSchedulingAutoConfiguration;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * ingestion-service runs two scheduled tasks: the outbox relay every second and the GitHub importer, which can take
 * minutes. With the service's own configuration, a long import must not hold back the relay.
 */
class SchedulingTest {

    private final ApplicationContextRunner context = new ApplicationContextRunner()
            .withInitializer(applicationContext -> applicationContext.getEnvironment().getPropertySources()
                    .addFirst(serviceConfiguration()))
            .withConfiguration(AutoConfigurations.of(TaskSchedulingAutoConfiguration.class))
            .withUserConfiguration(TwoTasks.class);

    @Test
    void theRelayKeepsRunningWhileAnImportTakesLong() {
        context.run(applicationContext -> {
            Tasks tasks = applicationContext.getBean(Tasks.class);
            try {
                assertThat(tasks.relayRanDuringImport.await(5, TimeUnit.SECONDS))
                        .as("the relay ran while the import was still running").isTrue();
            } finally {
                tasks.finishImport.countDown();
            }
        });
    }

    private static PropertySource<?> serviceConfiguration() {
        try {
            return new YamlPropertySourceLoader()
                    .load("ingestion-service", new ClassPathResource("application.yml")).getFirst();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    @Configuration(proxyBeanMethods = false)
    @EnableScheduling
    static class TwoTasks {

        @Bean
        Tasks tasks() {
            return new Tasks();
        }
    }

    static class Tasks {

        final CountDownLatch importStarted = new CountDownLatch(1);
        final CountDownLatch finishImport = new CountDownLatch(1);
        final CountDownLatch relayRanDuringImport = new CountDownLatch(1);

        @Scheduled(fixedDelay = 60_000)
        void slowImport() throws InterruptedException {
            importStarted.countDown();
            finishImport.await(10, TimeUnit.SECONDS);
        }

        @Scheduled(initialDelay = 100, fixedDelay = 20)
        void relay() {
            if (importStarted.getCount() == 0 && finishImport.getCount() == 1) {
                relayRanDuringImport.countDown();
            }
        }
    }
}
