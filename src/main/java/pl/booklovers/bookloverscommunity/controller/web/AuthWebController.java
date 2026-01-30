package pl.booklovers.bookloverscommunity.controller.web;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import pl.booklovers.bookloverscommunity.dto.RegisterUserDto;
import pl.booklovers.bookloverscommunity.service.UserService;

@Controller
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthWebController {

    private final UserService userService;

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login"; // => templates/auth/login.html
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerUserDto", new RegisterUserDto());
        return "auth/register"; // => templates/auth/register.html
    }

    @PostMapping("/register")
    public String register(@ModelAttribute RegisterUserDto dto) {
        userService.registerUser(dto.getUsername(), dto.getEmail(), dto.getPassword());
        return "redirect:/auth/login?registered=true";
    }

    @GetMapping("/account/delete")
    public String deleteAccount() {
        userService.deleteCurrentUser();
        return "redirect:/auth/login?deleted=true";
    }
}
