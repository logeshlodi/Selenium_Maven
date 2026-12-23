/**
 * Classic examples: the {@code main()} programs from the laptop copy of this repository,
 * brought into the learning path as a second way to do each topic.
 *
 * <p>Each sub-package keeps the name it had on the laptop ({@code waitConceptExamples},
 * {@code framesHandlingExamples}, ...), and each class keeps its name. They were updated to
 * Selenium 4 and Java 25: no driver paths (Selenium Manager finds the driver),
 * {@code Duration} waits instead of {@code Thread.sleep}, options classes instead of
 * {@code DesiredCapabilities}, {@code quit()} in {@code finally}, and output files under
 * {@code target/classic} instead of a {@code D:\} folder.
 *
 * <p>They were written for live public practice sites (LetCode, LeafGround, demoqa, jQuery UI and
 * others), which change. So each program opens a local copy of its page by default
 * ({@code src/test/resources/site/classic}, see {@link com.lodi.selenium.classic.Classic#page}),
 * the live site with {@code -Dclassic.live=true}, and checks what it teaches with
 * {@link com.lodi.selenium.classic.Classic#check}. {@code ClassicProgramsRunTest} runs every one
 * of them in CI; the programs marked {@link com.lodi.selenium.classic.NeedsDesktop} also run on a
 * virtual screen. The numbered topic packages ({@code t01} to {@code t20}) are the tested
 * versions; {@code docs/CLASSIC-EXAMPLES.md} maps every program to its topic.
 *
 * <p>Run one (the browser opens so you can watch):
 * <pre>
 * ./mvnw -q test-compile exec:java -Dexec.mainClass=com.lodi.selenium.classic.waitConceptExamples.ImplicitWait
 * </pre>
 */
package com.lodi.selenium.classic;
