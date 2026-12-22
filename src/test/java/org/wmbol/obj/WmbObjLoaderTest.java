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

    /**
     * Test all possible and implemented types for correct identification by the parser.
     */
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
}
