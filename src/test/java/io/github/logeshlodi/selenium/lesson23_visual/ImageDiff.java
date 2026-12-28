package io.github.logeshlodi.selenium.lesson23_visual;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;

import javax.imageio.ImageIO;

/**
 * Compares two pictures pixel by pixel, the core of every visual testing tool.
 *
 * <p>Two pixels count as the same when each colour channel differs by at most {@code tolerance}
 * (0 to 255). A small tolerance ignores anti-aliasing noise; the share of differing pixels then
 * decides whether the check passes. The result also holds a "diff" picture: the baseline faded,
 * with every differing pixel in red, so a person sees at once what changed.
 */
final class ImageDiff {

    private ImageDiff() {
    }

    record Result(double differentShare, BufferedImage diff) {

        /** Percentage of pixels that differ, for messages. */
        double percent() {
            return differentShare * 100;
        }
    }

    static BufferedImage read(byte[] png) {
        try {
            return ImageIO.read(new ByteArrayInputStream(png));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static Result compare(BufferedImage expected, BufferedImage actual, int tolerance) {
        if (expected.getWidth() != actual.getWidth() || expected.getHeight() != actual.getHeight()) {
            // A different size is a layout change; every pixel counts as different.
            return new Result(1.0, actual);
        }
        int width = expected.getWidth();
        int height = expected.getHeight();
        BufferedImage diff = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        long different = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int a = expected.getRGB(x, y);
                int b = actual.getRGB(x, y);
                if (channelsDiffer(a, b, tolerance)) {
                    different++;
                    diff.setRGB(x, y, 0xFF0000);
                } else {
                    diff.setRGB(x, y, fade(a));
                }
            }
        }
        return new Result((double) different / ((long) width * height), diff);
    }

    private static boolean channelsDiffer(int a, int b, int tolerance) {
        for (int shift = 0; shift <= 16; shift += 8) {
            if (Math.abs(((a >> shift) & 0xFF) - ((b >> shift) & 0xFF)) > tolerance) {
                return true;
            }
        }
        return false;
    }

    /** Mixes a colour with white, so the red differences stand out. */
    private static int fade(int rgb) {
        int r = ((rgb >> 16) & 0xFF) / 3 + 170;
        int g = ((rgb >> 8) & 0xFF) / 3 + 170;
        int b = (rgb & 0xFF) / 3 + 170;
        return (r << 16) | (g << 8) | b;
    }
}
