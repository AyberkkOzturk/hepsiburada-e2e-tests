package utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;

public class ConfigReader {
    private static JsonNode jsonNode;

    static {
        try {
            ObjectMapper mapper = new ObjectMapper();

            // config.json'ı classpath (resources) üzerinden oku - LocatorReader ile aynı mantık
            InputStream configStream = ConfigReader.class.getClassLoader().getResourceAsStream("config.json");

            if (configStream == null) {
                System.err.println(">> config.json dosyası resources altında bulunamadı!");
            } else {
                jsonNode = mapper.readTree(configStream);
                System.out.println(">> ConfigReader: config.json başarıyla hafızaya yüklendi.");
            }

        } catch (Exception e) {
            System.err.println(">> Yapılandırma JSON dosyası okunurken kritik hata oluştu!");
            e.printStackTrace();
        }
    }

    // String değerleri okumak için
    public static String get(String key) {
        if (jsonNode != null && jsonNode.has(key)) {
            return jsonNode.get(key).asText();
        }
        return null;
    }

    // Sayısal değerleri int olarak okumak için
    public static int getInt(String key) {
        if (jsonNode != null && jsonNode.has(key)) {
            return jsonNode.get(key).asInt();
        }
        return 0;
    }

    // Boolean değerleri okumak için
    public static boolean getBoolean(String key) {
        if (jsonNode != null && jsonNode.has(key)) {
            return jsonNode.get(key).asBoolean();
        }
        return false;
    }
}