package org.wmbol.obj;

import java.util.ArrayList;
import java.util.List;

/**
 * Records parsed data and callback order for loader tests.
 */
final class TestObjLoadConsumer implements IWmbObjLoadConsumer {

    record Vertex(float x, float y, float z, float w) {}

    record TextureCoordinate(float u, float v, float w) {}

    record Normal(float x, float y, float z) {}

    record Face(int aV, int aVT, int aVN,
                int bV, int bVT, int bVN,
                int cV, int cVT, int cVN) {}

    private final List<Vertex> vertices = new ArrayList<>();
    private final List<TextureCoordinate> textureCoordinates = new ArrayList<>();
    private final List<Normal> normals = new ArrayList<>();
    private final List<Face> faces = new ArrayList<>();
    private final List<String> errors = new ArrayList<>();
    private final List<String> warnings = new ArrayList<>();
    private final List<String> callbacks = new ArrayList<>();

    @Override
    public void consumeError(String message) {
        callbacks.add("error");
        errors.add(message);
    }

    @Override
    public void consumeWarning(String message) {
        callbacks.add("warning");
        warnings.add(message);
    }

    @Override
    public void consumeV(float x, float y, float z, float w) {
        callbacks.add("v");
        vertices.add(new Vertex(x, y, z, w));
    }

    @Override
    public void consumeVT(float u, float v, float w) {
        callbacks.add("vt");
        textureCoordinates.add(new TextureCoordinate(u, v, w));
    }

    @Override
    public void consumeVN(float x, float y, float z) {
        callbacks.add("vn");
        normals.add(new Normal(x, y, z));
    }

    @Override
    public void consumeF(int aV, int aVT, int aVN,
                         int bV, int bVT, int bVN,
                         int cV, int cVT, int cVN) {
        callbacks.add("f");
        faces.add(new Face(aV, aVT, aVN, bV, bVT, bVN, cV, cVT, cVN));
    }

    List<Vertex> getVertices() {
        return List.copyOf(vertices);
    }

    List<TextureCoordinate> getTextureCoordinates() {
        return List.copyOf(textureCoordinates);
    }

    List<Normal> getNormals() {
        return List.copyOf(normals);
    }

    List<Face> getFaces() {
        return List.copyOf(faces);
    }

    List<String> getErrors() {
        return List.copyOf(errors);
    }

    List<String> getWarnings() {
        return List.copyOf(warnings);
    }

    List<String> getCallbacks() {
        return List.copyOf(callbacks);
    }
}
