package io.github.logeshlodi.selenium.classic;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a classic program that uses {@code java.awt.Robot} or the system clipboard, in whole or
 * in part. Such a step needs a desktop and a visible browser, so on a headless machine the program
 * prints {@code Skipped: ... needs a desktop} for that step (see {@link Classic#desktop(String)}).
 *
 * <p>CI runs these programs a second time in the "classic desktop programs" job, on a virtual
 * screen ({@code xvfb-run}) with a visible browser and {@code -Dclassic.desktop=required}, where a
 * missing desktop fails the run instead of skipping.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface NeedsDesktop {

    /** What the desktop is needed for, shown in docs and test names. */
    String value();
}
