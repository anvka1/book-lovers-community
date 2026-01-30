package pl.booklovers.bookloverscommunity.controller.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import pl.booklovers.bookloverscommunity.dto.ProfileBackupDto;
import pl.booklovers.bookloverscommunity.service.ProfileBackupService;
import pl.booklovers.bookloverscommunity.service.UserService;

@Controller
@RequiredArgsConstructor
@RequestMapping("/profile")
public class ProfileBackupWebController {

    private final ProfileBackupService profileBackupService;
    private final UserService userService;

    /**
     * Eksport JSON — pobieranie pliku
     */
    @GetMapping("/export/json")
    public ResponseEntity<byte[]> exportBackup() throws Exception {
        Long userId = userService.getCurrentUserId();
        ProfileBackupDto dto = profileBackupService.generateBackup(userId);

        ObjectMapper mapper = new ObjectMapper();
        mapper.findAndRegisterModules();
        byte[] jsonBytes = mapper.writeValueAsBytes(dto);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=backup.json")
                .contentType(MediaType.APPLICATION_JSON)
                .body(jsonBytes);
    }

    /**
     * Import JSON — upload pliku
     */
    @PostMapping("/import")
    public String importBackup(@RequestParam("file") MultipartFile file) {

        if (file.isEmpty()) {
            return "redirect:/profile?importError=empty";
        }

        try {
            Long userId = userService.getCurrentUserId();
            profileBackupService.importBackup(userId, file);
        } catch (Exception e) {
            return "redirect:/profile?importError=true";
        }

        return "redirect:/profile?imported=true";
    }
}
