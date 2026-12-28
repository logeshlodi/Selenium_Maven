package io.github.logeshlodi.selenium.classic;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Runs every classic {@code main()} program (package {@code io.github.logeshlodi.selenium.classic}) the way
 * {@code mvn exec:java} would, so CI proves each one works, not only that it compiles.
 *
 * <p>Each program opens its local practice page by default (see {@link Classic#page}) and stops
 * with an {@link AssertionError} when its check fails, which fails its test here. A program that
 * needs something that is not on the machine (Opera, Safari) prints
 * {@code Skipped: needs ...} and shows as skipped, with that reason, in the test report; every skip
 * (a whole program, or one Robot part of a program) is also listed in
 * {@code target/classic/skipped.md}, which CI adds to the job summary.
 *
 * <p>Settings (system properties):
 * <ul>
 *   <li>{@code -Dclassic.only=desktop} runs only the {@link NeedsDesktop} programs;
 *       {@code -Dclassic.only=SafariCertificateWarningExample,ImplicitWaitExample} only the named ones.</li>
 *   <li>{@code -Dclassic.desktop=required} fails a Robot or clipboard step that finds no desktop
 *       instead of skipping it (the CI desktop job sets it, together with {@code -Dheadless=false}).</li>
 *   <li>{@code -Dclassic.live=true} runs the programs against their original live sites.</li>
 * </ul>
 *
 * <p>Tagged {@code classic}, so {@code -Pno-browser} leaves it out and the cross-browser jobs
 * ({@code -Dgroups=ui}) do not run it twice.
 */
@Tag("classic")
@DisplayName("Classic programs run")
class ClassicProgramsRunTest {

    /**
     * Every program: the 83 from the laptop, the one restored from the old version
     * ({@code calendars.FlightSearchDatePickerExample}) and the 14 added in December 2026 for the
     * controls no program covered (slider, text area, React drop-down, Shadow DOM, paging, sorting,
     * double-click, keys, infinite scroll, disappearing elements, web storage, broken links and
     * images, location, notifications); a lost or extra program fails {@link #everyProgramIsFound()}.
     */
    private static final int PROGRAMS = 98;

    static Stream<Named<Class<?>>> programs() {
        String only = System.getProperty("classic.only", "").strip();
        Stream<Class<?>> all = allPrograms().stream();
        if (only.equals("desktop")) {
            all = all.filter(program -> program.isAnnotationPresent(NeedsDesktop.class));
        } else if (!only.isEmpty()) {
            Set<String> names = Arrays.stream(only.split(",")).map(String::strip).collect(Collectors.toSet());
            all = all.filter(program -> names.contains(program.getSimpleName()));
        }
        // Shown as "waits.ImplicitWaitExample" in the report
        return all.map(program -> Named.of(program.getName().substring(Classic.class.getPackageName().length() + 1), program));
    }

    @BeforeAll
    static void startANewSkipReport() throws IOException {
        Files.deleteIfExists(Classic.outputDir(".").resolve("skipped.md"));
    }

    @Test
    @DisplayName("all 98 classic programs (83 from the laptop, 1 restored, 14 for more controls) are found")
    void everyProgramIsFound() {
        assertThat(allPrograms()).hasSize(PROGRAMS);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("programs")
    void runs(Class<?> program) throws Throwable {
        Method main = program.getMethod("main", String[].class);
        Classic.resetSkips();
        System.out.println("=== " + program.getName());
        try {
            main.invoke(null, (Object) new String[0]);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
        String name = program.getName().substring(Classic.class.getPackageName().length() + 1);
        List<String> parts = Classic.skippedParts();
        Optional<String> skipped = Classic.skipped();
        if (skipped.isPresent()) {
            report("- `" + name + "` (whole program): " + skipped.get());
            Assumptions.abort(program.getSimpleName() + " skipped: " + skipped.get());
        }
        if (!parts.isEmpty()) {
            System.out.println("Ran without these parts: " + parts);
            parts.forEach(part -> report("- `" + name + "` (one part, the rest ran): " + part));
        }
    }

    /** Appends a line to target/classic/skipped.md, which CI shows in the job summary. */
    private static synchronized void report(String line) {
        try {
            Files.writeString(Classic.outputDir(".").resolve("skipped.md"), line + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Classes under io/github/logeshlodi/selenium/classic that have {@code public static void main(String[])}. */
    static List<Class<?>> allPrograms() {
        try {
            Path root = Path.of(Classic.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            Path classic = root.resolve(Path.of("io", "github", "logeshlodi", "selenium", "classic"));
            try (Stream<Path> files = Files.walk(classic)) {
                return files.filter(file -> file.toString().endsWith(".class") && !file.toString().contains("$"))
                        .map(file -> root.relativize(file).toString().replace(file.getFileSystem().getSeparator(), ".")
                                .replaceAll("\\.class$", ""))
                        .sorted()
                        .<Class<?>>map(ClassicProgramsRunTest::load)
                        .filter(ClassicProgramsRunTest::hasMain)
                        .toList();
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Class<?> load(String name) {
        try {
            return Class.forName(name, false, ClassicProgramsRunTest.class.getClassLoader());
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }

    private static boolean hasMain(Class<?> type) {
        try {
            Method main = type.getMethod("main", String[].class);
            return Modifier.isStatic(main.getModifiers()) && main.getReturnType() == void.class;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }
}
