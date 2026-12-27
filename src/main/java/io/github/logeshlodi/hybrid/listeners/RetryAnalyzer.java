package io.github.logeshlodi.hybrid.listeners;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import io.github.logeshlodi.hybrid.config.Config;

/**
 * Re-runs a failed test up to {@code retry.max} times (default 1).
 *
 * <p>Use it only where failures can come from outside the code under test, such as a public
 * demo site that is sometimes slow: {@code @Test(retryAnalyzer = RetryAnalyzer.class)}.
 * Retrying every test hides real bugs and flaky tests, so this project does not apply it
 * globally. The Extent report marks a retried attempt as skipped, so retries stay visible.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger LOG = LogManager.getLogger(RetryAnalyzer.class);
    private int attempts;

    @Override
    public boolean retry(ITestResult result) {
        int max = Config.getInt("retry.max", 1);
        if (attempts < max) {
            attempts++;
            LOG.warn("{} failed, retry {} of {}", result.getName(), attempts, max);
            return true;
        }
        return false;
    }
}
