package utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import io.github.bonigarcia.wdm.config.DriverManagerType;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

public class BrowserFactory {
    private static final Properties properties = new Properties();
    private static final String DRIVERS_CACHE_DIR = "drivers_cache";
    private static final int DRIVER_SETUP_TIMEOUT_SEC = 120;

    static {
        // Настройка системы перед инициализацией
        System.setProperty("webdriver.http.factory", "jdk-http-client");
        System.setProperty("wdm.sslProtocol", "TLSv1.2");
        System.setProperty("wdm.gitHubToken", ""); // Можно добавить токен для увеличения лимитов

        // Создаем директорию для кеша драйверов, если её нет
        try {
            Files.createDirectories(Paths.get(DRIVERS_CACHE_DIR));
        } catch (IOException e) {
            System.err.println("Failed to create drivers cache directory: " + e.getMessage());
        }
    }

    public static WebDriver getDriver() {
        String browser = System.getProperty("browser", "chrome").toLowerCase();

        WebDriver driver;
        switch (browser) {
            case "firefox":
                driver = setupFirefox();
                break;
            case "edge":
                driver = setupEdge();
                break;
            case "chrome":
            default:
                driver = setupChrome();
        }

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().window().maximize();
        return driver;
    }

    private static WebDriver setupChrome() {
        try {
            WebDriverManager.getInstance(DriverManagerType.CHROME)
                    .cachePath(DRIVERS_CACHE_DIR)
                    .avoidBrowserDetection()
                    .avoidOutputTree()
                    .timeout(DRIVER_SETUP_TIMEOUT_SEC)
                    .setup();

            ChromeOptions options = new ChromeOptions();
            options.addArguments(
                    "--remote-allow-origins=*",
                    "--disable-dev-shm-usage",
                    "--no-sandbox",
                    "--disable-blink-features=AutomationControlled",
                    "--disable-extensions",
                    "--disable-gpu",
                    "--window-size=1920,1080"
            );

            // Для CI/CD можно добавить headless режим
            if (Boolean.parseBoolean(System.getProperty("headless", "false"))) {
                options.addArguments("--headless=new");
            }

            return new ChromeDriver(options);
        } catch (Exception e) {
            System.err.println("Chrome setup failed, trying fallback...");
            return chromeFallback();
        }
    }

    private static WebDriver chromeFallback() {
        try {
            // Попытка использовать системный ChromeDriver
            System.setProperty("webdriver.chrome.driver", System.getenv("CHROMEWEBDRIVER") + "/chromedriver");
            return new ChromeDriver();
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize ChromeDriver after fallback", e);
        }
    }

    private static WebDriver setupFirefox() {
        WebDriverManager.getInstance(DriverManagerType.FIREFOX)
                .cachePath(DRIVERS_CACHE_DIR)
                .timeout(DRIVER_SETUP_TIMEOUT_SEC)
                .setup();

        FirefoxOptions options = new FirefoxOptions();
        options.addArguments("--width=1920", "--height=1080");

        if (Boolean.parseBoolean(System.getProperty("headless", "false"))) {
            options.addArguments("--headless");
        }

        return new FirefoxDriver(options);
    }

    private static WebDriver setupEdge() {
        WebDriverManager.getInstance(DriverManagerType.EDGE)
                .cachePath(DRIVERS_CACHE_DIR)
                .timeout(DRIVER_SETUP_TIMEOUT_SEC)
                .setup();

        EdgeOptions options = new EdgeOptions();
        options.addArguments(
                "--remote-allow-origins=*",
                "--disable-dev-shm-usage",
                "--no-sandbox",
                "--disable-blink-features=AutomationControlled"
        );

        if (Boolean.parseBoolean(System.getProperty("headless", "false"))) {
            options.addArguments("--headless=new");
        }

        return new EdgeDriver(options);
    }

    // Утилиты для работы с конфигурацией
    private static String getProperty(String key, String defaultValue) {
        if (properties.isEmpty()) {
            try (InputStream input = BrowserFactory.class.getClassLoader()
                    .getResourceAsStream("config.properties")) {
                if (input != null) {
                    properties.load(input);
                }
            } catch (IOException ex) {
                System.err.println("Error reading config.properties: " + ex.getMessage());
            }
        }
        return properties.getProperty(key, defaultValue);
    }
}