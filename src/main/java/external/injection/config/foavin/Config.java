package external.injection.config.foavin;

import jakarta.inject.Qualifier;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Qualifier for a property in the code
 */
@Qualifier
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD})
public @interface Config {

    String NONE = "__NO0NES_null__";

    /**
     * Required
     * Name of the property
     */
    String value();

    /**
     * Optional
     * Value if the provider returns null
     */
    String defaultValue() default NONE;

    /**
     * Optional
     * If true launch a ConfigNotFoundException is the value of the property is null (and there's no default value or is empty)
     */
    boolean errorIfNotFound() default false;
}