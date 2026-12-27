package io.github.logeshlodi.hybrid.reports;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;

import org.testng.SkipException;
import org.testng.TestNG;
import org.testng.annotations.Test;

/**
 * Framework test (no browser): {@link ExtentReporterNG} turns a finished TestNG run into an
 * Extent report. A tiny TestNG run of {@link Sample} is started from inside this test.
 */
public class ExtentReporterNGTest {

    @Test(groups = "unit")
    public void writesOneEntryPerTestWithItsStatus() throws Exception {
        Path dir = Files.createTempDirectory("extent-reporterng");
        Path report = dir.resolve("report.html");

        TestNG testng = new TestNG(false);
        testng.setVerbose(0);
        testng.setOutputDirectory(dir.resolve("testng").toString());
        testng.setTestClasses(new Class<?>[] {Sample.class});
        testng.addListener(new ExtentReporterNG(report));
        testng.run();

        assertThat(report).exists();
        String html = Files.readString(report);
        assertThat(html).contains("passingCheck", "failingCheck", "skippedCheck", "demo-group");
    }

    /** Not run on its own: Surefire skips nested classes, and its methods are in no selected group. */
    public static class Sample {

        @Test(groups = "demo-group")
        public void passingCheck() {
        }

        @Test
        public void failingCheck() {
            throw new AssertionError("fails on purpose");
        }

        @Test
        public void skippedCheck() {
            throw new SkipException("skipped on purpose");
        }
    }
}
