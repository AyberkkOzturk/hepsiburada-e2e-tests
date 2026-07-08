package utils;

import driver.DriverManager;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

public class AutomationUtils {


    private static WebDriver getDriver() {
        return DriverManager.getDriver();
    }

    private static WebDriverWait getWait() {
        return new WebDriverWait(getDriver(), Duration.ofSeconds(15));
    }

    public static void click(String elementName) {
        By by = LocatorReader.getBy(elementName);
        getWait().until(ExpectedConditions.elementToBeClickable(by)).click();
    }

    public static void hoverOverElement(String elementName) {
        By by = LocatorReader.getBy(elementName);
        WebElement element = getWait().until(ExpectedConditions.visibilityOfElementLocated(by));
        new Actions(getDriver()).moveToElement(element).perform();
    }

    public static void scrollToElement(String elementName) {
        By by = LocatorReader.getBy(elementName);
        WebElement element = getWait().until(ExpectedConditions.presenceOfElementLocated(by));
        ((JavascriptExecutor) getDriver()).executeScript("arguments[0].scrollIntoView({behavior: 'instant', block: 'center'});", element);
        getWait().until(ExpectedConditions.elementToBeClickable(by));
    }

    public static void waitForPageToLoad(String elementName) {
        By locator = LocatorReader.getBy(elementName);

        getWait().until(ExpectedConditions.visibilityOfElementLocated(locator));
    }


    public static void clickElementInsideShadowDOM(String hostElementName, String innerButtonName) {
        try {
            By hostLocator = LocatorReader.getBy(hostElementName);
            By innerLocator = LocatorReader.getBy(innerButtonName);

            WebDriverWait shadowWait = new WebDriverWait(getDriver(), Duration.ofSeconds(10));
            WebElement shadowHost = shadowWait.until(ExpectedConditions.presenceOfElementLocated(hostLocator));

            shadowWait.until(d -> shadowHost.getShadowRoot() != null);
            SearchContext shadowRoot = shadowHost.getShadowRoot();

            WebElement innerButton = shadowRoot.findElement(innerLocator);

            ((JavascriptExecutor) getDriver()).executeScript("arguments[0].click();", innerButton);

        } catch (Exception e) {
            System.out.println("[" + hostElementName + "] Element yüklenmedi" + e.getMessage());
        }
    }

    public static String getElementText(String elementName) {
        By by = LocatorReader.getBy(elementName);
        getWait().until(ExpectedConditions.visibilityOfElementLocated(by));

        getWait().until(driver -> {
            String text = driver.findElement(by).getText();
            return text != null && !text.trim().isEmpty();
        });

        WebElement element = getDriver().findElement(by);
        String text = element.getText().trim();
        System.out.println("[" + elementName + "] elementinden okunan metin: '" + text + "'");
        return text;
    }

    public static void hoverAndClick(String hoverElementName, String clickElementName) {
        hoverOverElement(hoverElementName);

        click(clickElementName);

    }


    public static void searchForProduct(String keyword) {
        By searchBarInput = LocatorReader.getBy("searchInput");
        WebDriverWait nativeWait = new WebDriverWait(getDriver(), Duration.ofSeconds(20));
        JavascriptExecutor js = (JavascriptExecutor) getDriver();

        String setValueScript =
                "const el = arguments[0], val = arguments[1];" +
                        "const setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;" +
                        "setter.call(el, val);" +
                        "el.dispatchEvent(new Event('input', { bubbles: true }));";

        int attempts = 0;
        while (true) {
            attempts++;
            try {
                WebElement searchBox = nativeWait.until(
                        ExpectedConditions.visibilityOfElementLocated(searchBarInput));

                js.executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].focus();", searchBox);
                js.executeScript(setValueScript, searchBox, keyword);

                new Actions(getDriver()).sendKeys(Keys.ENTER).perform();

                nativeWait.until(ExpectedConditions.urlContains("ara"));
                return;
            } catch (Exception e) {
                if (attempts >= 3) {
                    throw new RuntimeException(
                            "Arama kutusuna yazılamadı (" + attempts + " deneme): " + e.getMessage(), e);
                }
                LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(700));
            }
        }
    }


    public static void sendKeysWithNativeActions(String elementName, String textValue) {
        By by = LocatorReader.getBy(elementName);
        WebElement element = getWait().until(ExpectedConditions.elementToBeClickable(by));
        element.clear();

        Actions actions = new Actions(getDriver());
        actions.moveToElement(element).click().perform();

        java.util.Random random = new java.util.Random();
        for (char ch : textValue.toCharArray()) {
            actions.sendKeys(String.valueOf(ch)).perform();
            long randomDelay = 60 + random.nextInt(120);
            LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(randomDelay));
        }
    }



    public static void verifySearchResultContainsKeyword(String elementName, String expectedKeyword) {
        By locator = LocatorReader.getBy(elementName);
        WebDriverWait nativeWait = new WebDriverWait(getDriver(), Duration.ofSeconds(20));

        WebElement element = nativeWait.until(ExpectedConditions.visibilityOfElementLocated(locator));

        // Metin dolana kadar bekle (boş render anını yakalamamak için)
        nativeWait.until(d -> !d.findElement(locator).getText().trim().isEmpty());

        String actualText = getDriver().findElement(locator).getText().trim();
        System.out.println("[" + elementName + "] okunan özet: '" + actualText + "'");

        Assertions.assertTrue(
                actualText.toLowerCase().contains(expectedKeyword.toLowerCase()),
                "Arama sonucu özeti aranan kelimeyi içermiyor!\n" +
                        "Beklenen kelime: " + expectedKeyword + "\nOkunan metin: " + actualText
        );
    }

    public static void clickAndVerifyToastWithOptionalPopup(String actionElementName, String optionalPopupName, String toastElementName) {
        WebDriverWait wait = new WebDriverWait(getDriver(), Duration.ofSeconds(15));
        Actions actions = new Actions(getDriver());
        JavascriptExecutor js = (JavascriptExecutor) getDriver();

        By actionLocator = LocatorReader.getBy(actionElementName);
        WebElement actionBtn = wait.until(ExpectedConditions.elementToBeClickable(actionLocator));
        actions.moveToElement(actionBtn).click().perform();

        try {
            By popupLocator = LocatorReader.getBy(optionalPopupName);

            WebDriverWait popupWait = new WebDriverWait(getDriver(), Duration.ofSeconds(3));
            WebElement popupBtn = popupWait.until(ExpectedConditions.visibilityOfElementLocated(popupLocator));

            popupWait.until(ExpectedConditions.elementToBeClickable(popupBtn));
            popupBtn.click();
        } catch (Exception e) {
        }

        By toastLocator = LocatorReader.getBy(toastElementName);
        WebElement toastElement = wait.until(ExpectedConditions.visibilityOfElementLocated(toastLocator));
        System.out.println("Toast mesajı başarıyla yakalandı: '" + toastElement.getText().trim() + "'");

        getDriver().navigate().refresh();
        wait.until(webDriver -> js.executeScript("return document.readyState").equals("complete"));
    }

    public static void clickWithActions(String elementName) {
        WebDriverWait wait = new WebDriverWait(getDriver(), Duration.ofSeconds(15));
        By locator = LocatorReader.getBy(elementName);

        try {
            WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));

            wait.until(ExpectedConditions.elementToBeClickable(element));

            new Actions(getDriver()).moveToElement(element).click().perform();
        } catch (Exception e) {
            Assertions.fail("[" + elementName + "] butonuna tıklanırken bir sorun oluştu" + e.getMessage());
        }
    }
    public static void basketCheck(String expectedTitle) {
        WebDriverWait wait = new WebDriverWait(getDriver(), Duration.ofSeconds(15));

        By basketValue = LocatorReader.getBy("ProductValue");
        WebElement basketBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(basketValue));
        int basket = Integer.parseInt(basketBtn.getAttribute("value"));
        Assertions.assertTrue(basket > 0, "Sepet boş veya ürün adedi artmadı!");

        By basketTitleLocator = LocatorReader.getBy("basketProductTitle");
        WebElement basketTitleElement = wait.until(ExpectedConditions.visibilityOfElementLocated(basketTitleLocator));
        String basketProductTitle = basketTitleElement.getText().trim();



        Assertions.assertTrue(
                basketProductTitle.toLowerCase().contains(expectedTitle.toLowerCase()) ||
                        expectedTitle.toLowerCase().contains(basketProductTitle.toLowerCase()),
                "Sepetteki ürün başlığı ile eklenen ürün başlığı eşleşmiyor!\n" +
                        "Beklenen: " + expectedTitle + "\nSepetteki: " + basketProductTitle
        );
    }
    public static void deleteItemAndVerifyMessage(String deleteBtnName, String confirmBtnName, String messageElementName, String expectedConfigKey) {
        WebDriverWait wait = new WebDriverWait(getDriver(), Duration.ofSeconds(15));

        By deleteBtnLocator = LocatorReader.getBy(deleteBtnName);
        wait.until(ExpectedConditions.elementToBeClickable(deleteBtnLocator)).click();

        By confirmBtnLocator = LocatorReader.getBy(confirmBtnName);
        wait.until(ExpectedConditions.elementToBeClickable(confirmBtnLocator)).click();

        By messageLocator = LocatorReader.getBy(messageElementName);
        WebElement messageElement = wait.until(ExpectedConditions.visibilityOfElementLocated(messageLocator));
        String actualMessage = messageElement.getText().trim().replace("\n", " ");

        String expectedMessage = ConfigReader.get(expectedConfigKey).trim().replace("\n", " ");



        Assertions.assertEquals(expectedMessage, actualMessage,
                " [" + messageElementName + "] alanındaki mesaj eşleşmedi");

    }
}