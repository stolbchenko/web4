package itmo.web4.dto;

import jakarta.ws.rs.core.Response;

public class ServiceResult<T> {
    private final boolean success;
    private final T data;
    private final String errorMessage;
    private final Response.Status statusCode;

    private ServiceResult(boolean success, T data, String errorMessage, Response.Status statusCode) {
        this.success = success;
        this.data = data;
        this.errorMessage = errorMessage;
        this.statusCode = statusCode;
    }

    public static <T> ServiceResult<T> success(T data) {
        return new ServiceResult<>(true, data, null, Response.Status.OK);
    }

    public static <T> ServiceResult<T> error(String errorMessage, Response.Status statusCode) {
        return new ServiceResult<>(false, null, errorMessage, statusCode);
    }

    public boolean isSuccess() {
        return success;
    }

    public T getData() {
        return data;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public Response.Status getStatusCode() {
        return statusCode;
    }
}

