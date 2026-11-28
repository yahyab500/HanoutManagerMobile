package dto;

public class ResponseDTO {

    private int status;
    private String message;
    private Object data;

    public ResponseDTO(int status, String message, Object data) {
        this.status = status;
        this.message = message;
        this.data = data;
    }

    public ResponseDTO(int status, String message) {
        this.status = status;
        this.message = message;
        this.data = null;
    }

    // Getters
    public int getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public Object getData() {
        return data;
    }
}