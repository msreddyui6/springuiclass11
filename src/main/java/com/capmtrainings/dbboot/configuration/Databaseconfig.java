package com.capmtrainings.dbboot.configuration;

import javax.persistence.EntityManagerFactory;
import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;

import com.capmtrainings.dbboot.entities.*;

@Configuration
//@Profile({"local", "cf-test", "cf-dev", "cf-prod"})
public class Databaseconfig {

    Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${vcap.services.postgresql.credentials.username:postgres}")
    private String username;

    @Value("${vcap.services.postgresql.credentials.password:password}")
    private String password;

    @Value("${vcap.services.postgresql.credentials.hostname:localhost}")
    private String hostname;

    @Value("${vcap.services.postgresql.credentials.port:5432}")
    private String port;

    @Value("${vcap.services.postgresql.credentials.dbname:testdb}")
    private String dbname;

    /**
     * Step 1:
     * Parse VCAP_SERVICES and create DataSource
     */
    @Bean
    public DataSource dataSource() {
        org.springframework.boot.jdbc.DataSourceBuilder<?> dataSourceBuilder = 
            org.springframework.boot.jdbc.DataSourceBuilder.create();
        
        dataSourceBuilder.driverClassName("org.postgresql.Driver");
        dataSourceBuilder.url("jdbc:postgresql://" + hostname + ":" + port + "/" + dbname);
        dataSourceBuilder.username(username);
        dataSourceBuilder.password(password);

        logger.info("Detected Host: " + hostname);
        logger.info("Detected Port: " + port);
        logger.info("Detected DB: " + dbname);

        return dataSourceBuilder.build();
    }

    /**
     * Step 2a:
     * Create EntityManagerFactory
     */
    @Bean(name = "entityManagerFactory")
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource) {

        return EntityManagerFactoryProvider.get(
                dataSource,
                Vendor.class.getPackage().getName()
        );
    }

    /**
     * Step 2b:
     * Create TransactionManager
     */
    @Bean(name = "transactionManager")
    public JpaTransactionManager transactionManager(
            EntityManagerFactory entityManagerFactory) {

        return new JpaTransactionManager(entityManagerFactory);
    }
}