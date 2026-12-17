package com.itmecasey.arcweapons.client;

/**
 * An element rotation this version's model format cannot hold (it only takes 0, 22.5 and 45 degrees). The build takes such a
 * rotation out of the model file and lists it in {@code arc_rotations.json}; this turns the baked corners by it. Plain Java.
 *
 * @param axis  0 for x, 1 for y, 2 for z
 * @param angle degrees
 */
public record QuadRotation(int axis, double angle, double originX, double originY, double originZ) {
    /** Turns a point given in blocks, the unit of baked quads; the origin is in the model file's sixteenths. */
    public float[] apply(float x, float y, float z) {
        double[] p = {x - originX / 16.0, y - originY / 16.0, z - originZ / 16.0};
        double cos = Math.cos(Math.toRadians(angle));
        double sin = Math.sin(Math.toRadians(angle));
        int a = (axis + 1) % 3;
        int b = (axis + 2) % 3;
        double u = p[a] * cos - p[b] * sin;
        double v = p[a] * sin + p[b] * cos;
        p[a] = u;
        p[b] = v;
        return new float[] {(float) (p[0] + originX / 16.0), (float) (p[1] + originY / 16.0), (float) (p[2] + originZ / 16.0)};
    }
}
