package io.github.logeshlodi.selenium.lesson27_bidi_network;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.bidi.module.Network;
import org.openqa.selenium.bidi.network.AddInterceptParameters;
import org.openqa.selenium.bidi.network.BytesValue;
import org.openqa.selenium.bidi.network.ContinueRequestParameters;
import org.openqa.selenium.bidi.network.Header;
import org.openqa.selenium.bidi.network.InterceptPhase;
import org.openqa.selenium.bidi.network.ProvideResponseParameters;
import org.openqa.selenium.chromium.ChromiumDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.selenium.support.PracticeSite;

/**
 * Topic 27: the browser's network, seen and changed through WebDriver BiDi. Everything runs against
 * {@code network.html} on the local practice site, so no public site is involved.
 *
 * <p>The tests use {@code org.openqa.selenium.bidi.module.Network}, the W3C BiDi network commands as
 * they are: an <em>intercept</em> pauses matching requests at one phase (before the request is sent,
 * when the response starts, or when the server asks for a login), and the test then decides:
 * {@code provideResponse} (mock), {@code failRequest} (block), or {@code continueRequest} (let it through,
 * changed or not). A paused request waits until the test answers, so every intercept handler must
 * answer. HTTP Basic logins with BiDi ({@code AUTH_REQUIRED}, Firefox) are in topic 26's
 * {@code BrowserPermissionsTest}.
 */
@Tag("ui")
@DisplayName("Topic 27: network checks with WebDriver BiDi")
class BiDiNetworkTest {

    private WebDriver driver;
    private PracticeSite site;
    private WebDriverWait wait;

    @BeforeEach
    void start() {
        driver = BiDiBrowser.start();
        site = PracticeSite.start();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    void stop() {
        if (driver != null) {
            driver.quit();
        }
        if (site != null) {
            site.close();
        }
    }

    private void waitForStatus(String text) {
        wait.until(ExpectedConditions.textToBe(By.id("status"), text));
    }

    @Test
    @DisplayName("record the page's requests and responses")
    void recordRequestsAndResponses() {
        try (NetworkRecorder network = new NetworkRecorder(driver)) {
            driver.get(site.url("network.html"));
            waitForStatus("2 products");

            assertThat(network.requests())
                    .contains(new NetworkRecorder.Request("GET", site.url("api/products.json")));
            wait.until(d -> network.responses().stream().anyMatch(r -> r.url().endsWith("api/logo.svg")));
            assertThat(network.responses())
                    .filteredOn(response -> response.url().endsWith("api/products.json"))
                    .singleElement()
                    .satisfies(response -> {
                        assertThat(response.status()).isEqualTo(200);
                        assertThat(response.mimeType()).startsWith("application/json");
                    });
            assertThat(network.failedResponses()).isEmpty();
        }
    }

    @Test
    @DisplayName("find a request that failed with 404")
    void findFailedRequests() {
        try (NetworkRecorder network = new NetworkRecorder(driver)) {
            driver.get(site.url("network.html"));
            waitForStatus("2 products");

            driver.findElement(By.id("old-prices")).click();
            wait.until(ExpectedConditions.textToBe(By.id("old-prices-status"), "Old price list: HTTP 404"));

            wait.until(d -> !network.failedResponses().isEmpty());
            assertThat(network.failedResponses())
                    .extracting(NetworkRecorder.Response::url, NetworkRecorder.Response::status)
                    .containsExactly(tuple(site.url("api/old-prices.json"), 404));
        }
    }

    @Test
    @DisplayName("mock the product API: the page shows the test's data, not the server's")
    void mockApiResponse() {
        try (Network network = new Network(driver)) {
            network.addIntercept(new AddInterceptParameters(InterceptPhase.BEFORE_REQUEST_SENT)
                    .urlStringPattern(site.url("api/products.json")));
            network.onBeforeRequestSent(request -> {
                if (request.isBlocked()) {
                    network.provideResponse(new ProvideResponseParameters(request.getRequest().getRequestId())
                            .statusCode(200)
                            .headers(List.of(new Header("Content-Type",
                                    new BytesValue(BytesValue.Type.STRING, "application/json"))))
                            .body(new BytesValue(BytesValue.Type.STRING, """
                                    [{"name": "Test coffee", "price": 1.0},
                                     {"name": "Test tea", "price": 2.0},
                                     {"name": "Test cake", "price": 3.5}]""")));
                }
            });

            driver.get(site.url("network.html"));
            waitForStatus("3 products");

            assertThat(driver.findElements(By.cssSelector("#products li")))
                    .extracting(item -> item.getText())
                    .containsExactly("Test coffee: 1.00", "Test tea: 2.00", "Test cake: 3.50");
        }
    }

    @Test
    @DisplayName("simulate a server error: the page shows its error message and logs a console error")
    void simulateServerError() {
        try (Network network = new Network(driver); ConsoleGuard console = new ConsoleGuard(driver)) {
            network.addIntercept(new AddInterceptParameters(InterceptPhase.BEFORE_REQUEST_SENT)
                    .urlStringPattern(site.url("api/products.json")));
            network.onBeforeRequestSent(request -> {
                if (request.isBlocked()) {
                    network.provideResponse(new ProvideResponseParameters(request.getRequest().getRequestId())
                            .statusCode(500).reasonPhrase("Internal Server Error"));
                }
            });

            driver.get(site.url("network.html"));
            waitForStatus("Could not load products");

            assertThat(driver.findElements(By.cssSelector("#products li"))).isEmpty();
            wait.until(d -> !console.errors().isEmpty());
            assertThat(console.errors()).containsExactly("console.error: Product list failed: HTTP 500");
        }
    }

    @Test
    @DisplayName("block a tracking call: the request fails and the page carries on")
    void blockTrackingCall() {
        try (Network network = new Network(driver); NetworkRecorder recorder = new NetworkRecorder(driver)) {
            network.addIntercept(new AddInterceptParameters(InterceptPhase.BEFORE_REQUEST_SENT)
                    .urlStringPattern(site.url("analytics/event")));
            network.onBeforeRequestSent(request -> {
                if (request.isBlocked()) {
                    network.failRequest(request.getRequest().getRequestId());
                }
            });

            driver.get(site.url("network.html"));
            waitForStatus("2 products");
            driver.findElement(By.id("track")).click();

            wait.until(ExpectedConditions.textToBe(By.id("track-status"), "Event blocked"));
            wait.until(d -> !recorder.fetchErrors().isEmpty());
            assertThat(recorder.fetchErrors()).containsExactly(site.url("analytics/event"));
            assertThat(driver.findElement(By.id("status")).getText()).isEqualTo("2 products");
        }
    }

    @Test
    @DisplayName("change a request on its way: send the product call to the sale price list")
    void rewriteRequest() {
        // Browsers don't all support every BiDi command yet. Chrome and Edge change the URL; in
        // Firefox the changed request fails (December 2026), so the test is skipped there.
        assumeTrue(driver instanceof ChromiumDriver, "Firefox's BiDi does not rewrite a request's URL yet");
        try (Network network = new Network(driver)) {
            network.addIntercept(new AddInterceptParameters(InterceptPhase.BEFORE_REQUEST_SENT)
                    .urlStringPattern(site.url("api/products.json")));
            network.onBeforeRequestSent(request -> {
                if (request.isBlocked()) {
                    // The real server answers, but for another URL: useful to try a feature flag,
                    // a new API version or a test data set without changing the page.
                    network.continueRequest(new ContinueRequestParameters(request.getRequest().getRequestId())
                            .url(site.url("api/products-sale.json")));
                }
            });

            driver.get(site.url("network.html"));
            waitForStatus("1 products");

            assertThat(driver.findElement(By.cssSelector("#products li")).getText()).isEqualTo("Coffee (sale): 9.99");
        }
    }
}
