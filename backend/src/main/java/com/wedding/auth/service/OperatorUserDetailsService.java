package com.wedding.auth.service;

import com.wedding.auth.repository.OperatorRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class OperatorUserDetailsService implements UserDetailsService {

    private final OperatorRepository operatorRepository;

    public OperatorUserDetailsService(OperatorRepository operatorRepository) {
        this.operatorRepository = operatorRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return operatorRepository.findByUsernameAndActiveTrue(username)
                .map(OperatorPrincipal::new)
                .orElseThrow(() -> new UsernameNotFoundException("Operator not found: " + username));
    }
}
