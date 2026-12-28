/**
 * The controls examples: one working test of every common web control and browser feature,
 * each through a page object in {@code io.github.logeshlodi.hybrid.pages.controls} (Dec 2026).
 *
 * <p>Every test is in TestNG groups "live" and "controls": the pages are public practice sites
 * (see {@link io.github.logeshlodi.hybrid.practice.ControlUrls}) with no local copy, so they run
 * with {@code ./mvnw verify -Plive} or the suite file {@code suites/controls.xml}, and in CI's live
 * job. A public site is the one place where a retry is fair, so they use RetryAnalyzer, as
 * LiveLoginPageTest does. The full list, with the site of each, is in docs/controls.md.
 */
package io.github.logeshlodi.hybrid.tests.controls;
