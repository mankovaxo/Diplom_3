package tests;

import api.AuthApi;
import data.User;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import pages.LoginPage;
import pages.MainPage;
import user.UserGenerator;
import utils.BrowserFactory;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginTest {

    private static final String BASE_URL = "https://stellarburgers.nomoreparties.site/";
    private static final String REGISTER_URL = BASE_URL + "register";

    private WebDriver driver;
    private MainPage mainPage;
    private LoginPage loginPage;
    private User user;
    private String accessToken;

    @BeforeEach
    public void setUp() {
        driver = BrowserFactory.getDriver();
        mainPage = new MainPage(driver);
        loginPage = new LoginPage(driver);
        user = UserGenerator.getValidUser();
        var response = AuthApi.registerUser(user);
        accessToken = response.then().extract().path("accessToken");
    }

    @Test
    @DisplayName("Вход по кнопке 'Войти в аккаунт'")
    @Description("Тест проверяет вход через кнопку 'Войти в аккаунт' на главной странице")
    void loginViaMainPageButtonTest() {
        driver.get(REGISTER_URL);
        loginPage.clickLoginLink();
        loginPage.login(user.getEmail(), user.getPassword());
        mainPage.waitForUrlToBeBase();
        assertTrue(mainPage.isBunsActiveByDefault(), "Главная страница не отображается после входа");
    }

    @Test
    @DisplayName("Вход через кнопку 'Личный кабинет'")
    @Description("Тест проверяет вход через кнопку 'Личный кабинет' в хедере")
    void loginViaPersonalAccountButtonTest() {
        mainPage.open();
        mainPage.clickPersonalAccountButton();
        loginPage.login(user.getEmail(), user.getPassword());
        mainPage.waitForUrlToBeBase();
        assertTrue(mainPage.isBunsActiveByDefault(), "Главная страница не отображается после входа");
    }

    @Test
    @DisplayName("Вход через ссылку в форме регистрации")
    @Description("Тест проверяет вход через ссылку 'Войти' на странице регистрации")
    void loginViaRegistrationFormLinkTest() {
        driver.get(REGISTER_URL);
        loginPage.waitForUrlContainsRegister();
        loginPage.clickLoginLink();
        loginPage.login(user.getEmail(), user.getPassword());
        mainPage.waitForUrlToBeBase();
        assertTrue(mainPage.isBunsActiveByDefault(), "Главная страница не отображается после входа");
    }

    @Test
    @DisplayName("Вход через ссылку в форме восстановления пароля")
    @Description("Тест проверяет вход через ссылку 'Войти' на странице восстановления пароля")
    void loginViaPasswordRecoveryFormLinkTest() {
        loginPage.open();
        loginPage.clickRestorePasswordLink();
        driver.navigate().back();
        loginPage.login(user.getEmail(), user.getPassword());
        mainPage.waitForUrlToBeBase();
        assertTrue(mainPage.isBunsActiveByDefault(), "Главная страница не отображается после входа");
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