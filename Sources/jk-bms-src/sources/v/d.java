package v;

/* JADX INFO: loaded from: classes.dex */
public enum d {
    DEX_FILES(0),
    EXTRA_DESCRIPTORS(1),
    CLASSES(2),
    METHODS(3),
    AGGREGATION_COUNT(4);

    private final long mValue;

    d(int i2) {
        this.mValue = j;
    }

    public static d fromValue(long j2) {
        d[] dVarArrValues = values();
        for (int i2 = 0; i2 < dVarArrValues.length; i2++) {
            if (dVarArrValues[i2].getValue() == j2) {
                return dVarArrValues[i2];
            }
        }
        throw new IllegalArgumentException("Unsupported FileSection Type " + j2);
    }

    public long getValue() {
        return this.mValue;
    }
}
