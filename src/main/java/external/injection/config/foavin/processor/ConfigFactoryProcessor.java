package external.injection.config.foavin.processor;

import external.injection.config.foavin.Config;
import io.avaje.inject.Bean;

import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.Filer;
import javax.annotation.processing.Messager;
import javax.annotation.processing.ProcessingEnvironment;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.annotation.processing.SupportedSourceVersion;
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

    private static final String JAVA_LANG_STRING  = "java.lang.String";
    private static final String JAVA_LANG_BOOLEAN = "java.lang.Boolean";
    private static final String JAVA_LANG_BYTE    = "java.lang.Byte";
    private static final String JAVA_LANG_SHORT   = "java.lang.Short";
    private static final String JAVA_LANG_INTEGER = "java.lang.Integer";
    private static final String JAVA_LANG_LONG    = "java.lang.Long";
    private static final String JAVA_LANG_FLOAT   = "java.lang.Float";
    private static final String JAVA_LANG_DOUBLE  = "java.lang.Double";
    private static final String JAVA_LANG_CHARACTER  = "java.lang.Character";

    private static final String JAVA_BOOLEAN = "boolean";
    private static final String JAVA_BYTE    = "byte";
    private static final String JAVA_SHORT   = "short";
    private static final String JAVA_INT     = "int";
    private static final String JAVA_LONG    = "long";
    private static final String JAVA_FLOAT   = "float";
    private static final String JAVA_DOUBLE  = "double";
    private static final String JAVA_CHAR    = "char";

    private static final String PACKAGE_NAME = "external.injection.config.foavin";
    private static final String CLASS_NAME = "GeneratedConfigFactory";

    private static final String CONFIG_VALUE_ANNOTATION = "external.injection.config.foavin.ConfigValue";

    private static final Set<String> SUPPORTED_VALUE_ANNOTATIONS = Set.of(
            JAVA_LANG_STRING, JAVA_LANG_CHARACTER, JAVA_LANG_BOOLEAN,
            JAVA_LANG_BYTE, JAVA_LANG_SHORT, JAVA_LANG_INTEGER,
            JAVA_LANG_LONG, JAVA_LANG_FLOAT, JAVA_LANG_DOUBLE);

    private static final Set<TypeKind> SUPPORTED_TYPE_KINDS = Set.of(
            TypeKind.CHAR, TypeKind.BOOLEAN,
            TypeKind.BYTE, TypeKind.SHORT,
            TypeKind.INT, TypeKind.LONG,
            TypeKind.FLOAT, TypeKind.DOUBLE
    );

    private static final Set<String> SUPPORTED_VALUE_TYPES = Set.of(
            JAVA_LANG_STRING, JAVA_LANG_CHARACTER, JAVA_LANG_BOOLEAN,
            JAVA_LANG_BYTE, JAVA_LANG_SHORT, JAVA_LANG_INTEGER,
            JAVA_LANG_LONG, JAVA_LANG_FLOAT, JAVA_LANG_DOUBLE);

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
        messager.printMessage(Diagnostic.Kind.NOTE, "ConfigFactoryProcessor running");
    }

    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
        Set<SpecKey> collectedSpecs = new HashSet<>();
        for (Element element : roundEnv.getElementsAnnotatedWith(Config.class)) {
            if (element.getKind() == ElementKind.METHOD && element.getAnnotation(Bean.class) != null) {
                // Skip @Bean methods emitted by GeneratedConfigFactory during follow-up rounds.
                continue;
            }

            if (!(element instanceof VariableElement)) {
                messager.printMessage(
                        Diagnostic.Kind.ERROR,
                        "ConfigFactoryProcessor @Config can only be placed on fields or parameters",
                        element);
                continue;
            }

            VariableElement varElement = (VariableElement) element;
            if (varElement.getKind() != ElementKind.FIELD && varElement.getKind() != ElementKind.PARAMETER) {
                messager.printMessage(
                        Diagnostic.Kind.ERROR,
                        "ConfigFactoryProcessor @Config can only be placed on fields or parameters",
                        element);
                continue;
            }

            TypeMirror targetType = varElement.asType();
            ExtractedTarget target = extractTarget(targetType);
            Config cfg = element.getAnnotation(Config.class);
            String key = cfg == null ? null : cfg.value().trim();

            if (target == null) {
                messager.printMessage(
                        Diagnostic.Kind.ERROR,
                        "ConfigFactoryProcessor Unsupported @Config target type (expected ConfigValue<String|Boolean|Integer|Long|Double> or String|Long): "
                                + targetType,
                        element);
                continue;
            }
            if (key == null || key.isEmpty()) {
                messager.printMessage(
                        Diagnostic.Kind.ERROR,
                        "@Config value() must not be blank",
                        element);
                continue;
            }

            collectedSpecs.add(new SpecKey(
                    key,
                    cfg.defaultValue(),
                    cfg.errorIfNotFound(),
                    target.valueType(),
                    target.wrapped()));
        }

        if (!roundEnv.processingOver() && !factoryWritten && !collectedSpecs.isEmpty()) {
            writeFactoryClass(collectedSpecs);
            factoryWritten = true;
            String msg = MessageFormat.format("ConfigFactoryProcessor generated {0}.{1}", PACKAGE_NAME, CLASS_NAME);
            messager.printMessage(Diagnostic.Kind.NOTE, msg);
        }
        return false;
    }

    private ExtractedTarget extractTarget(TypeMirror type) {
        if (type == null) {
            return null;
        }
        if (SUPPORTED_TYPE_KINDS.contains(type.getKind())) {
            return resolveExtractedTypeKind(type);
        }


        if (type.getKind() != TypeKind.DECLARED) {
            return null;
        }

        String erasedName = types.erasure(type).toString();
        if (SUPPORTED_VALUE_ANNOTATIONS.contains(erasedName)) {
            return resolveExtractedTarget(erasedName);
        }

        TypeElement configValueElement = elements.getTypeElement(CONFIG_VALUE_ANNOTATION);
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
        return SUPPORTED_VALUE_TYPES.contains(argName)
                ? new ExtractedTarget(argName, true)
                : null;
    }

    ExtractedTarget resolveExtractedTypeKind(TypeMirror type) {
        switch (type.getKind()) {
            case CHAR: return new ExtractedTarget("char", false);
            case BOOLEAN: return new ExtractedTarget("boolean", false);
            case BYTE: return new ExtractedTarget("byte", false);
            case SHORT: return new ExtractedTarget("short", false);
            case INT: return new ExtractedTarget("int", false);
            case LONG: return new ExtractedTarget("long", false);
            case FLOAT: return new ExtractedTarget("float", false);
            case DOUBLE: return new ExtractedTarget("double", false);
            default:
                throw new IllegalArgumentException("supported annotation type kind not found: " + type);
        }
    }

    ExtractedTarget resolveExtractedTarget(String erasedName) {
        switch (erasedName) {
            case JAVA_LANG_STRING:
                return new ExtractedTarget(JAVA_LANG_STRING, false);
            case JAVA_LANG_CHARACTER:
                return new ExtractedTarget(JAVA_LANG_CHARACTER, false);
            case JAVA_LANG_BOOLEAN:
                return new ExtractedTarget(JAVA_LANG_BOOLEAN, false);
            case JAVA_LANG_BYTE:
                return new ExtractedTarget(JAVA_LANG_BYTE, false);
            case JAVA_LANG_SHORT:
                return new ExtractedTarget(JAVA_LANG_SHORT, false);
            case JAVA_LANG_INTEGER:
                return new ExtractedTarget(JAVA_LANG_INTEGER, false);
            case JAVA_LANG_LONG:
                return new ExtractedTarget(JAVA_LANG_LONG, false);
            case JAVA_LANG_FLOAT:
                return new ExtractedTarget(JAVA_LANG_FLOAT, false);
            case JAVA_LANG_DOUBLE:
                return new ExtractedTarget(JAVA_LANG_DOUBLE, false);
            default:
                throw new IllegalArgumentException("supported annotation type not found: " + erasedName);
        }
    }

    void writeFactoryClass(Set<SpecKey> collectedSpecs) {
        StringBuilder sb = new StringBuilder();
        appendClassHeader(sb);
        int index = 0;
        for (SpecKey spec : collectedSpecs) {
            appendBeanMethod(sb, spec, index++);
        }
        sb.append("}\n");
        try {
            JavaFileObject sourceFile = filer.createSourceFile(PACKAGE_NAME + "." + CLASS_NAME);
            try (Writer writer = sourceFile.openWriter()) {
                writer.write(sb.toString());
            }
        } catch (IOException e) {
            String msg = MessageFormat.format("ConfigFactoryProcessor Failed to generate {0}.{1} error: {2}",
                    PACKAGE_NAME, CLASS_NAME, e.getMessage());
            messager.printMessage(Diagnostic.Kind.ERROR, msg);
        }
    }

    void appendClassHeader(StringBuilder sb) {
        sb.append("package ").append(PACKAGE_NAME).append(";\n\n");
        sb.append("import io.avaje.inject.Bean;\n");
        sb.append("import io.avaje.inject.Factory;\n");
        sb.append("import io.avaje.inject.spi.Generated;\n\n");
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
        final String kindPrefix = spec.wrapped() ? "config" : "raw";
        final String methodName = kindPrefix + "_" + idx + "_" + sanitizeIdentifier(spec.propertyKey());
        final String escapedKey = escapeJava(spec.propertyKey());
        final String escapedDefault = escapeJava(spec.defaultValue());
        final String returnType = spec.wrapped()
                ? "ConfigValue<" + spec.returnType() + ">"
                : spec.returnType();

        sb.append("  @Bean\n");
        sb.append("  @Config(value=\"").append(escapedKey).append("\", ");
        sb.append("defaultValue=\"").append(escapedDefault).append("\", ");
        sb.append("errorIfNotFound=").append(spec.errorIfNotFound()).append(")\n");
        sb.append("  public ").append(returnType).append(" ").append(methodName).append("() {\n");
        String providerMethodName = spec.wrapped()
                ? providerMethodName(spec)
                : resolverMethodName(spec);
        sb.append("    return provider.")
                .append(providerMethodName)
                .append("(\"")
                .append(escapedKey)
                .append("\", \"")
                .append(escapedDefault)
                .append("\", ")
                .append(spec.errorIfNotFound())
                .append(");\n");
        sb.append("  }\n\n");
    }

    String providerMethodName(SpecKey spec) {
        switch (spec.returnType()) {
            case JAVA_LANG_STRING:
                return "resolveStringConfigValue";
            case JAVA_LANG_CHARACTER:
                return "resolveCharacterConfigValue";
            case JAVA_LANG_BOOLEAN:
                return "resolveBooleanConfigValue";
            case JAVA_LANG_BYTE:
                return "resolveByteConfigValue";
            case JAVA_LANG_SHORT:
                return "resolveShortConfigValue";
            case JAVA_LANG_INTEGER:
                return "resolveIntegerConfigValue";
            case JAVA_LANG_LONG:
                return "resolveLongConfigValue";
            case JAVA_LANG_FLOAT:
                return "resolveFloatConfigValue";
            case JAVA_LANG_DOUBLE:
                return "resolveDoubleConfigValue";
            default:
                throw new IllegalArgumentException("spec return type not found: " + spec.returnType());
        }
    }

    String resolverMethodName(SpecKey spec) {
        switch (spec.returnType()) {
            case JAVA_LANG_STRING:
                return "resolveString";
            case JAVA_CHAR:
            case JAVA_LANG_CHARACTER:
                return "resolveCharacter";
            case JAVA_BOOLEAN:
            case JAVA_LANG_BOOLEAN:
                return "resolveBoolean";
            case JAVA_BYTE:
            case JAVA_LANG_BYTE:
                return "resolveByte";
            case JAVA_SHORT:
            case JAVA_LANG_SHORT:
                return "resolveShort";
            case JAVA_INT:
            case JAVA_LANG_INTEGER:
                return "resolveInteger";
            case JAVA_LONG:
            case JAVA_LANG_LONG:
                return "resolveLong";
            case JAVA_FLOAT:
            case JAVA_LANG_FLOAT:
                return "resolveFloat";
            case JAVA_DOUBLE:
            case JAVA_LANG_DOUBLE:
                return "resolveDouble";
            default:
                throw new IllegalArgumentException("resolver return type not found: " + spec.returnType());
        }
    }

    private static String sanitizeIdentifier(String raw) {
        return raw.replaceAll("[^A-Za-z0-9_]", "_");
    }

    private static String escapeJava(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

}