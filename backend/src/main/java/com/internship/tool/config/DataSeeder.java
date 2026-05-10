package com.internship.tool.config;

import com.internship.tool.dto.FineRequest;
import com.internship.tool.entity.AppUser;
import com.internship.tool.entity.RegulatoryFine;
import com.internship.tool.repository.AppUserRepository;
import com.internship.tool.repository.RegulatoryFineRepository;
import com.internship.tool.service.FineService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Configuration
public class DataSeeder {
    @Bean
    CommandLineRunner seed(AppUserRepository users, RegulatoryFineRepository fines, PasswordEncoder encoder, FineService fineService) {
        return args -> {
            if (!users.existsByEmail("admin@regulatory.local")) {
                AppUser admin = new AppUser();
                admin.setName("Demo Admin");
                admin.setEmail("admin@regulatory.local");
                admin.setPasswordHash(encoder.encode("Admin@12345"));
                admin.setRole("ADMIN");
                users.save(admin);
            }
            if (fines.count() > 0) return;
            List<String> companies = List.of("NovaPay", "MediLedger", "CloudCart", "FinAxis", "EduSphere", "MetroHealth", "SwiftBank", "RetailGrid", "InsureFlow", "DataNest");
            List<String> regs = List.of("GDPR", "HIPAA", "PCI DSS", "SOX", "CCPA");
            for (int i = 0; i < 30; i++) {
                RegulatoryFine fine = new RegulatoryFine();
                FineRequest request = new FineRequest(
                    companies.get(i % companies.size()) + " " + (i + 1),
                    regs.get(i % regs.size()),
                    i % 3 == 0 ? "European Union" : i % 3 == 1 ? "United States" : "India",
                    i % 2 == 0 ? "Delayed breach notification" : "Insufficient access controls",
                    List.of("LOW", "MEDIUM", "HIGH", "CRITICAL").get(i % 4),
                    LocalDate.now().minusDays(18L * i + 3),
                    BigDecimal.valueOf(2_000_000L + (long) i * 850_000L),
                    500 + i * 1250,
                    i % 5 == 0,
                    List.of("LOW", "MODERATE", "HIGH").get(i % 3),
                    List.of("OPEN", "UNDER_REVIEW", "MITIGATED", "CLOSED").get(i % 4)
                );
                fine.setCompanyName(request.companyName());
                fine.setRegulation(request.regulation());
                fine.setJurisdiction(request.jurisdiction());
                fine.setViolationType(request.violationType());
                fine.setSeverity(request.severity());
                fine.setIncidentDate(request.incidentDate());
                fine.setAnnualRevenue(request.annualRevenue());
                fine.setAffectedRecords(request.affectedRecords());
                fine.setRepeatOffense(request.repeatOffense());
                fine.setCooperationLevel(request.cooperationLevel());
                fine.setStatus(request.status());
                fine.setCreatedBy("seed");
                fines.save(fineService.updateCalculatedForSeed(fine));
            }
        };
    }
}
