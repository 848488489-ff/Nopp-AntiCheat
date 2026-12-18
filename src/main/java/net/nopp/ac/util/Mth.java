package net.nopp.ac.util;

/**
 * Small math helpers used by the checks. Every implementation here is original.
 */
public final class Mth {

    public static final double EPS = 1.0E-6;

    private Mth() {
    }

    public static double clamp(double v, double min, double max) {
        if (v < min) return min;
        if (v > max) return max;
        return v;
    }

    public static int clamp(int v, int min, int max) {
        if (v < min) return min;
        if (v > max) return max;
        return v;
    }

    public static double horizontal(double dx, double dz) {
        return Math.sqrt(dx * dx + dz * dz);
    }

    public static double lengthSq(double x, double y, double z) {
        return x * x + y * y + z * z;
    }

    /** Wrap an angle in degrees to [-180, 180). */
    public static double wrap180(double deg) {
        deg = deg % 360.0D;
        if (deg >= 180.0D) deg -= 360.0D;
        if (deg < -180.0D) deg += 360.0D;
        return deg;
    }

    /** Greatest common divisor for floats, used by the aim analysis. */
    public static double gcd(double a, double b) {
        a = Math.abs(a);
        b = Math.abs(b);
        if (a < 1.0E-4) return b;
        if (b < 1.0E-4) return a;
        // Newton / Euclid over the double values, with an epsilon cutoff.
        double r;
        while (b > 1.0E-4) {
            r = a % b;
            a = b;
            b = r;
        }
        return a;
    }

    /** Euclidean distance between two 3D points. */
    public static double dist(double x1, double y1, double z1, double x2, double y2, double z2) {
        return Math.sqrt((x1 - x2) * (x1 - x2) + (y1 - y2) * (y1 - y2) + (z1 - z2) * (z1 - z2));
    }

    public static double distHorizontal(double x1, double z1, double x2, double z2) {
        return Math.sqrt((x1 - x2) * (x1 - x2) + (z1 - z2) * (z1 - z2));
    }

    public static int floor(double d) {
        int i = (int) d;
        return d < i ? i - 1 : i;
    }

    public static boolean isFinite(double d) {
        return !Double.isNaN(d) && !Double.isInfinite(d);
    }

    /** Normalised dot of two vectors (both should be unit length), clamped to [-1, 1]. */
    public static double dot(double ax, double ay, double az, double bx, double by, double bz) {
        return clamp(ax * bx + ay * by + az * bz, -1.0D, 1.0D);
    }
}
