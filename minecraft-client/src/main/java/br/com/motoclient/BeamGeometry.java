package br.com.motoclient;

/** Tests a target offset against a finite beam with a normalized direction. */
final class BeamGeometry {
    private BeamGeometry() { }
    static boolean contains(double x, double y, double z, double dx, double dy, double dz,
                            double length, double radius) {
        double along = x * dx + y * dy + z * dz;
        double acrossSquared = Math.max(0, x * x + y * y + z * z - along * along);
        return along >= 0 && along <= length && acrossSquared <= radius * radius;
    }
}
