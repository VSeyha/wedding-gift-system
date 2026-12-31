package com.wedding.config;

import com.wedding.auth.entity.Operator;
import com.wedding.auth.repository.OperatorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final OperatorRepository operatorRepository;
    private final PasswordEncoder passwordEncoder;
    private final String defaultAdminUsername;
    private final String defaultAdminPassword;
    private final String defaultAdminFullName;
    private final String defaultStaffUsername;
    private final String defaultStaffPassword;
    private final String defaultStaffFullName;

    public DataInitializer(
            OperatorRepository operatorRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.default-operator.username:admin}") String defaultAdminUsername,
            @Value("${app.default-operator.password:wedding2026}") String defaultAdminPassword,
            @Value("${app.default-operator.full-name:Wedding Admin}") String defaultAdminFullName,
            @Value("${app.default-staff-operator.username:operator}") String defaultStaffUsername,
            @Value("${app.default-staff-operator.password:operator2026}") String defaultStaffPassword,
            @Value("${app.default-staff-operator.full-name:Reception Operator}") String defaultStaffFullName
    ) {
        this.operatorRepository = operatorRepository;
        this.passwordEncoder = passwordEncoder;
        this.defaultAdminUsername = defaultAdminUsername;
        this.defaultAdminPassword = defaultAdminPassword;
        this.defaultAdminFullName = defaultAdminFullName;
        this.defaultStaffUsername = defaultStaffUsername;
        this.defaultStaffPassword = defaultStaffPassword;
        this.defaultStaffFullName = defaultStaffFullName;
    }

    @Override
    public void run(ApplicationArguments args) {
        operatorRepository.findByUsername(defaultAdminUsername).ifPresentOrElse(existing -> {
            if (!"ADMIN".equalsIgnoreCase(existing.getRole())) {
                existing.setRole("ADMIN");
                operatorRepository.save(existing);
                log.info("Upgraded default admin account '{}' to ADMIN role", defaultAdminUsername);
            }
        }, () -> {
            Operator admin = new Operator();
            admin.setUsername(defaultAdminUsername);
            admin.setPasswordHash(passwordEncoder.encode(defaultAdminPassword));
            admin.setFullName(defaultAdminFullName);
            admin.setRole("ADMIN");
            admin.setActive(true);
            operatorRepository.save(admin);
            log.info("Seeded default wedding admin account '{}'", defaultAdminUsername);
        });

        if (!defaultStaffUsername.equalsIgnoreCase(defaultAdminUsername)
                && !operatorRepository.existsByUsername(defaultStaffUsername)) {
            Operator staff = new Operator();
            staff.setUsername(defaultStaffUsername);
            staff.setPasswordHash(passwordEncoder.encode(defaultStaffPassword));
            staff.setFullName(defaultStaffFullName);
            staff.setRole("OPERATOR");
            staff.setActive(true);
            operatorRepository.save(staff);
            log.info("Seeded default wedding operator account '{}'", defaultStaffUsername);
        }
    }
}
