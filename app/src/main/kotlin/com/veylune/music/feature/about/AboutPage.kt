package com.veylune.music.feature.about

import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.veylune.music.BuildConfig
import com.veylune.music.R
import com.veylune.music.core.feature.SettingsScope
import com.veylune.music.ui.components.VeyluneMark
import com.veylune.music.ui.components.drawVeyluneMark
import com.veylune.music.ui.nav.Route
import com.veylune.music.ui.settings.SettingsSection
import com.veylune.music.ui.theme.Au

/** "Tentang": header, update check, credit of the original project and the open-source licences. */
internal object AboutPage {
    @Composable
    fun Content(scope: SettingsScope) {
        val c = Au.colors
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = scope.screen.bottomPadding.calculateBottomPadding())) {
            com.veylune.music.ui.settings.SettingsHeaderFirst()
            // header card: the bare 64 dp mark (white on dark, dark ink on light), "Veylune Musik" at the page-title size, "<version>  ·  universal" (16 dp under
            // the bar, as measured on the old page)
            Row(
                Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp).fillMaxWidth().clip(com.veylune.music.ui.settings.SettingsCardShape).background(c.surface).padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ComposeCanvas(Modifier.size(64.dp)) { drawVeyluneMark(VeyluneMark.forPage(c.dark)) }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("Veylune Musik", style = Au.type.display.copy(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold), color = c.text)
                    Text(
                        stringResource(R.string.look_version_line, BuildConfig.VERSION_NAME) + if (BuildConfig.DEBUG) "  \u00B7  debug" else "",
                        style = com.veylune.music.ui.settings.rowSubStyle(),
                        color = c.muted,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Box(Modifier.padding(horizontal = 16.dp)) {
                com.veylune.music.ui.settings.SettingsCard { com.veylune.music.feature.update.UpdateFeature.CheckRow(scope.highlight) }
            }
            // developer of this edition and their GitHub; the original project is credited on the licences page
            SettingsSection(null) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Text(
                        buildAnnotatedString {
                            withStyle(SpanStyle(color = c.muted, fontWeight = FontWeight.Normal)) { append("Dibuat oleh ") }
                            withStyle(SpanStyle(color = c.text, fontWeight = FontWeight.SemiBold, letterSpacing = 0.4.sp)) { append("MkdirCup") }
                        },
                        style = Au.type.title.copy(fontSize = 18.sp, lineHeight = 24.sp),
                    )
                    Spacer(Modifier.height(10.dp))
                    val links = androidx.compose.ui.platform.LocalUriHandler.current
                    Text(
                        "github.com/cupp-capsclock",
                        style = com.veylune.music.ui.settings.rowSubStyle().copy(textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline),
                        color = c.text,
                        modifier = Modifier.clickable { runCatching { links.openUri("https://github.com/cupp-capsclock") } }.padding(vertical = 6.dp),
                    )
                }
            }
            // the open-source licences (docs/LICENCES-AUDIT.md): one quiet row under everything else
            SettingsSection(null) {
                com.veylune.music.ui.settings.SettingsRow(stringResource(R.string.look_licences), onClick = { scope.screen.open(Route.Settings(AboutFeature.LICENCES_PAGE)) })
            }
            Spacer(Modifier.height(48.dp))
        }
    }
}
