package olang.runtime;

/**
 * Класс ArrayBoolean языка O.
 */
public final class OArrayBoolean {

    private final OBoolean[] items;

    public OArrayBoolean(OInteger length) {
        items = new OBoolean[length.raw()];
        for (int i = 0; i < items.length; i++) {
            items[i] = new OBoolean();
        }
    }

    public OInteger Length() {
        return new OInteger(items.length);
    }

    public OBoolean get(OInteger index) {
        check(index.raw());
        return items[index.raw()];
    }

    public void set(OInteger index, OBoolean value) {
        check(index.raw());
        items[index.raw()] = value;
    }

    public OListBoolean toList() {
        OListBoolean list = new OListBoolean();
        for (OBoolean item : items) {
            list = list.append(item);
        }
        return list;
    }

    private void check(int index) {
        if (index < 0 || index >= items.length) {
            throw new RuntimeException("array index " + index
                    + " is out of bounds for length " + items.length);
        }
    }
}
