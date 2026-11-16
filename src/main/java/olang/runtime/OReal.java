package olang.runtime;

/** Класс Real языка O. */
public final class OReal {

    private final double value;

    public OReal() {
        this(0.0);
    }

    public OReal(double value) {
        this.value = value;
    }

    public OReal(OReal other) {
        this(other.value);
    }

    public OReal(OInteger other) {
        this(other.raw());
    }

    public double raw() {
        return value;
    }

    public OReal Plus(OReal other) {
        return new OReal(value + other.value);
    }

    public OReal Plus(OInteger other) {
        return new OReal(value + other.raw());
    }

    public OReal Minus(OReal other) {
        return new OReal(value - other.value);
    }

    public OReal Minus(OInteger other) {
        return new OReal(value - other.raw());
    }

    public OReal Mult(OReal other) {
        return new OReal(value * other.value);
    }

    public OReal Mult(OInteger other) {
        return new OReal(value * other.raw());
    }

    public OReal Div(OReal other) {
        return new OReal(value / other.value);
    }

    public OReal Div(OInteger other) {
        return new OReal(value / other.raw());
    }

    public OReal Rem(OReal other) {
        return new OReal(value % other.value);
    }

    public OReal Rem(OInteger other) {
        return new OReal(value % other.raw());
    }

    public OBoolean Less(OReal other) {
        return new OBoolean(value < other.value);
    }

    public OBoolean Less(OInteger other) {
        return new OBoolean(value < other.raw());
    }

    public OBoolean LessEqual(OReal other) {
        return new OBoolean(value <= other.value);
    }

    public OBoolean LessEqual(OInteger other) {
        return new OBoolean(value <= other.raw());
    }

    public OBoolean Greater(OReal other) {
        return new OBoolean(value > other.value);
    }

    public OBoolean Greater(OInteger other) {
        return new OBoolean(value > other.raw());
    }

    public OBoolean GreaterEqual(OReal other) {
        return new OBoolean(value >= other.value);
    }

    public OBoolean GreaterEqual(OInteger other) {
        return new OBoolean(value >= other.raw());
    }

    public OBoolean Equal(OReal other) {
        return new OBoolean(value == other.value);
    }

    public OBoolean Equal(OInteger other) {
        return new OBoolean(value == other.raw());
    }

    public OReal Min(OReal other) {
        return new OReal(Math.min(value, other.value));
    }

    public OReal Max(OReal other) {
        return new OReal(Math.max(value, other.value));
    }

    public OReal UnaryMinus() {
        return new OReal(-value);
    }

    public OInteger toInteger() {
        return new OInteger((int) value);
    }

    public OReal Epsilon() {
        return new OReal(Math.ulp(1.0));
    }

    public void Print() {
        System.out.println(value);
    }
}
