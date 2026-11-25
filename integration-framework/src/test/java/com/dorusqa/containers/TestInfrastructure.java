package com.dorusqa.containers;

import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext;
import org.springframework.data.redis.core.StringRedisTemplate;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;

import com.dorusqa.ecommerce.EcommerceBackendApplication;

public class TestInfrastructure {

    private static ConfigurableApplicationContext applicationContext;

    public static void start() {

        // Start PostgreSQL
        PostgreSQLContainerManager.start();

        // Start Redis
        RedisContainerManager.start();

        // Configure backend properties
        String[] properties = {
                "--server.port=0",
                "--spring.datasource.url=" + PostgreSQLContainerManager.getJdbcUrl(),
                "--spring.datasource.username=" + PostgreSQLContainerManager.getUsername(),
                "--spring.datasource.password=" + PostgreSQLContainerManager.getPassword(),
                "--spring.data.redis.host=" + RedisContainerManager.getHost(),
                "--spring.data.redis.port=" + RedisContainerManager.getPort()
        };

        // Start Spring Boot backend
        applicationContext = SpringApplication.run(
                EcommerceBackendApplication.class,
                properties
        );
    }
    
    public static Statistics getHibernateStatistics() {
        EntityManagerFactory entityManagerFactory = applicationContext.getBean(EntityManagerFactory.class);

        SessionFactory sessionFactory = entityManagerFactory.unwrap(SessionFactory.class);

        return sessionFactory.getStatistics();
    }
    
    public static int getPort() {
        return ((ServletWebServerApplicationContext) applicationContext)
                .getWebServer()
                .getPort();
    }

    public static StringRedisTemplate getRedisTemplate() {
        return applicationContext.getBean(StringRedisTemplate.class);
    }

    public static void stop() {

        // Stop Spring Boot backend
        if (applicationContext != null) {
            applicationContext.close();
        }

        // Stop Redis
        RedisContainerManager.stop();

        // Stop PostgreSQL
        PostgreSQLContainerManager.stop();
    }
}