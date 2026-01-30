//package pl.booklovers.bookloverscommunity.exception;
//
//import org.junit.jupiter.api.Test;
//import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
//import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
//import org.springframework.context.annotation.Import;
//import org.springframework.test.web.servlet.MockMvc;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
//
//@WebMvcTest(excludeAutoConfiguration = SecurityAutoConfiguration.class)
//@Import({GlobalExceptionHandler.class, GlobalExceptionHandlerTest.TestController.class})
//class GlobalExceptionHandlerTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @RestController
//    static class TestController {
//
//        @GetMapping("/crash")
//        public void crash() throws Exception {
//            throw new Exception("Boom");
//        }
//    }
//
//    @Test
//    void shouldReturn500() throws Exception {
//        mockMvc.perform(get("/crash"))
//                .andExpect(status().isInternalServerError());
//    }
//}
//
//
