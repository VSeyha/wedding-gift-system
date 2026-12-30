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
    private final String defaultUsername;
    private final String defaultPassword;
    private final String defaultFullName;

    public DataInitializer(
            OperatorRepository operatorRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.default-operator.username:admin}") String defaultUsername,
            @Value("${app.default-operator.password:wedding2026}") String defaultPassword,
            @Value("${app.default-operator.full-name:Wedding Operator}") String defaultFullName
    ) {
        this.operatorRepository = operatorRepository;
        this.passwordEncoder = passwordEncoder;
        this.defaultUsername = defaultUsername;
        this.defaultPassword = defaultPassword;
        this.defaultFullName = defaultFullName;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!operatorRepository.existsByUsername(defaultUsername)) {
            Operator operator = new Operator();
            operator.setUsername(defaultUsername);
            operator.setPasswordHash(passwordEncoder.encode(defaultPassword));
            operator.setFullName(defaultFullName);
            operator.setRole("OPERATOR");
            operator.setActive(true);
            operatorRepository.save(operator);
            log.info("Seeded default wedding operator account '{}'", defaultUsername);
        }
    }
}
