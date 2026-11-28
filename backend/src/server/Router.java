// ============================================
// Router.java
// ============================================
package server;

import controller.*;
import server.HanoutRequest;
import server.RequestHandler;
import java.util.LinkedHashMap;
import java.util.Map;

public class Router {

    // Map: "METHOD /path" → handler
    private final Map<String, RequestHandler> routes = new LinkedHashMap<>();

    // Controllers
    private final ProductController  productController  = new ProductController();
    private final CustomerController customerController = new CustomerController();
    private final SaleController     saleController     = new SaleController();
    private final UserController     userController     = new UserController();
    private final CategoryController categoryController = new CategoryController();
    private final DashboardController dashboardController = new DashboardController();
    private final SupplierController supplierController = new SupplierController();

    public Router() {
        registerRoutes();
    }

    // ============================================
    // ENREGISTREMENT DES ROUTES
    // ============================================
    private void registerRoutes() {

        // ── AUTH ──
        register("POST", "/api/auth/login",
                req -> userController.login(req.getBody()));

        // ── CATEGORIES ──
        register("GET",    "/api/categories",
                req -> categoryController.getAll());
        register("GET",    "/api/categories/:id",
                req -> categoryController.getById(req.getParamAsInt("id")));
        register("POST",   "/api/categories",
                req -> categoryController.create(req.getBody()));
        register("PUT",    "/api/categories/:id",
                req -> categoryController.update(req.getParamAsInt("id"), req.getBody()));
        register("DELETE", "/api/categories/:id",
                req -> categoryController.delete(req.getParamAsInt("id")));

        // ── PRODUITS ──
        register("GET",    "/api/produits",
                req -> productController.getAll());
        register("GET",    "/api/produits/alertes",
                req -> productController.getEnAlerte());
        register("GET",    "/api/produits/categorie/:id",
                req -> productController.getByCategorie(req.getParamAsInt("id")));
        register("GET",    "/api/produits/:id",
                req -> productController.getById(req.getParamAsInt("id")));
        register("POST",   "/api/produits",
                req -> productController.create(req.getBody()));
        register("PUT",    "/api/produits/:id",
                req -> productController.update(req.getParamAsInt("id"), req.getBody()));
        register("DELETE", "/api/produits/:id",
                req -> productController.delete(req.getParamAsInt("id")));

        // ── CLIENTS ──
        register("GET",    "/api/clients",
                req -> customerController.getAll());
        register("GET",    "/api/clients/search",
                req -> customerController.getByNom(req.getQueryParam("nom")));
        register("GET",    "/api/clients/:id",
                req -> customerController.getById(req.getParamAsInt("id")));
        register("GET",    "/api/clients/:id/reglements",
                req -> customerController.getReglements(req.getParamAsInt("id")));
        register("POST",   "/api/clients",
                req -> customerController.create(req.getBody()));
        register("PUT",    "/api/clients/:id",
                req -> customerController.update(req.getParamAsInt("id"), req.getBody()));
        register("DELETE", "/api/clients/:id",
                req -> customerController.delete(req.getParamAsInt("id")));
        register("POST",   "/api/clients/:id/regler-dette",
                req -> customerController.reglerDette(req.getParamAsInt("id"), req.getBody()));

        // ── VENTES ──
        register("GET",    "/api/ventes",
                req -> saleController.getAll());
        register("GET",    "/api/ventes/jour",
                req -> saleController.getVentesJour(req.getQueryParam("date")));
        register("GET",    "/api/ventes/client/:id",
                req -> saleController.getByClient(req.getParamAsInt("id")));
        register("GET",    "/api/ventes/:id",
                req -> saleController.getById(req.getParamAsInt("id")));
        register("POST",   "/api/ventes",
                req -> saleController.create(req.getBody()));
        register("PUT",    "/api/ventes/:id/annuler",
                req -> saleController.annuler(req.getParamAsInt("id")));

        // ── USERS ──
        register("GET",    "/api/users",
                req -> userController.getAll());
        register("POST",   "/api/users",
                req -> userController.create(req.getBody()));
        register("PUT",    "/api/users/:id",
                req -> userController.update(req.getParamAsInt("id"), req.getBody()));
        register("DELETE", "/api/users/:id",
                req -> userController.delete(req.getParamAsInt("id")));

        // ── DASHBOARD ──
        register("GET", "/api/dashboard",
                req -> dashboardController.getDashboard());
        register("GET", "/api/dashboard/mois",
                req -> dashboardController.getCaMois(
                        Integer.parseInt(req.getQueryParam("mois")),
                        Integer.parseInt(req.getQueryParam("annee"))
                ));
        register("GET", "/api/dashboard/graphique",
                req -> dashboardController.getGraphiqueVentes());

        // ── FOURNISSEURS ──
        register("GET",    "/api/fournisseurs",
                req -> supplierController.getAll());
        register("GET",    "/api/fournisseurs/:id",
                req -> supplierController.getById(req.getParamAsInt("id")));
        register("POST",   "/api/fournisseurs",
                req -> supplierController.create(req.getBody()));
        register("PUT",    "/api/fournisseurs/:id",
                req -> supplierController.update(req.getParamAsInt("id"), req.getBody()));
        register("DELETE", "/api/fournisseurs/:id",
                req -> supplierController.delete(req.getParamAsInt("id")));
    }

    // ============================================
    // ENREGISTRER UNE ROUTE
    // ============================================
    private void register(String method, String path, RequestHandler handler) {
        routes.put(method + " " + path, handler);
    }

    // ============================================
    // ROUTER — trouve le bon handler
    // ============================================
    public String route(HanoutRequest request) {

        String method = request.getMethod().trim().toUpperCase();
        String path   = request.getPath().trim();

        // Normalise le path : supprime le slash de fin si présent (sauf pour "/")
        if (path.length() > 1 && path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }

        // Cherche une route exacte d'abord
        String key = method + " " + path;
        if (routes.containsKey(key)) {
            return routes.get(key).handle(request);
        }

        // Cherche une route avec paramètres (:id)
        for (Map.Entry<String, RequestHandler> entry : routes.entrySet()) {
            String routeKey = entry.getKey();

            if (matches(routeKey, method, path, request)) {
                return entry.getValue().handle(request);
            }
        }

        // Route introuvable
        System.out.println("✗ Route introuvable : " + method + " " + path);
        return "{\"status\":404,\"message\":\"Route introuvable: " + method + " " + path + "\"}";
    }

    // ============================================
    // MATCHING avec paramètres (:id)
    // ============================================
    private boolean matches(String routeKey, String method,
                            String path, HanoutRequest request) {

        String[] routeParts = routeKey.split(" ");
        if (!routeParts[0].equals(method)) return false;

        String[] routeSegments = routeParts[1].split("/");
        String[] pathSegments  = path.split("/");

        if (routeSegments.length != pathSegments.length) return false;

        for (int i = 0; i < routeSegments.length; i++) {
            if (routeSegments[i].startsWith(":")) {
                // Paramètre dynamique → extrait la valeur
                String paramName = routeSegments[i].substring(1);
                request.setParam(paramName, pathSegments[i]);
            } else if (!routeSegments[i].equals(pathSegments[i])) {
                return false;
            }
        }

        return true;
    }
}