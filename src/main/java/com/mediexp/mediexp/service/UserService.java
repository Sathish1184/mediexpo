package com.mediexp.mediexp.service;

import com.mediexp.mediexp.domain.AppUser;
import com.mediexp.mediexp.dto.RegisterForm;
import com.mediexp.mediexp.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean emailExists(String email) {
        return appUserRepository.existsByEmail(email.trim().toLowerCase());
    }

    public AppUser registerUser(RegisterForm form) {
        AppUser user = new AppUser();
        user.setName(form.getName().trim());
        user.setEmail(form.getEmail().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        return appUserRepository.save(user);
    }

    public AppUser findByEmail(String email) {
        return appUserRepository.findByEmail(email)
            .orElseThrow(() -> new IllegalArgumentException("User not found."));
    }
}
