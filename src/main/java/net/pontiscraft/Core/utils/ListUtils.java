package net.pontiscraft.Core.utils;

public class ListUtils {

    public static int getContainingIndex(Object[] array, Object object) {
        int i = 0;
        for (Object o : array) {
            if (o != null) {
                if (o.equals(object))
                    return i;
            }
            i++;
        }

        return -1;
    }

}
