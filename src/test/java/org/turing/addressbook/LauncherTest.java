package org.turing.addressbook;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LauncherTest {

    private static final int JAVA_8_CLASS_VERSION = 52;
    private static final int JAVA_17_CLASS_VERSION = 61;

    @Test
    void readsBothVersionFormats() {
        assertEquals(8, Launcher.featureVersion("1.8"));
        assertEquals(7, Launcher.featureVersion("1.7"));
        assertEquals(9, Launcher.featureVersion("9"));
        assertEquals(17, Launcher.featureVersion("17"));
        assertEquals(21, Launcher.featureVersion("21"));
        assertEquals(25, Launcher.featureVersion(" 25 "));
        assertEquals(21, Launcher.featureVersion("21.0.7"));
    }

    @Test
    void unknownVersionIsTreatedAsTooOld() {
        assertEquals(-1, Launcher.featureVersion(null));
        assertEquals(-1, Launcher.featureVersion(""));
        assertEquals(-1, Launcher.featureVersion("abc"));
    }

    @Test
    void thisJvmIsSupported() {
        int version = Launcher.featureVersion(System.getProperty("java.specification.version"));

        assertTrue(version >= Launcher.REQUIRED_VERSION, "versione letta: " + version);
    }

    @Test
    void messageSaysWhatIsRequiredAndWhatIsInstalled() {
        assertEquals("""
                        Rubrica richiede Java 17 o successivo.
                        Versione in uso: 1.8.0_51 (C:\\Program Files\\Java\\jre1.8.0_51).

                        Installare Java 17 o successivo e riaprire Rubrica.jar.""",
                Launcher.unsupportedVersionMessage("1.8.0_51", "C:\\Program Files\\Java\\jre1.8.0_51"));
    }

    /**
     * Se Launcher non fosse per Java 8, su una Java vecchia non comparirebbe nessun messaggio.
     * Solo nella build Maven: un IDE che compila da sé usa la stessa versione per tutte le classi.
     */
    @Test
    @EnabledIfSystemProperty(named = "rubrica.maven.build", matches = "true")
    void launcherIsCompiledForJava8AndTheRestForJava17() throws IOException {
        assertEquals(JAVA_8_CLASS_VERSION, classFileVersion(Launcher.class));
        assertEquals(JAVA_17_CLASS_VERSION, classFileVersion(App.class));
    }

    private static int classFileVersion(Class<?> type) throws IOException {
        try (InputStream in = type.getResourceAsStream(type.getSimpleName() + ".class")) {
            assertNotNull(in, type.getName());
            DataInputStream data = new DataInputStream(in);
            data.readInt(); // 0xCAFEBABE
            data.readUnsignedShort(); // minor
            return data.readUnsignedShort();
        }
    }
}
