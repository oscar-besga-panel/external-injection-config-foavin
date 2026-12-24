package external.injection.config.foavin.processor;

import external.injection.config.foavin.ConfigValue;
import io.avaje.inject.Bean;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.lang.model.SourceVersion;
import javax.lang.model.element.*;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Elements;
import javax.lang.model.util.Types;
import javax.tools.*;
import java.io.IOException;
import java.lang.annotation.Annotation;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class ConfigFactoryProcessorMethodsTest {

    @TempDir
    Path tempDir;

    private ConfigFactoryProcessor processor;
    private List<Diagnostic<? extends Element>> diagnostics;

    @BeforeEach
    void setUp() {
        diagnostics = new ArrayList<>();
        processor = new ConfigFactoryProcessor();
        processor.init(new StubProcessingEnvironment(null, null, diagnostics));
    }

    @Test
    void resolverMethodNameMapsPrimitivesBoxedDurationListAndMap() {
        assertEquals("resolveString", processor.resolverMethodName(spec("java.lang.String", false)));
        assertEquals("resolveCharacter", processor.resolverMethodName(spec("char", false)));
        assertEquals("resolveCharacter", processor.resolverMethodName(spec("java.lang.Character", false)));
        assertEquals("resolveBoolean", processor.resolverMethodName(spec("boolean", false)));
        assertEquals("resolveInteger", processor.resolverMethodName(spec("int", false)));
        assertEquals("resolveLong", processor.resolverMethodName(spec("long", false)));
        assertEquals("resolveDouble", processor.resolverMethodName(spec("double", false)));
        assertEquals("resolveDuration", processor.resolverMethodName(spec("java.time.Duration", false)));
        assertEquals("resolveStringList", processor.resolverMethodName(spec("List<java.lang.String>", false)));
        assertEquals("resolveStringMap", processor.resolverMethodName(spec("Map<java.lang.String,java.lang.String>", false)));
    }

    @Test
    void providerMethodNameMapsWrappedTypes() {
        assertEquals("resolveStringConfigValue", processor.providerMethodName(spec("java.lang.String", true)));
        assertEquals("resolveIntegerConfigValue", processor.providerMethodName(spec("java.lang.Integer", true)));
        assertEquals("resolveDurationConfigValue", processor.providerMethodName(spec("java.time.Duration", true)));
        assertEquals("resolveStringListConfigValue", processor.providerMethodName(spec("List<java.lang.String>", true)));
        assertEquals("resolveStringMapConfigValue", processor.providerMethodName(spec("Map<java.lang.String,java.lang.String>", true)));
    }

    @Test
    void methodNameMappingsThrowOnUnsupportedType() {
        assertThrows(IllegalArgumentException.class,
                () -> processor.resolverMethodName(spec("java.math.BigDecimal", false)));
        assertThrows(IllegalArgumentException.class,
                () -> processor.providerMethodName(spec("java.math.BigDecimal", true)));
    }

    @Test
    void resolveExtractedTypeKindHandlesPrimitivesAndRejectsDeclared() throws IOException {
        withCompilerModel((elements, types) -> {
            ExtractedTarget intTarget = processor.resolveExtractedTypeKind(types.getPrimitiveType(TypeKind.INT));
            assertEquals("int", intTarget.valueType());
            assertFalse(intTarget.wrapped());

            TypeMirror stringType = elements.getTypeElement("java.lang.String").asType();
            assertThrows(IllegalArgumentException.class,
                    () -> processor.resolveExtractedTypeKind(stringType));
        });
    }

    @Test
    void resolveExtractedTargetAcceptsDurationAndRejectsUnknown() {
        ExtractedTarget duration = processor.resolveExtractedTarget(Duration.class.getName());
        assertEquals("java.time.Duration", duration.valueType());
        assertFalse(duration.wrapped());

        assertThrows(IllegalArgumentException.class,
                () -> processor.resolveExtractedTarget("java.util.UUID"));
    }

    @Test
    void resolveSupportedValueTypesHandlesConfigValueOfListAndMap() throws IOException {
        withCompilerModel((elements, types) -> {
            TypeElement configValueEl = elements.getTypeElement(ConfigValue.class.getName());
            TypeElement listEl = elements.getTypeElement(List.class.getName());
            TypeElement mapEl = elements.getTypeElement(java.util.Map.class.getName());
            TypeMirror stringMirror = elements.getTypeElement(String.class.getName()).asType();
            TypeMirror integerMirror = elements.getTypeElement(Integer.class.getName()).asType();

            DeclaredType listOfString = types.getDeclaredType(listEl, stringMirror);
            DeclaredType configValueListOfString = types.getDeclaredType(configValueEl, listOfString);

            ExtractedTarget listTarget = processor.resolveSupportedValueTypes(
                    configValueListOfString, ConfigValue.class.getName());
            assertNotNull(listTarget);
            assertEquals("List<java.lang.String>", listTarget.valueType());
            assertTrue(listTarget.wrapped());

            DeclaredType mapOfString = types.getDeclaredType(mapEl, stringMirror, stringMirror);
            DeclaredType configValueMapOfString = types.getDeclaredType(configValueEl, mapOfString);

            ExtractedTarget mapTarget = processor.resolveSupportedValueTypes(
                    configValueMapOfString, ConfigValue.class.getName());
            assertNotNull(mapTarget);
            assertEquals("Map<java.lang.String,java.lang.String>", mapTarget.valueType());
            assertTrue(mapTarget.wrapped());

            DeclaredType listOfInt = types.getDeclaredType(listEl, integerMirror);
            DeclaredType configValueListOfInt = types.getDeclaredType(configValueEl, listOfInt);
            assertNull(processor.resolveSupportedValueTypes(configValueListOfInt, ConfigValue.class.getName()));
        });
    }

    @Test
    void checkElementRejectsNonVariableAndSkipsBeanMethod() {
        Element beanMethod = new StubExecutableElement(ElementKind.METHOD, true);
        assertFalse(processor.checkElement(beanMethod));
        assertTrue(diagnostics.size() ==1 &&
                diagnostics.stream().allMatch(d -> d.getKind() == Diagnostic.Kind.NOTE));
        Element plainMethod = new StubExecutableElement(ElementKind.METHOD, false);
        assertFalse(processor.checkElement(plainMethod));
        assertEquals(Diagnostic.Kind.NOTE, diagnostics.get(0).getKind());
        assertEquals(Diagnostic.Kind.ERROR, diagnostics.get(1).getKind());
    }

    @Test
    void checkTargetKeyReportsErrorsForNullTargetOrBlankKey() {
        TypeMirror anyType = new StubTypeMirror(TypeKind.DECLARED);
        VariableElement field = new StubVariableElement(ElementKind.FIELD, anyType);

        assertFalse(processor.checkTargetKey(field, null, "app.key"));
        assertFalse(processor.checkTargetKey(field, new ExtractedTarget("java.lang.String", false), "  "));
        assertTrue(processor.checkTargetKey(field, new ExtractedTarget("java.lang.String", false), "app.key"));
        assertEquals(3, diagnostics.size());
        int errorsSize = diagnostics.stream().
                filter( d -> d.getKind() == Diagnostic.Kind.ERROR).
                collect(Collectors.toList()).size();
        assertEquals(2, errorsSize);
    }

    @Test
    void appendBeanMethodAndHeaderFooterProduceExpectedCode() {
        StringBuilder sb = new StringBuilder();
        processor.appendClassHeader(sb);
        SpecKey spec = new SpecKey("app.timeout-ms", "5s", true, "java.time.Duration", false);
        processor.appendBeanMethod(sb, spec, 2);
        processor.appendClassFooter(sb);

        String code = sb.toString();
        assertTrue(code.contains("public class GeneratedConfigFactory"));
        assertTrue(code.contains("@Bean"));
        assertTrue(code.contains("public java.time.Duration raw_2_app_timeout_ms()"));
        assertTrue(code.contains("provider.resolveDuration(\"app.timeout-ms\", \"5s\", true);"));
    }

    @Test
    void sanitizeAndEscapeHelpersHandleSpecialCharacters() {
        assertEquals("a_b_c_1", ConfigFactoryProcessor.sanitizeIdentifier("a.b-c:1"));
        assertEquals("x\\\"y\\\\z", ConfigFactoryProcessor.escapeJava("x\"y\\z"));
    }

    private static SpecKey spec(String returnType, boolean wrapped) {
        return new SpecKey("k", "d", false, returnType, wrapped);
    }

    @FunctionalInterface
    interface CompilerModelConsumer {
        void accept(Elements elements, Types types);
    }

    private void withCompilerModel(CompilerModelConsumer consumer) throws IOException {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        JavaFileObject fixture = new SimpleJavaFileObject(
                URI.create("string:///Fixture.java"), JavaFileObject.Kind.SOURCE) {
            @Override
            public CharSequence getCharContent(boolean ignoreEncodingErrors) {
                return "import java.time.Duration; import java.util.List; import java.util.Map; "
                        + "class Fixture { Duration d; List<String> ls; List<Integer> li; "
                        + "Map<String, String> ms; Map<String, Integer> mi; }";
            }
        };

        javax.annotation.processing.Processor probe =
                new javax.annotation.processing.AbstractProcessor() {
                    @Override
                    public Set<String> getSupportedAnnotationTypes() {
                        return Set.of("*");
                    }

                    @Override
                    public SourceVersion getSupportedSourceVersion() {
                        return SourceVersion.RELEASE_11;
                    }

                    @Override
                    public boolean process(
                            Set<? extends TypeElement> annotations,
                            javax.annotation.processing.RoundEnvironment roundEnv) {
                        if (!roundEnv.processingOver()) {
                            consumer.accept(processingEnv.getElementUtils(), processingEnv.getTypeUtils());
                        }
                        return false;
                    }
                };

        Path out = tempDir.resolve("probe-" + System.nanoTime());
        Files.createDirectories(out);
        try (StandardJavaFileManager fm =
                     compiler.getStandardFileManager(null, Locale.ROOT, StandardCharsets.UTF_8)) {
            JavaCompiler.CompilationTask task = compiler.getTask(
                    null, fm, null, List.of("-d", out.toString()), null, List.of(fixture));
            task.setProcessors(List.of(probe));
            assertTrue(Boolean.TRUE.equals(task.call()));
        }
    }

    // Minimal stubs for ProcessingEnvironment / Messager / Element / TypeMirror
    private static final class StubProcessingEnvironment
            implements javax.annotation.processing.ProcessingEnvironment {
        private final Elements elements;
        private final Types types;
        private final javax.annotation.processing.Messager messager;

        StubProcessingEnvironment(Elements elements, Types types,
                                  List<Diagnostic<? extends Element>> out) {
            this.elements = elements;
            this.types = types;
            this.messager = new javax.annotation.processing.Messager() {
                @Override
                public void printMessage(Diagnostic.Kind kind, CharSequence msg) {
                    out.add(diag(kind, msg, null));
                }

                @Override
                public void printMessage(Diagnostic.Kind kind, CharSequence msg, Element e) {
                    out.add(diag(kind, msg, e));
                }

                @Override
                public void printMessage(Diagnostic.Kind kind, CharSequence msg, Element e,
                                         javax.lang.model.element.AnnotationMirror a) {
                    out.add(diag(kind, msg, e));
                }

                @Override
                public void printMessage(Diagnostic.Kind kind, CharSequence msg, Element e,
                                         javax.lang.model.element.AnnotationMirror a,
                                         javax.lang.model.element.AnnotationValue v) {
                    out.add(diag(kind, msg, e));
                }

                private Diagnostic<Element> diag(Diagnostic.Kind kind, CharSequence msg, Element e) {
                    return new Diagnostic<>() {
                        @Override public Kind getKind() { return kind; }
                        @Override public Element getSource() { return e; }
                        @Override public long getPosition() { return NOPOS; }
                        @Override public long getStartPosition() { return NOPOS; }
                        @Override public long getEndPosition() { return NOPOS; }
                        @Override public long getLineNumber() { return NOPOS; }
                        @Override public long getColumnNumber() { return NOPOS; }
                        @Override public String getCode() { return ""; }
                        @Override public String getMessage(Locale locale) { return msg.toString(); }
                    };
                }
            };
        }

        @Override public java.util.Map<String, String> getOptions() { return java.util.Map.of(); }
        @Override public javax.annotation.processing.Messager getMessager() { return messager; }
        @Override public javax.annotation.processing.Filer getFiler() { return null; }
        @Override public Elements getElementUtils() { return elements; }
        @Override public Types getTypeUtils() { return types; }
        @Override public SourceVersion getSourceVersion() { return SourceVersion.RELEASE_11; }
        @Override public Locale getLocale() { return Locale.ROOT; }
    }

    private static final class StubTypeMirror implements TypeMirror {
        private final TypeKind kind;

        StubTypeMirror(TypeKind kind) {
            this.kind = kind;
        }

        @Override public TypeKind getKind() { return kind; }
        @Override public <R, P> R accept(javax.lang.model.type.TypeVisitor<R, P> v, P p) { return null; }
        @Override public List<? extends javax.lang.model.element.AnnotationMirror> getAnnotationMirrors() { return List.of(); }
        @Override public <A extends Annotation> A getAnnotation(Class<A> annotationType) { return null; }
        @Override public <A extends Annotation> A[] getAnnotationsByType(Class<A> annotationType) { return null; }
        @Override public String toString() { return kind.name(); }
    }

    private static class StubElement implements Element {
        private final ElementKind kind;
        private final TypeMirror type;

        StubElement(ElementKind kind, TypeMirror type) {
            this.kind = kind;
            this.type = type;
        }

        @Override public TypeMirror asType() { return type; }
        @Override public ElementKind getKind() { return kind; }
        @Override public List<? extends javax.lang.model.element.AnnotationMirror> getAnnotationMirrors() { return List.of(); }
        @Override public <A extends Annotation> A getAnnotation(Class<A> annotationType) { return null; }
        @Override public <A extends Annotation> A[] getAnnotationsByType(Class<A> annotationType) { return null; }
        @Override public Set<Modifier> getModifiers() { return Set.of(); }
        @Override public Name getSimpleName() { return null; }
        @Override public Element getEnclosingElement() { return null; }
        @Override public List<? extends Element> getEnclosedElements() { return List.of(); }
        @Override public <R, P> R accept(javax.lang.model.element.ElementVisitor<R, P> v, P p) { return null; }
    }

    private static final class StubVariableElement extends StubElement implements VariableElement {
        StubVariableElement(ElementKind kind, TypeMirror type) { super(kind, type); }
        @Override public Object getConstantValue() { return null; }
    }

    private static final class StubExecutableElement extends StubElement implements ExecutableElement {
        private final boolean hasBean;

        StubExecutableElement(ElementKind kind, boolean hasBean) {
            super(kind, null);
            this.hasBean = hasBean;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <A extends Annotation> A getAnnotation(Class<A> annotationType) {
            if (hasBean && Bean.class.equals(annotationType)) {
                return (A) new Bean() {
                    @Override public String initMethod() { return ""; }
                    @Override public String destroyMethod() { return ""; }
                    @Override public int destroyPriority() { return 1000; }
                    @Override public boolean autoCloseable() { return false; }
                    @Override public Class<? extends Annotation> annotationType() { return Bean.class; }
                    public boolean singleton() { return true; }
                };
            }
            return null;
        }

        @Override public List<? extends javax.lang.model.element.TypeParameterElement> getTypeParameters() { return List.of(); }
        @Override public TypeMirror getReturnType() { return null; }
        @Override public List<? extends VariableElement> getParameters() { return List.of(); }
        @Override public TypeMirror getReceiverType() { return null; }
        @Override public boolean isVarArgs() { return false; }
        @Override public boolean isDefault() { return false; }
        @Override public List<? extends TypeMirror> getThrownTypes() { return List.of(); }
        @Override public AnnotationValue getDefaultValue() { return null; }
    }
}