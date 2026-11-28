// ============================================
// HTTPServer.java
// ============================================
// Version adaptée pour le client Android (HanoutManagerMobile) :
//  - lecture du body en OCTETS (UTF-8) : les accents (é, è, ç...) ne bloquent plus la lecture
//  - réponse encodée explicitement en UTF-8, Content-Length exact
//  - en-tête "Connection: close" : le client (OkHttp) ne tente pas de réutiliser la socket
//  - décodage des paramètres d'URL (?nom=Fatima%20B -> "Fatima B")
//  - affichage des adresses IP du PC au démarrage (pour configurer l'appli Android)
package server;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;

public class HTTPServer {

    private final int port;
    private final Router router;
    private boolean running;

    public HTTPServer(int port) {
        this.port   = port;
        this.router = new Router();
    }

    // ============================================
    // DEMARRER LE SERVEUR
    // ============================================
    public void start() {
        running = true;

        // Écoute explicitement sur toutes les interfaces IPv4 (0.0.0.0)
        try (ServerSocket serverSocket = new ServerSocket(port, 50, InetAddress.getByName("0.0.0.0"))) {

            System.out.println("✓ HanoutManager démarré sur le port " + port);
            System.out.println("  → Depuis ce PC          : http://localhost:" + port + "/");
            System.out.println("  → Émulateur Android     : http://10.0.2.2:" + port + "/");
            printLanAddresses();

            while (running) {
                Socket clientSocket = serverSocket.accept();
                new Thread(() -> handleClient(clientSocket)).start();
            }

        } catch (IOException e) {
            System.err.println("✗ Erreur serveur : " + e.getMessage());
        }
    }

    // Affiche les IP locales (téléphone réel sur le même Wi-Fi)
    private void printLanAddresses() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) continue;
                Enumeration<InetAddress> addresses = ni.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (addr instanceof Inet4Address) {
                        System.out.println("  → Téléphone (même Wi-Fi) : http://"
                                + addr.getHostAddress() + ":" + port + "/   [" + ni.getDisplayName() + "]");
                    }
                }
            }
        } catch (SocketException ignored) {
            // pas bloquant
        }
    }

    // ============================================
    // TRAITER UNE REQUETE
    // ============================================
    private void handleClient(Socket clientSocket) {
        try (Socket socket = clientSocket;
             InputStream in = new BufferedInputStream(socket.getInputStream());
             OutputStream out = socket.getOutputStream()) {

            // ── 1. Première ligne : "GET /api/produits HTTP/1.1" ──
            String requestLine = readLine(in);
            if (requestLine == null || requestLine.isEmpty()) return;

            System.out.println("→ " + requestLine);

            String[] parts = requestLine.split("\\s+");
            if (parts.length < 2) return;
            String method   = parts[0];
            String fullPath = parts[1];

            // ── 2. Séparer path et query string ──
            String path        = fullPath;
            String queryString = "";
            int q = fullPath.indexOf('?');
            if (q >= 0) {
                path        = fullPath.substring(0, q);
                queryString = fullPath.substring(q + 1);
            }

            // ── 3. Headers ──
            int contentLength = 0;
            String headerLine;
            while ((headerLine = readLine(in)) != null && !headerLine.isEmpty()) {
                if (headerLine.toLowerCase().startsWith("content-length:")) {
                    contentLength = Integer.parseInt(
                            headerLine.substring(headerLine.indexOf(':') + 1).trim());
                }
            }

            // ── 4. Body : on lit exactement contentLength OCTETS puis on décode en UTF-8 ──
            String body = "";
            if (contentLength > 0) {
                byte[] bodyBytes = new byte[contentLength];
                int totalRead = 0;
                while (totalRead < contentLength) {
                    int read = in.read(bodyBytes, totalRead, contentLength - totalRead);
                    if (read == -1) break;
                    totalRead += read;
                }
                body = new String(bodyBytes, 0, totalRead, StandardCharsets.UTF_8);
            }

            // ── 5. OPTIONS (CORS pour le navigateur) ──
            if (method.equalsIgnoreCase("OPTIONS")) {
                sendOptionsResponse(out);
                return;
            }

            // ── 6. Construire la requête ──
            HanoutRequest request = new HanoutRequest();
            request.setMethod(method);
            request.setPath(path);
            request.setBody(body);

            if (!queryString.isEmpty()) {
                for (String param : queryString.split("&")) {
                    String[] kv = param.split("=", 2);
                    if (kv.length == 2) {
                        request.setQueryParam(decode(kv[0]), decode(kv[1]));
                    }
                }
            }

            // ── 7. Router → controller ──
            String jsonResponse;
            try {
                jsonResponse = router.route(request);
            } catch (Exception e) {
                // Évite que le client reste sans réponse en cas d'erreur inattendue
                System.err.println("✗ Erreur inattendue : " + e);
                jsonResponse = "{\"status\":500,\"message\":\"Erreur serveur : "
                        + String.valueOf(e.getMessage()).replace("\\", "\\\\").replace("\"", "\\\"")
                        + "\"}";
            }

            // ── 8. Réponse ──
            sendResponse(out, jsonResponse);

        } catch (IOException e) {
            System.err.println("✗ Erreur client : " + e.getMessage());
        }
    }

    // Lit une ligne terminée par \r\n (ou \n) directement en octets
    private String readLine(InputStream in) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int b;
        while ((b = in.read()) != -1) {
            if (b == '\n') break;
            if (b != '\r') buffer.write(b);
        }
        if (b == -1 && buffer.size() == 0) return null;
        return buffer.toString(StandardCharsets.UTF_8.name());
    }

    private String decode(String value) {
        try {
            return URLDecoder.decode(value, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            return value;
        }
    }

    // ============================================
    // REPONSE OPTIONS (CORS)
    // ============================================
    private void sendOptionsResponse(OutputStream out) throws IOException {
        String headers = "HTTP/1.1 204 No Content\r\n"
                + "Access-Control-Allow-Origin: *\r\n"
                + "Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS\r\n"
                + "Access-Control-Allow-Headers: Content-Type\r\n"
                + "Access-Control-Max-Age: 86400\r\n"
                + "Connection: close\r\n"
                + "\r\n";
        out.write(headers.getBytes(StandardCharsets.UTF_8));
        out.flush();
    }

    // ============================================
    // ENVOYER REPONSE HTTP
    // ============================================
    private void sendResponse(OutputStream out, String jsonBody) throws IOException {
        byte[] bodyBytes = jsonBody.getBytes(StandardCharsets.UTF_8);
        String headers = "HTTP/1.1 200 OK\r\n"
                + "Content-Type: application/json; charset=UTF-8\r\n"
                + "Access-Control-Allow-Origin: *\r\n"
                + "Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS\r\n"
                + "Access-Control-Allow-Headers: Content-Type\r\n"
                + "Content-Length: " + bodyBytes.length + "\r\n"
                + "Connection: close\r\n"
                + "\r\n";
        out.write(headers.getBytes(StandardCharsets.UTF_8));
        out.write(bodyBytes);
        out.flush();
    }
}
