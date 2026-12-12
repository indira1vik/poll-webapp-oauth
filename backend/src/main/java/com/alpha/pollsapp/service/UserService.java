package com.alpha.pollsapp.service;

import com.alpha.pollsapp.model.User;
import com.alpha.pollsapp.repository.UserRepo;
import jakarta.transaction.Transactional;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepo userRepo;

    public UserService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @Transactional
    public User findOrCreate(String provider, OAuth2User principal) {
        String email = principal.getAttribute("email");
        String providerId;
        String name;

        if (provider.equals("github")) {
            providerId = String.valueOf((Object) principal.getAttribute("id"));
            String login = principal.getAttribute("login");
            String fullName = principal.getAttribute("name");
            name = fullName != null ? fullName : login;
        } else if (provider.equals("google")) {
            providerId = principal.getAttribute("sub");
            name = principal.getAttribute("name");
        } else {
            throw new IllegalArgumentException("Unsupported login provider: " + provider);
        }

        if (name == null) {
            name = email;
        }

        Optional<User> existing = userRepo.findByProviderAndProviderId(provider, providerId);
        if (existing.isPresent()) {
            User u = existing.get();
            u.setName(name);
            u.setEmail(email);
            return u;
        }
        return userRepo.save(new User(provider, providerId, name, email));
    }

}
