package dev.rylex.gmaddons.client.theme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class ThemeFileTest {

    @Test
    void stylesKeepTheirOrderAndValues() {
        List<ThemeStyle> styles = ThemeFile.parse("""
                {"styles": [
                  {"name": "plain"},
                  {"name": "night",
                   "page": {"background": "#FF101010", "maxWidth": 420},
                   "tags": {"Box": {"padding": "6", "fullWidth": false}}}
                ]}
                """).styles();
        assertEquals(2, styles.size());
        assertEquals("plain", styles.get(0).name());
        assertTrue(styles.get(0).page().isEmpty());
        ThemeStyle night = styles.get(1);
        assertEquals("#FF101010", night.page().get("background"));
        assertEquals("420", night.page().get("maxWidth"));
        assertEquals("6", night.tagDefault("Box", "padding"));
        assertEquals("false", night.tagDefault("Box", "fullWidth"));
        assertNull(night.tagDefault("Box", "border"));
        assertNull(night.tagDefault("Span", "color"));
    }

    @Test
    void recipeLookIsReadPerStyle() {
        Theme theme = ThemeFile.parse("""
                {"styles": [
                  {"name": "night", "recipe": {"background": "#FF222631", "border": "1 #FF4A5266", "color": "#FFD8DCE6"}},
                  {"name": "plain"}
                ]}
                """);
        ThemeStyle night = theme.style("night");
        assertEquals("#FF222631", night.recipe().get("background"));
        assertEquals("1 #FF4A5266", night.recipe().get("border"));
        assertEquals("#FFD8DCE6", night.recipe().get("color"));
        assertTrue(theme.style("plain").recipe().isEmpty());
        assertThrows(
                IllegalArgumentException.class,
                () -> ThemeFile.parse("{\"styles\": [{\"name\": \"a\", \"recipe\": \"dark\"}]}"));
    }

    @Test
    void badFilesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> ThemeFile.parse("not json {"));
        assertThrows(IllegalArgumentException.class, () -> ThemeFile.parse("{}"));
        assertThrows(IllegalArgumentException.class, () -> ThemeFile.parse("{\"navigation\": []}"));
        assertThrows(IllegalArgumentException.class, () -> ThemeFile.parse("{\"styles\": {}}"));
        assertThrows(IllegalArgumentException.class, () -> ThemeFile.parse("{\"styles\": [{}]}"));
        assertThrows(
                IllegalArgumentException.class,
                () -> ThemeFile.parse("{\"styles\": [{\"name\": \"a\", \"page\": {\"x\": [1]}}]}"));
    }

    @Test
    void navigationIsReadFromTheFileAndFromStyles() {
        Theme theme = ThemeFile.parse("""
                {"navigation": {"layout": "header", "width": 180},
                 "styles": [{"name": "night", "navigation": {"color": "#FFFFFFFF"}}, {"name": "plain"}]}
                """);
        assertEquals("header", theme.navigation().get("layout"));
        assertEquals("180", theme.navigation().get("width"));
        assertEquals("#FFFFFFFF", theme.style("night").navigation().get("color"));
        assertTrue(theme.styledNavigation());
        assertEquals("night", theme.style("missing").name());
    }

    @Test
    void navigationAloneIsAValidThemeFile() {
        Theme theme = ThemeFile.parse("{\"navigation\": {\"layout\": \"header\"}}");
        assertTrue(theme.styles().isEmpty());
        assertTrue(theme.styledNavigation());
        assertEquals("", theme.style(null).name());
    }
}
