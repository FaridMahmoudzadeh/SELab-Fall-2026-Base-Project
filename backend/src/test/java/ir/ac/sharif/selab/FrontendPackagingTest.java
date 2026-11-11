package ir.ac.sharif.selab;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class FrontendPackagingTest {

    @Test
    void rtlFrontendIsPackagedOnTheClasspath() throws Exception {
        ClassPathResource index = new ClassPathResource("static/index.html");
        assertThat(index.exists()).isTrue();

        String html = new String(index.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertThat(html).contains("lang=\"fa\"");
        assertThat(html).contains("dir=\"rtl\"");

        assertThat(new ClassPathResource("static/assets/styles.css").exists()).isTrue();
        assertThat(new ClassPathResource("static/src/main.js").exists()).isTrue();
    }
}
