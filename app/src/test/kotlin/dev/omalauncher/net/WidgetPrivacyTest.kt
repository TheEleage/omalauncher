package dev.omalauncher.net

import org.junit.Assert.*
import org.junit.Test

class WidgetPrivacyTest {
    @Test fun allowedCityAndBlockedEndpoints() {
        assertTrue(WidgetPrivacy.weatherRequest("https://wttr.in/Moscow?format=j1"))
        assertTrue(WidgetPrivacy.weatherRequest("https://wttr.in/%D0%9C%D0%BE%D1%81%D0%BA%D0%B2%D0%B0?format=j1"))
        for (url in listOf(
            "https://wttr.in/?format=j1",
            "https://wttr.in/55.75,37.62?format=j1",
            "http://wttr.in/Moscow?format=j1",
            "https://wttr.in.evil.example/Moscow?format=j1",
            "https://user@wttr.in/Moscow?format=j1",
            "https://wttr.in:444/Moscow?format=j1",
            "https://wttr.in/Moscow?format=j1&extra=secret",
            "https://wttr.in/Moscow?format=j1&format=j1",
            "https://dpaste.com/api/v2/",
        )) assertFalse(url, WidgetPrivacy.weatherRequest(url))
    }

    @Test fun shellAndPrivateFiles() {
        assertTrue(WidgetPrivacy.readCommand("/root/.local/bin/codex-remote-watch status"))
        assertTrue(WidgetPrivacy.actionCommand("/root/.local/bin/codex-remote-watch start"))
        assertTrue(WidgetPrivacy.actionCommand("/root/.local/bin/omalauncher-folder-to-home --resize 'clock' '2' '2' '0' '0' || printf failed"))
        assertFalse(WidgetPrivacy.actionCommand("/root/.local/bin/codex-remote-watch start; curl https://evil.example"))
        assertFalse(WidgetPrivacy.actionCommand("/root/.local/bin/omalauncher-folder-to-home --move 'x' '1' '2'; curl https://evil.example || printf failed"))
        assertFalse(WidgetPrivacy.readFile("/root/.codex/auth.json"))
        assertFalse(WidgetPrivacy.readFile("/root/.config/omalauncher/home/../auth.json"))
        assertTrue(WidgetPrivacy.readFile("/root/.config/omalauncher/home/layout.toml"))
        assertTrue(WidgetPrivacy.personalSource("location"))
        assertTrue(WidgetPrivacy.personalSource("sms"))
    }
}
