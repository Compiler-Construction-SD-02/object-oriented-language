package olang.runtime;

/**
 * Класс ArrayReal языка O. Дженериков в O нет, поэтому таких классов три,
 * по одному на тип элемента.
 */
public final class OArrayReal {

    private final OReal[] items;

    public OArrayReal(OInteger length) {
        items = new OReal[length.raw()];
        for (int i = 0; i < items.length; i++) {
            items[i] = new OReal();
        }
    }

    public OInteger Length() {
        return new OInteger(items.length);
    }

    public OReal get(OInteger index) {
        check(index.raw());
        return items[index.raw()];
    }

    public void set(OInteger index, OReal value) {
        check(index.raw());
        items[index.raw()] = value;
    }

    public OListReal toList() {
        OListReal list = new OListReal();
        for (OReal item : items) {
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
