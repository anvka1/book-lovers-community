package pl.booklovers.bookloverscommunity.e2e;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.By;

import static org.junit.jupiter.api.Assertions.assertTrue;
@Disabled
class LoginE2ETest {

    private WebDriver driver;

    @BeforeEach
    void setup() {

        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
    }

    @AfterEach
    void tearDown() {
        driver.quit();
    }

    @Test
    void shouldOpenLoginPage() {

        driver.get("http://localhost:8080/login");

        Assertions.assertNotNull(
                driver.findElement(By.name("username"))
        );
    }
}

