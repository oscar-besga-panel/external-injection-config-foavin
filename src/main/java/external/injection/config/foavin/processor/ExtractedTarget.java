package external.injection.config.foavin.processor;

import java.util.Objects;

/**
 * Utility POJO for ConfigFactoryProcessor, like a record
 */
final class ExtractedTarget {

    private final String valueType;
    private final boolean wrapped;

    ExtractedTarget(String valueType, boolean wrapped) {
        this.valueType = valueType;
        this.wrapped = wrapped;
    }

    String valueType() {
        return valueType;
    }

    public boolean wrapped() {
        return wrapped;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ExtractedTarget)) return false;
        ExtractedTarget extractedTarget = (ExtractedTarget) o;
        return wrapped == extractedTarget.wrapped
                && Objects.equals(valueType, extractedTarget.valueType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(valueType, wrapped);
    }

    @Override
    public String toString() {
        return "SpecKey{" +
                "valueType='" + valueType + '\'' +
                ", wrapped='" + wrapped + '\'' +
                '}';
    }
}
