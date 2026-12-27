package io.github.logeshlodi.selenium.classic.advanced;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import org.openqa.selenium.io.Zip;

import io.github.logeshlodi.selenium.classic.Classic;

/**
 * Zip and unzip a folder with Selenium's own {@code org.openqa.selenium.io.Zip} class (the
 * class Selenium uses to send files and Firefox profiles to a remote browser). Topic 13 (files).
 * No browser opens.
 *
 * <p>Changed: the laptop version unzipped a {@code Books.zip} of e-books, which is not in the
 * repository. Now the program writes a small folder under {@code target/classic/zip}, zips it
 * ({@code Zip.zip} returns the zip as Base64 text), saves the zip, and unzips it again into
 * another folder, and checks that both files came back unchanged. Pass
 * {@code -Dzip.file=<path to a .zip>} to unzip one of your own instead.
 */
public class ZipFileExample {

    public static void main(String[] args) throws IOException {
        Path work = Classic.outputDir("zip");

        String ownZip = System.getProperty("zip.file");
        if (ownZip != null && !ownZip.isBlank()) {
            // Unzip the folder
            Path target = work.resolve("unzipped-own");
            try (InputStream in = Files.newInputStream(Path.of(ownZip))) {
                Zip.unzip(in, target.toFile());
            }
            System.out.println("Unzipped " + ownZip + " into " + target.toAbsolutePath());
            try (var files = Files.list(target)) {
                Classic.check(files.findAny().isPresent(), "the zip had something in it");
            }
            return;
        }

        Path folder = Files.createDirectories(work.resolve("notes"));
        Files.writeString(folder.resolve("first.txt"), "First file\n");
        Files.writeString(folder.resolve("second.txt"), "Second file\n");

        // Zip the folder
        String zip = Zip.zip(folder.toFile());
        Path zipFile = work.resolve("notes.zip");
        Files.write(zipFile, Base64.getDecoder().decode(zip));
        System.out.println("Zipped " + folder.toAbsolutePath() + " into " + zipFile.toAbsolutePath());

        // Unzip the folder
        Path unzipped = work.resolve("unzipped");
        try (InputStream in = Files.newInputStream(zipFile)) {
            Zip.unzip(in, unzipped.toFile());
        }
        try (var files = Files.list(unzipped)) {
            files.forEach(file -> System.out.println("Unzipped: " + file.getFileName()));
        }
        Classic.checkEquals("First file", Files.readString(unzipped.resolve("first.txt")).strip(), "first.txt came back unchanged");
        Classic.checkEquals("Second file", Files.readString(unzipped.resolve("second.txt")).strip(), "second.txt came back unchanged");
    }
}
