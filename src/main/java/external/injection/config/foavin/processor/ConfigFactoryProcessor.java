package external.injection.config.foavin.processor;

import external.injection.config.foavin.Config;
import io.avaje.inject.Bean;

import javax.annotation.processing.*;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.VariableElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Elements;
import javax.lang.model.util.Types;
import javax.tools.Diagnostic;
import javax.tools.JavaFileObject;
import java.io.IOException;
import java.io.Writer;
import java.text.MessageFormat;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@SupportedAnnotationTypes("external.injection.config.foavin.Config")
@SupportedSourceVersion(SourceVersion.RELEASE_11)
public class ConfigFactoryProcessor extends AbstractProcessor {

    private static final String PACKAGE_NAME = "external.injection.config.foavin";
    private static final String CLASS_NAME = "GeneratedConfigFactory";

    private static final String CONFIG_VALUE_TYPE = "external.injection.config.foavin.ConfigValue";
    private static final Set<String> SUPPORTED_VALUE_TYPES = Set.of(
            "java.lang.String",
            "java.lang.Boolean",
            "java.lang.Integer",
            "java.lang.Long",
            "java.lang.Double");

    private Filer filer;
    private Messager messager;
    private Elements elements;
    private Types types;

    private boolean factoryWritten = false;

    @Override
    public synchronized void init(ProcessingEnvironment processingEnv) {
        super.init(processingEnv);

        this.filer = processingEnv.getFiler();
        this.messager = processingEnv.getMessager();
        this.elements = processingEnv.getElementUtils();
        this.types = processingEnv.getTypeUtils();
        messager.printMessage(Diagnostic.Kind.NOTE, "Running ConfigFactoryProcessor");
    }

    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
        Set<SpecKey> collectedSpecs = new HashSet<>();
        for (Element element : roundEnv.getElementsAnnotatedWith(Config.class)) {
            TypeMirror targetType = element.asType();
            String valueType = extractValueType(targetType);
            Config cfg = element.getAnnotation(Config.class);
            String key = cfg == null ? null : cfg.value().trim();
            boolean valid = checkIfValid(element, valueType, targetType, key);
            if (valid) {
                collectedSpecs.add(new SpecKey(key, cfg.defaultValue(), cfg.errorIfNotFound(), valueType));
            }
        }
        if (!roundEnv.processingOver() && !factoryWritten && !collectedSpecs.isEmpty()) {
            writeFactoryClass(collectedSpecs);
            factoryWritten = true;
        }
        return false;
    }

    private boolean checkIfValid(Element element, String valueType, TypeMirror targetType, String key) {
        boolean valid = true;
        if (element.getKind() == ElementKind.METHOD) {
            // If it's a @Bean method (like in GeneratedConfigFactory), it's a factory producer, not an injection point
            if (element.getAnnotation(Bean.class) != null) {
                valid = false;
            }
        }
        if (valid && !(element instanceof VariableElement)) {
            VariableElement varElement = (VariableElement) element;
            if ((varElement.getKind() != ElementKind.FIELD && varElement.getKind() != ElementKind.PARAMETER)) {
                messager.printMessage(
                        Diagnostic.Kind.ERROR,
                        "@Config can only be placed on fields or parameters",
                        element);
                valid = false;
            }
        }
        if (valid && valueType == null) {
            messager.printMessage(
                    Diagnostic.Kind.ERROR,
                    "Unsupported @Config target type (expected ConfigurationValue<String|Boolean|Integer|Long|Double>): "
                            + targetType,
                    element);
            valid = false;
        }
        if (valid && (key == null || key.isEmpty())) {
            messager.printMessage(
                    Diagnostic.Kind.ERROR,
                    "@Config value() must not be blank",
                    element);
            valid = false;
        }
        return valid;
    }

    String extractValueType(TypeMirror type) {
        if (type == null || type.getKind() != TypeKind.DECLARED) {
            return null;
        }

        TypeElement configValueElement = elements.getTypeElement(CONFIG_VALUE_TYPE);
        if (configValueElement == null) {
            return null;
        }

        TypeMirror erasedTarget = types.erasure(type);
        TypeMirror erasedConfigValue = types.erasure(configValueElement.asType());
        if (!types.isSameType(erasedTarget, erasedConfigValue)) {
            return null;
        }

        DeclaredType declaredType = (DeclaredType) type;
        List<? extends TypeMirror> typeArgs = declaredType.getTypeArguments();
        if (typeArgs.size() != 1) {
            return null;
        }

        TypeMirror arg = typeArgs.get(0);
        if (arg.getKind() != TypeKind.DECLARED) {
            return null;
        }

        String argName = types.erasure(arg).toString();
        return SUPPORTED_VALUE_TYPES.contains(argName) ? argName : null;
    }

    void writeFactoryClass(Set<SpecKey> collectedSpecs) {
        StringBuilder sb = new StringBuilder();
        appendClassHeader(sb);
        int index = 0;
        for (SpecKey spec : collectedSpecs) {
            appendBeanMethod(sb, spec, index++);
        }
        sb.append("}");
        try {
            JavaFileObject sourceFile = filer.createSourceFile(PACKAGE_NAME + "." + CLASS_NAME);
            try (Writer writer = sourceFile.openWriter()) {
                writer.write(sb.toString());
            }
        } catch (IOException e) {
            messager.printMessage(
                    Diagnostic.Kind.ERROR,
                    "Failed to generate " + PACKAGE_NAME + "." + CLASS_NAME + ": " + e.getMessage());
        }
    }

    void appendClassHeader(StringBuilder sb) {
        sb.append("package ").append(PACKAGE_NAME).append(";\n\n");
        sb.append("import io.avaje.inject.Bean;\n");
        sb.append("import io.avaje.inject.spi.Generated;\n");
        sb.append("import io.avaje.inject.Factory;\n");
        sb.append("import jakarta.inject.Named;\n\n");
        sb.append("import external.injection.config.foavin.Config;\n");
        sb.append("import external.injection.config.foavin.ConfigValue;\n");
        sb.append("import external.injection.config.foavin.provider.ConfigProvider;\n\n");
        sb.append("@Generated(\"external.injection.config.foavin.processor.ConfigFactoryProcessor\")\n");
        sb.append("@Factory\n");
        sb.append("public class ").append(CLASS_NAME).append(" {\n\n");
        sb.append("  private final ConfigProvider provider;\n\n");
        sb.append("  public ").append(CLASS_NAME).append("(ConfigProvider provider) {\n");
        sb.append("    this.provider = provider;\n");
        sb.append("  }\n\n");
    }

    void appendBeanMethod(StringBuilder sb, SpecKey spec, int idx) {
        String methodName = "config_" + idx + "_" + sanitizeIdentifier(spec.propertyKey());
        String escapedKey = escapeJava(spec.propertyKey());
        String escapedDefault = escapeJava(spec.defaultValue());
        sb.append("  @Bean\n");
        sb.append("  @Config(value=\"").append(escapedKey).append("\", ");
        sb.append("defaultValue=\"").append(escapedDefault).append("\", ");
        sb.append("errorIfNotFound=").append(spec.errorIfNotFound()).append(")\n");
        sb.append("  public ConfigValue<")
                .append(spec.returnType())
                .append("> ")
                .append(methodName)
                .append("() {\n");
        sb.append("    return provider.").append(providerMethodName(spec));
        String parameters = MessageFormat.format("(\"{0}\", \"{1}\", {2});\n",
                escapedKey, escapedDefault, spec.errorIfNotFound());
        sb.append(parameters);
        sb.append("  }\n\n");
    }

    String providerMethodName(SpecKey spec) {
        switch (spec.returnType()) {
            case "java.lang.String": return "resolveStringConfigValue";
            case "boolean":
            case "java.lang.Boolean": return "resolveBooleanConfigValue";
            case "int":
            case "java.lang.Integer": return "resolveIntegerConfigValue";
            case "long":
            case "java.lang.Long": return "resolveLongConfigValue";
            case "double":
            case "java.lang.Double": return "resolveDoubleConfigValue";
            default:
                throw new IllegalArgumentException("spec return type not found: " + spec.returnType());
        }

    }

    private static String sanitizeIdentifier(String raw) {
        return raw.replaceAll("[^A-Za-z0-9_]", "_");
    }

    private static String escapeJava(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

}