package olang.runtime;

/** Класс Boolean языка O. */
public final class OBoolean {

    private final boolean value;

    public OBoolean() {
        this(false);
    }

    public OBoolean(boolean value) {
        this.value = value;
    }

    public OBoolean(OBoolean other) {
        this(other.value);
    }

    public boolean value() {
        return value;
    }

    public OBoolean Or(OBoolean other) {
        return new OBoolean(value || other.value);
    }

    public OBoolean And(OBoolean other) {
        return new OBoolean(value && other.value);
    }

    public OBoolean Xor(OBoolean other) {
        return new OBoolean(value ^ other.value);
    }

    public OBoolean Not() {
        return new OBoolean(!value);
    }

    public OInteger toInteger() {
        return new OInteger(value ? 1 : 0);
    }

    public void Print() {
        System.out.println(value);
    }
}
