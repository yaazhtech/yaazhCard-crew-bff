package com.yaazhtech.yaazhcard_crew.service;

import com.yaazhtech.yaazhcard_crew.entity.User;
import com.yaazhtech.yaazhcard_crew.repository.UserRepository;

import com.yaazhtech.yaazhcard_crew.security.CustomUserDetails;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        User user = userRepository.findByEmail(
                email.trim().toLowerCase()
        ).orElseThrow(() ->
                new UsernameNotFoundException("User not found")
        );

        return new CustomUserDetails(
                user.getId().toString(),
                user.getEmail(),
                user.getPassword(),
                user.getFullName(),
                user.getEmail(),
                java.util.List.of(
                        new SimpleGrantedAuthority("ROLE_USER")
                )
        );
    }
}

