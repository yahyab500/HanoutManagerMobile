
//Lit database.properties

package config;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class AppConfig {

    private static AppConfig instance;
    private final Properties properties = new Properties();

    private AppConfig() {
        // Chemin RELATIF : le backend est autonome dans le projet HanoutManagerMobile.
        // On cherche d'abord depuis le dossier backend/, puis depuis la racine du projet.
        File configFile = new File("config/database.properties");
        if (!configFile.exists()) {
            configFile = new File("backend/config/database.properties");
        }

        try (FileInputStream fis = new FileInputStream(configFile)) {
            properties.load(fis);
            System.out.println("✓ Configuration chargée depuis " + configFile.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("✗ Erreur chargement config (" + configFile.getAbsolutePath() + ") : " + e.getMessage());
        }
    }

    public static AppConfig getInstance() {
        if (instance == null) {
            instance = new AppConfig();
        }
        return instance;
    }

    public String get(String key) {
        return properties.getProperty(key);
    }

    public int getInt(String key, int defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) return defaultValue;
        return Integer.parseInt(value.trim());
    }
}