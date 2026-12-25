package external.injection.config.foavin.provider;

import external.injection.config.foavin.provider.providers.DefaultSystemAndEnvConfigProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class DefaultSystemAndEnvConfigProviderTest {


    private DefaultSystemAndEnvConfigProvider provider;

    @BeforeEach
    void setUp() {
        provider = DefaultSystemAndEnvConfigProvider.INSTANCE;
    }

    @Test
    void checkData() {
        assertNotNull(provider.getRaw("USER"));
    }

}
