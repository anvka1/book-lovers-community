package pl.booklovers.bookloverscommunity.controller.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import pl.booklovers.bookloverscommunity.dto.ProfileBackupDto;
import pl.booklovers.bookloverscommunity.service.ProfileBackupService;
import pl.booklovers.bookloverscommunity.service.UserService;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProfileBackupWebController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProfileBackupWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProfileBackupService profileBackupService;

    @MockBean
    private UserService userService;

    // ⭐ EXPORT TEST
    @Test
    void shouldExportBackup() throws Exception {

        when(userService.getCurrentUserId()).thenReturn(1L);
        when(profileBackupService.generateBackup(1L))
                .thenReturn(new ProfileBackupDto());

        mockMvc.perform(get("/profile/export/json"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition",
                        "attachment; filename=backup.json"))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verify(profileBackupService).generateBackup(1L);
    }

    // ⭐ EMPTY FILE TEST
    @Test
    void shouldRedirectWhenFileEmpty() throws Exception {

        MockMultipartFile emptyFile =
                new MockMultipartFile("file", new byte[0]);

        mockMvc.perform(multipart("/profile/import")
                        .file(emptyFile))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile?importError=empty"));

        verifyNoInteractions(profileBackupService);
    }

    // ⭐ SUCCESS IMPORT
    @Test
    void shouldImportBackup() throws Exception {

        MockMultipartFile file =
                new MockMultipartFile(
                        "file",
                        "backup.json",
                        MediaType.APPLICATION_JSON_VALUE,
                        "{}".getBytes()
                );

        when(userService.getCurrentUserId()).thenReturn(1L);

        mockMvc.perform(multipart("/profile/import")
                        .file(file))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile?imported=true"));

        verify(profileBackupService)
                .importBackup(eq(1L), any());
    }

    // ⭐ IMPORT ERROR
    @Test
    void shouldRedirectWhenImportFails() throws Exception {

        MockMultipartFile file =
                new MockMultipartFile(
                        "file",
                        "backup.json",
                        MediaType.APPLICATION_JSON_VALUE,
                        "{}".getBytes()
                );

        when(userService.getCurrentUserId()).thenReturn(1L);
        doThrow(new RuntimeException())
                .when(profileBackupService)
                .importBackup(eq(1L), any());

        mockMvc.perform(multipart("/profile/import")
                        .file(file))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile?importError=true"));
    }
}
