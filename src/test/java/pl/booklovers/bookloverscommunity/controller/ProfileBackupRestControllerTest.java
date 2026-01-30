package pl.booklovers.bookloverscommunity.controller;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import org.springframework.mock.web.MockMultipartFile;

import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import pl.booklovers.bookloverscommunity.dto.ProfileBackupDto;
import pl.booklovers.bookloverscommunity.service.ProfileBackupService;
import pl.booklovers.bookloverscommunity.service.UserService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(ProfileBackupRestController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProfileBackupRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProfileBackupService profileBackupService;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    private final Long USER_ID = 1L;

    @BeforeEach
    void setup() {
        when(userService.getCurrentUserId()).thenReturn(USER_ID);
    }

    // ✅ EXPORT
    @Test
    void shouldExportBackup() throws Exception {

        ProfileBackupDto dto = new ProfileBackupDto();
        dto.setShelves(List.of());
        dto.setReviews(List.of());

        when(profileBackupService.generateBackup(USER_ID))
                .thenReturn(dto);

        mockMvc.perform(get("/api/v1/profile/backup/export"))
                .andExpect(status().isOk())
                .andExpect(header().exists(HttpHeaders.CONTENT_DISPOSITION))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verify(profileBackupService).generateBackup(USER_ID);
    }

    // ✅ IMPORT success
    @Test
    void shouldImportBackup() throws Exception {

        MockMultipartFile file =
                new MockMultipartFile(
                        "file",
                        "backup.json",
                        MediaType.APPLICATION_JSON_VALUE,
                        "{\"shelves\":[],\"reviews\":[]}".getBytes()
                );

        mockMvc.perform(multipart("/api/v1/profile/backup/import")
                        .file(file))
                .andExpect(status().isNoContent());

        verify(profileBackupService)
                .importBackup(eq(USER_ID), any());
    }

    // ✅ IMPORT empty file -> 400
    @Test
    void shouldReturnBadRequestWhenFileEmpty() throws Exception {

        MockMultipartFile empty =
                new MockMultipartFile(
                        "file",
                        "backup.json",
                        MediaType.APPLICATION_JSON_VALUE,
                        new byte[0]
                );

        mockMvc.perform(multipart("/api/v1/profile/backup/import")
                        .file(empty))
                .andExpect(status().isBadRequest());

        verify(profileBackupService, never())
                .importBackup(any(), any());
    }
}
