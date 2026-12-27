package external.injection.config.foavin.processor;

import external.injection.config.foavin.Config;
import io.avaje.inject.Bean;
import org.jspecify.annotations.Nullable;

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
public final class ConfigFactoryProcessor extends AbstractProcessor {

    private static final String JAVA_LANG_STRING    = "java.lang.String";
    private static final String JAVA_LANG_BOOLEAN   = "java.lang.Boolean";
    private static final String JAVA_LANG_BYTE      = "java.lang.Byte";
    private static final String JAVA_LANG_SHORT     = "java.lang.Short";
    private static final String JAVA_LANG_INTEGER   = "java.lang.Integer";
    private static final String JAVA_LANG_LONG      = "java.lang.Long";
    private static final String JAVA_LANG_FLOAT     = "java.lang.Float";
    private static final String JAVA_LANG_DOUBLE    = "java.lang.Double";
    private static final String JAVA_LANG_CHARACTER = "java.lang.Character";
    private static final String JAVA_TIME_DURATION  = "java.time.Duration";
    private static final String JAVA_UTIL_LIST      = "java.util.List";
    private static final String JAVA_UTIL_MAP      = "java.util.Map";


    private static final String JAVA_BOOLEAN = "boolean";
    private static final String JAVA_BYTE    = "byte";
    private static final String JAVA_SHORT   = "short";
    private static final String JAVA_INT     = "int";
    private static final String JAVA_LONG    = "long";
    private static final String JAVA_FLOAT   = "float";
    private static final String JAVA_DOUBLE  = "double";
    private static final String JAVA_CHAR    = "char";

    private static final String LIST_OF_STRING = "List<java.lang.String>";
    private static final String MAP_OF_STRING = "Map<java.lang.String,java.lang.String>";

    private static final String PACKAGE_NAME = "external.injection.config.foavin";
    private static final String CLASS_NAME = "GeneratedConfigFactory";

    private static final String CONFIG_VALUE_ANNOTATION = "external.injection.config.foavin.ConfigValue";

    private static final Set<String> SUPPORTED_VALUE_ANNOTATIONS = Set.of(
            JAVA_LANG_STRING, JAVA_LANG_CHARACTER, JAVA_LANG_BOOLEAN,
            JAVA_LANG_BYTE, JAVA_LANG_SHORT, JAVA_LANG_INTEGER,
            JAVA_LANG_LONG, JAVA_LANG_FLOAT, JAVA_LANG_DOUBLE,
            JAVA_TIME_DURATION);

    private static final Set<TypeKind> SUPPORTED_TYPE_KINDS = Set.of(
            TypeKind.CHAR, TypeKind.BOOLEAN,
            TypeKind.BYTE, TypeKind.SHORT,
            TypeKind.INT, TypeKind.LONG,
            TypeKind.FLOAT, TypeKind.DOUBLE
    );

    private static final Set<String> SUPPORTED_VALUE_TYPES = Set.of(
            JAVA_LANG_STRING, JAVA_LANG_CHARACTER, JAVA_LANG_BOOLEAN,
            JAVA_LANG_BYTE, JAVA_LANG_SHORT, JAVA_LANG_INTEGER,
            JAVA_LANG_LONG, JAVA_LANG_FLOAT, JAVA_LANG_DOUBLE,
            JAVA_TIME_DURATION);

    private Filer filer;
    private Messager messager;

    private boolean factoryWritten = false;

    @Override
    public synchronized void init(ProcessingEnvironment processingEnv) {
        super.init(processingEnv);
        this.filer = processingEnv.getFiler();
        this.messager = processingEnv.getMessager();
        messager.printMessage(Diagnostic.Kind.NOTE, "ConfigFactoryProcessor running");
    }

    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
        Set<SpecKey> collectedSpecs = processToCollectedSpecs(roundEnv);
        if (!roundEnv.processingOver() && !factoryWritten && !collectedSpecs.isEmpty()) {
            writeFactoryClass(collectedSpecs);
            factoryWritten = true;
            messager.printMessage(
                    Diagnostic.Kind.NOTE,
                    MessageFormat.format("ConfigFactoryProcessor generated {0}.{1}", PACKAGE_NAME, CLASS_NAME));
        }
        return false;
    }

    Set<SpecKey>  processToCollectedSpecs(RoundEnvironment roundEnv) {
        Set<SpecKey> collectedSpecs = new HashSet<>();
        for (Element element : roundEnv.getElementsAnnotatedWith(Config.class)) {
            boolean validElement = checkElement(element);
            if (!validElement) {
                continue;
            }
            VariableElement varElement = (VariableElement) element;
            ExtractedTarget extractedTarget = extractTarget(varElement.asType());
            Config cfg = element.getAnnotation(Config.class);
            String key = cfg == null ? null : cfg.value().trim();
            validElement = checkTargetKey(element, extractedTarget, key);
            if (!validElement) {
                continue;
            }
            collectedSpecs.add(new SpecKey(
                    key,
                    cfg.defaultValue(),
                    cfg.errorIfNotFound(),
                    extractedTarget.valueType(),
                    extractedTarget.wrapped()));
        }
        return collectedSpecs;
    }

    boolean checkElement(Element element) {
        if (element.getKind() == ElementKind.METHOD && element.getAnnotation(Bean.class) != null) {
            return false;
        }

        if (!(element instanceof VariableElement)) {
            messager.printMessage(
                    Diagnostic.Kind.ERROR,
                    "ConfigFactoryProcessor @Config can only be placed on fields or parameters",
                    element);
            return false;
        }

        VariableElement varElement = (VariableElement) element;
        if (varElement.getKind() != ElementKind.FIELD && varElement.getKind() != ElementKind.PARAMETER) {
            messager.printMessage(
                    Diagnostic.Kind.ERROR,
                    "ConfigFactoryProcessor @Config can only be placed on fields or parameters",
                    element);
            return false;
        }
        return true;
    }

    boolean checkTargetKey(Element element, ExtractedTarget target, String key) {
        if (target == null) {
            messager.printMessage(
                    Diagnostic.Kind.ERROR,
                    "ConfigFactoryProcessor Unsupported @Config target type: "
                            + ((VariableElement) element).asType(), element);
            return false;
        } else if (key == null || key.isBlank() || key.isEmpty()) {
            messager.printMessage(
                    Diagnostic.Kind.ERROR,
                    "@Config value() must not be blank", element);
            return false;
        } else {
            return true;
        }
    }

    private ExtractedTarget extractTarget(TypeMirror type) {
        if (type == null) {
            return null;
        } else if (SUPPORTED_TYPE_KINDS.contains(type.getKind())) {
            return resolveExtractedTypeKind(type);
        } else if (type.getKind() != TypeKind.DECLARED) {
            return null;
        } else {

            DeclaredType declaredType = (DeclaredType) type;
            TypeElement rawElement = (TypeElement) declaredType.asElement();
            String rawName = rawElement.getQualifiedName().toString();

            if (JAVA_UTIL_LIST.equals(rawName)) {
                return isListOfString(declaredType) ? new ExtractedTarget(LIST_OF_STRING, false) : null;
            }
            if (JAVA_UTIL_MAP.equals(rawName)) {
                return isMapOfString(declaredType) ? new ExtractedTarget(MAP_OF_STRING, false) : null;
            }
            if (SUPPORTED_VALUE_ANNOTATIONS.contains(rawName)) {
                return resolveExtractedTarget(rawName);
            }
            return resolveSupportedValueTypes(declaredType, rawName);
        }
    }

    private boolean isListOfString(DeclaredType listType) {
        List<? extends TypeMirror> args = listType.getTypeArguments();
        if (args.size() != 1) {
            return false;
        }
        TypeMirror elem = args.get(0);
        if (elem.getKind() != TypeKind.DECLARED) {
            return false;
        }
        TypeElement elemElement = (TypeElement) ((DeclaredType) elem).asElement();
        return JAVA_LANG_STRING.equals(elemElement.getQualifiedName().toString());
    }

    private boolean isMapOfString(DeclaredType listType) {
        List<? extends TypeMirror> args = listType.getTypeArguments();
        if (args.size() != 2) {
            return false;
        }
        TypeMirror elem0 = args.get(0);
        TypeMirror elem1 = args.get(1);
        if ( (elem0.getKind() != TypeKind.DECLARED) || (elem1.getKind() != TypeKind.DECLARED)) {
            return false;
        }
        TypeElement elemElement0 = (TypeElement) ((DeclaredType) elem0).asElement();
        TypeElement elemElement1 = (TypeElement) ((DeclaredType) elem1).asElement();
        return JAVA_LANG_STRING.equals(elemElement0.getQualifiedName().toString()) &&
                JAVA_LANG_STRING.equals(elemElement1.getQualifiedName().toString());
    }

    ExtractedTarget resolveExtractedTypeKind(TypeMirror type) {
        switch (type.getKind()) {
            case CHAR: return new ExtractedTarget(JAVA_CHAR, false);
            case BOOLEAN: return new ExtractedTarget(JAVA_BOOLEAN, false);
            case BYTE: return new ExtractedTarget(JAVA_BYTE, false);
            case SHORT: return new ExtractedTarget(JAVA_SHORT, false);
            case INT: return new ExtractedTarget(JAVA_INT, false);
            case LONG: return new ExtractedTarget(JAVA_LONG, false);
            case FLOAT: return new ExtractedTarget(JAVA_FLOAT, false);
            case DOUBLE: return new ExtractedTarget(JAVA_DOUBLE, false);
            default:
                throw new IllegalArgumentException("supported annotation type kind not found: " + type);
        }
    }

    ExtractedTarget resolveExtractedTarget(String rawName) {
        if (SUPPORTED_VALUE_ANNOTATIONS.contains(rawName)) {
            return new ExtractedTarget(rawName, false);
        }
        throw new IllegalArgumentException("supported annotation type not found: " + rawName);
    }

    ExtractedTarget resolveSupportedValueTypes(DeclaredType declaredType, String rawName) {
        if (!CONFIG_VALUE_ANNOTATION.equals(rawName)) {
            return null;
        }
        List<? extends TypeMirror> typeArgs = declaredType.getTypeArguments();
        if (typeArgs.size() != 1) {
            return null;
        }

        TypeMirror arg = typeArgs.get(0);
        if (arg.getKind() != TypeKind.DECLARED) {
            return null;
        }
        DeclaredType argDeclared = (DeclaredType) arg;
        String argRawName = ((TypeElement) argDeclared.asElement()).getQualifiedName().toString();

        if (JAVA_UTIL_LIST.equals(argRawName)) {
            return isListOfString(argDeclared) ? new ExtractedTarget(LIST_OF_STRING, true) : null;
        }
        if (JAVA_UTIL_MAP.equals(argRawName)) {
            return isMapOfString(argDeclared) ? new ExtractedTarget(MAP_OF_STRING, true) : null;
        }
        return SUPPORTED_VALUE_TYPES.contains(argRawName)
                ? new ExtractedTarget(argRawName, true)
                : null;
    }

    void writeFactoryClass(Set<SpecKey> collectedSpecs) {
        StringBuilder sb = new StringBuilder();
        appendClassHeader(sb);
        int index = 0;
        for (SpecKey spec : collectedSpecs) {
            appendBeanMethod(sb, spec, index++);
        }
        appendClassFooter(sb);
        try {
            JavaFileObject sourceFile = filer.createSourceFile(PACKAGE_NAME + "." + CLASS_NAME);
            try (Writer writer = sourceFile.openWriter()) {
                writer.write(sb.toString());
            }
        } catch (IOException e) {
            messager.printMessage(
                    Diagnostic.Kind.ERROR,
                    MessageFormat.format("ConfigFactoryProcessor Failed to generate {0}.{1} error: {2}",
                            PACKAGE_NAME, CLASS_NAME, e.getMessage()));
        }
    }

    void appendClassHeader(StringBuilder sb) {
        sb.append("package ").append(PACKAGE_NAME).append(";\n\n");
        sb.append("import java.time.Duration;\n");
        sb.append("import java.util.Map;\n");
        sb.append("import java.util.List;\n\n");
        sb.append("import io.avaje.inject.Bean;\n");
        sb.append("import io.avaje.inject.Factory;\n");
        sb.append("import io.avaje.inject.spi.Generated;\n\n");
        sb.append("import external.injection.config.foavin.Config;\n");
        sb.append("import external.injection.config.foavin.ConfigValue;\n");
        sb.append("import external.injection.config.foavin.provider.ConfigProvider;\n\n");
        sb.append("/**\n * Class generated by ConfigFactoryProcessor in Avaje Inject\n * Please do not touch\n */\n");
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

    void appendClassFooter(StringBuilder sb) {
        sb.append("}\n");
    }

    String providerMethodName(SpecKey spec) {
        String ret = spec.returnType();
        switch (ret) {
            case JAVA_LANG_STRING:    return "resolveStringConfigValue";
            case JAVA_LANG_CHARACTER: return "resolveCharacterConfigValue";
            case JAVA_LANG_BOOLEAN:   return "resolveBooleanConfigValue";
            case JAVA_LANG_BYTE:      return "resolveByteConfigValue";
            case JAVA_LANG_SHORT:     return "resolveShortConfigValue";
            case JAVA_LANG_INTEGER:   return "resolveIntegerConfigValue";
            case JAVA_LANG_LONG:      return "resolveLongConfigValue";
            case JAVA_LANG_FLOAT:     return "resolveFloatConfigValue";
            case JAVA_LANG_DOUBLE:    return "resolveDoubleConfigValue";
            case JAVA_TIME_DURATION:  return "resolveDurationConfigValue";
            case LIST_OF_STRING:      return "resolveStringListConfigValue";
            case MAP_OF_STRING:       return "resolveStringMapConfigValue";
            default:
                throw new IllegalArgumentException("spec return type not found: " + ret);
        }
    }

    String resolverMethodName(SpecKey spec) {
        String ret = spec.returnType();
        switch (ret) {
            case JAVA_LANG_STRING:    return "resolveString";
            case JAVA_CHAR:
            case JAVA_LANG_CHARACTER: return "resolveCharacter";
            case JAVA_BOOLEAN:
            case JAVA_LANG_BOOLEAN:   return "resolveBoolean";
            case JAVA_BYTE:
            case JAVA_LANG_BYTE:      return "resolveByte";
            case JAVA_SHORT:
            case JAVA_LANG_SHORT:     return "resolveShort";
            case JAVA_INT:
            case JAVA_LANG_INTEGER:   return "resolveInteger";
            case JAVA_LONG:
            case JAVA_LANG_LONG:      return "resolveLong";
            case JAVA_FLOAT:
            case JAVA_LANG_FLOAT:     return "resolveFloat";
            case JAVA_DOUBLE:
            case JAVA_LANG_DOUBLE:    return "resolveDouble";
            case JAVA_TIME_DURATION:  return "resolveDuration";
            case LIST_OF_STRING:      return "resolveStringList";
            case MAP_OF_STRING:       return "resolveStringMap";
            default:
                throw new IllegalArgumentException("resolver return type not found: " + ret);
        }
    }

    static String sanitizeIdentifier(String raw) {
        return raw.replaceAll("[^A-Za-z0-9_]", "_");
    }

    static String escapeJava(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}