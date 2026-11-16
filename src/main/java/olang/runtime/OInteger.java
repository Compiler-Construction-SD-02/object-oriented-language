package olang.runtime;

/**
 * Класс Integer языка O.
 */
public final class OInteger {

    private final int value;

    public OInteger() {
        this(0);
    }

    public OInteger(int value) {
        this.value = value;
    }

    public OInteger(OInteger other) {
        this(other.value);
    }

    public OInteger(OReal other) {
        this((int) other.raw());
    }

    public int raw() {
        return value;
    }

    public OInteger Plus(OInteger other) {
        return new OInteger(value + other.value);
    }

    public OReal Plus(OReal other) {
        return new OReal(value + other.raw());
    }

    public OInteger Minus(OInteger other) {
        return new OInteger(value - other.value);
    }

    public OReal Minus(OReal other) {
        return new OReal(value - other.raw());
    }

    public OInteger Mult(OInteger other) {
        return new OInteger(value * other.value);
    }

    public OReal Mult(OReal other) {
        return new OReal(value * other.raw());
    }

    public OInteger Div(OInteger other) {
        return new OInteger(value / other.value);
    }

    public OReal Div(OReal other) {
        return new OReal(value / other.raw());
    }

    public OInteger Rem(OInteger other) {
        return new OInteger(value % other.value);
    }

    public OReal Rem(OReal other) {
        return new OReal(value % other.raw());
    }

    public OBoolean Less(OInteger other) {
        return new OBoolean(value < other.value);
    }

    public OBoolean Less(OReal other) {
        return new OBoolean(value < other.raw());
    }

    public OBoolean LessEqual(OInteger other) {
        return new OBoolean(value <= other.value);
    }

    public OBoolean LessEqual(OReal other) {
        return new OBoolean(value <= other.raw());
    }

    public OBoolean Greater(OInteger other) {
        return new OBoolean(value > other.value);
    }

    public OBoolean Greater(OReal other) {
        return new OBoolean(value > other.raw());
    }

    public OBoolean GreaterEqual(OInteger other) {
        return new OBoolean(value >= other.value);
    }

    public OBoolean GreaterEqual(OReal other) {
        return new OBoolean(value >= other.raw());
    }

    public OBoolean Equal(OInteger other) {
        return new OBoolean(value == other.value);
    }

    public OBoolean Equal(OReal other) {
        return new OBoolean(value == other.raw());
    }

    public OInteger Min(OInteger other) {
        return new OInteger(Math.min(value, other.value));
    }

    public OInteger Max(OInteger other) {
        return new OInteger(Math.max(value, other.value));
    }

    public OInteger UnaryMinus() {
        return new OInteger(-value);
    }

    public OReal toReal() {
        return new OReal(value);
    }

    public OBoolean toBoolean() {
        return new OBoolean(value != 0);
    }

    public void Print() {
        System.out.println(value);
    }
}
