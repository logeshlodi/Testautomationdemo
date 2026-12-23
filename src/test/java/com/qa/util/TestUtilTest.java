package com.qa.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Test;

/** Framework test (no browser): screenshot names are always valid file names. */
public class TestUtilTest {

    @Test(groups = "unit")
    public void unsafeCharactersBecomeUnderscores() {
        assertThat(TestUtil.safe("login [admin]/1")).isEqualTo("login__admin__1");
    }
}
