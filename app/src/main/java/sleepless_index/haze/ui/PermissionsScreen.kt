package sleepless_index.haze.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import sleepless_index.haze.ui.theme.GIcons

/** What the app has been allowed to do. All three are required. */
data class PermState(
    val images: Boolean,
    val videos: Boolean,
    val allFiles: Boolean,
) {
    val media: Boolean get() = images && videos
    val all: Boolean get() = media && allFiles
}

/**
 * Explains the permissions the app needs and whether each has been granted, in a Material 3 list:
 * tonal icon, title and one line of why, then an "Allow" pill or a check. Tap a row to grant it.
 * First-run gate when [onBack] is null; reachable from Settings afterwards.
 */
@Composable
fun PermissionsScreen(
    state: PermState,
    onGrantAll: () -> Unit,
    onRequestMedia: () -> Unit,
    onRequestAllFiles: () -> Unit,
    onBack: (() -> Unit)? = null,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxSize()
            .background(cs.background)
            .statusBarsPadding(),
    ) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp).height(48.dp)) {
            if (onBack != null) {
                GIconButton(GIcons.Back, "Back", onClick = onBack, modifier = Modifier.align(Alignment.CenterStart))
            }
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier.size(88.dp).clip(CircleShape).background(cs.primary.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) { Icon(GIcons.Image, null, tint = cs.primary, modifier = Modifier.size(40.dp)) }
            Spacer(Modifier.height(20.dp))
            Text(
                "Let Haze see your photos",
                fontSize = 28.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
                color = cs.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "Haze needs a few permissions to show and manage the photos and videos on your phone.",
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            Spacer(Modifier.height(28.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(cs.surface)
                    .border(1.dp, cs.outline, RoundedCornerShape(28.dp))
                    .padding(8.dp),
            ) {
                PermRow(GIcons.Image, "Photos", "Show the pictures stored on your phone", state.images, onRequestMedia)
                PermDivider()
                PermRow(GIcons.VideoAlbum, "Videos", "Show and play your videos", state.videos, onRequestMedia)
                PermDivider()
                PermRow(GIcons.Folder, "All files access", "Move, rename and delete files and albums, also on the SD card", state.allFiles, onRequestAllFiles)
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                Icon(GIcons.Lock, null, tint = cs.onSurfaceVariant, modifier = Modifier.padding(top = 1.dp).size(18.dp))
                Text(
                    "Your photos stay on this device. Haze has no account and uploads nothing.",
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = cs.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(16.dp))
        }
        Text(
            when {
                state.all -> "All set"
                state.media -> "Allow all files access"
                else -> "Allow access"
            },
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = cs.onPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 16.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(cs.primary)
                .bounceClick(onClick = { if (!state.all) onGrantAll() else onBack?.invoke() })
                .padding(vertical = 17.dp),
        )
    }
}

@Composable
private fun PermDivider() {
    Box(Modifier.fillMaxWidth().padding(start = 70.dp, end = 16.dp).height(1.dp).background(MaterialTheme.colorScheme.outline))
}

@Composable
private fun PermRow(
    icon: ImageVector,
    title: String,
    support: String,
    granted: Boolean,
    onAllow: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .then(if (granted) Modifier else Modifier.bounceClick(onClick = onAllow))
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(cs.primary.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = cs.primary, modifier = Modifier.size(22.dp)) }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold, color = cs.onBackground)
            Text(support, fontSize = 13.sp, lineHeight = 18.sp, color = cs.onSurfaceVariant)
        }
        if (granted) {
            Box(
                Modifier.size(36.dp).clip(CircleShape).background(cs.primary.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) { Icon(GIcons.Check, "Granted", tint = cs.primary, modifier = Modifier.size(20.dp)) }
        } else {
            Text(
                "Allow",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = cs.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(cs.primary.copy(alpha = 0.18f))
                    .padding(horizontal = 16.dp, vertical = 9.dp),
            )
        }
    }
}
