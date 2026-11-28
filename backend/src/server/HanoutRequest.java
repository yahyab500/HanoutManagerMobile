// ============================================
// HttpRequest.java
// ============================================
package server;

import java.util.HashMap;
import java.util.Map;

public class HanoutRequest {

    private String method;
    private String path;
    private String body;
    private Map<String, String> params;
    private Map<String, String> queryParams;

    public HanoutRequest() {
        this.params      = new HashMap<>();
        this.queryParams = new HashMap<>();
    }

    // ============================================
    // GETTERS / SETTERS
    // ============================================
    public String getMethod()  { return method; }
    public String getPath()    { return path; }
    public String getBody()    { return body; }

    public void setMethod(String method)   { this.method = method; }
    public void setPath(String path)       { this.path = path; }
    public void setBody(String body)       { this.body = body; }

    // Path params: /api/produits/:id → params.get("id")
    public void setParam(String key, String value) {
        params.put(key, value);
    }
    public String getParam(String key) {
        return params.get(key);
    }
    public int getParamAsInt(String key) {
        return Integer.parseInt(params.get(key));
    }

    // Query params: /api/ventes/jour?date=2024-01-01
    public void setQueryParam(String key, String value) {
        queryParams.put(key, value);
    }
    public String getQueryParam(String key) {
        return queryParams.getOrDefault(key, "");
    }
}