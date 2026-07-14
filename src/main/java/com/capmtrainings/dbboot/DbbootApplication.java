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
import org.springframework.boot.CommandLineRunner;
import java.util.ArrayList;
import java.util.List;
import com.capmtrainings.dbboot.entities.Vendor;
import com.capmtrainings.dbboot.service.IVendorPersistence;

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
        name = "myODataServiceFactory"
    )
    public ODataServiceFactory getServiceFactory() {

        return new com.capmtrainings.dbboot.processor.MyODataServiceFactory(
                "com.capmtrainings.dbboot"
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

    @Bean
    public CommandLineRunner loadSampleVendors(IVendorPersistence vendorRepo) {
        return args -> {
            try {
                long before = vendorRepo.count();
                System.out.println("[DataLoader] vendor count before: " + before);

                if (before > 0) {
                    System.out.println("[DataLoader] vendors already present, skipping seeding.");
                    return;
                }

                List<Vendor> vendors = new ArrayList<>();

                for (int i = 1; i <= 10; i++) {
                    Vendor v = new Vendor();
                    v.setCode(null); // let UUID generator create ID
                    v.setCompanyName("Sample Company " + i);
                    v.setContactPerson("Contact " + i);
                    v.setFirstName("First" + i);
                    v.setLastName("Last" + i);
                    v.setWebsite("company" + i + ".example.com");
                    v.setEmail("first" + i + ".last" + i + "@company" + i + ".com");
                    v.setStatus(1);
                    vendors.add(v);
                }

                vendorRepo.saveAll(vendors);
                vendorRepo.flush();

                long after = vendorRepo.count();
                System.out.println("[DataLoader] vendor count after: " + after);
            } catch (Exception e) {
                // ignore on startup; log if desired
                e.printStackTrace();
            }
        };
    }
}



