package org.wmbol.obj;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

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
}
