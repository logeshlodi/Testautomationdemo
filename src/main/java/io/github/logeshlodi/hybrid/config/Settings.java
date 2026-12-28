package io.github.logeshlodi.hybrid.config;

import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * The framework's settings as typed values, checked all at once before a browser starts.
 *
 * <p>{@link Config} returns strings, so a typo like {@code -Dbrowser=chorme} or
 * {@code -Dexplicit.wait.seconds=ten} used to surface late, deep inside Selenium, with a confusing
 * message. {@link #current()} reads every key once, turns it into the right type (an enum, a
 * {@link Duration}, a {@link URI}) and, when something is wrong, fails with one message that lists
 * every problem. That is the "fail fast" idea: a bad run stops in the first second, not after the
 * Grid has queued twenty sessions.
 *
 * <p>Where the browser runs is now said out loud with {@code driver.target} (environment variable {@code DRIVER_TARGET}):
 * <ul>
 *   <li>{@code local}: a browser on this machine (Selenium Manager finds the driver)</li>
 *   <li>{@code grid}: a Selenium Grid or cloud provider at {@code grid.url}</li>
 * </ul>
 * When {@code driver.target} is empty, a non-empty {@code grid.url} still means grid, so old commands
 * like {@code -Dgrid.url=http://localhost:4444} keep working.
 *
 * <p>Idea from the bookmarked selenium-java-lean-test-architecture by Elias Nogueira (MIT), which
 * uses a typed configuration and a target switch; written fresh here on top of {@link Config}.
 *
 * @param browser       which browser to start when a suite file does not name one
 * @param headless      run without a window
 * @param target        local or grid
 * @param gridUrl       the Grid address; present exactly when target is grid
 * @param explicitWait  longest wait for an element
 * @param pageLoad      longest page load
 * @param retryMax      how often RetryAnalyzer re-runs a failed test
 */
public record Settings(Browser browser, boolean headless, Target target, Optional<URI> gridUrl,
                       Duration explicitWait, Duration pageLoad, int retryMax) {

    /** The browsers the framework can start. */
    public enum Browser {
        CHROME, FIREFOX, EDGE, SAFARI;

        /** "Firefox", " edge " and "EDGE" all work; anything else is an error that names the choices. */
        public static Browser parse(String name) {
            try {
                return valueOf(name.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("browser '" + name + "' is unknown. Use chrome, firefox, edge or safari.", e);
            }
        }

        /** The lower-case name used in options, logs and suite files. */
        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** Where the browser runs. */
    public enum Target {
        LOCAL, GRID
    }

    /** Reads and checks the settings now (system properties can change between tests, so nothing is cached). */
    public static Settings current() {
        return from(Config::get);
    }

    /**
     * Reads and checks the settings from any source: {@link #current()} passes {@link Config},
     * and a unit test passes a map, so it does not depend on the machine's environment variables.
     *
     * @param lookup returns the value for a key, or an empty string when the key is not set
     */
    public static Settings from(UnaryOperator<String> lookup) {
        List<String> problems = new ArrayList<>();

        String browserText = lookup.apply("browser");
        Browser browser = parse(problems, () -> Browser.parse(browserText.isEmpty() ? "chrome" : browserText), Browser.CHROME);
        boolean headless = parseBoolean(problems, lookup, "headless", false);
        Duration explicitWait = seconds(problems, lookup, "explicit.wait.seconds", 10);
        Duration pageLoad = seconds(problems, lookup, "page.load.timeout.seconds", 30);
        int retryMax = number(problems, lookup, "retry.max", 1, 0);

        String gridText = lookup.apply("grid.url");
        String targetText = lookup.apply("driver.target");
        Target target = targetText.isEmpty()
                ? (gridText.isEmpty() ? Target.LOCAL : Target.GRID)
                : parse(problems, () -> parseTarget(targetText), Target.LOCAL);

        Optional<URI> gridUrl = Optional.empty();
        if (target == Target.GRID) {
            if (gridText.isEmpty()) {
                problems.add("driver.target is grid, so grid.url is needed, e.g. -Dgrid.url=http://localhost:4444");
            } else {
                gridUrl = Optional.ofNullable(parse(problems, () -> httpUri(gridText), null));
            }
        }

        if (!problems.isEmpty()) {
            throw new IllegalStateException("The settings have " + problems.size() + " problem(s):\n - "
                    + String.join("\n - ", problems));
        }
        return new Settings(browser, headless, target, gridUrl, explicitWait, pageLoad, retryMax);
    }

    private static Target parseTarget(String text) {
        try {
            return Target.valueOf(text.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("driver.target '" + text + "' is unknown. Use local or grid.", e);
        }
    }

    private static URI httpUri(String text) {
        URI uri;
        try {
            uri = URI.create(text.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("grid.url '" + text + "' is not a valid URL", e);
        }
        if (!"http".equals(uri.getScheme()) && !"https".equals(uri.getScheme()) || uri.getHost() == null) {
            throw new IllegalArgumentException("grid.url '" + text + "' must be an http(s) URL with a host, e.g. http://localhost:4444");
        }
        return uri;
    }

    private static boolean parseBoolean(List<String> problems, UnaryOperator<String> lookup, String key, boolean fallback) {
        String text = lookup.apply(key);
        if (text.isEmpty()) {
            return fallback;
        }
        return switch (text.toLowerCase(Locale.ROOT)) {
            case "true" -> true;
            case "false" -> false;
            default -> {
                // Boolean.parseBoolean("yes") is silently false; say it instead.
                problems.add(key + " '" + text + "' must be true or false");
                yield fallback;
            }
        };
    }

    private static Duration seconds(List<String> problems, UnaryOperator<String> lookup, String key, int fallback) {
        return Duration.ofSeconds(number(problems, lookup, key, fallback, 1));
    }

    private static int number(List<String> problems, UnaryOperator<String> lookup, String key, int fallback, int minimum) {
        String text = lookup.apply(key);
        if (text.isEmpty()) {
            return fallback;
        }
        try {
            int value = Integer.parseInt(text);
            if (value < minimum) {
                problems.add(key + " is " + value + ", but must be at least " + minimum);
                return fallback;
            }
            return value;
        } catch (NumberFormatException e) {
            problems.add(key + " '" + text + "' is not a whole number");
            return fallback;
        }
    }

    private static <T> T parse(List<String> problems, Supplier<T> parser, T fallback) {
        try {
            return parser.get();
        } catch (IllegalArgumentException e) {
            problems.add(e.getMessage());
            return fallback;
        }
    }
}
