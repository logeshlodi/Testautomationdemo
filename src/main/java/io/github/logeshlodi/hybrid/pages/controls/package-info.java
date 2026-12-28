/**
 * Page objects for the controls examples: one class per practice page, one working example of
 * every common web control (Dec 2026).
 *
 * <p>They follow the same rules as the project's own pages: locators stay private, methods are
 * named after what a user does, waits are explicit (see {@link io.github.logeshlodi.hybrid.pages.BasePage}),
 * and a method that leads to another page returns it. The address is passed to {@code open(url)},
 * so a test (through {@code ControlUrls}) decides which site, as with the login page.
 */
package io.github.logeshlodi.hybrid.pages.controls;
