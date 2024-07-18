package net.pontiscraft.Core.database;

public enum DatabaseSorting {
    ASCENDING(1),
    DESCENDING(-1);

    private final int sortOrder;

    DatabaseSorting(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    public int getSortOrder() {
        return sortOrder;
    }
}
