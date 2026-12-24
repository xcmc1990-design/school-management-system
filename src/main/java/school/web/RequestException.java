package school.web;

/** Stops a request that cannot be accepted. The status is sent to the client. */
public class RequestException extends RuntimeException {
    private final int status;

    public RequestException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
