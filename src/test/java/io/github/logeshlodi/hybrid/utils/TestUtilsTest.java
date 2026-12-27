package io.github.logeshlodi.hybrid.utils;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Test;

/** Framework test (no browser): screenshot names are always valid file names. */
public class TestUtilsTest {

    @Test(groups = "unit")
    public void unsafeCharactersBecomeUnderscores() {
        assertThat(TestUtils.safe("login [admin]/1")).isEqualTo("login__admin__1");
    }
}
