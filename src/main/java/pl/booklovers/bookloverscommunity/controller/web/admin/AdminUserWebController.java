package pl.booklovers.bookloverscommunity.controller.web.admin;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import pl.booklovers.bookloverscommunity.service.AdminUserService;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/users")
public class AdminUserWebController {

    private final AdminUserService adminUserService;

    @GetMapping
    public String listUsers(Model model) {
        model.addAttribute("users", adminUserService.getAllUsers());
        return "admin/users-list";
    }

    @PostMapping("/block/{id}")
    public String block(@PathVariable Long id) {
        adminUserService.blockUser(id);
        return "redirect:/admin/users";
    }

    @PostMapping("/unblock/{id}")
    public String unblock(@PathVariable Long id) {
        adminUserService.unblockUser(id);
        return "redirect:/admin/users";
    }
}
