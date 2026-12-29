package io.github.logeshlodi.selenium.lesson27_bidi_network;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.bidi.module.Network;
import org.openqa.selenium.bidi.network.ResponseDetails;

/**
 * Records the page's network traffic through WebDriver BiDi's {@code network} module: each request
 * the browser sends ({@code network.beforeRequestSent}), each response it receives
 * ({@code network.responseCompleted}) and each request that failed without a response
 * ({@code network.fetchError}, for example a blocked or refused call).
 *
 * <p>Events arrive on another thread while the test runs, so the lists are thread-safe. Close the
 * recorder (try-with-resources) to stop listening.
 */
public final class NetworkRecorder implements AutoCloseable {

    /** One request: its HTTP method and URL. */
    public record Request(String method, String url) {
    }

    /** One response: the URL, the HTTP status and the content type the server sent. */
    public record Response(String url, int status, String mimeType) {
    }

    private final Network network;
    private final List<Request> requests = new CopyOnWriteArrayList<>();
    private final List<Response> responses = new CopyOnWriteArrayList<>();
    private final List<String> fetchErrors = new CopyOnWriteArrayList<>();

    public NetworkRecorder(WebDriver driver) {
        network = new Network(driver);
        network.onBeforeRequestSent(event -> requests.add(
                new Request(event.getRequest().getMethod(), event.getRequest().getUrl())));
        network.onResponseCompleted(this::record);
        network.onFetchError(event -> fetchErrors.add(event.getRequest().getUrl()));
    }

    private void record(ResponseDetails event) {
        responses.add(new Response(event.getRequest().getUrl(), event.getResponseData().getStatus(),
                event.getResponseData().getMimeType()));
    }

    public List<Request> requests() {
        return List.copyOf(requests);
    }

    public List<Response> responses() {
        return List.copyOf(responses);
    }

    /** Responses with a status of 400 or more: broken links, missing files, server errors. */
    public List<Response> failedResponses() {
        return responses.stream().filter(response -> response.status() >= 400).toList();
    }

    /** URLs of requests that got no response at all (blocked, refused, cancelled). */
    public List<String> fetchErrors() {
        return List.copyOf(fetchErrors);
    }

    @Override
    public void close() {
        network.close();
    }
}
