package kg.addtech.brokersclient.config;

import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisServerCommands;
import org.springframework.session.MapSessionRepository;
import org.springframework.session.SessionRepository;

import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebConfiguration has hardcoded @EnableRedisHttpSession.
 * It requires a RedisConnectionFactory bean at startup — we provide a mock.
 * The mock must return a RedisConnection that can respond to getConfig() so that
 * EnableRedisKeyspaceNotificationsInitializer does not throw NullPointerException.
 * We also override the sessionRepository bean with an in-memory implementation.
 * spring.main.allow-bean-definition-overriding=true is required in test properties.
 */
@TestConfiguration
public class TestSessionConfig {

    @Bean
    @Primary
    public RedisConnectionFactory mockRedisConnectionFactory() {
        // Spring Session calls connection.serverCommands().getConfig(...): return empty Properties so the keyspace initializer is a no-op
        RedisServerCommands serverCommands = Mockito.mock(RedisServerCommands.class);
        Mockito.when(serverCommands.getConfig(Mockito.anyString())).thenReturn(new Properties());
        RedisConnection mockConnection = Mockito.mock(RedisConnection.class);
        Mockito.when(mockConnection.serverCommands()).thenReturn(serverCommands);

        RedisConnectionFactory mockFactory = Mockito.mock(RedisConnectionFactory.class);
        Mockito.when(mockFactory.getConnection()).thenReturn(mockConnection);
        return mockFactory;
    }

    @Bean
    @Primary
    public SessionRepository<?> sessionRepository() {
        return new MapSessionRepository(new ConcurrentHashMap<>());
    }
}
