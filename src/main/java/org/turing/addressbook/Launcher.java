package org.turing.addressbook;

import javax.swing.JOptionPane;
import java.awt.GraphicsEnvironment;

/**
 * Punto di ingresso di {@code Rubrica.jar}: controlla la versione di Java prima di avviare {@link App}.
 * <p>
 * L'applicazione è compilata per Java 17. Su una Java più vecchia le sue classi non si caricano
 * ({@code UnsupportedClassVersionError}) e, con il doppio click sul jar, non comparirebbe nulla.
 * Questa classe invece, nella build Maven, viene ricompilata per Java 8 (esecuzione
 * {@code compile-launcher-java8} di {@code maven-antrun-plugin} nel {@code pom.xml}), quindi parte
 * anche su una Java vecchia e può spiegare all'utente cosa fare. Dall'IDE è compilata per Java 17
 * come il resto, e va bene così: lì si avvia con una JDK recente.
 * <p>
 * Va scritta solo con sintassi e API di Java 8 e non deve usare Lombok né altre classi
 * dell'applicazione prima del controllo.
 */
public final class Launcher {

    static final int REQUIRED_VERSION = 17;
    static final String TITLE = "Rubrica";

    private Launcher() {
    }

    public static void main(String[] args) {
        int version = featureVersion(System.getProperty("java.specification.version"));
        if (version < REQUIRED_VERSION) {
            String message = unsupportedVersionMessage(System.getProperty("java.version"),
                    System.getProperty("java.home"));
            System.err.println(message);
            if (!GraphicsEnvironment.isHeadless()) {
                JOptionPane.showMessageDialog(null, message, TITLE, JOptionPane.ERROR_MESSAGE);
            }
            System.exit(1);
            return;
        }
        App.main(args); // App viene caricata solo qui, quando la versione è adeguata
    }

    /**
     * Numero principale della versione di Java: {@code "1.8"} → 8, {@code "17"} → 17, {@code "21"} → 21.
     *
     * @return -1 se la versione non è riconoscibile
     */
    static int featureVersion(String specificationVersion) {
        if (specificationVersion == null) {
            return -1;
        }
        String version = specificationVersion.trim();
        if (version.startsWith("1.")) {
            version = version.substring(2); // fino a Java 8 il formato era 1.x
        }
        int end = 0;
        while (end < version.length() && Character.isDigit(version.charAt(end))) {
            end++;
        }
        return end == 0 ? -1 : Integer.parseInt(version.substring(0, end));
    }

    static String unsupportedVersionMessage(String javaVersion, String javaHome) {
        return "Rubrica richiede Java " + REQUIRED_VERSION + " o successivo.\n"
                + "Versione in uso: " + javaVersion + " (" + javaHome + ").\n\n"
                + "Installare Java " + REQUIRED_VERSION + " o successivo e riaprire Rubrica.jar.";
    }
}
