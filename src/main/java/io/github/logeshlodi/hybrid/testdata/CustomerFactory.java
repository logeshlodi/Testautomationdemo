package io.github.logeshlodi.hybrid.testdata;

import java.util.Locale;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import io.github.logeshlodi.hybrid.config.Config;
import io.github.logeshlodi.hybrid.model.Customer;
import net.datafaker.Faker;

/**
 * Makes signup data for tests: one method per kind of customer a test needs (a data factory).
 *
 * <p>Why a factory next to the {@link Customer} builder: the builder states <em>how</em> to
 * build one customer; the factory knows <em>which</em> customers the tests need ("a new valid
 * customer", "one whose passwords differ") and fills them with fresh, realistic values from
 * <a href="https://www.datafaker.net/">Datafaker</a>. A test then reads like its intent:
 * {@code CustomerFactory.withMismatchedPasswords()}.
 *
 * <p>Two rules keep made-up data safe and useful:
 * <ul>
 *   <li>E-mail addresses use {@code example.com}, a domain reserved for examples, so no mail can
 *       reach a real person, and each address gets a counter so two tests never collide on a
 *       shop that keeps every account.</li>
 *   <li>Random but repeatable: the seed comes from {@code data.seed} or is picked and logged once
 *       per run. Copy it into {@code -Ddata.seed=...} to get the very same data again when a
 *       failure needs repeating.</li>
 * </ul>
 *
 * <p>Idea from the bookmarked selenium-java-lean-test-architecture by Elias Nogueira (MIT), whose
 * data factory uses Datafaker; written fresh here for this project's signup form.
 */
public final class CustomerFactory {

    private static final Logger LOG = LogManager.getLogger(CustomerFactory.class);
    private static final long SEED = pickSeed();
    private static final Faker FAKER = new Faker(Locale.ENGLISH, new Random(SEED));
    private static final AtomicLong COUNTER = new AtomicLong();

    private CustomerFactory() {
    }

    /** The seed this run uses, for logs and reports. */
    public static long seed() {
        return SEED;
    }

    /** A new customer that passes every check of the form. */
    public static Customer valid() {
        String first;
        String last;
        // Datafaker shares one Random; synchronise so parallel tests do not interleave its values.
        synchronized (FAKER) {
            first = FAKER.name().firstName();
            last = FAKER.name().lastName();
        }
        return Customer.builder()
                .gender(COUNTER.get() % 2 == 0 ? "F" : "M")
                .firstName(first)
                .lastName(last)
                .email(uniqueEmail(first, last))
                .password(password())
                .build();
    }

    /** A valid customer whose confirmation password differs from the password. */
    public static Customer withMismatchedPasswords() {
        Customer base = valid();
        return Customer.builder()
                .gender(base.gender()).firstName(base.firstName()).lastName(base.lastName())
                .email(base.email()).password(base.password())
                .confirmPassword(base.password() + "x")
                .build();
    }

    /** Every field empty: for the required-field messages. */
    public static Customer blank() {
        return Customer.builder().gender("").firstName("").lastName("").email("").password("").build();
    }

    /** A password the form accepts: at least six characters, with an upper-case letter, a digit and a symbol. */
    private static String password() {
        synchronized (FAKER) {
            return FAKER.credentials().password(8, 12, true, true, true);
        }
    }

    private static String uniqueEmail(String first, String last) {
        String local = (first + "." + last).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9.]", "");
        return local + "." + Long.toString(SEED, 36).replace("-", "n") + "." + COUNTER.incrementAndGet() + "@example.com";
    }

    private static long pickSeed() {
        String configured = Config.get("data.seed");
        long seed = configured.isEmpty() ? new Random().nextLong() : Long.parseLong(configured);
        LOG.info("CustomerFactory data seed: {} (repeat this data with -Ddata.seed={})", seed, seed);
        return seed;
    }
}
