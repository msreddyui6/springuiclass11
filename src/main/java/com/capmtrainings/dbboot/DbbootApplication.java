package com.capmtrainings.dbboot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;

import com.capmtrainings.dbboot.entities.AddressODataAgent;
import com.capmtrainings.dbboot.entities.VendorODataAgent;
import org.apache.olingo.odata2.api.ODataServiceFactory;

@SpringBootApplication(
		scanBasePackages = "com.capmtrainings.dbboot"
)

@EnableJpaRepositories(
        basePackages = "com.capmtrainings.dbboot"
)

@EntityScan(
        basePackages = "com.capmtrainings.dbboot"
)

@ServletComponentScan(
        basePackages = "com.capmtrainings.dbboot"
)

@EnableAsync
public class DbbootApplication {

    public static void main(String[] args) {

        SpringApplication.run(
                DbbootApplication.class,
                args
        );
    }

    @Bean(
        name = "com.capmtrainings.dbboot.processor.MyODataServiceFactory"
    )
    public ODataServiceFactory getServiceFactory() {

        return new com.capmtrainings.dbboot.processor.MyODataServiceFactory(
                "com.capmtrainings.dbboot.processor"
        );
    }

    @Bean(
        name = "com.capmtrainings.dbboot.entities.VendorODataAgent"
    )
    public VendorODataAgent vendorODataAgent() {

        return new VendorODataAgent();
    }

    @Bean(
        name = "com.capmtrainings.dbboot.entities.AddressODataAgent"
    )
    public AddressODataAgent addressODataAgent() {

        return new AddressODataAgent();
    }
}



