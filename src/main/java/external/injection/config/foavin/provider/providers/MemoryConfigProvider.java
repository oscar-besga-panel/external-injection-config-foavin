package external.injection.config.foavin.provider.providers;

import external.injection.config.foavin.provider.ConfigProvider;
import external.injection.config.foavin.provider.OnChangeHelper;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * A config provider backed by a tree map in memory
 * Can change it values at any time, and it will fire a changeEvent method
 */
public class MemoryConfigProvider extends OnChangeHelper implements ConfigProvider {

    private final Map<String, String> properties = new TreeMap<>();

    public int size() {
        return properties.size();
    }

    public boolean isEmpty() {
        return properties.isEmpty();
    }

    public boolean containsKey(Object key) {
        return properties.containsKey(key);
    }

    public String put(String key, String value) {
        String previous = properties.put(key, value);
        changeEvent();
        return previous;

    }

    public void putAll(Map<? extends String, ? extends String> m) {
        properties.putAll(m);
        changeEvent();
    }

    public void clear() {
        properties.clear();
    }

    public String putIfAbsent(String key, String value) {
        String previous = properties.putIfAbsent(key, value);
        changeEvent();
        return previous;
    }

    public String computeIfAbsent(String key, Function<? super String, ? extends String> mappingFunction) {
        String current = properties.computeIfAbsent(key, mappingFunction);
        changeEvent();
        return current;
    }

    public String computeIfPresent(String key, BiFunction<? super String, ? super String, ? extends String> remappingFunction) {
        String current = properties.computeIfPresent(key, remappingFunction);
        changeEvent();
        return current;
    }

    @Override
    @Nullable
    public String getRaw(String property) {
        return properties.get(property);
    }

}
