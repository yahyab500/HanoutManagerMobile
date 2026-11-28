package util;

import dto.ResponseDTO;
import entity.Customer;
import entity.DebtSettlement;
import entity.Product;
import entity.ProductCategory;
import entity.Sale;
import entity.Supplier;
import entity.User;

import java.util.List;

public class JsonSerializer {

    public static String toJson(ResponseDTO response) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"status\":").append(response.getStatus()).append(",");
        sb.append("\"message\":\"").append(escape(response.getMessage())).append("\"");

        if (response.getData() != null) {
            sb.append(",\"data\":").append(objectToJson(response.getData()));
        }

        sb.append("}");
        return sb.toString();
    }

    private static String objectToJson(Object obj) {
        if (obj == null) {
            return "null";
        }
        if (obj instanceof List) {
            return listToJson((List<?>) obj);
        }
        if (obj instanceof Product) {
            return productToJson((Product) obj);
        }
        if (obj instanceof Customer) {
            return customerToJson((Customer) obj);
        }
        if (obj instanceof Sale) {
            return saleToJson((Sale) obj);
        }
        if (obj instanceof User) {
            return userToJson((User) obj);
        }
        if (obj instanceof Supplier) {
            return supplierToJson((Supplier) obj);
        }
        if (obj instanceof ProductCategory) {
            return categoryToJson((ProductCategory) obj);
        }
        if (obj instanceof DebtSettlement) {
            return debtSettlementToJson((DebtSettlement) obj);
        }
        if (obj instanceof java.util.Map) {
            return mapToJson((java.util.Map<?, ?>) obj);
        }
        if (obj instanceof Number || obj instanceof Boolean) {
            return obj.toString();
        }
        return "\"" + escape(obj.toString()) + "\"";
    }

    private static String mapToJson(java.util.Map<?, ?> map) {
        StringBuilder sb = new StringBuilder("{");
        int i = 0;
        for (java.util.Map.Entry<?, ?> entry : map.entrySet()) {
            sb.append("\"").append(escape(String.valueOf(entry.getKey()))).append("\":");
            sb.append(objectToJson(entry.getValue()));
            if (i < map.size() - 1) {
                sb.append(",");
            }
            i++;
        }
        sb.append("}");
        return sb.toString();
    }

    private static String listToJson(List<?> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            sb.append(objectToJson(list.get(i)));
            if (i < list.size() - 1) {
                sb.append(",");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    private static String productToJson(Product p) {
        return "{"
                + "\"id\":" + p.getProduct_id() + ","
                + "\"nom\":\"" + escape(p.getNom()) + "\","
                + "\"codeBarre\":\"" + escape(p.getCode_barre()) + "\","
                + "\"prixAchat\":" + p.getPrixAchat() + ","
                + "\"prixVente\":" + p.getPrixVente() + ","
                + "\"stockActuel\":" + p.getStockActuel() + ","
                + "\"seuilAlerte\":" + p.getSeuilAlerte() + ","
                + "\"enAlerte\":" + p.estEnAlerte() + ","
                + "\"categorieId\":" + p.getCategorie_id()
                + "}";
    }

    private static String customerToJson(Customer c) {
        return "{"
                + "\"id\":" + c.getClient_id() + ","
                + "\"nomComplet\":\"" + escape(nullSafe(c.getNomComplet())) + "\","
                + "\"telephone\":\"" + escape(nullSafe(c.getTelephone())) + "\","
                + "\"email\":\"" + escape(nullSafe(c.getEmail())) + "\","
                + "\"adresse\":\"" + escape(nullSafe(c.getAdresse())) + "\","
                + "\"detteTotale\":" + c.getDetteTotale() + ","
                + "\"limiteCredit\":" + c.getLimiteCredit() + ","
                + "\"creditDisponible\":" + (c.getLimiteCredit() - c.getDetteTotale()) + ","
                + "\"nombreTransactions\":" + c.getNombreTransactions()
                + "}";
    }

    private static String saleToJson(Sale s) {
        return "{"
                + "\"id\":" + s.getSale_id() + ","
                + "\"clientId\":" + s.getClientId() + ","
                + "\"utilisateurId\":" + s.getUserId() + ","
                + "\"montantTotal\":" + s.getMontantTotal() + ","
                + "\"montantPayeCash\":" + s.getMontantPayeCash() + ","
                + "\"resteACredit\":" + s.getResteACredit() + ","
                + "\"typePaiement\":\"" + escape(s.getTypePaiement().name()) + "\","
                + "\"statut\":\"" + escape(s.getStatusVente().name()) + "\","
                + "\"dateVente\":\"" + escape(String.valueOf(s.getDateVente())) + "\""
                + "}";
    }

    private static String userToJson(User u) {
        return "{"
                + "\"id\":" + u.getUser_id() + ","
                + "\"nom\":\"" + escape(nullSafe(u.getNom())) + "\","
                + "\"prenom\":\"" + escape(nullSafe(u.getPrenom())) + "\","
                + "\"login\":\"" + escape(nullSafe(u.getLogin())) + "\","
                + "\"fonction\":\"" + escape(nullSafe(u.getRole())) + "\""
                + "}";
    }

    private static String supplierToJson(Supplier s) {
        return "{"
                + "\"id\":" + s.getId() + ","
                + "\"nom\":\"" + escape(nullSafe(s.getNom())) + "\","
                + "\"contact\":\"" + escape(nullSafe(s.getContact())) + "\","
                + "\"telephone\":\"" + escape(nullSafe(s.getTelephone())) + "\","
                + "\"email\":\"" + escape(nullSafe(s.getEmail())) + "\","
                + "\"adresse\":\"" + escape(nullSafe(s.getAdresse())) + "\","
                + "\"createdAt\":\"" + escape(String.valueOf(s.getCreatedAt())) + "\""
                + "}";
    }

    private static String categoryToJson(ProductCategory c) {
        return "{"
                + "\"id\":" + c.getCategorie_id() + ","
                + "\"libelle\":\"" + escape(nullSafe(c.getLibelle())) + "\""
                + "}";
    }

    private static String debtSettlementToJson(DebtSettlement settlement) {
        return "{"
                + "\"id\":" + settlement.getDebtSettlement_id() + ","
                + "\"clientId\":" + settlement.getClientId() + ","
                + "\"montantVerse\":" + settlement.getMontantVerse() + ","
                + "\"dateReglement\":\"" + escape(String.valueOf(settlement.getDateReglement())) + "\","
                + "\"reste\":" + settlement.getReste()
                + "}";
    }

    private static String nullSafe(String value) {
        return value != null ? value : "";
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
