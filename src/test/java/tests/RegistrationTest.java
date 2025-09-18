package tests;

import api.AuthApi;
import data.User;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import pages.RegistrationPage;
import user.UserGenerator;
import utils.BrowserFactory;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RegistrationTest {

    private static final String BASE_URL = "https://stellarburgers.nomoreparties.site/";
    private static final String REGISTER_URL = BASE_URL + "register";

    private WebDriver driver;
    private RegistrationPage registrationPage;
    private String accessToken;

    @BeforeEach
    public void setUp() {
        driver = BrowserFactory.getDriver();
        registrationPage = new RegistrationPage(driver);
        registrationPage.open();
    }

    @Test
    @DisplayName("Успешная регистрация")
    @Description("Тест проверяет успешную регистрацию пользователя с валидными данными")
    void successfulRegistrationTest() {
        User user = UserGenerator.getValidUser();
        registrationPage.register(user.getName(), user.getEmail(), user.getPassword());
        registrationPage.waitForRedirectToLogin();
        accessToken = AuthApi.loginUser(user)
                .then()
                .extract()
                .path("accessToken");
    }

    @Test
    @DisplayName("Ошибка при регистрации с коротким паролем")
    @Description("Тест проверяет отображение ошибки при регистрации с паролем короче 6 символов")
    void registrationWithShortPasswordTest() {
        User user = UserGenerator.getUserWithShortPassword();
        registrationPage.register(user.getName(), user.getEmail(), user.getPassword());
        assertTrue(registrationPage.isPasswordErrorDisplayed(), "Ошибка о коротком пароле не отображается");
    }

    @AfterEach
    public void tearDown() {
        try {
            if (accessToken != null) {
                AuthApi.deleteUser(accessToken);
            }
        } catch (Exception e) {
            System.out.println("Ошибка очистки: " + e.getMessage());
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }
}