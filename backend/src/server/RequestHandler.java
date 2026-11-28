package server;

import java.net.http.HttpRequest;

@FunctionalInterface
public interface RequestHandler {
    String handle(HanoutRequest request);
}
