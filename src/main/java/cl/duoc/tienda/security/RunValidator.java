package cl.duoc.tienda.security;

public final class RunValidator {
    private RunValidator() {}

    /** Valida el dígito verificador (módulo 11). Formato sin puntos ni guion, ej: 19011022K */
    public static boolean esValido(String run) {
        if (run == null || !run.matches("^\\d{7,8}[0-9Kk]$")) return false;
        String cuerpo = run.substring(0, run.length() - 1);
        char dv = Character.toUpperCase(run.charAt(run.length() - 1));
        int suma = 0, mult = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * mult;
            mult = mult == 7 ? 2 : mult + 1;
        }
        int r = 11 - (suma % 11);
        char esperado = r == 11 ? '0' : r == 10 ? 'K' : (char) ('0' + r);
        return dv == esperado;
    }
}
