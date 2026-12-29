/**
 * Topic 27: network and console checks with WebDriver BiDi. Topic 18 listened to one console
 * message; this topic builds the checks teams put into every UI test:
 * <ul>
 *   <li>{@code NetworkRecorder}: record every request and response, and find failed ones (4xx, 5xx);</li>
 *   <li>{@code BiDiNetworkTest}: mock an API answer, simulate a server error, block a tracking call,
 *       and sign in to HTTP Basic Authentication without putting the password in the URL;</li>
 *   <li>{@code ConsoleGuard}, {@code ConsoleChecksTest}: collect console errors and JavaScript
 *       exceptions, and fail the test when there are any.</li>
 * </ul>
 * Learning note and interview questions: {@code docs/bidi-network-console.md}.
 */
package io.github.logeshlodi.selenium.lesson27_bidi_network;
