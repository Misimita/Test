package org.example.project.controller;

import org.example.project.model.User;
import org.example.project.model.UserProfile;
import org.example.project.repository.UserProfileRepository;
import org.example.project.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/passenger")
public class ProfileController {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;

    public ProfileController(UserRepository userRepository, UserProfileRepository userProfileRepository) {
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
    }

    // Hiển thị trang Profile
    @GetMapping("/profile")
    public String showProfile(Authentication authentication, Model model) {
        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            model.addAttribute("username", username);

            User user = userRepository.findByUsername(username);
            if (user != null) {
                model.addAttribute("user", user);

                // Lấy profile nếu có, nếu chưa có thì tạo mới
                UserProfile profile = userProfileRepository.findByUser(user)
                        .orElse(new UserProfile());
                profile.setUser(user);
                model.addAttribute("profile", profile);
            }
        }
        return "passenger/profile";
    }

    // Cập nhật Profile (giữ nguyên kiểu ngắn gọn như bạn)
    @PostMapping("/profile")
    public String updateProfile(@ModelAttribute UserProfile profile, Authentication authentication) {
        String username = authentication.getName();
        User user = userRepository.findByUsername(username);

        if (user == null) {
            return "redirect:/login";
        }

        profile.setId(profile.getId());     // Giữ id nếu có
        profile.setUser(user);
        userProfileRepository.save(profile);

        return "redirect:/passenger/profile?success";
    }
}