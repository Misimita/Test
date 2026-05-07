package org.example.project.controller;

import org.example.project.model.User;
import org.example.project.model.UserProfile;
import org.example.project.repository.UserRepository;
import org.example.project.repository.UserProfileRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/passenger")
public class PassengerController {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;

    public PassengerController(UserRepository userRepository, UserProfileRepository userProfileRepository) {
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
    }

    @GetMapping("/profile")
    public String profilePage(Authentication authentication, Model model) {
        String username = authentication.getName();
        User user = userRepository.findByUsername(username);

        if (user == null) {
            return "redirect:/login";
        }

        UserProfile profile = userProfileRepository.findById(user.getId())
                .orElse(new UserProfile());

        profile.setId(user.getId());
        profile.setUser(user);

        model.addAttribute("profile", profile);
        model.addAttribute("user", user);   // Để hiển thị username, role...
        return "passenger/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@ModelAttribute UserProfile profile, Authentication authentication) {
        String username = authentication.getName();
        User user = userRepository.findByUsername(username);

        if (user == null) {
            return "redirect:/login";
        }

        profile.setId(user.getId());
        profile.setUser(user);
        userProfileRepository.save(profile);

        return "redirect:/passenger/profile?success";
    }
}