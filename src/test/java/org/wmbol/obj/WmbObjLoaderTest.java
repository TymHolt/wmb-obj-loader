package org.wmbol.obj;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Tests for the {@link WmbObjLoader} class.
 */
class WmbObjLoaderTest {

    private static String loadResource(String path) {
        try (InputStream inputStream = WmbObjLoaderTest.class.getResourceAsStream(path)) {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    @Test
    void parsePossibleTypes() {
        final TestObjLoadConsumer consumer = new TestObjLoadConsumer();
        new WmbObjLoader(consumer).load(loadResource("/org/wmbol/obj/parsePossibleTypes.obj"));

        Assertions.assertEquals(List.of(), consumer.getErrors());
        Assertions.assertEquals(List.of(), consumer.getWarnings());

        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Vertex(0.0f, 1.0f, 2.0f, 0.0f)),
                consumer.getVertices());
        Assertions.assertEquals(List.of(new TestObjLoadConsumer.TextureCoordinate(3.0f, 4.0f, 0.0f)),
                consumer.getTextureCoordinates());
        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Normal(5.0f, 6.0f, 7.0f)),
                consumer.getNormals());
        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Face(0, 0, 0, 0, 0, 0, 0, 0, 0)),
                consumer.getFaces());

        Assertions.assertEquals(List.of("v", "vt", "vn", "f"), consumer.getCallbacks());
    }

    private static TestObjLoadConsumer loadSuccessfully(String source, String... callbacks) {
        final TestObjLoadConsumer consumer = new TestObjLoadConsumer();
        new WmbObjLoader(consumer).load(source);

        Assertions.assertEquals(List.of(), consumer.getErrors());
        Assertions.assertEquals(List.of(), consumer.getWarnings());
        Assertions.assertEquals(List.of(callbacks), consumer.getCallbacks());

        return consumer;
    }

    @Test
    void parseVertex() {
        final TestObjLoadConsumer consumer = loadSuccessfully("v 1.0 2.0 3.0", "v");

        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Vertex(1.0f, 2.0f, 3.0f, 0.0f)),
                consumer.getVertices());
    }

    @Test
    void parseVertexWithW() {
        final TestObjLoadConsumer consumer = loadSuccessfully("v 1.0 2.0 3.0 0.5", "v");

        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Vertex(1.0f, 2.0f, 3.0f, 0.5f)),
                consumer.getVertices());
    }

    @Test
    void parseTextureCoordinate1D() {
        final TestObjLoadConsumer consumer = loadSuccessfully("vt 0.5", "vt");

        Assertions.assertEquals(List.of(new TestObjLoadConsumer.TextureCoordinate(0.5f, 0.0f, 0.0f)),
                consumer.getTextureCoordinates());
    }

    @Test
    void parseTextureCoordinate2D() {
        final TestObjLoadConsumer consumer = loadSuccessfully("vt 0.5 0.8", "vt");

        Assertions.assertEquals(List.of(new TestObjLoadConsumer.TextureCoordinate(0.5f, 0.8f, 0.0f)),
                consumer.getTextureCoordinates());
    }

    @Test
    void parseTextureCoordinate3D() {
        final TestObjLoadConsumer consumer = loadSuccessfully("vt 0.5 0.8 0.2", "vt");

        Assertions.assertEquals(List.of(new TestObjLoadConsumer.TextureCoordinate(0.5f, 0.8f, 0.2f)),
                consumer.getTextureCoordinates());
    }

    @Test
    void parseNormal() {
        final TestObjLoadConsumer consumer = loadSuccessfully("vn 0.0 1.0 0.0", "vn");

        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Normal(0.0f, 1.0f, 0.0f)),
                consumer.getNormals());
    }

    @Test
    void parseFaceWithVertices() {
        final TestObjLoadConsumer consumer = loadSuccessfully("""
                v 0.0 0.0 0.0
                v 1.0 0.0 0.0
                v 0.0 1.0 0.0
                f 3 1 2
                """, "v", "v", "v", "f");

        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Face(2, -1, -1, 0, -1, -1, 1, -1, -1)),
                consumer.getFaces());
    }

    @Test
    void parseFaceWithTextures() {
        final TestObjLoadConsumer consumer = loadSuccessfully("""
                v 0.0 0.0 0.0
                v 1.0 0.0 0.0
                v 0.0 1.0 0.0
                vt 0.0 0.0
                vt 1.0 0.0
                vt 0.0 1.0
                f 3/1 1/2 2/3
                """, "v", "v", "v", "vt", "vt", "vt", "f");

        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Face(2, 0, -1, 0, 1, -1, 1, 2, -1)),
                consumer.getFaces());
    }

    @Test
    void parseFaceWithNormals() {
        final TestObjLoadConsumer consumer = loadSuccessfully("""
                v 0.0 0.0 0.0
                v 1.0 0.0 0.0
                v 0.0 1.0 0.0
                vn 1.0 0.0 0.0
                vn 0.0 1.0 0.0
                vn 0.0 0.0 1.0
                f 3//2 1//3 2//1
                """, "v", "v", "v", "vn", "vn", "vn", "f");

        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Face(2, -1, 1, 0, -1, 2, 1, -1, 0)),
                consumer.getFaces());
    }

    @Test
    void parseFaceWithAllIndices() {
        final TestObjLoadConsumer consumer = loadSuccessfully("""
                v 0.0 0.0 0.0
                v 1.0 0.0 0.0
                v 0.0 1.0 0.0
                vt 0.0 0.0
                vt 1.0 0.0
                vt 0.0 1.0
                vn 1.0 0.0 0.0
                vn 0.0 1.0 0.0
                vn 0.0 0.0 1.0
                f 3/1/2 1/2/3 2/3/1
                """, "v", "v", "v", "vt", "vt", "vt", "vn", "vn", "vn", "f");

        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Face(2, 0, 1, 0, 1, 2, 1, 2, 0)),
                consumer.getFaces());
    }

    private static TestObjLoadConsumer loadWithError(String source, String expectedError, String... callbacks) {
        final TestObjLoadConsumer consumer = new TestObjLoadConsumer();
        Assertions.assertDoesNotThrow(() -> new WmbObjLoader(consumer).load(source));

        final List<String> errors = consumer.getErrors();
        Assertions.assertEquals(1, errors.size());
        Assertions.assertTrue(errors.getFirst().startsWith(expectedError),
                () -> "Unexpected error: " + errors.getFirst());
        Assertions.assertEquals(List.of(), consumer.getWarnings());
        Assertions.assertEquals(List.of(callbacks), consumer.getCallbacks());

        return consumer;
    }

    private static void assertFaceError(String face, String expectedError) {
        final String source = """
                v 0.0 0.0 0.0
                vt 0.0 0.0
                vn 0.0 1.0 0.0
                """ + face;

        final TestObjLoadConsumer consumer = loadWithError(source, expectedError, "v", "vt", "vn", "error");
        Assertions.assertEquals(List.of(), consumer.getFaces());
    }

    @ParameterizedTest
    @ValueSource(strings = {"v", "v 1", "v 1 2", "v 1 2 3 4 5"})
    void parseMalformedVertex(String source) {
        loadWithError(source, "Malformed 'v' type", "error");
    }

    @ParameterizedTest
    @ValueSource(strings = {"vt", "vt 1 2 3 4"})
    void parseMalformedTextureCoordinate(String source) {
        loadWithError(source, "Malformed 'vt' type", "error");
    }

    @ParameterizedTest
    @ValueSource(strings = {"vn", "vn 1 2", "vn 1 2 3 4"})
    void parseMalformedNormal(String source) {
        loadWithError(source, "Malformed 'vn' type", "error");
    }

    @ParameterizedTest
    @ValueSource(strings = {"f", "f 1 1", "f 1 1 1 1", "f 1 1/", "f 1//"})
    void parseMalformedFace(String face) {
        assertFaceError(face, "Malformed 'f' type");
    }

    @ParameterizedTest
    @ValueSource(strings = {"v abc 2 3", "v 1 2 3 abc", "vt 1 abc", "vn 1 2 abc"})
    void parseInvalidFloat(String source) {
        loadWithError(source, "Failed to parse float: abc", "error");
    }

    @ParameterizedTest
    @ValueSource(strings = {"f 1.5 1 1", "f 1/abc 1/1 1/1", "f 1//abc 1//1 1//1"})
    void parseInvalidInteger(String face) {
        assertFaceError(face, "Failed to parse integer:");
    }

    @ParameterizedTest
    @ValueSource(strings = {"f 2 1 1", "f 1 2 1", "f 1 1 2", "f 1/2 1/1 1/1", "f 1//2 1//1 1//1"})
    void parseOutOfBoundsIndex(String face) {
        assertFaceError(face, "Vertex indices out of bounds:");
    }

    @ParameterizedTest
    @ValueSource(strings = {"f 0 1 1", "f 1/0 1/1 1/1", "f 1//0 1//1 1//1"})
    void parseZeroIndex(String face) {
        assertFaceError(face, "Vertex indices out of bounds:");
    }

    @Test
    void stopsParsingAfterError() {
        final TestObjLoadConsumer consumer = loadWithError("""
                v 1.0 2.0 3.0
                v 4.0 5.0
                v 6.0 7.0 8.0
                vt 0.5 0.5
                """, "Malformed 'v' type", "v", "error");

        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Vertex(1.0f, 2.0f, 3.0f, 0.0f)),
                consumer.getVertices());
        Assertions.assertEquals(List.of(), consumer.getTextureCoordinates());
    }

    private static TestObjLoadConsumer loadWithWarnings(String source, List<String> expectedWarnings,
                                                        String... callbacks) {
        final TestObjLoadConsumer consumer = new TestObjLoadConsumer();
        Assertions.assertDoesNotThrow(() -> new WmbObjLoader(consumer).load(source));

        Assertions.assertEquals(List.of(), consumer.getErrors());
        Assertions.assertEquals(expectedWarnings, consumer.getWarnings());
        Assertions.assertEquals(List.of(callbacks), consumer.getCallbacks());

        return consumer;
    }

    @Test
    void parseUnknownType() {
        loadWithWarnings("unknown 1 2", List.of("Unknown type: unknown"), "warning");
    }

    @ParameterizedTest
    @ValueSource(strings = {"vp 0.1 0.2", "o Cube", "mtllib material.mtl", "usemtl material",
            "l 1 2", "s off", "g group"})
    void parseUnsupportedType(String source) {
        final String type = source.substring(0, source.indexOf(' '));
        loadWithWarnings(source, List.of("Type not implemented: " + type), "warning");
    }

    @Test
    void parseUnexpectedCharacter() {
        final TestObjLoadConsumer consumer = loadWithWarnings("v 1.0 2.0 3.0 @",
                List.of("Unexpected char '@'"), "warning", "v");

        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Vertex(1.0f, 2.0f, 3.0f, 0.0f)),
                consumer.getVertices());
    }

    @Test
    void continuesParsingAfterWarning() {
        final TestObjLoadConsumer consumer = loadWithWarnings("""
                v 1.0 2.0 3.0
                unknown 1 2
                vt 0.5 0.8
                """, List.of("Unknown type: unknown"), "v", "warning", "vt");

        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Vertex(1.0f, 2.0f, 3.0f, 0.0f)),
                consumer.getVertices());
        Assertions.assertEquals(List.of(new TestObjLoadConsumer.TextureCoordinate(0.5f, 0.8f, 0.0f)),
                consumer.getTextureCoordinates());
    }

    @Test
    void parseMultipleWarnings() {
        final TestObjLoadConsumer consumer = loadWithWarnings("""
                o Cube
                unknown 1 2
                @
                v 1.0 2.0 3.0
                """, List.of("Type not implemented: o", "Unknown type: unknown", "Unexpected char '@'"),
                "warning", "warning", "warning", "v");

        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Vertex(1.0f, 2.0f, 3.0f, 0.0f)),
                consumer.getVertices());
    }

    @Test
    void parseEmptySource() {
        loadSuccessfully("");
    }

    @Test
    void parseWhitespaceOnly() {
        loadSuccessfully(" \t\r\n\n  \t\n ");
    }

    @Test
    void parseComments() {
        final TestObjLoadConsumer consumer = loadSuccessfully("""
                # First comment
                v 1.0 2.0 3.0
                # Another comment
                """, "v");

        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Vertex(1.0f, 2.0f, 3.0f, 0.0f)),
                consumer.getVertices());
    }

    @Test
    void parseInlineComments() {
        final TestObjLoadConsumer consumer = loadSuccessfully("""
                v 1.0 2.0 3.0 # Vertex
                vt 0.5 0.8 # Texture coordinate
                """, "v", "vt");

        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Vertex(1.0f, 2.0f, 3.0f, 0.0f)),
                consumer.getVertices());
        Assertions.assertEquals(List.of(new TestObjLoadConsumer.TextureCoordinate(0.5f, 0.8f, 0.0f)),
                consumer.getTextureCoordinates());
    }

    @ParameterizedTest
    @ValueSource(strings = {"# Größe / Pfad @!?\nv 1.0 2.0 3.0", "v 1.0 2.0 3.0 # Größe / Pfad @!?"})
    void parseCommentsWithSpecialCharacters(String source) {
        final TestObjLoadConsumer consumer = loadSuccessfully(source, "v");

        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Vertex(1.0f, 2.0f, 3.0f, 0.0f)),
                consumer.getVertices());
    }

    @Test
    void parseMultipleWhitespaces() {
        final TestObjLoadConsumer consumer = loadSuccessfully("   v   1.0    2.0  3.0   \n\n", "v");

        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Vertex(1.0f, 2.0f, 3.0f, 0.0f)),
                consumer.getVertices());
    }

    @Test
    void parseTabs() {
        final TestObjLoadConsumer consumer = loadSuccessfully("\tv\t1.0\t\t2.0\t3.0\t", "v");

        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Vertex(1.0f, 2.0f, 3.0f, 0.0f)),
                consumer.getVertices());
    }

    @ParameterizedTest
    @ValueSource(strings = {"\n", "\r\n"})
    void parseLineEndings(String lineEnding) {
        final String source = "v 1.0 2.0 3.0" + lineEnding + "v 4.0 5.0 6.0" + lineEnding;
        final TestObjLoadConsumer consumer = loadSuccessfully(source, "v", "v");

        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Vertex(1.0f, 2.0f, 3.0f, 0.0f),
                new TestObjLoadConsumer.Vertex(4.0f, 5.0f, 6.0f, 0.0f)), consumer.getVertices());
    }

    @Test
    void parseWithoutTrailingNewline() {
        final TestObjLoadConsumer consumer = loadSuccessfully("v 1.0 2.0 3.0\nf 1 1 1", "v", "f");

        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Face(0, -1, -1, 0, -1, -1, 0, -1, -1)),
                consumer.getFaces());
    }

    @Test
    void parseNegativeCoordinates() {
        final TestObjLoadConsumer consumer = loadSuccessfully("""
                v -1.0 -2.0 -3.0 -0.5
                vt -0.5 -0.8 -0.2
                vn -1.0 0.0 0.0
                """, "v", "vt", "vn");

        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Vertex(-1.0f, -2.0f, -3.0f, -0.5f)),
                consumer.getVertices());
        Assertions.assertEquals(List.of(new TestObjLoadConsumer.TextureCoordinate(-0.5f, -0.8f, -0.2f)),
                consumer.getTextureCoordinates());
        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Normal(-1.0f, 0.0f, 0.0f)),
                consumer.getNormals());
    }

    @ParameterizedTest
    @ValueSource(strings = {"v 1.5e-3 2e3 -3E2", "v 1.5e-3 2e+3 -3E+2"})
    void parseScientificNotation(String source) {
        final TestObjLoadConsumer consumer = loadSuccessfully(source, "v");

        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Vertex(0.0015f, 2000.0f, -300.0f, 0.0f)),
                consumer.getVertices());
    }

    @Test
    void loadMultipleSources() {
        final TestObjLoadConsumer consumer = new TestObjLoadConsumer();
        final WmbObjLoader loader = new WmbObjLoader(consumer);

        loader.load("v 1.0 2.0 3.0\nf 1 1 1");
        loader.load("v 4.0 5.0 6.0\nf 1 1 1");

        Assertions.assertEquals(List.of(), consumer.getErrors());
        Assertions.assertEquals(List.of(), consumer.getWarnings());
        Assertions.assertEquals(List.of("v", "f", "v", "f"), consumer.getCallbacks());
        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Vertex(1.0f, 2.0f, 3.0f, 0.0f),
                new TestObjLoadConsumer.Vertex(4.0f, 5.0f, 6.0f, 0.0f)), consumer.getVertices());
        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Face(0, -1, -1, 0, -1, -1, 0, -1, -1),
                new TestObjLoadConsumer.Face(0, -1, -1, 0, -1, -1, 0, -1, -1)), consumer.getFaces());
    }

    private static void assertCounterReset(String firstSource, String secondSource, String expectedError,
                                           String... callbacks) {
        final TestObjLoadConsumer consumer = new TestObjLoadConsumer();
        final WmbObjLoader loader = new WmbObjLoader(consumer);

        loader.load(firstSource);
        Assertions.assertEquals(List.of(), consumer.getErrors());
        Assertions.assertEquals(List.of(), consumer.getWarnings());

        loader.load(secondSource);
        Assertions.assertEquals(List.of(expectedError), consumer.getErrors());
        Assertions.assertEquals(List.of(), consumer.getWarnings());
        Assertions.assertEquals(List.of(callbacks), consumer.getCallbacks());
        Assertions.assertEquals(List.of(), consumer.getFaces());
    }

    @Test
    void resetsGeometryDataCount() {
        assertCounterReset("v 1.0 2.0 3.0", "v 4.0 5.0 6.0\nf 2 1 1",
                "Vertex indices out of bounds: 1 -1 -1", "v", "v", "error");
    }

    @Test
    void resetsTextureDataCount() {
        assertCounterReset("vt 0.1 0.2", "v 1.0 2.0 3.0\nvt 0.3 0.4\nf 1/2 1/1 1/1",
                "Vertex indices out of bounds: 0 1 -1", "vt", "v", "vt", "error");
    }

    @Test
    void resetsNormalDataCount() {
        assertCounterReset("vn 1.0 0.0 0.0", "v 1.0 2.0 3.0\nvn 0.0 1.0 0.0\nf 1//2 1//1 1//1",
                "Vertex indices out of bounds: 0 -1 1", "vn", "v", "vn", "error");
    }

    @Test
    void loadAfterError() {
        final TestObjLoadConsumer consumer = new TestObjLoadConsumer();
        final WmbObjLoader loader = new WmbObjLoader(consumer);

        loader.load("v 1.0 2.0 invalid");
        Assertions.assertEquals(List.of("Failed to parse float: invalid"), consumer.getErrors());
        Assertions.assertEquals(List.of("error"), consumer.getCallbacks());

        loader.load("v 4.0 5.0 6.0\nf 1 1 1");

        Assertions.assertEquals(List.of("Failed to parse float: invalid"), consumer.getErrors());
        Assertions.assertEquals(List.of(), consumer.getWarnings());
        Assertions.assertEquals(List.of("error", "v", "f"), consumer.getCallbacks());
        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Vertex(4.0f, 5.0f, 6.0f, 0.0f)),
                consumer.getVertices());
        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Face(0, -1, -1, 0, -1, -1, 0, -1, -1)),
                consumer.getFaces());
    }

    @Test
    void loadAfterWarning() {
        final TestObjLoadConsumer consumer = new TestObjLoadConsumer();
        final WmbObjLoader loader = new WmbObjLoader(consumer);

        loader.load("o Cube\nv 1.0 2.0 3.0");
        loader.load("v 4.0 5.0 6.0\nf 1 1 1");

        Assertions.assertEquals(List.of(), consumer.getErrors());
        Assertions.assertEquals(List.of("Type not implemented: o"), consumer.getWarnings());
        Assertions.assertEquals(List.of("warning", "v", "v", "f"), consumer.getCallbacks());
        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Vertex(1.0f, 2.0f, 3.0f, 0.0f),
                new TestObjLoadConsumer.Vertex(4.0f, 5.0f, 6.0f, 0.0f)), consumer.getVertices());
        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Face(0, -1, -1, 0, -1, -1, 0, -1, -1)),
                consumer.getFaces());
    }

    @Test
    void loadEmptySourceBetweenLoads() {
        final TestObjLoadConsumer consumer = new TestObjLoadConsumer();
        final WmbObjLoader loader = new WmbObjLoader(consumer);

        loader.load("v 1.0 2.0 3.0");
        loader.load("");
        Assertions.assertEquals(List.of("v"), consumer.getCallbacks());

        loader.load("v 4.0 5.0 6.0\nf 1 1 1");

        Assertions.assertEquals(List.of(), consumer.getErrors());
        Assertions.assertEquals(List.of(), consumer.getWarnings());
        Assertions.assertEquals(List.of("v", "v", "f"), consumer.getCallbacks());
        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Vertex(1.0f, 2.0f, 3.0f, 0.0f),
                new TestObjLoadConsumer.Vertex(4.0f, 5.0f, 6.0f, 0.0f)), consumer.getVertices());
        Assertions.assertEquals(List.of(new TestObjLoadConsumer.Face(0, -1, -1, 0, -1, -1, 0, -1, -1)),
                consumer.getFaces());
    }
}
