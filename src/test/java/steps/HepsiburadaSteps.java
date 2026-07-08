package steps;

import com.thoughtworks.gauge.Step;
import org.junit.jupiter.api.Assertions;
import utils.AutomationUtils;
import utils.ConfigReader;

import static driver.DriverManager.getDriver;

public class HepsiburadaSteps {

    private String detailPageProductTitle = "";


    @Step("Hepsiburada <urlKey> adresine git")
    public void navigateToHepsiburada(String urlKey) {
        String url = ConfigReader.get(urlKey);
        getDriver().get(url);
        AutomationUtils.waitForPageToLoad("myAccountSection");
        AutomationUtils.clickElementInsideShadowDOM("cookieShadowHost", "cookieAcceptBtn");
    }

    @Step("Giriş yap menüsünden giriş ekranına geçiş yap")
    public void navigateToLoginScreen() {
        AutomationUtils.hoverAndClick("myAccountSection", "loginDropdownButton");
        AutomationUtils.clickElementInsideShadowDOM("cookieShadowHost", "cookieAcceptBtn");
    }
    @Step("Giriş ekranındaki email alanına <email> anahtarini doldur")
    public void enterEmail(String emailKey) {
        String dynamicEmail = ConfigReader.get(emailKey);
        System.out.println(">> JSON'dan Okunan Email: " + dynamicEmail);
        AutomationUtils.sendKeysWithNativeActions("emailInput", dynamicEmail);
    }

    @Step("Giriş ekranındaki password alanına <password> anahtarini doldur")
    public void enterPassword(String passwordKey) {
        String dynamicPassword = ConfigReader.get(passwordKey);
        AutomationUtils.sendKeysWithNativeActions("passwordInput", dynamicPassword);
    }

    @Step("Giriş formundaki submit butonuna tıkla")
    public void clickLoginSubmit() {
        AutomationUtils.scrollToElement("loginSubmitButton");
        AutomationUtils.click("loginSubmitButton");
    }

    @Step("Profil alanında giriş başarısını kontrol et")
    public void verifyLoginSuccess() {
        String expectedText = "Hesabım";
        String actualText = AutomationUtils.getElementText("myAccountSpan");
        Assertions.assertTrue(
                actualText.contains(expectedText),
                "Giriş doğrulaması başarısız!"
        );
    }

    @Step("Arama menüsüne <keywordKey> anahtarını yaz ve Enter'a bas")
    public void searchProduct(String keywordKey) {
        String keyword = ConfigReader.get(keywordKey);
        AutomationUtils.searchForProduct(keyword);
    }

    @Step("Arama sonuçlarının <keyword> için listelendiğini doğrula ve 2. satır 1. sütundaki ürüne tıkla")
    public void clickTargetProduct(String keyword) {
        String keywordk = ConfigReader.get(keyword);
        AutomationUtils.verifySearchResultContainsKeyword("searchResultSummary", keywordk);

        AutomationUtils.scrollToElement("quickAddToBasketBtn");
    }

    @Step("Ürünü sepete ekle ve sepete git")
    public void addProductToBasketAndGo() {
        detailPageProductTitle = AutomationUtils.getElementText("targetProductTitle");

        AutomationUtils.clickAndVerifyToastWithOptionalPopup(
                "quickAddToBasketBtn",
                "variantAddBtn",
                "basketToastMessage"
        );
        AutomationUtils.clickWithActions("BasketButton");
    }

    @Step("Ürünün başarıyla sepete eklendiğini doğrula")
    public void verifyProductInBasket() {
        AutomationUtils.basketCheck(detailPageProductTitle);
    }

    @Step("Ürünü sepetten <expectedMessageKey> mesajıyla çıkart ve sepetin boş olduğunu doğrula")
    public void removeProductAndVerifyEmpty(String expectedMessageKey) {
        AutomationUtils.clickElementInsideShadowDOM("cookieShadowHost", "cookieAcceptBtn");

        AutomationUtils.deleteItemAndVerifyMessage(
                "basketDeleteBtn",
                "basketDeleteConfirmBtn",
                "emptyBasketMessage",
                expectedMessageKey
        );
    }

}