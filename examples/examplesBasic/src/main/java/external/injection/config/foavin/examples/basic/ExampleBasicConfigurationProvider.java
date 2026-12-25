package external.injection.config.foavin.examples.basic;

import external.injection.config.foavin.provider.providers.MemoryConfigProvider;
import external.injection.config.foavin.provider.OnChangeHelper;
import external.injection.config.foavin.provider.OnChangeListener;
import jakarta.inject.Singleton;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Singleton
public class ExampleBasicConfigurationProvider extends MemoryConfigProvider {

    public static final Map<String, String> EXAMPLES;

    static {
        Map<String, String> data = new HashMap<>();
        data.put("example_string","hello world");
        data.put("example_boolean","false");
        data.put("example_char","a");
        data.put("example_byte","2");
        data.put("example_short","4");
        data.put("example_int","42");
        data.put("example_long","4422");
        data.put("example_float","3.14");
        data.put("example_double","6.28");
        data.put("example_list","a,b,c");
        data.put("example_map","a=1,b=2,c=3");
        data.put("example_duration","PT5S");
        EXAMPLES = Collections.unmodifiableMap(data);
    }

    private final OnChangeHelper onChangeHelper;

    ExampleBasicConfigurationProvider() {
        this.onChangeHelper = new OnChangeHelper(true);
        this.putAll(EXAMPLES);
    }

    public void addListener(OnChangeListener listener) {
        onChangeHelper.addListener(listener);
    }

    @Override
    public void changeEvent() {
        onChangeHelper.changeEvent();
    }

}
