package org.turing.addressbook.bootstrap;

import org.junit.jupiter.api.Test;

import javax.swing.UIDefaults;
import javax.swing.plaf.FontUIResource;
import java.awt.Color;
import java.awt.Font;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UiDefaultsTest {

    @Test
    void enlargesEveryDefaultFontKeepingFamilyAndStyle() {
        UIDefaults defaults = new UIDefaults();
        defaults.put("Label.font", new FontUIResource("Dialog", Font.PLAIN, 12));
        defaults.put("TableHeader.font", new FontUIResource("Dialog", Font.BOLD, 16));

        Map<Object, FontUIResource> scaled = UiDefaults.scaledFonts(defaults, 1.25f);

        assertEquals(2, scaled.size());
        assertEquals(15f, scaled.get("Label.font").getSize2D());
        assertEquals(20f, scaled.get("TableHeader.font").getSize2D());
        assertEquals("Dialog", scaled.get("Label.font").getFamily());
        assertEquals(Font.BOLD, scaled.get("TableHeader.font").getStyle());
    }

    @Test
    void ignoresValuesThatAreNotDefaultFonts() {
        UIDefaults defaults = new UIDefaults();
        defaults.put("Label.foreground", Color.BLACK);
        defaults.put("Custom.font", new Font("Dialog", Font.PLAIN, 12)); // font impostato a mano, non un default

        assertEquals(Map.of(), UiDefaults.scaledFonts(defaults, 1.25f));
    }

    @Test
    void readsFontsThatTheLookAndFeelComputesLazily() {
        UIDefaults defaults = new UIDefaults();
        defaults.put("Button.font", (UIDefaults.LazyValue) table -> new FontUIResource("Dialog", Font.PLAIN, 12));

        assertEquals(15f, UiDefaults.scaledFonts(defaults, 1.25f).get("Button.font").getSize2D());
    }

    @Test
    void textsAreAQuarterLarger() {
        assertEquals(1.25f, UiDefaults.FONT_SCALE);
    }
}
