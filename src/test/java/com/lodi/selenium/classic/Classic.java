package com.lodi.selenium.classic;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;

/**
 * Small helpers the classic programs share, so none of them needs a path to one laptop's drive.
 */
public final class Classic {

    private static final DateTimeFormatter STAMP =
            DateTimeFormatter.ofPattern("dd_MMM_yyyy_HH_mm_ss", Locale.ENGLISH);

    private Classic() {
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
     * (browser extensions, for example). Prints how to supply it when the property is not set or
     * the file does not exist, and returns empty, so the program can stop cleanly.
     */
    public static Optional<Path> fileFromProperty(String property, String whatItIs) {
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) {
            System.out.println("Skipped: this example needs " + whatItIs + ". Pass its path with -D"
                    + property + "=<path to the file>. See docs/CLASSIC-EXAMPLES.md.");
            return Optional.empty();
        }
        Path file = Path.of(value.strip());
        if (!Files.isRegularFile(file)) {
            System.out.println("Skipped: -D" + property + " points to " + file.toAbsolutePath()
                    + ", which does not exist.");
            return Optional.empty();
        }
        return Optional.of(file);
    }

    /** A {@code file:} URL for a page in src/test/resources/classic, for examples that need a local page. */
    public static String localPage(String fileName) {
        URL page = Classic.class.getResource("/classic/" + fileName);
        if (page == null) {
            throw new IllegalStateException("Missing src/test/resources/classic/" + fileName);
        }
        try {
            return page.toURI().toString();
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }
}
