// conversion JSON --> objet java
package util;

import entity.*;
import exception.ValidationException;

import java.util.ArrayList;
import java.util.List;

public class JsonParser {

    // ============================================
    // HELPERS — extraction valeurs depuis JSON
    // ============================================
    private static String extractString(String json, String key) {
        if (json == null || key == null) return null;
        String search = "\"" + key + "\"";
        int keyIndex = json.indexOf(search);
        if (keyIndex == -1) return null;

        int start = keyIndex + search.length();

        // Saute les espaces et le ":"
        while (start < json.length() && (json.charAt(start) == ' ' || json.charAt(start) == ':'
                || json.charAt(start) == '\t' || json.charAt(start) == '\r' || json.charAt(start) == '\n')) {
            start++;
        }

        if (start >= json.length()) return null;

        if (json.startsWith("null", start)) {
            return null;
        }

        if (json.charAt(start) == '"') {
            start++;
            StringBuilder sb = new StringBuilder();
            boolean escaped = false;
            for (int i = start; i < json.length(); i++) {
                char c = json.charAt(i);
                if (escaped) {
                    if (c == 'n') sb.append('\n');
                    else if (c == 'r') sb.append('\r');
                    else if (c == 't') sb.append('\t');
                    else sb.append(c);
                    escaped = false;
                } else if (c == '\\') {
                    escaped = true;
                } else if (c == '"') {
                    return sb.toString();
                } else {
                    sb.append(c);
                }
            }
            return sb.toString();
        }

        int end = start;
        while (end < json.length()) {
            char c = json.charAt(end);
            if (c == ',' || c == '}' || c == ']' || Character.isWhitespace(c)) break;
            end++;
        }
        String val = json.substring(start, end).trim();
        return val.equalsIgnoreCase("null") ? null : val;
    }

    private static float extractFloat(String json, String key) {
        if (json == null || key == null) return 0;
        String search = "\"" + key + "\"";
        int keyIndex = json.indexOf(search);
        if (keyIndex == -1) return 0;

        int start = keyIndex + search.length();

        while (start < json.length() && (json.charAt(start) == ' ' || json.charAt(start) == ':'
                || json.charAt(start) == '\t' || json.charAt(start) == '\r' || json.charAt(start) == '\n')) {
            start++;
        }

        if (start >= json.length()) return 0;

        if (json.startsWith("null", start)) {
            return 0;
        }

        int end = start;
        while (end < json.length()) {
            char c = json.charAt(end);
            if (c == ',' || c == '}' || c == ']' || Character.isWhitespace(c)) break;
            end++;
        }

        String val = json.substring(start, end).trim();
        if (val.isEmpty() || val.equalsIgnoreCase("null")) return 0;
        try {
            return Float.parseFloat(val);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static int extractInt(String json, String key) {
        return (int) extractFloat(json, key);
    }

    // Méthode utilitaire publique — utilisée par CustomerController
    public static String extractValue(String json, String key) {
        return extractString(json, key);
    }

    public static float extractFloatValue(String json, String key) {
        return extractFloat(json, key);
    }

    // ============================================
    // PRODUCT
    // ============================================
    public static Product parseProduct(String json) {
        Product product = new Product();
        product.setNom(extractString(json, "nom"));
        product.setCode_barre(extractString(json, "codeBarre"));
        product.setPrixAchat(extractFloat(json, "prixAchat"));
        product.setPrixVente(extractFloat(json, "prixVente"));
        product.setStockActuel(extractInt(json, "stockActuel"));
        product.setSeuilAlerte(extractInt(json, "seuilAlerte"));
        product.setCategorie_id(extractInt(json, "categorieId"));
        return product;
    }

    // ============================================
    // CUSTOMER
    // ============================================
    public static Customer parseCustomer(String json) {
        Customer customer = new Customer();
        customer.setNomComplet(extractString(json, "nomComplet"));
        customer.setTelephone(extractString(json, "telephone"));
        customer.setEmail(extractString(json, "email"));
        customer.setAdresse(extractString(json, "adresse"));
        customer.setLimiteCredit(extractFloat(json, "limiteCredit"));
        return customer;
    }

    // ============================================
    // CATEGORY
    // ============================================
    public static ProductCategory parseCategory(String json) {
        ProductCategory category = new ProductCategory();
        category.setLibelle(extractString(json, "libelle"));
        return category;
    }

    // ============================================
    // SUPPLIER
    // ============================================
    public static Supplier parseSupplier(String json) {
        Supplier supplier = new Supplier();
        supplier.setNom(extractString(json, "nom"));
        supplier.setContact(extractString(json, "contact"));
        supplier.setTelephone(extractString(json, "telephone"));
        supplier.setEmail(extractString(json, "email"));
        supplier.setAdresse(extractString(json, "adresse"));
        return supplier;
    }

    // Parse Sale
    public static Sale parseSale(String json) {
        Sale sale = new Sale();
        sale.setClientId(extractInt(json, "clientId"));
        sale.setUserId(extractInt(json, "utilisateurId"));
        sale.setMontantPayeCash(extractFloat(json, "montantPayeCash"));
        String typePaiementStr = extractString(json, "typePaiement");
        if (typePaiementStr != null) {
            try {
                sale.setTypePaiement(PaymentMethod.valueOf(typePaiementStr.trim()));
            } catch (Exception e) {
                throw new ValidationException("Type de paiement invalide : " + typePaiementStr);
            }
        }
        return sale;
    }

    // Parse liste de lignes
    public static List<SalesLineItem> parseLignes(String json) {
        List<SalesLineItem> lignes = new ArrayList<>();
        if (json == null) return lignes;

        int keyIndex = json.indexOf("\"lignes\"");
        if (keyIndex == -1) return lignes;

        int arrayStart = json.indexOf("[", keyIndex);
        if (arrayStart == -1) return lignes;

        int arrayEnd = json.indexOf("]", arrayStart);
        if (arrayEnd == -1) arrayEnd = json.length();

        String arrayContent = json.substring(arrayStart + 1, arrayEnd);

        int cursor = 0;
        while (cursor < arrayContent.length()) {
            int objStart = arrayContent.indexOf("{", cursor);
            if (objStart == -1) break;
            int objEnd = arrayContent.indexOf("}", objStart);
            if (objEnd == -1) break;

            String itemJson = arrayContent.substring(objStart, objEnd + 1);
            SalesLineItem ligne = new SalesLineItem();
            ligne.setProductId(extractInt(itemJson, "produitId"));
            ligne.setQuantite(extractInt(itemJson, "quantite"));
            ligne.setRemise(extractFloat(itemJson, "remise"));
            lignes.add(ligne);

            cursor = objEnd + 1;
        }

        return lignes;
    }

    // Parse User
    public static User parseUser(String json) {
        User user = new User();
        user.setNom(extractString(json, "nom"));
        user.setPrenom(extractString(json, "prenom"));
        user.setLogin(extractString(json, "login"));
        user.setMdp(extractString(json, "motDePasse"));
        String fonctionStr = extractString(json, "fonction");
        if (fonctionStr != null) {
            try {
                user.setRole(UserRole.valueOf(fonctionStr.trim()).name());
            } catch (Exception e) {
                user.setRole(fonctionStr.trim());
            }
        }
        return user;
    }
}

