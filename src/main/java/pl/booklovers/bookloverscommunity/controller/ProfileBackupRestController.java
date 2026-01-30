package pl.booklovers.bookloverscommunity.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import pl.booklovers.bookloverscommunity.dto.ProfileBackupDto;
import pl.booklovers.bookloverscommunity.service.ProfileBackupService;
import pl.booklovers.bookloverscommunity.service.UserService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/profile/backup")
public class ProfileBackupRestController {

    private final ProfileBackupService profileBackupService;
    private final UserService userService;

    /**
     * GET /api/v1/profile/backup/export
     * Eksport danych profilu w formacie JSON
     */
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportBackup() throws Exception {
        Long userId = userService.getCurrentUserId();

        ProfileBackupDto dto = profileBackupService.generateBackup(userId);

        ObjectMapper mapper = new ObjectMapper();
        mapper.findAndRegisterModules();
        byte[] json = mapper.writeValueAsBytes(dto);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=profile-backup.json")
                .contentType(MediaType.APPLICATION_JSON)
                .body(json);
    }

    /**
     * POST /api/v1/profile/backup/import
     * Import danych profilu z pliku JSON
     */
    @PostMapping("/import")
    public ResponseEntity<Void> importBackup(
            @RequestParam("file") MultipartFile file
    ) throws Exception {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        Long userId = userService.getCurrentUserId();
        profileBackupService.importBackup(userId, file);

        return ResponseEntity.noContent().build();
    }
}
