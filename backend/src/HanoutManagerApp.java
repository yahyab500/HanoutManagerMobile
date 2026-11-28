

import config.AppConfig;
import config.DatabaseConfig;
import server.HTTPServer;
import util.Constants;

public class HanoutManagerApp {

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════╗");
        System.out.println("║       HANOUT MANAGER             ║");
        System.out.println("║   Système de gestion épicerie    ║");
        System.out.println("╚══════════════════════════════════╝");

        // 1. Charger configuration
        AppConfig.getInstance();
        System.out.println("✓ Configuration chargée");

        // 2. Tester connexion BD
        boolean connected = DatabaseConfig.getInstance().testConnection();
        if (!connected) {
            System.err.println("✗ Impossible de se connecter à la BD. Arrêt.");
            return;
        }

        // 3. Démarrer le serveur HTTP
        HTTPServer server = new HTTPServer(Constants.PORT);
        server.start();
    }
}
