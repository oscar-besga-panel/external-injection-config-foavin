package external.injection.config.foavin.processor;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.tools.*;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class ConfigFactoryProcessorTest {

    @TempDir
    Path tempDir;

    @Test
    void generatesFactoryForSupportedTypesAndConfigValues() throws IOException {
        JavaFileObject sampleConsumer = sourceObject(
                "external.injection.config.foavin.sample.SampleConsumer",
                "package external.injection.config.foavin.sample;\n"
                        + "import external.injection.config.foavin.Config;\n"
                        + "import external.injection.config.foavin.ConfigValue;\n"
                        + "import java.time.Duration;\n"
                        + "import java.util.List;\n"
                        + "import java.util.Map;\n"
                        + "public class SampleConsumer {\n"
                        + "  @Config(\"app.port\") int port;\n"
                        + "  @Config(\"app.timeout\") Duration timeout;\n"
                        + "  @Config(\"app.tags\") List<String> tags;\n"
                        + "  @Config(\"app.headers\") Map<String, String> headers;\n"
                        + "  @Config(\"app.timeout.cv\") ConfigValue<Duration> timeoutCv;\n"
                        + "  @Config(\"app.tags.cv\") ConfigValue<List<String>> tagsCv;\n"
                        + "  @Config(\"app.headers.cv\") ConfigValue<Map<String,String>> headersCv;\n"
                        + "}\n"
        );

        CompilationResult result = compile(List.of(sampleConsumer));

        //assertTrue(result.success(), () -> "Compilation failed:\n" + result.formatErrors());

        Path generated = result.generatedSourcesDir()
                .resolve("external/injection/config/foavin/GeneratedConfigFactory.java");
        assertTrue(Files.exists(generated), "GeneratedConfigFactory.java should be generated");

        String source = Files.readString(generated, StandardCharsets.UTF_8);
        assertTrue(source.contains("@Factory"));
        assertTrue(source.contains("public int "));
        assertTrue(source.contains("resolveInteger("));
        assertTrue(source.contains("public java.time.Duration "));
        assertTrue(source.contains("resolveDuration("));
        assertTrue(source.contains("public List<java.lang.String> "));
        assertTrue(source.contains("resolveStringList("));
        assertTrue(source.contains("public Map<java.lang.String,java.lang.String> "));
        assertTrue(source.contains("resolveStringMap("));
        assertTrue(source.contains("public ConfigValue<java.time.Duration> "));
        assertTrue(source.contains("resolveDurationConfigValue("));
        assertTrue(source.contains("public ConfigValue<List<java.lang.String>> "));
        assertTrue(source.contains("resolveStringListConfigValue("));
        assertTrue(source.contains("public ConfigValue<Map<java.lang.String,java.lang.String>> "));
        assertTrue(source.contains("resolveStringMapConfigValue("));
    }

    @Test
    void reportsErrorForUnsupportedListElementType() {
        JavaFileObject badConsumer = sourceObject(
                "external.injection.config.foavin.sample.BadListConsumer",
                "package external.injection.config.foavin.sample;\n"
                        + "import external.injection.config.foavin.Config;\n"
                        + "import java.util.List;\n"
                        + "public class BadListConsumer {\n"
                        + "  @Config(\"app.numbers\") List<Integer> numbers;\n"
                        + "}\n"
        );

        CompilationResult result = compile(List.of(badConsumer));

        assertFalse(result.success());
        assertTrue(result.errors().stream()
                .anyMatch(d -> d.getMessage(Locale.ROOT).contains("Unsupported @Config target type")));
    }

    @Test
    void reportsErrorForBlankConfigKey() {
        JavaFileObject blankKeyConsumer = sourceObject(
                "external.injection.config.foavin.sample.BlankKeyConsumer",
                "package external.injection.config.foavin.sample;\n"
                        + "import external.injection.config.foavin.Config;\n"
                        + "public class BlankKeyConsumer {\n"
                        + "  @Config(\"   \") String value;\n"
                        + "}\n"
        );

        CompilationResult result = compile(List.of(blankKeyConsumer));

        assertFalse(result.success());
        assertTrue(result.errors().stream()
                .anyMatch(d -> d.getMessage(Locale.ROOT).contains("@Config value() must not be blank")));
    }

    @Test
    void helperMethodsSanitizeAndEscapeStrings() {
        assertEquals("app_port_0", ConfigFactoryProcessor.sanitizeIdentifier("app.port-0"));
        assertEquals("a\\\"b\\\\c", ConfigFactoryProcessor.escapeJava("a\"b\\c"));
    }

    private CompilationResult compile(List<JavaFileObject> sources) {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();

        Path classesDir = tempDir.resolve("classes");
        Path generatedDir = tempDir.resolve("generated");
        try {
            Files.createDirectories(classesDir);
            Files.createDirectories(generatedDir);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }

        try (StandardJavaFileManager fileManager =
                     compiler.getStandardFileManager(diagnostics, Locale.ROOT, StandardCharsets.UTF_8)) {
            List<String> options = List.of(
                    "--release", "11",
                    "-proc:only",
                    "-d", classesDir.toString(),
                    "-s", generatedDir.toString()
            );

            ConfigFactoryProcessor processor = new ConfigFactoryProcessor();
            JavaCompiler.CompilationTask task = compiler.getTask(
                    null,
                    fileManager,
                    diagnostics,
                    options,
                    null,
                    sources
            );
            task.setProcessors(List.of(processor));

            boolean ok = Boolean.TRUE.equals(task.call());
            return new CompilationResult(ok, generatedDir, diagnostics.getDiagnostics());
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static JavaFileObject sourceObject(String className, String code) {
        URI uri = URI.create("string:///" + className.replace('.', '/') + ".java");
        return new SimpleJavaFileObject(uri, JavaFileObject.Kind.SOURCE) {
            @Override
            public CharSequence getCharContent(boolean ignoreEncodingErrors) {
                return code;
            }
        };
    }

    private class CompilationResult {

            boolean success;
            Path generatedSourcesDir;
            List<Diagnostic<? extends JavaFileObject>> diagnostics;

        CompilationResult() { }

        public CompilationResult(boolean success, Path generatedSourcesDir, List<Diagnostic<? extends JavaFileObject>> diagnostics) {
            this.success = success;
            this.generatedSourcesDir = generatedSourcesDir;
            this.diagnostics = diagnostics;
        }

        boolean success() {
            return success;
        }

        Path generatedSourcesDir() {
            return generatedSourcesDir;
        }

        List<Diagnostic<? extends JavaFileObject>> errors() {
            return diagnostics.stream()
                    .filter(d -> d.getKind() == Diagnostic.Kind.ERROR)
                    .collect(Collectors.toList());
        }

        String formatErrors() {
            return errors().stream()
                    .map(d -> d.getMessage(Locale.ROOT))
                    .collect(Collectors.joining("\n"));
        }
    }
}