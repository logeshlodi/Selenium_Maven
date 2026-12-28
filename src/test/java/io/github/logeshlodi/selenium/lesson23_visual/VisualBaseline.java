package io.github.logeshlodi.selenium.lesson23_visual;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;

/**
 * The baseline workflow of visual testing tools, in a few lines.
 *
 * <ol>
 *   <li>The first run has no baseline: it saves the screenshot as the baseline and passes.
 *       A person looks at the picture and commits it ("approves" it).</li>
 *   <li>Later runs compare with the baseline. Above the allowed difference, the check fails and
 *       saves the actual picture and a diff picture next to the baseline.</li>
 *   <li>An intended change: delete the old baseline (or copy the actual over it) and approve again.</li>
 * </ol>
 * Baselines depend on the browser, the operating system and the screen scale, because each draws
 * fonts a little differently. Keep one folder per browser and system, as {@link #folderFor} does,
 * or take baselines inside the same CI container every time.
 */
final class VisualBaseline {

    private final Path folder;
    private final double allowedShare;
    private final int tolerance;

    VisualBaseline(Path folder, double allowedShare, int tolerance) {
        this.folder = folder;
        this.allowedShare = allowedShare;
        this.tolerance = tolerance;
    }

    /** A folder per browser and operating system, such as {@code baselines/chrome-linux}. */
    static Path folderFor(Path root, String browser) {
        String os = System.getProperty("os.name").toLowerCase().split(" ")[0];
        return root.resolve(browser.toLowerCase() + "-" + os);
    }

    enum Outcome { NEW_BASELINE, MATCHES, DIFFERS }

    record Check(Outcome outcome, double differentShare, Path diff) {
    }

    Check check(String name, BufferedImage actual) {
        try {
            Files.createDirectories(folder);
            Path baseline = folder.resolve(name + ".png");
            if (Files.notExists(baseline)) {
                ImageIO.write(actual, "png", baseline.toFile());
                return new Check(Outcome.NEW_BASELINE, 0, null);
            }
            ImageDiff.Result result = ImageDiff.compare(ImageIO.read(baseline.toFile()), actual, tolerance);
            if (result.differentShare() <= allowedShare) {
                return new Check(Outcome.MATCHES, result.differentShare(), null);
            }
            ImageIO.write(actual, "png", folder.resolve(name + ".actual.png").toFile());
            Path diff = folder.resolve(name + ".diff.png");
            ImageIO.write(result.diff(), "png", diff.toFile());
            return new Check(Outcome.DIFFERS, result.differentShare(), diff);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
