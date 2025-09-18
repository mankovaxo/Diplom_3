package tests;

import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import pages.MainPage;
import utils.BrowserFactory;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ConstructorTest {  // В JUnit 5 класс может быть package-private

    private WebDriver driver;
    private MainPage mainPage;

    @BeforeEach
    public void setUp() {
        driver = BrowserFactory.getDriver();
        mainPage = new MainPage(driver);
        mainPage.open();
    }

    @Test
    @DisplayName("Переход к разделу Соусы")
    @Description("Тест проверяет успешность перехода к разделу 'Соусы'")
    void switchToSaucesSectionTest() {
        mainPage.clickSaucesSection();
        assertTrue(mainPage.isSaucesActive(), "Вкладка Соусы не активна");
    }

    @Test
    @DisplayName("Переход к разделу Начинки")
    @Description("Тест проверяет успешность перехода к разделу 'Начинки'")
    void switchToFillingsSectionTest() {
        mainPage.clickFillingsSection();
        assertTrue(mainPage.isFillingsActive(), "Вкладка Начинки не активна");
    }

    @Test
    @DisplayName("Переход к разделу Булки")
    @Description("Тест проверяет успешность перехода к разделу Булки после переключения")
    void switchToBunsSectionTest() {
        assertTrue(mainPage.isBunsActiveByDefault(), "Вкладка Булки не активна по умолчанию");
        mainPage.clickFillingsSection();
        assertTrue(mainPage.isFillingsActive(), "Вкладка Начинки не активна");
        mainPage.clickBunsSection();
        assertTrue(mainPage.isBunsActive(), "Вкладка Булки не активна после переключения");
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}