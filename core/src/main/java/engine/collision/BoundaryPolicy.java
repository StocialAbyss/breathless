package engine.collision;

public enum BoundaryPolicy {
    NONE,
    IGNORE,
    CLAMP,
    BOUNCE,
    DESTROY,
	WRAP;

    public static BoundaryPolicy fromResponseType(String responseType) {
        if (responseType == null || responseType.trim().isEmpty()) return NONE;
        try {
            return BoundaryPolicy.valueOf(responseType.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return NONE;
        }
    }
}
