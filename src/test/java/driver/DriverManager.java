package driver;

import com.thoughtworks.gauge.AfterScenario;
import com.thoughtworks.gauge.BeforeScenario;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class DriverManager {

    private static final ThreadLocal<WebDriver> driverThread = new ThreadLocal<>();

    public static WebDriver getDriver() {
        return driverThread.get();
    }

    public static WebDriverWait getWait() {
        // Tip dönüşümüyle uğraşmadan doğrudan int olarak alıyoruz
        int explicitWaitTime = ConfigReader.getInt("explicitWait");
        return new WebDriverWait(getDriver(), Duration.ofSeconds(explicitWaitTime));
    }

    @BeforeScenario
    public void initializeDriver() {
        // Tarayıcı tipini json'dan oku (Gelecekte firefox/edge desteği eklemek istersen diye hazır)
        String browserType = ConfigReader.get("browser");

        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();

        // Bildirimleri ve kimlik doğrulama pencerelerini kapatma ayarları
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("profile.default_content_setting_values.notifications", 2);
        prefs.put("credentials_enable_service", false);
        options.setExperimentalOption("prefs", prefs);

        // Standart Chrome Argümanları
        options.addArguments("--start-maximized");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-gpu");
        options.addArguments("--disable-blink-features=AutomationControlled");

        // Headless (Arka planda çalıştırma) kontrolü config.json'dan okunuyor
        if (ConfigReader.getBoolean("headless")) {
            options.addArguments("--headless=new");
        }

        WebDriver driver = new ChromeDriver(options);

        // Anti-Bot / WebDriver izini gizleme simülasyonu
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("Object.defineProperty(navigator, 'webdriver', {get: () => undefined})");

        // JSON'dan milisaniye/saniye değerlerini güvenle çekiyoruz
        int implicitWaitTime = ConfigReader.getInt("implicitWait");
        int pageLoadTimeoutTime = ConfigReader.getInt("pageLoadTimeout");

        // Süre atamaları düzeltildi
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWaitTime));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadTimeoutTime));

        driverThread.set(driver);
        System.out.println(">> Sürücü Başarıyla Ayağa Kalktı. Tarayıcı: " + browserType + " | Thread ID: " + Thread.currentThread().getId());
    }

    @AfterScenario
    public void quitDriver() {
        if (getDriver() != null) {
            getDriver().quit();
            driverThread.remove();
            System.out.println(">> Sürücü Kapatıldı ve Thread Temizlendi. Thread ID: " + Thread.currentThread().getId());
        }
    }
}