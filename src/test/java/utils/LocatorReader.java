package utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.openqa.selenium.By;
import java.io.IOException;
import java.io.InputStream;

public class LocatorReader {
    private static JsonNode rootNode;

    static {
        ObjectMapper mapper = new ObjectMapper();

        InputStream locatorStream = LocatorReader.class.getClassLoader().getResourceAsStream("locators.json");
        if (locatorStream == null) {
            locatorStream = LocatorReader.class.getClassLoader().getResourceAsStream("locator.json");
        }

        if (locatorStream == null) {
            System.err.println("Locator JSON dosyası resources altında bulunamadı");
        } else {
            try {
                rootNode = mapper.readTree(locatorStream);
                System.out.println("Locator JSON dosyası başarıyla hafızaya yüklendi.");
            } catch (IOException e) {
                throw new RuntimeException("Locator JSON dosyası ayrıştırılırken hata oluştu!", e);
            }
        }
    }

    public static By getBy(String elementName) {
        if (rootNode == null) {
            throw new RuntimeException("rootNode yüklenemediği için locator okunamıyor");
        }

        JsonNode foundNode = null;
        for (JsonNode node : rootNode) {
            if (node.path("name").asText().equals(elementName)) {
                foundNode = node;
                break;
            }
        }

        if (foundNode == null) {
            throw new RuntimeException("'" + elementName + "' isimli element JSON içinde yok");
        }

        String type = foundNode.path("type").asText().toLowerCase();
        String value = foundNode.path("value").asText();

        switch (type) {
            case "id":
                return By.id(value);
            case "css":
            case "cssselector":
                return By.cssSelector(value);
            case "xpath":
                return By.xpath(value);
            case "name":
                return By.name(value);
            case "classname":
                return By.className(value);
            default:
                throw new IllegalArgumentException("Desteklenmeyen locator tipi: " + type);
        }
    }
}