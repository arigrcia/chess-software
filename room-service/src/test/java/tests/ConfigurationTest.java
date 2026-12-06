package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.infrastructure.Configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ConfigurationTest {

    @Test
    @DisplayName("The configuration file gives the port of the room service")
    void configurationShouldGivePort() {
        assertThat(Configuration.load("/configuration.json").port()).isEqualTo(8082);
    }

    @Test
    @DisplayName("A missing configuration file is reported clearly")
    void missingConfigurationShouldFail() {
        assertThatThrownBy(() -> Configuration.load("/missing.json"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("/missing.json");
    }
}