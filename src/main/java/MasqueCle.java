public final class MasqueCle {

    private static final int CARACTERES_VISIBLES = 4;
    private static final String MASQUE = "****";

    private MasqueCle() {
    }

    public static String masquer(String cle) {
        if (cle == null || cle.length() <= CARACTERES_VISIBLES) {
            return MASQUE;
        }
        return cle.substring(0, CARACTERES_VISIBLES) + MASQUE;
    }
}
