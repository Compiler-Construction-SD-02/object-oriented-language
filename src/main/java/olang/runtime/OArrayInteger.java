package olang.runtime;

/**
 * Класс ArrayInteger языка O. Дженериков в O нет, поэтому таких классов три,
 * по одному на тип элемента.
 */
public final class OArrayInteger {

    private final OInteger[] items;

    public OArrayInteger(OInteger length) {
        items = new OInteger[length.raw()];
        for (int i = 0; i < items.length; i++) {
            items[i] = new OInteger();
        }
    }

    public OInteger Length() {
        return new OInteger(items.length);
    }

    public OInteger get(OInteger index) {
        check(index.raw());
        return items[index.raw()];
    }

    public void set(OInteger index, OInteger value) {
        check(index.raw());
        items[index.raw()] = value;
    }

    public OListInteger toList() {
        OListInteger list = new OListInteger();
        for (OInteger item : items) {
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
