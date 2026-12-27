package io.github.logeshlodi.selenium.classic;

import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;

import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;

import io.github.logeshlodi.selenium.support.Browser;
import io.github.logeshlodi.selenium.support.PracticeSite;
import com.sun.net.httpserver.HttpsConfigurator;
import com.sun.net.httpserver.HttpsServer;

/**
 * Small helpers the classic programs share, so none of them needs a path to one laptop's drive
 * and every one of them runs on any machine, CI included.
 *
 * <h2>Local or live</h2>
 * Each program opens its page with {@link #page(String, String)}: by default the matching local
 * page from {@code src/test/resources/site/classic} (served on {@code 127.0.0.1} by
 * {@link PracticeSite}), so the program runs offline and the same way every time. The site the
 * program was first written for is kept:
 * <ul>
 *   <li>{@code -Dclassic.live=true} opens the live site (LeafGround, LetCode, demoqa...): the one the
 *       program was written for, or, where that page is gone, a similar public practice page
 *       (see docs/classic-examples.md);</li>
 *   <li>{@code -Durl=https://...} opens any address you give instead (for programs that open one page).</li>
 * </ul>
 *
 * <h2>Checks</h2>
 * {@link #check(boolean, String)} stops the program with an {@link AssertionError} when what it
 * teaches did not happen, so a run that only printed something is never mistaken for a run that
 * worked. {@code ClassicProgramsRunTest} runs every program this way in CI.
 *
 * <h2>Desktop and missing files</h2>
 * Programs that use {@code java.awt.Robot} or the system clipboard need a real desktop and a
 * visible browser: {@link #desktop(String)} says whether there is one. Programs that need a file
 * or a browser that is not here (Opera, Safari) call {@link #skip(String)},
 * which prints {@code Skipped: needs ...} so the program can stop cleanly.
 */
public final class Classic {

    /** The title of the page {@link #selfSignedPage()} serves. */
    public static final String SELF_SIGNED_TITLE = "Self-signed practice page";

    private static final DateTimeFormatter STAMP =
            DateTimeFormatter.ofPattern("dd_MMM_yyyy_HH_mm_ss", Locale.ENGLISH);

    /** What the current program skipped, read by ClassicProgramsRunTest. */
    private static final ThreadLocal<String> SKIPPED = new ThreadLocal<>();
    private static final ThreadLocal<List<String>> SKIPPED_PARTS = ThreadLocal.withInitial(ArrayList::new);

    private static PracticeSite site;
    private static String selfSignedUrl;

    private Classic() {
    }

    // ----------------------------------------------------------------------------------------
    // Pages
    // ----------------------------------------------------------------------------------------

    /** True with {@code -Dclassic.live=true}: open the live sites the programs were written for. */
    public static boolean live() {
        return Boolean.getBoolean("classic.live");
    }

    /**
     * The page a program opens: {@code -Durl} if given, else the live address with
     * {@code -Dclassic.live=true}, else the local practice page (a path under
     * {@code src/test/resources/site}, for example {@code classic/theinternet/javascript_alerts.html}).
     */
    public static String page(String localPage, String liveUrl) {
        String url = System.getProperty("url");
        if (url != null && !url.isBlank()) {
            return url.strip();
        }
        return live() ? liveUrl : localUrl(localPage);
    }

    /** The address of a local practice page, whatever the mode (for pages that exist only locally). */
    public static synchronized String localUrl(String localPage) {
        if (site == null) {
            site = startInDaemonThread(PracticeSite::start);
        }
        return site.url(localPage);
    }

    /**
     * An HTTPS page with a self-signed certificate on {@code 127.0.0.1}, the local stand-in for
     * badssl.com. The certificate is made once with the JDK's {@code keytool} in
     * {@code target/classic/ssl}; browsers do not trust it, which is the point.
     */
    public static synchronized String selfSignedPage() {
        if (selfSignedUrl == null) {
            selfSignedUrl = startInDaemonThread(Classic::selfSignedServer);
        }
        return selfSignedUrl;
    }

    // ----------------------------------------------------------------------------------------
    // Browsers
    // ----------------------------------------------------------------------------------------

    /**
     * Headless unless {@code -Dheadless=false}. With nothing set: visible on a laptop (so you can
     * watch), headless on CI (where {@code CI} is set) and on machines without a display.
     */
    public static boolean headless() {
        boolean noScreen = GraphicsEnvironment.isHeadless() || System.getenv("CI") != null;
        return Browser.headless(noScreen);
    }

    /** {@code ChromeOptions} with headless and the window size set; add the program's own options to them. */
    public static ChromeOptions chromeOptions() {
        return (ChromeOptions) Browser.CHROME.options(headless());
    }

    /**
     * {@code ChromeOptions} that let a program install a Chrome extension while it runs, with
     * {@code driver.installWebExtension(path)}.
     *
     * <p>Dec 2026: Chrome 137 and later ignore {@code --load-extension}, and
     * {@code addExtensions(crx)} relies on that switch, so the old way no longer loads anything in
     * branded Chrome. What works now is WebDriver BiDi's {@code webExtension.install}: start the
     * session with BiDi ({@code enableBiDi()}), let Chrome accept the command
     * ({@code --enable-unsafe-extension-debugging}, over a pipe: {@code --remote-debugging-pipe}),
     * then install the unpacked folder.
     */
    public static ChromeOptions chromeOptionsForExtensions() {
        ChromeOptions options = chromeOptions();
        options.enableBiDi();
        options.addArguments("--enable-unsafe-extension-debugging", "--remote-debugging-pipe");
        return options;
    }

    /**
     * The folder of one of the practice extensions in {@code src/test/resources/extensions}
     * ({@code weather-panel}, {@code word-lookup}): from the test classpath when the build copied it
     * there, else straight from the source folder.
     */
    public static Path extensionFolder(String name) {
        java.net.URL copied = Classic.class.getResource("/extensions/" + name + "/manifest.json");
        Path folder;
        try {
            folder = copied != null && "file".equals(copied.getProtocol())
                    ? Path.of(copied.toURI()).getParent()
                    : Path.of("src", "test", "resources", "extensions", name);
        } catch (java.net.URISyntaxException e) {
            throw new IllegalStateException(e);
        }
        if (!Files.isRegularFile(folder.resolve("manifest.json"))) {
            throw new IllegalStateException("No practice extension at " + folder.toAbsolutePath());
        }
        return folder.toAbsolutePath();
    }

    /** {@code FirefoxOptions} with headless and the window size set. */
    public static FirefoxOptions firefoxOptions() {
        return (FirefoxOptions) Browser.FIREFOX.options(headless());
    }

    /** {@code EdgeOptions} with headless and the window size set. */
    public static EdgeOptions edgeOptions() {
        return (EdgeOptions) Browser.EDGE.options(headless());
    }

    /**
     * True when {@code java.awt.Robot} and the system clipboard can reach the browser: there is a
     * display and the browser is visible ({@code -Dheadless=false}). When not, prints
     * {@code Skipped: <what> needs a desktop ...} and returns false. With
     * {@code -Dclassic.desktop=required} (the CI desktop job) a missing desktop is an error instead.
     */
    public static boolean desktop(String what) {
        if (!GraphicsEnvironment.isHeadless() && !headless()) {
            return true;
        }
        String reason = what + " needs a desktop and a visible browser (java.awt.Robot or the system"
                + " clipboard): run with -Dheadless=false on a machine with a screen, or under xvfb-run";
        if ("required".equals(System.getProperty("classic.desktop"))) {
            throw new AssertionError("No desktop although -Dclassic.desktop=required: " + reason);
        }
        System.out.println("Skipped: " + reason);
        SKIPPED_PARTS.get().add(reason);
        return false;
    }

    /**
     * Like {@link #desktop(String)}, for a program that is all Robot or clipboard: when there is no
     * desktop the whole program counts as skipped (shown as skipped in the test report).
     */
    public static boolean desktopForWholeProgram(String what) {
        if (desktop(what)) {
            return true;
        }
        SKIPPED.set("a desktop and a visible browser for " + what);
        return false;
    }

    // ----------------------------------------------------------------------------------------
    // Checks, skips, files
    // ----------------------------------------------------------------------------------------

    /** Prints {@code Check passed: ...}, or throws {@link AssertionError} {@code Check failed: ...}. */
    public static void check(boolean passed, String what) {
        if (!passed) {
            throw new AssertionError("Check failed: " + what);
        }
        System.out.println("Check passed: " + what);
    }

    /** {@link #check} that two values are equal, with both values in the message. */
    public static void checkEquals(Object expected, Object actual, String what) {
        check(Objects.equals(expected, actual), what + " (expected <" + expected + ">, got <" + actual + ">)");
    }

    /**
     * Checks that a file is a picture with pixels in it (a screenshot that was really written)
     * and returns the picture, so a program can check its size too.
     */
    public static java.awt.image.BufferedImage checkPicture(java.io.File file) {
        java.awt.image.BufferedImage picture;
        try {
            picture = file.isFile() ? javax.imageio.ImageIO.read(file) : null;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + file.getAbsolutePath(), e);
        }
        check(picture != null && picture.getWidth() > 0 && picture.getHeight() > 0,
                "a picture was saved: " + file.getAbsolutePath()
                        + (picture == null ? "" : " (" + picture.getWidth() + "x" + picture.getHeight() + ")"));
        return picture;
    }

    /**
     * The whole program is skipped because something it needs is not here (a file you supply, a
     * browser that is not installed). Prints {@code Skipped: needs ...}.
     */
    public static void skip(String needs) {
        System.out.println("Skipped: needs " + needs);
        SKIPPED.set("needs " + needs);
    }

    /** For ClassicProgramsRunTest: forget what the previous program skipped. */
    public static void resetSkips() {
        SKIPPED.remove();
        SKIPPED_PARTS.get().clear();
    }

    /** For ClassicProgramsRunTest: why the whole program was skipped, if it was. */
    public static Optional<String> skipped() {
        return Optional.ofNullable(SKIPPED.get());
    }

    /** For ClassicProgramsRunTest: the parts (Robot, clipboard) skipped for want of a desktop. */
    public static List<String> skippedParts() {
        return List.copyOf(SKIPPED_PARTS.get());
    }

    /**
     * A folder for files a program writes: {@code target/classic/<name>}, created when missing.
     * {@code target/} is build output, so nothing written here ends up in git.
     */
    public static Path outputDir(String name) {
        Path dir = Path.of("target", "classic", name);
        try {
            return Files.createDirectories(dir);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not create " + dir.toAbsolutePath(), e);
        }
    }

    /** A time stamp for file names, like {@code 29_Sep_2021_17_55_53}. */
    public static String timestamp() {
        return LocalDateTime.now().format(STAMP);
    }

    /**
     * A local file named by a system property, for files that are not in the repository
     * (a basic-auth extension, Opera's program file). When the property is not set or the file does not exist,
     * calls {@link #skip} with how to supply it and returns empty, so the program can stop cleanly.
     */
    public static Optional<Path> fileFromProperty(String property, String whatItIs) {
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) {
            skip(whatItIs + "; pass its path with -D" + property + "=<path to the file> (see docs/classic-examples.md)");
            return Optional.empty();
        }
        Path file = Path.of(value.strip());
        if (!Files.isRegularFile(file)) {
            skip(whatItIs + "; -D" + property + " points to " + file.toAbsolutePath() + ", which does not exist");
            return Optional.empty();
        }
        return Optional.of(file);
    }

    /** A free TCP port on this machine. */
    public static int freePort() {
        try (ServerSocket socket = new ServerSocket(0, 0, InetAddress.getLoopbackAddress())) {
            return socket.getLocalPort();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // ----------------------------------------------------------------------------------------
    // Local servers
    // ----------------------------------------------------------------------------------------

    /*
     * The JDK's HTTP server runs its dispatcher on a normal (non-daemon) thread, which would keep
     * "mvn exec:java" waiting after main() returns. A thread inherits "daemon" from the thread
     * that creates it, so starting the server from a daemon thread makes its threads daemons too.
     */
    private static <T> T startInDaemonThread(java.util.function.Supplier<T> start) {
        List<T> started = new ArrayList<>(1);
        List<RuntimeException> failed = new ArrayList<>(1);
        Thread starter = new Thread(() -> {
            try {
                started.add(start.get());
            } catch (RuntimeException e) {
                failed.add(e);
            }
        }, "classic-server-starter");
        starter.setDaemon(true);
        starter.start();
        try {
            starter.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while starting a local server", e);
        }
        if (!failed.isEmpty()) {
            throw failed.getFirst();
        }
        return started.getFirst();
    }

    private static String selfSignedServer() {
        // A throwaway key for 127.0.0.1, made at run time under target/; it protects nothing.
        char[] storePassword = "classic-local-only".toCharArray();
        Path keyStoreFile = outputDir("ssl").resolve("self-signed.p12");
        try {
            if (!Files.exists(keyStoreFile)) {
                makeSelfSignedKeyStore(keyStoreFile, new String(storePassword));
            }
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            try (InputStream in = Files.newInputStream(keyStoreFile)) {
                keyStore.load(in, storePassword);
            }
            KeyManagerFactory keys = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
            keys.init(keyStore, storePassword);
            SSLContext ssl = SSLContext.getInstance("TLS");
            ssl.init(keys.getKeyManagers(), null, null);

            HttpsServer server = HttpsServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            server.setHttpsConfigurator(new HttpsConfigurator(ssl));
            // One thread per connection: without an executor the server answers on a single thread,
            // and a browser's spare connection that never sends a request would block every other one.
            server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
            byte[] body = ("<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"utf-8\"><title>" + SELF_SIGNED_TITLE
                    + "</title></head><body><h1>" + SELF_SIGNED_TITLE + "</h1><p>Served over HTTPS with a"
                    + " certificate that no browser trusts.</p></body></html>").getBytes(StandardCharsets.UTF_8);
            server.createContext("/", exchange -> {
                try (exchange) {
                    exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
                    exchange.sendResponseHeaders(200, body.length);
                    try (OutputStream out = exchange.getResponseBody()) {
                        out.write(body);
                    }
                }
            });
            server.start();
            return "https://127.0.0.1:" + server.getAddress().getPort() + "/";
        } catch (IOException e) {
            throw new UncheckedIOException("Could not start the self-signed HTTPS page", e);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Could not start the self-signed HTTPS page", e);
        }
    }

    private static void makeSelfSignedKeyStore(Path file, String storePassword) throws IOException {
        boolean windows = System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win");
        String keytool = Path.of(System.getProperty("java.home"), "bin", windows ? "keytool.exe" : "keytool").toString();
        Process process = new ProcessBuilder(keytool, "-genkeypair", "-alias", "classic", "-keyalg", "RSA",
                "-keysize", "2048", "-validity", "30", "-dname", "CN=127.0.0.1",
                "-ext", "SAN=IP:127.0.0.1,DNS:localhost", "-storetype", "PKCS12",
                "-keystore", file.toString(), "-storepass", storePassword, "-keypass", storePassword)
                .redirectErrorStream(true)
                .start();
        try {
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            if (!process.waitFor(60, TimeUnit.SECONDS) || process.exitValue() != 0) {
                throw new IOException("keytool failed: " + output);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted while running keytool", e);
        }
    }
}
