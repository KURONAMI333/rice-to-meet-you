package com.kuronami.ricetomeetyou.vfx;

/**
 * Pure, loader-agnostic catenary sampling and twist-free frame construction.
 * No Minecraft or NeoForge types appear here so the math can be unit-tested on its own.
 */
public final class CatenaryMath {

    private CatenaryMath() {
    }

    public record Vec3f(float x, float y, float z) {
        public static final Vec3f ZERO = new Vec3f(0.0F, 0.0F, 0.0F);

        public Vec3f add(Vec3f other) {
            return new Vec3f(x + other.x, y + other.y, z + other.z);
        }

        public Vec3f sub(Vec3f other) {
            return new Vec3f(x - other.x, y - other.y, z - other.z);
        }

        public Vec3f scale(float scalar) {
            return new Vec3f(x * scalar, y * scalar, z * scalar);
        }

        public float dot(Vec3f other) {
            return x * other.x + y * other.y + z * other.z;
        }

        public Vec3f cross(Vec3f other) {
            return new Vec3f(
                    y * other.z - z * other.y,
                    z * other.x - x * other.z,
                    x * other.y - y * other.x);
        }

        public float lengthSquared() {
            return x * x + y * y + z * z;
        }

        public float length() {
            return (float) Math.sqrt(lengthSquared());
        }

        public Vec3f normalize() {
            float len = length();
            return len > 1.0E-6F ? scale(1.0F / len) : ZERO;
        }

        public Vec3f lerp(Vec3f other, float t) {
            return new Vec3f(
                    x + (other.x - x) * t,
                    y + (other.y - y) * t,
                    z + (other.z - z) * t);
        }
    }

    public record ChainFrame(Vec3f origin, Vec3f tangent, Vec3f normal, Vec3f binormal) {
    }

    /**
     * Samples a sagging chain between {@code a} and {@code b} with a parabolic sag envelope and a
     * transverse whip oscillation that vanishes at both endpoints.
     */
    public static Vec3f[] sampleCatenary(
            Vec3f a,
            Vec3f b,
            int segments,
            float restLength,
            float sagScale,
            float whipAmp,
            float whipFreq,
            float whipPhase) {
        if (a == null || b == null) {
            throw new IllegalArgumentException("catenary endpoints must not be null");
        }
        if (segments < 1) {
            throw new IllegalArgumentException("segments must be >= 1");
        }
        Vec3f chord = b.sub(a);
        float dist = chord.length();
        Vec3f dir = dist > 1.0E-5F ? chord.scale(1.0F / dist) : new Vec3f(0.0F, 1.0F, 0.0F);

        Vec3f worldDown = new Vec3f(0.0F, -1.0F, 0.0F);
        Vec3f downProj = worldDown.sub(dir.scale(worldDown.dot(dir)));
        Vec3f down;
        if (downProj.lengthSquared() > 1.0E-6F) {
            down = downProj.normalize();
        } else {
            Vec3f fallback = Math.abs(dir.x()) < 0.995F
                    ? new Vec3f(1.0F, 0.0F, 0.0F)
                    : new Vec3f(0.0F, 0.0F, 1.0F);
            Vec3f projected = fallback.sub(dir.scale(fallback.dot(dir)));
            down = projected.lengthSquared() > 1.0E-6F ? projected.normalize() : new Vec3f(1.0F, 0.0F, 0.0F);
        }
        Vec3f side = dir.cross(down);
        side = side.lengthSquared() > 1.0E-6F ? side.normalize() : new Vec3f(0.0F, 0.0F, 1.0F);

        float slack = Math.max(0.0F, restLength - dist);
        float sag = dist > 1.0E-4F
                ? (float) Math.sqrt(3.0 * dist * slack / 8.0) * sagScale
                : slack * sagScale;
        sag *= (float) Math.sqrt(Math.max(0.0F, 1.0F - dir.y() * dir.y()));

        Vec3f[] points = new Vec3f[segments + 1];
        for (int i = 0; i <= segments; i++) {
            float t = (float) i / (float) segments;
            float envelope = 4.0F * t * (1.0F - t);
            float whip = whipAmp
                    * (float) Math.sin(2.0 * Math.PI * whipFreq * t + whipPhase)
                    * envelope;
            Vec3f p = a
                    .add(dir.scale(dist * t))
                    .add(down.scale(sag * envelope))
                    .add(side.scale(whip));
            points[i] = p;
        }
        points[0] = a;
        points[segments] = b;
        return points;
    }

    /**
     * Builds one frame per sample point using minimal-rotation parallel transport, so vertical
     * chains never flip or gimbal-lock. Each frame is right-handed: {@code normal x binormal = tangent}.
     */
    public static ChainFrame[] buildParallelTransportFrames(Vec3f[] points) {
        if (points == null || points.length < 2) {
            throw new IllegalArgumentException("at least two points are required");
        }
        int count = points.length;
        Vec3f[] tangents = new Vec3f[count];
        for (int i = 0; i < count; i++) {
            Vec3f tangent;
            if (i == 0) {
                tangent = points[1].sub(points[0]).normalize();
            } else if (i == count - 1) {
                tangent = points[count - 1].sub(points[count - 2]).normalize();
            } else {
                Vec3f incoming = points[i].sub(points[i - 1]).normalize();
                Vec3f outgoing = points[i + 1].sub(points[i]).normalize();
                Vec3f mid = incoming.add(outgoing);
                tangent = mid.lengthSquared() > 1.0E-8F ? mid.normalize() : incoming;
            }
            if (tangent.lengthSquared() < 0.25F) {
                tangent = new Vec3f(0.0F, 1.0F, 0.0F);
            }
            tangents[i] = tangent;
        }

        Vec3f reference = Math.abs(tangents[0].y()) < 0.995F
                ? new Vec3f(0.0F, 1.0F, 0.0F)
                : new Vec3f(1.0F, 0.0F, 0.0F);
        Vec3f normal = reference.sub(tangents[0].scale(reference.dot(tangents[0])));
        if (normal.lengthSquared() < 1.0E-6F) {
            reference = new Vec3f(0.0F, 0.0F, 1.0F);
            normal = reference.sub(tangents[0].scale(reference.dot(tangents[0])));
        }
        normal = normal.normalize();

        ChainFrame[] frames = new ChainFrame[count];
        for (int i = 0; i < count; i++) {
            Vec3f tangent = tangents[i];
            if (i > 0) {
                Vec3f prevTangent = tangents[i - 1];
                Vec3f axis = prevTangent.cross(tangent);
                float sin = axis.length();
                float cos = clamp(prevTangent.dot(tangent), -1.0F, 1.0F);
                if (sin > 1.0E-6F) {
                    normal = rotateAroundAxis(normal, axis.scale(1.0F / sin), (float) Math.atan2(sin, cos));
                } else if (cos < 0.0F) {
                    Vec3f perp = Math.abs(prevTangent.y()) < 0.995F
                            ? new Vec3f(0.0F, 1.0F, 0.0F)
                            : new Vec3f(1.0F, 0.0F, 0.0F);
                    Vec3f flipAxis = prevTangent.cross(perp).normalize();
                    if (flipAxis.lengthSquared() > 0.25F) {
                        normal = rotateAroundAxis(normal, flipAxis, (float) Math.PI);
                    }
                }
                Vec3f projected = normal.sub(tangent.scale(normal.dot(tangent)));
                if (projected.lengthSquared() < 1.0E-8F) {
                    Vec3f fallback = Math.abs(tangent.y()) < 0.995F
                            ? new Vec3f(0.0F, 1.0F, 0.0F)
                            : new Vec3f(1.0F, 0.0F, 0.0F);
                    projected = fallback.sub(tangent.scale(fallback.dot(tangent)));
                }
                normal = projected.normalize();
            }
            Vec3f binormal = tangent.cross(normal);
            binormal = binormal.lengthSquared() > 1.0E-8F
                    ? binormal.normalize()
                    : new Vec3f(0.0F, 0.0F, 1.0F);
            frames[i] = new ChainFrame(points[i], tangent, normal, binormal);
        }
        return frames;
    }

    /**
     * Returns the frame rotated by 90 degrees around the tangent for odd link indices, so adjacent
     * crossed link planes alternate orientation without changing handedness.
     */
    public static ChainFrame crossedLinkFrame(ChainFrame frame, int linkIndex) {
        if ((linkIndex & 1) == 0) {
            return frame;
        }
        return new ChainFrame(
                frame.origin(),
                frame.tangent(),
                frame.binormal(),
                frame.normal().scale(-1.0F));
    }

    public static Vec3f rotateAroundAxis(Vec3f v, Vec3f axisUnit, float angleRadians) {
        float cos = (float) Math.cos(angleRadians);
        float sin = (float) Math.sin(angleRadians);
        float dot = axisUnit.dot(v);
        return v.scale(cos)
                .add(axisUnit.cross(v).scale(sin))
                .add(axisUnit.scale(dot * (1.0F - cos)));
    }

    private static float clamp(float value, float min, float max) {
        return value < min ? min : (value > max ? max : value);
    }
}
