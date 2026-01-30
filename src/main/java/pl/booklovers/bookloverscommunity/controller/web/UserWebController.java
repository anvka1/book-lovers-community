package pl.booklovers.bookloverscommunity.controller.web;


import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import pl.booklovers.bookloverscommunity.dto.EditProfileDto;
import pl.booklovers.bookloverscommunity.service.UserService;

@Controller
@RequiredArgsConstructor
@RequestMapping("/profile")
public class UserWebController {

    private final UserService userService;

    /**
     * Widok profilu
     */
    @GetMapping
    public String profile(Model model) {
        model.addAttribute("user", userService.getCurrentUserProfile());
        return "user/profile";
    }

    /**
     * Formularz edycji profilu
     */
    @GetMapping("/edit")
    public String editProfile(Model model) {
        var user = userService.getCurrentUserProfile();

        EditProfileDto dto = new EditProfileDto();
        dto.setAvatarUrl(user.getAvatarUrl());
        dto.setBio(user.getBio());
        dto.setReadingGoal(user.getReadingGoal());

        model.addAttribute("user", dto);
        return "user/profile_edit";
    }


    /**
     * Zapis edycji profilu
     */
    @PostMapping("/edit")
    public String updateProfile(
            @Valid @ModelAttribute("user") EditProfileDto dto,
            BindingResult result,
            Model model
    ) {
        if (result.hasErrors()) {
            return "user/profile_edit";
        }

        Long userId = userService.getCurrentUserId();
        userService.updateProfile(
                userId,
                dto.getAvatarUrl(),
                dto.getBio(),
                dto.getReadingGoal()
        );

        return "redirect:/profile?updated=true";
    }


    /**
     * Usunięcie konta
     */
    @PostMapping("/delete")
    public String deleteAccount() {

        userService.deleteCurrentUser();

        SecurityContextHolder.clearContext();

        return "redirect:/auth/login?deleted";
    }
}
