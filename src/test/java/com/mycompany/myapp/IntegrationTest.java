package com.mycompany.myapp;

import com.mycompany.myapp.config.AsyncSyncConfiguration;
import com.mycompany.myapp.config.EmbeddedSQL;
import com.mycompany.myapp.config.JacksonConfiguration;
import com.mycompany.myapp.config.RedisTestContainer;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;

/**
 * Base composite annotation for integration tests.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(
    classes = {
        SondageApp.class,
        JacksonConfiguration.class,
        AsyncSyncConfiguration.class,
        com.mycompany.myapp.config.JacksonHibernateConfiguration.class,
    }
)
@EmbeddedSQL
@ImportTestcontainers(RedisTestContainer.class)
public @interface IntegrationTest {}
