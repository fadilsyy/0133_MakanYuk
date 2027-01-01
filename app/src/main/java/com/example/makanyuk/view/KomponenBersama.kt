package com.example.makanyuk.view

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dataset
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CoPresent
import androidx.compose.material.icons.outlined.Dataset
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.example.makanyuk.R
import com.example.makanyuk.ui.theme.LocalReducedMotion
import com.example.makanyuk.ui.theme.WarnaMakanYuk
import kotlinx.coroutines.delay

@Composable
fun AturIkonStatusBar(ikonTerang: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    LaunchedEffect(view, ikonTerang) {
        val window = view.context.cariActivityBar()?.window ?: return@LaunchedEffect
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !ikonTerang
    }
}

private tailrec fun Context.cariActivityBar(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.cariActivityBar()
    else -> null
}

const val DURASI_MASUK_MS = 250
const val DURASI_KELUAR_MS = 150
const val JEDA_STAGGER_MS = 40
private const val MAKS_ITEM_STAGGER = 6

fun transisiStatusKonten(kurangiAnimasi: Boolean): ContentTransform = if (kurangiAnimasi) {
    fadeIn(tween(DURASI_KELUAR_MS)) togetherWith fadeOut(tween(DURASI_KELUAR_MS))
} else {
    (fadeIn(tween(DURASI_MASUK_MS, easing = FastOutSlowInEasing)) +
        slideInVertically(tween(DURASI_MASUK_MS, easing = FastOutSlowInEasing)) { it / 20 }) togetherWith
        (fadeOut(tween(DURASI_KELUAR_MS, easing = FastOutSlowInEasing)) +
            slideOutVertically(tween(DURASI_KELUAR_MS, easing = FastOutSlowInEasing)) { -it / 24 })
}

@Composable
fun Modifier.skalaTekan(
    enabled: Boolean,
    interactionSource: MutableInteractionSource
): Modifier {
    val kurangiAnimasi = LocalReducedMotion.current
    val ditekan by interactionSource.collectIsPressedAsState()
    val skala by animateFloatAsState(
        targetValue = if (ditekan && enabled && !kurangiAnimasi) 0.96f else 1f,
        animationSpec = tween(durationMillis = DURASI_KELUAR_MS, easing = FastOutSlowInEasing),
        label = "skala_tekan"
    )
    return this.graphicsLayer {
        scaleX = skala
        scaleY = skala
    }
}

@Composable
fun Modifier.animasiMasukBertahap(index: Int): Modifier {
    val kurangiAnimasi = LocalReducedMotion.current
    var terlihat by remember { mutableStateOf(false) }
    val jeda = if (kurangiAnimasi) 0 else (index.coerceIn(0, MAKS_ITEM_STAGGER) * JEDA_STAGGER_MS)
    LaunchedEffect(Unit) {
        if (jeda > 0) delay(jeda.toLong())
        terlihat = true
    }
    val alpha by animateFloatAsState(
        targetValue = if (terlihat) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (kurangiAnimasi) DURASI_KELUAR_MS else DURASI_MASUK_MS,
            easing = FastOutSlowInEasing
        ),
        label = "stagger_alpha"
    )
    val offsetPx by animateFloatAsState(
        targetValue = if (terlihat || kurangiAnimasi) 0f else 16f,
        animationSpec = tween(
            durationMillis = DURASI_MASUK_MS,
            easing = FastOutSlowInEasing
        ),
        label = "stagger_offset"
    )
    return this.graphicsLayer {
        this.alpha = alpha
        this.translationY = offsetPx
    }
}

@Composable
fun AngkaBergulir(
    nilai: Int,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier
) {
    val kurangiAnimasi = LocalReducedMotion.current
    AnimatedContent(
        targetState = nilai,
        transitionSpec = {
            if (kurangiAnimasi) {
                fadeIn(tween(DURASI_KELUAR_MS)) togetherWith fadeOut(tween(DURASI_KELUAR_MS))
            } else {
                val naik = targetState >= initialState
                val springSpec = spring<androidx.compose.ui.unit.IntOffset>(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
                (slideInVertically(springSpec) { if (naik) it else -it } + fadeIn(tween(DURASI_MASUK_MS))) togetherWith
                    (slideOutVertically(springSpec) { if (naik) -it else it } + fadeOut(tween(DURASI_KELUAR_MS)))
            }
        },
        label = "angka_bergulir",
        modifier = modifier
    ) { angka ->
        Text(
            text = angka.toString(),
            style = style.copy(fontFeatureSettings = "tnum"),
            color = color
        )
    }
}

enum class VarianStatusChip {
    ASISTEN,
    INSTRUKTUR,
    SUKSES,
    MENUNGGU,
    GAGAL,
    INFO
}

@Composable
fun LatarKaca(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBarKelola(
    judul: String,
    modifier: Modifier = Modifier,
    onKembali: (() -> Unit)? = null,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    isScrolled: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val containerColor = WarnaMakanYuk.heroSurface
    val touchMin = dimensionResource(R.dimen.size_touch_min)

    TopAppBar(
        title = {
            Text(
                text = judul,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        modifier = modifier,
        navigationIcon = {
            if (onKembali != null) {
                IconButton(
                    onClick = onKembali,
                    modifier = Modifier.sizeIn(minWidth = touchMin, minHeight = touchMin)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_kembali)
                    )
                }
            }
        },
        actions = actions,
        expandedHeight = dimensionResource(R.dimen.height_app_bar),
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = containerColor,
            scrolledContainerColor = WarnaMakanYuk.heroSurface,
            navigationIconContentColor = WarnaMakanYuk.heroOnSurface,
            titleContentColor = WarnaMakanYuk.heroOnSurface,
            actionIconContentColor = WarnaMakanYuk.heroOnSurface
        ),
        scrollBehavior = scrollBehavior
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WadahTarikSegar(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val state = rememberPullToRefreshState()
    val kurangiAnimasi = LocalReducedMotion.current
    val maxOffsetPx = with(LocalDensity.current) {
        dimensionResource(R.dimen.offset_pull_refresh).toPx()
    }
    val targetFraksi = if (kurangiAnimasi) {
        0f
    } else if (isRefreshing) {
        0.55f
    } else {
        val raw = state.distanceFraction.coerceAtLeast(0f)
        raw / (1f + raw * 0.65f)
    }
    val fraksiHalus by animateFloatAsState(
        targetValue = targetFraksi.coerceIn(0f, 1.15f),
        animationSpec = if (state.distanceFraction > 0f && !isRefreshing) {
            spring(stiffness = Spring.StiffnessHigh)
        } else {
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        },
        label = "pull_refresh_rubber"
    )

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        state = state,
        modifier = modifier,
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = state,
                isRefreshing = isRefreshing,
                modifier = Modifier.align(Alignment.TopCenter),
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                color = MaterialTheme.colorScheme.primary
            )
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationY = fraksiHalus * maxOffsetPx
                }
        ) {
            content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBarModePilih(
    jumlahTerpilih: Int,
    semuaTerpilih: Boolean,
    onBatal: () -> Unit,
    onTogglePilihSemua: () -> Unit,
    modifier: Modifier = Modifier,
    sedangMemuat: Boolean = false
) {
    val touchMin = dimensionResource(R.dimen.size_touch_min)

    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.format_terpilih, jumlahTerpilih),
                style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        modifier = modifier,
        navigationIcon = {
            IconButton(
                onClick = onBatal,
                enabled = !sedangMemuat,
                modifier = Modifier.sizeIn(minWidth = touchMin, minHeight = touchMin)
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.cd_tutup_mode_pilih)
                )
            }
        },
        actions = {
            TextButton(
                onClick = onTogglePilihSemua,
                enabled = !sedangMemuat,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = WarnaMakanYuk.inversePrimary,
                    disabledContentColor = WarnaMakanYuk.heroOnSurfaceMuted
                )
            ) {
                Text(
                    text = stringResource(
                        if (semuaTerpilih) {
                            R.string.aksi_batal_semua
                        } else {
                            R.string.aksi_pilih_semua_ringkas
                        }
                    ),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        },
        expandedHeight = dimensionResource(R.dimen.height_app_bar),
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = WarnaMakanYuk.heroCardSurface,
            navigationIconContentColor = WarnaMakanYuk.heroOnSurface,
            titleContentColor = WarnaMakanYuk.heroOnSurface,
            actionIconContentColor = WarnaMakanYuk.inversePrimary
        )
    )
}

@Composable
fun BarBawahHapus(
    jumlahTerpilih: Int,
    sedangMenghapus: Boolean,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            dimensionResource(R.dimen.border_width),
            MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = paddingMedium, vertical = paddingSmall),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = onHapus,
                enabled = jumlahTerpilih > 0 && !sedangMenghapus,
                modifier = Modifier
                    .widthIn(max = dimensionResource(R.dimen.width_content_max))
                    .fillMaxWidth()
                    .heightIn(min = dimensionResource(R.dimen.height_button)),
                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                    disabledContainerColor = if (sedangMenghapus) {
                        MaterialTheme.colorScheme.error
                    } else {
                        WarnaMakanYuk.stateDisabledContainer
                    },
                    disabledContentColor = if (sedangMenghapus) {
                        MaterialTheme.colorScheme.onError
                    } else {
                        WarnaMakanYuk.stateDisabledContent
                    }
                )
            ) {
                if (sedangMenghapus) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(dimensionResource(R.dimen.size_progress_small)),
                        color = MaterialTheme.colorScheme.onError,
                        strokeWidth = dimensionResource(R.dimen.stroke_progress)
                    )
                } else {
                    IsiTombol(
                        teks = stringResource(R.string.aksi_hapus_terpilih, jumlahTerpilih),
                        ikon = Icons.Outlined.DeleteOutline
                    )
                }
            }
        }
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun KartuKaca(
    modifier: Modifier = Modifier,
    fluted: Boolean = false,
    penonjolan: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card))
    val containerColor = if (penonjolan) {
        WarnaMakanYuk.heroSurface
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest
    }
    val borderColor = if (penonjolan) {
        WarnaMakanYuk.heroBorder
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    val border = BorderStroke(dimensionResource(R.dimen.border_width), borderColor)
    val elevation = CardDefaults.cardElevation(
        defaultElevation = dimensionResource(R.dimen.elevation_card)
    )
    val colors = CardDefaults.cardColors(
        containerColor = containerColor,
        contentColor = if (penonjolan) {
            WarnaMakanYuk.heroOnSurface
        } else {
            MaterialTheme.colorScheme.onSurface
        }
    )

    val innerModifier = Modifier
        .fillMaxWidth()
        .padding(dimensionResource(R.dimen.padding_medium))

    if (onClick != null) {
        val interactionSource = remember { MutableInteractionSource() }
        Card(
            onClick = onClick,
            modifier = modifier.skalaTekan(enabled = true, interactionSource = interactionSource),
            shape = shape,
            colors = colors,
            elevation = elevation,
            border = border,
            interactionSource = interactionSource
        ) {
            Column(modifier = innerModifier, content = content)
        }
    } else {
        Card(
            modifier = modifier,
            shape = shape,
            colors = colors,
            elevation = elevation,
            border = border
        ) {
            Column(modifier = innerModifier, content = content)
        }
    }
}

@Composable
fun KartuMenu(
    judul: String,
    ikon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    KartuKaca(
        modifier = modifier
            .heightIn(min = dimensionResource(R.dimen.height_menu_card))
            .semantics { role = Role.Button },
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.size_icon_container))
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_icon_box))
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = ikon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(dimensionResource(R.dimen.size_icon_large))
            )
        }
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
        Text(
            text = judul,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun KartuRingkasan(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    KartuKaca(
        modifier = modifier,
        fluted = false,
        penonjolan = false,
        onClick = onClick,
        content = content
    )
}

@Composable
fun AvatarInisial(
    nama: String,
    modifier: Modifier = Modifier,
    ukuran: Dp? = null,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer
) {
    val ukuranKotak = ukuran ?: dimensionResource(R.dimen.size_avatar_list)
    val inisial = remember(nama) {
        val bagian = nama.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        when {
            bagian.size >= 2 -> "${bagian[0].first()}${bagian[1].first()}".uppercase()
            bagian.size == 1 && bagian[0].length >= 2 -> bagian[0].take(2).uppercase()
            bagian.size == 1 -> bagian[0].uppercase()
            else -> "?"
        }
    }

    Box(
        modifier = modifier
            .size(ukuranKotak)
            .background(
                color = containerColor,
                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_icon_box))
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = inisial,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
fun WadahDaftarGrup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card)),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            dimensionResource(R.dimen.border_width),
            MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

@Composable
fun BarisMenuGrup(
    judul: String,
    ikon: ImageVector,
    onClick: () -> Unit,
    containerIkon: Color,
    tintIkon: Color,
    tampilPemisah: Boolean,
    modifier: Modifier = Modifier
) {
    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingRow = dimensionResource(R.dimen.padding_row_vertical)
    val sizeAvatar = dimensionResource(R.dimen.size_avatar_list)

    Column(modifier = modifier.fillMaxWidth()) {
        Surface(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = dimensionResource(R.dimen.height_list_row_min))
                .semantics { role = Role.Button },
            color = WarnaMakanYuk.transparent
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = paddingMedium, vertical = paddingRow),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(paddingMedium)
            ) {
                Box(
                    modifier = Modifier
                        .size(sizeAvatar)
                        .background(
                            color = containerIkon,
                            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_icon_box))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = ikon,
                        contentDescription = null,
                        tint = tintIkon,
                        modifier = Modifier.size(dimensionResource(R.dimen.size_icon_small))
                    )
                }
                Text(
                    text = judul,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(dimensionResource(R.dimen.size_icon))
                )
            }
        }
        if (tampilPemisah) {
            HorizontalDivider(
                modifier = Modifier.padding(
                    start = paddingMedium + sizeAvatar + paddingMedium,
                    end = paddingMedium
                ),
                thickness = dimensionResource(R.dimen.border_width),
                color = WarnaMakanYuk.divider
            )
        }
    }
}

@Composable
fun bentukItemGrup(
    index: Int,
    total: Int
): Shape {
    val luar = dimensionResource(R.dimen.radius_card)
    val dalam = dimensionResource(R.dimen.padding_extra_small)
    return when {
        total <= 1 -> RoundedCornerShape(luar)
        index == 0 -> RoundedCornerShape(
            topStart = luar,
            topEnd = luar,
            bottomStart = dalam,
            bottomEnd = dalam
        )
        index == total - 1 -> RoundedCornerShape(
            topStart = dalam,
            topEnd = dalam,
            bottomStart = luar,
            bottomEnd = luar
        )
        else -> RoundedCornerShape(dalam)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarisDaftarKelola(
    nama: String,
    barisPendukung: String,
    onKlikBaris: () -> Unit,
    onUbah: () -> Unit,
    onHapus: () -> Unit,
    index: Int,
    total: Int,
    modifier: Modifier = Modifier,
    barisTambahan: String? = null,
    barisPendukungTabular: Boolean = false,
    onDetail: (() -> Unit)? = null,
    onAktifkan: (() -> Unit)? = null,
    onResetPassword: (() -> Unit)? = null,
    chipSamping: (@Composable () -> Unit)? = null,
    containerAvatar: Color = MaterialTheme.colorScheme.primaryContainer,
    contentAvatar: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    bolehHapus: Boolean = true,
    modePilihAktif: Boolean = false,
    terpilih: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    onTogglePilih: (() -> Unit)? = null,
    teksUbah: String? = null,
    teksHapus: String? = null
) {
    val shape = bentukItemGrup(index = index, total = total)
    val borderWidth = dimensionResource(R.dimen.border_width)
    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)
    val touchMin = dimensionResource(R.dimen.size_touch_min)
    val haptic = LocalHapticFeedback.current
    var sheetTerbuka by remember { mutableStateOf(false) }

    val warnaKartu = if (terpilih) {
        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest
    }
    val labelUbah = teksUbah ?: stringResource(R.string.aksi_ubah)
    val labelHapus = teksHapus ?: stringResource(R.string.aksi_hapus)

    val kontenBaris: @Composable () -> Unit = {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .combinedClickable(
                    onClick = {
                        if (modePilihAktif) {
                            if (bolehHapus) onTogglePilih?.invoke()
                        } else {
                            onKlikBaris()
                        }
                    },
                    onLongClick = if (onLongClick != null && !modePilihAktif) {
                        {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onLongClick()
                        }
                    } else {
                        null
                    }
                ),
            shape = shape,
            color = warnaKartu,
            border = BorderStroke(borderWidth, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = dimensionResource(R.dimen.height_list_row_min))
                    .padding(
                        start = if (modePilihAktif && bolehHapus) paddingSmall else paddingMedium,
                        end = paddingSmall,
                        top = dimensionResource(R.dimen.padding_row_vertical),
                        bottom = dimensionResource(R.dimen.padding_row_vertical)
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(
                    if (modePilihAktif && bolehHapus) paddingSmall else paddingMedium
                )
            ) {
                if (modePilihAktif && bolehHapus) {
                    Checkbox(
                        checked = terpilih,
                        onCheckedChange = { onTogglePilih?.invoke() }
                    )
                }
                AvatarInisial(
                    nama = nama,
                    containerColor = containerAvatar,
                    contentColor = contentAvatar
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.padding_extra_small)
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(paddingSmall)
                    ) {
                        Text(
                            text = nama,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (chipSamping != null) {
                            chipSamping()
                        }
                    }
                    Text(
                        text = barisPendukung,
                        style = if (barisPendukungTabular) {
                            MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum")
                        } else {
                            MaterialTheme.typography.bodyMedium
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!barisTambahan.isNullOrBlank()) {
                        Text(
                            text = barisTambahan,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (!modePilihAktif) {
                    IconButton(
                        onClick = { sheetTerbuka = true },
                        modifier = Modifier.sizeIn(minWidth = touchMin, minHeight = touchMin)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = stringResource(R.string.cd_aksi_lainnya),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (modePilihAktif) {
        Box(modifier = modifier.fillMaxWidth()) {
            kontenBaris()
        }
    } else {
        val swipeState = rememberSwipeToDismissBoxState(
            confirmValueChange = { value ->
                when (value) {
                    SwipeToDismissBoxValue.StartToEnd -> onUbah()
                    SwipeToDismissBoxValue.EndToStart -> if (bolehHapus) onHapus()
                    SwipeToDismissBoxValue.Settled -> Unit
                }
                false
            }
        )

        SwipeToDismissBox(
            state = swipeState,
            modifier = modifier.fillMaxWidth(),
            enableDismissFromStartToEnd = true,
            enableDismissFromEndToStart = bolehHapus,
            backgroundContent = {
                val arah = swipeState.dismissDirection
                val warnaBg = when (arah) {
                    SwipeToDismissBoxValue.StartToEnd -> MaterialTheme.colorScheme.secondaryContainer
                    SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.errorContainer
                    else -> WarnaMakanYuk.transparent
                }
                val perataan = when (arah) {
                    SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                    else -> Alignment.CenterEnd
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape)
                        .background(warnaBg)
                        .padding(horizontal = paddingMedium),
                    contentAlignment = perataan
                ) {
                    when (arah) {
                        SwipeToDismissBoxValue.StartToEnd -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(paddingSmall)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = labelUbah,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(dimensionResource(R.dimen.size_icon_small))
                                )
                                Text(
                                    text = labelUbah,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                        SwipeToDismissBoxValue.EndToStart -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(paddingSmall)
                            ) {
                                Text(
                                    text = labelHapus,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = labelHapus,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(dimensionResource(R.dimen.size_icon_small))
                                )
                            }
                        }
                        else -> Unit
                    }
                }
            }
        ) {
            kontenBaris()
        }
    }

    if (sheetTerbuka) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { sheetTerbuka = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = RoundedCornerShape(
                topStart = dimensionResource(R.dimen.radius_extra_large),
                topEnd = dimensionResource(R.dimen.radius_extra_large)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(
                        start = paddingMedium,
                        end = paddingMedium,
                        bottom = dimensionResource(R.dimen.padding_large)
                    ),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_extra_small))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = paddingSmall),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(paddingMedium)
                ) {
                    AvatarInisial(
                        nama = nama,
                        containerColor = containerAvatar,
                        contentColor = contentAvatar
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = nama,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = barisPendukung,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                HorizontalDivider(thickness = borderWidth, color = WarnaMakanYuk.divider)
                if (onDetail != null) {
                    BarisAksiSheet(
                        judul = stringResource(R.string.aksi_lihat_detail),
                        ikon = Icons.Outlined.Visibility,
                        onClick = {
                            sheetTerbuka = false
                            onDetail()
                        }
                    )
                }
                if (onAktifkan != null) {
                    BarisAksiSheet(
                        judul = stringResource(R.string.aksi_aktifkan),
                        ikon = Icons.Outlined.CheckCircle,
                        warna = MaterialTheme.colorScheme.secondary,
                        onClick = {
                            sheetTerbuka = false
                            onAktifkan()
                        }
                    )
                }
                BarisAksiSheet(
                    judul = labelUbah,
                    ikon = Icons.Outlined.Edit,
                    onClick = {
                        sheetTerbuka = false
                        onUbah()
                    }
                )
                if (onResetPassword != null) {
                    BarisAksiSheet(
                        judul = stringResource(R.string.aksi_reset_password),
                        ikon = Icons.Outlined.LockReset,
                        onClick = {
                            sheetTerbuka = false
                            onResetPassword()
                        }
                    )
                }
                if (bolehHapus) {
                    HorizontalDivider(thickness = borderWidth, color = WarnaMakanYuk.divider)
                    BarisAksiSheet(
                        judul = labelHapus,
                        ikon = Icons.Outlined.Delete,
                        warna = WarnaMakanYuk.errorText,
                        onClick = {
                            sheetTerbuka = false
                            onHapus()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun BarisAksiSheet(
    judul: String,
    ikon: ImageVector,
    onClick: () -> Unit,
    warna: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimensionResource(R.dimen.radius_medium)))
            .clickable(onClick = onClick)
            .heightIn(min = dimensionResource(R.dimen.size_touch_min))
            .padding(
                horizontal = dimensionResource(R.dimen.padding_small),
                vertical = dimensionResource(R.dimen.padding_row_vertical)
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        Icon(
            imageVector = ikon,
            contentDescription = null,
            tint = warna,
            modifier = Modifier.size(dimensionResource(R.dimen.size_icon_small))
        )
        Text(
            text = judul,
            style = MaterialTheme.typography.titleSmall,
            color = warna
        )
    }
}

@Composable
private fun rememberShimmerBrush(): Brush {
    if (LocalReducedMotion.current) {
        return SolidColor(WarnaMakanYuk.shimmerBase)
    }
    val transition = rememberInfiniteTransition(label = "shimmer")
    val posisi by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_offset"
    )
    return Brush.linearGradient(
        colors = listOf(
            WarnaMakanYuk.shimmerBase,
            WarnaMakanYuk.shimmerHighlight,
            WarnaMakanYuk.shimmerBase
        ),
        start = Offset(posisi - 300f, 0f),
        end = Offset(posisi, 200f)
    )
}

@Composable
fun KotakSkeleton(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(dimensionResource(R.dimen.radius_small))
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(brush = rememberShimmerBrush())
    )
}

@Composable
fun SkeletonDaftar(
    modifier: Modifier = Modifier,
    jumlahBaris: Int = 5
) {
    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = paddingMedium),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_extra_small))
    ) {
        repeat(jumlahBaris) { index ->
            val shape = bentukItemGrup(index = index, total = jumlahBaris)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = shape,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(
                    dimensionResource(R.dimen.border_width),
                    MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = paddingMedium,
                            vertical = dimensionResource(R.dimen.padding_row_vertical)
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(paddingMedium)
                ) {
                    KotakSkeleton(
                        modifier = Modifier.size(dimensionResource(R.dimen.size_avatar_list)),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_icon_box))
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(paddingSmall)
                    ) {
                        KotakSkeleton(
                            modifier = Modifier
                                .width(dimensionResource(R.dimen.width_skeleton_medium))
                                .height(dimensionResource(R.dimen.height_skeleton_title))
                        )
                        KotakSkeleton(
                            modifier = Modifier
                                .width(dimensionResource(R.dimen.width_skeleton_short))
                                .height(dimensionResource(R.dimen.height_skeleton_subtitle))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SkeletonBerandaAdmin(modifier: Modifier = Modifier) {
    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(paddingMedium)
    ) {
        KotakSkeleton(
            modifier = Modifier
                .width(dimensionResource(R.dimen.width_skeleton_medium))
                .height(dimensionResource(R.dimen.padding_large))
        )
        KotakSkeleton(
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.height_skeleton_hero)),
            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card))
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(paddingSmall)
        ) {
            KotakSkeleton(
                modifier = Modifier
                    .weight(1f)
                    .height(dimensionResource(R.dimen.height_button_compact)),
                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium))
            )
            KotakSkeleton(
                modifier = Modifier
                    .weight(1f)
                    .height(dimensionResource(R.dimen.height_button_compact)),
                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium))
            )
        }
        SkeletonDaftar(jumlahBaris = 4)
    }
}

@Composable
fun SkeletonBerandaPengguna(modifier: Modifier = Modifier) {
    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(paddingMedium)
    ) {
        KotakSkeleton(
            modifier = Modifier
                .width(dimensionResource(R.dimen.width_skeleton_medium))
                .height(dimensionResource(R.dimen.padding_large))
        )
        KotakSkeleton(
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.height_menu_card)),
            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card))
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(paddingSmall)
        ) {
            KotakSkeleton(
                modifier = Modifier
                    .weight(1f)
                    .height(dimensionResource(R.dimen.height_skeleton_tile)),
                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card))
            )
            KotakSkeleton(
                modifier = Modifier
                    .weight(1f)
                    .height(dimensionResource(R.dimen.height_skeleton_tile)),
                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card))
            )
        }
        KotakSkeleton(
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.height_field)),
            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card))
        )
    }
}

@Composable
fun SkeletonForm(modifier: Modifier = Modifier) {
    val paddingMedium = dimensionResource(R.dimen.padding_medium)

    KartuKaca(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(paddingMedium)
        ) {
            repeat(3) {
                KotakSkeleton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.height_skeleton_field)),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium))
                )
            }
        }
    }
}

@Composable
fun KolomPencarian(
    nilai: String,
    onNilaiBerubah: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = nilai,
        onValueChange = onNilaiBerubah,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = dimensionResource(R.dimen.height_search)),
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge,
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            focusedBorderColor = MaterialTheme.colorScheme.secondary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            cursorColor = MaterialTheme.colorScheme.secondary
        )
    )
}

@Composable
fun ChipFilter(
    teks: String,
    terpilih: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderWidth = dimensionResource(R.dimen.border_width)
    FilterChip(
        selected = terpilih,
        onClick = onClick,
        label = {
            Text(
                text = teks,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        modifier = modifier.heightIn(min = dimensionResource(R.dimen.height_chip)),
        leadingIcon = if (terpilih) {
            {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(dimensionResource(R.dimen.size_icon_chip))
                )
            }
        } else {
            null
        },
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondaryContainer
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = terpilih,
            borderColor = MaterialTheme.colorScheme.outlineVariant,
            selectedBorderColor = MaterialTheme.colorScheme.secondary,
            borderWidth = borderWidth,
            selectedBorderWidth = borderWidth
        )
    )
}

@Composable
fun ChipStatus(
    teks: String,
    varian: VarianStatusChip,
    modifier: Modifier = Modifier
) {
    val containerColor = when (varian) {
        VarianStatusChip.ASISTEN -> MaterialTheme.colorScheme.primaryContainer
        VarianStatusChip.INSTRUKTUR -> WarnaMakanYuk.heroCardSurface
        VarianStatusChip.SUKSES -> MaterialTheme.colorScheme.secondaryContainer
        VarianStatusChip.MENUNGGU -> WarnaMakanYuk.statusPendingContainer
        VarianStatusChip.GAGAL -> MaterialTheme.colorScheme.errorContainer
        VarianStatusChip.INFO -> MaterialTheme.colorScheme.primaryContainer
    }
    val contentColor = when (varian) {
        VarianStatusChip.ASISTEN -> MaterialTheme.colorScheme.onPrimaryContainer
        VarianStatusChip.INSTRUKTUR -> WarnaMakanYuk.heroOnSurface
        VarianStatusChip.SUKSES -> WarnaMakanYuk.statusSuccess
        VarianStatusChip.MENUNGGU -> WarnaMakanYuk.statusPending
        VarianStatusChip.GAGAL -> WarnaMakanYuk.statusError
        VarianStatusChip.INFO -> MaterialTheme.colorScheme.onPrimaryContainer
    }
    val icon = when (varian) {
        VarianStatusChip.ASISTEN -> Icons.Outlined.School
        VarianStatusChip.INSTRUKTUR -> Icons.Outlined.CoPresent
        VarianStatusChip.SUKSES -> Icons.Filled.CheckCircle
        VarianStatusChip.MENUNGGU -> Icons.Outlined.Schedule
        VarianStatusChip.GAGAL -> Icons.Outlined.ErrorOutline
        VarianStatusChip.INFO -> Icons.Outlined.CalendarMonth
    }
    val border = if (varian == VarianStatusChip.MENUNGGU) {
        BorderStroke(dimensionResource(R.dimen.border_width), MaterialTheme.colorScheme.outlineVariant)
    } else {
        null
    }

    Surface(
        modifier = modifier.heightIn(min = dimensionResource(R.dimen.height_chip_status)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_small)),
        color = containerColor,
        contentColor = contentColor,
        border = border
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.padding_small),
                vertical = dimensionResource(R.dimen.padding_extra_small)
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_extra_small))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(dimensionResource(R.dimen.size_icon_chip))
            )
            Text(
                text = teks,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TombolUtama(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    sedangMemuat: Boolean = false,
    compact: Boolean = false,
    ikon: ImageVector? = null
) {
    val minHeight = dimensionResource(
        if (compact) R.dimen.height_button_compact else R.dimen.height_button
    )
    val interactionSource = remember { MutableInteractionSource() }
    val kurangiAnimasi = LocalReducedMotion.current
    Button(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = minHeight)
            .skalaTekan(enabled = enabled && !sedangMemuat, interactionSource = interactionSource),
        enabled = enabled && !sedangMemuat,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium)),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary,
            disabledContainerColor = if (sedangMemuat) {
                MaterialTheme.colorScheme.secondary
            } else {
                WarnaMakanYuk.stateDisabledContainer
            },
            disabledContentColor = if (sedangMemuat) {
                MaterialTheme.colorScheme.onSecondary
            } else {
                WarnaMakanYuk.stateDisabledContent
            }
        )
    ) {
        AnimatedContent(
            targetState = sedangMemuat,
            transitionSpec = { transisiStatusKonten(kurangiAnimasi) },
            label = "tombol_utama_morph"
        ) { memuat ->
            if (memuat) {
                CircularProgressIndicator(
                    modifier = Modifier.size(dimensionResource(R.dimen.size_progress_small)),
                    color = MaterialTheme.colorScheme.onSecondary,
                    strokeWidth = dimensionResource(R.dimen.stroke_progress)
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    IsiTombol(teks = teks, ikon = ikon)
                }
            }
        }
    }
}

@Composable
fun TombolSekunder(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    compact: Boolean = false,
    ikon: ImageVector? = null
) {
    val minHeight = dimensionResource(
        if (compact) R.dimen.height_button_compact else R.dimen.height_button
    )
    val border = if (enabled) {
        BorderStroke(dimensionResource(R.dimen.border_width), MaterialTheme.colorScheme.outline)
    } else {
        null
    }
    val interactionSource = remember { MutableInteractionSource() }
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = minHeight)
            .skalaTekan(enabled = enabled, interactionSource = interactionSource),
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium)),
        border = border,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            contentColor = MaterialTheme.colorScheme.onSurface,
            disabledContainerColor = WarnaMakanYuk.stateDisabledContainer,
            disabledContentColor = WarnaMakanYuk.stateDisabledContent
        )
    ) {
        IsiTombol(teks = teks, ikon = ikon)
    }
}

@Composable
fun TombolDestruktif(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    compact: Boolean = true,
    ikon: ImageVector? = null
) {
    val minHeight = dimensionResource(
        if (compact) R.dimen.height_button_compact else R.dimen.height_button
    )
    val border = if (enabled) {
        BorderStroke(dimensionResource(R.dimen.border_width), MaterialTheme.colorScheme.error)
    } else {
        null
    }
    val interactionSource = remember { MutableInteractionSource() }
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = minHeight)
            .skalaTekan(enabled = enabled, interactionSource = interactionSource),
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium)),
        border = border,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = WarnaMakanYuk.transparent,
            contentColor = WarnaMakanYuk.errorText,
            disabledContainerColor = WarnaMakanYuk.stateDisabledContainer,
            disabledContentColor = WarnaMakanYuk.stateDisabledContent
        )
    ) {
        IsiTombol(teks = teks, ikon = ikon)
    }
}

@Composable
fun TombolTeks(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    ikon: ImageVector? = null
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = dimensionResource(R.dimen.height_button_compact)),
        enabled = enabled,
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium)),
        colors = ButtonDefaults.textButtonColors(
            containerColor = WarnaMakanYuk.transparent,
            contentColor = WarnaMakanYuk.secondaryText,
            disabledContainerColor = WarnaMakanYuk.transparent,
            disabledContentColor = WarnaMakanYuk.stateDisabledContent
        )
    ) {
        IsiTombol(teks = teks, ikon = ikon)
    }
}

@Composable
private fun IsiTombol(
    teks: String,
    ikon: ImageVector?
) {
    if (ikon != null) {
        Icon(
            imageVector = ikon,
            contentDescription = null,
            modifier = Modifier.size(dimensionResource(R.dimen.size_icon_small))
        )
        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_small)))
    }
    Text(
        text = teks,
        style = MaterialTheme.typography.labelLarge,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center
    )
}

@Composable
fun TombolTambah(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    ExtendedFloatingActionButton(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = dimensionResource(R.dimen.size_fab))
            .skalaTekan(enabled = true, interactionSource = interactionSource),
        interactionSource = interactionSource,
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card)),
        containerColor = MaterialTheme.colorScheme.secondary,
        contentColor = MaterialTheme.colorScheme.onSecondary,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = dimensionResource(R.dimen.elevation_fab)
        ),
        icon = {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null
            )
        },
        text = {
            Text(
                text = stringResource(R.string.aksi_tambah),
                style = MaterialTheme.typography.labelLarge
            )
        }
    )
}

@Composable
fun TombolSpeedDial(
    onTambahManual: () -> Unit,
    onImporCsv: () -> Unit,
    onEksporCsv: () -> Unit,
    modifier: Modifier = Modifier,
    terbuka: Boolean? = null,
    onUbahTerbuka: ((Boolean) -> Unit)? = null
) {
    var terbukaInternal by rememberSaveable { mutableStateOf(false) }
    val sedangTerbuka = terbuka ?: terbukaInternal
    val ubahTerbuka: (Boolean) -> Unit = { nilai ->
        if (onUbahTerbuka != null) onUbahTerbuka(nilai) else terbukaInternal = nilai
    }
    BackHandler(enabled = sedangTerbuka) {
        ubahTerbuka(false)
    }
    val kurangiAnimasi = LocalReducedMotion.current
    val rotasi by animateFloatAsState(
        targetValue = if (sedangTerbuka) 45f else 0f,
        animationSpec = if (kurangiAnimasi) {
            tween(DURASI_KELUAR_MS)
        } else {
            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
        },
        label = "speed_dial_rotate"
    )
    val radiusFab by animateDpAsState(
        targetValue = dimensionResource(if (sedangTerbuka) R.dimen.radius_pill else R.dimen.radius_card),
        animationSpec = if (kurangiAnimasi) {
            tween(DURASI_KELUAR_MS)
        } else {
            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
        },
        label = "speed_dial_radius"
    )
    val paddingSmall = dimensionResource(R.dimen.padding_small)
    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val masukSpec = if (kurangiAnimasi) {
        fadeIn(tween(DURASI_KELUAR_MS))
    } else {
        fadeIn(tween(DURASI_MASUK_MS)) + scaleIn(initialScale = 0.92f) + slideInVertically { it / 2 }
    }
    val keluarSpec = if (kurangiAnimasi) {
        fadeOut(tween(DURASI_KELUAR_MS))
    } else {
        fadeOut(tween(DURASI_KELUAR_MS)) + scaleOut(targetScale = 0.92f) + slideOutVertically { it / 3 }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(paddingSmall)
    ) {
        AnimatedVisibility(visible = sedangTerbuka, enter = masukSpec, exit = keluarSpec) {
            ItemSpeedDial(
                teks = stringResource(R.string.aksi_template_csv),
                ikon = Icons.Outlined.Download,
                onClick = {
                    ubahTerbuka(false)
                    onEksporCsv()
                },
                paddingMedium = paddingMedium,
                paddingSmall = paddingSmall
            )
        }
        AnimatedVisibility(visible = sedangTerbuka, enter = masukSpec, exit = keluarSpec) {
            ItemSpeedDial(
                teks = stringResource(R.string.judul_impor_csv),
                ikon = Icons.Outlined.UploadFile,
                onClick = {
                    ubahTerbuka(false)
                    onImporCsv()
                },
                paddingMedium = paddingMedium,
                paddingSmall = paddingSmall
            )
        }
        AnimatedVisibility(visible = sedangTerbuka, enter = masukSpec, exit = keluarSpec) {
            ItemSpeedDial(
                teks = stringResource(R.string.aksi_tambah_manual),
                ikon = Icons.Filled.Add,
                onClick = {
                    ubahTerbuka(false)
                    onTambahManual()
                },
                paddingMedium = paddingMedium,
                paddingSmall = paddingSmall
            )
        }
        val interactionSource = remember { MutableInteractionSource() }
        FloatingActionButton(
            onClick = { ubahTerbuka(!sedangTerbuka) },
            modifier = Modifier
                .size(dimensionResource(R.dimen.size_fab))
                .skalaTekan(enabled = true, interactionSource = interactionSource),
            interactionSource = interactionSource,
            shape = RoundedCornerShape(radiusFab),
            containerColor = if (sedangTerbuka) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.secondary
            },
            contentColor = if (sedangTerbuka) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSecondary
            },
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = dimensionResource(R.dimen.elevation_fab)
            )
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = stringResource(
                    if (sedangTerbuka) R.string.cd_tutup_menu_tambah else R.string.cd_menu_tambah
                ),
                modifier = Modifier.rotate(rotasi)
            )
        }
    }
}

@Composable
private fun ItemSpeedDial(
    teks: String,
    ikon: ImageVector,
    onClick: () -> Unit,
    paddingMedium: Dp,
    paddingSmall: Dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        modifier = Modifier
            .heightIn(min = dimensionResource(R.dimen.height_button_compact))
            .skalaTekan(enabled = true, interactionSource = interactionSource),
        interactionSource = interactionSource,
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = dimensionResource(R.dimen.elevation_fab)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = paddingMedium, vertical = paddingSmall),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(paddingSmall)
        ) {
            Icon(
                imageVector = ikon,
                contentDescription = null,
                modifier = Modifier.size(dimensionResource(R.dimen.size_icon_small))
            )
            Text(
                text = teks,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
fun BarisPengaturanAnimasi(
    aktif: Boolean,
    onUbah: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(
                value = aktif,
                role = Role.Switch,
                onValueChange = onUbah
            )
            .heightIn(min = dimensionResource(R.dimen.height_list_row_min))
            .padding(
                horizontal = dimensionResource(R.dimen.padding_medium),
                vertical = dimensionResource(R.dimen.padding_row_vertical)
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.size_avatar_list))
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_icon_box))
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Tune,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(dimensionResource(R.dimen.size_icon_small))
            )
        }
        Text(
            text = stringResource(R.string.pengaturan_kurangi_animasi),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = aktif,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onSecondary,
                checkedTrackColor = MaterialTheme.colorScheme.secondary,
                uncheckedThumbColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                uncheckedBorderColor = MaterialTheme.colorScheme.outline
            )
        )
    }
}

@Composable
fun StepperLangkah(
    daftarLangkah: List<String>,
    langkahAktif: Int,
    modifier: Modifier = Modifier
) {
    val kurangiAnimasi = LocalReducedMotion.current
    val jumlah = daftarLangkah.size.coerceAtLeast(1)
    val fraksi by animateFloatAsState(
        targetValue = if (jumlah <= 1) 1f else (langkahAktif.coerceIn(0, jumlah - 1)).toFloat() / (jumlah - 1).toFloat(),
        animationSpec = if (kurangiAnimasi) {
            tween(DURASI_KELUAR_MS)
        } else {
            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
        },
        label = "stepper_progress"
    )
    val ukuranLingkaran = dimensionResource(R.dimen.size_stepper_circle)
    val tinggiGaris = dimensionResource(R.dimen.height_stepper_line)

    KartuKaca(modifier = modifier) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(
                        start = ukuranLingkaran,
                        end = ukuranLingkaran,
                        top = (ukuranLingkaran - tinggiGaris) / 2
                    )
                    .fillMaxWidth()
                    .height(tinggiGaris)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraksi)
                        .height(tinggiGaris)
                        .background(MaterialTheme.colorScheme.secondary)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                daftarLangkah.forEachIndexed { index, label ->
                    val selesai = index < langkahAktif
                    val saatIni = index == langkahAktif
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_extra_small))
                    ) {
                        Box(
                            modifier = Modifier
                                .size(ukuranLingkaran)
                                .background(
                                    color = when {
                                        selesai -> MaterialTheme.colorScheme.secondary
                                        saatIni -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill))
                                )
                                .border(
                                    width = dimensionResource(R.dimen.border_width),
                                    color = when {
                                        selesai -> MaterialTheme.colorScheme.secondary
                                        saatIni -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.outlineVariant
                                    },
                                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selesai) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondary,
                                    modifier = Modifier.size(dimensionResource(R.dimen.size_icon_chip))
                                )
                            } else {
                                Text(
                                    text = (index + 1).toString(),
                                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                    color = if (saatIni) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                        Text(
                            text = label,
                            style = if (saatIni) {
                                MaterialTheme.typography.labelMedium
                            } else {
                                MaterialTheme.typography.bodySmall
                            },
                            color = if (saatIni || selesai) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TeksErrorKolom(
    pesan: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_extra_small))
    ) {
        Icon(
            imageVector = Icons.Outlined.ErrorOutline,
            contentDescription = null,
            tint = WarnaMakanYuk.errorText,
            modifier = Modifier.size(dimensionResource(R.dimen.size_icon_chip))
        )
        Text(
            text = pesan,
            style = MaterialTheme.typography.bodySmall,
            color = WarnaMakanYuk.errorText
        )
    }
}

@Composable
fun KolomTeks(
    nilai: String,
    onNilaiBerubah: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
    pesanError: String? = null
) {
    val adaError = !pesanError.isNullOrBlank()
    val kurangiAnimasi = LocalReducedMotion.current
    OutlinedTextField(
        value = nilai,
        onValueChange = onNilaiBerubah,
        modifier = modifier
            .fillMaxWidth()
            .then(if (kurangiAnimasi) Modifier else Modifier.animateContentSize())
            .heightIn(min = dimensionResource(R.dimen.height_field)),
        enabled = enabled,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall
            )
        },
        isError = adaError,
        supportingText = if (adaError) {
            { TeksErrorKolom(pesan = pesanError.orEmpty()) }
        } else {
            null
        },
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        textStyle = MaterialTheme.typography.bodyLarge,
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium)),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            disabledContainerColor = WarnaMakanYuk.stateDisabledContainer,
            errorContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            focusedBorderColor = MaterialTheme.colorScheme.secondary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            disabledBorderColor = WarnaMakanYuk.transparent,
            errorBorderColor = WarnaMakanYuk.errorText,
            focusedLabelColor = MaterialTheme.colorScheme.secondary,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            disabledLabelColor = WarnaMakanYuk.stateDisabledContent,
            errorLabelColor = WarnaMakanYuk.errorText,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            disabledTextColor = WarnaMakanYuk.stateDisabledContent,
            errorTextColor = MaterialTheme.colorScheme.onSurface,
            cursorColor = MaterialTheme.colorScheme.secondary,
            errorCursorColor = WarnaMakanYuk.errorText,
            errorSupportingTextColor = WarnaMakanYuk.errorText
        )
    )
}

@Composable
fun KolomPassword(
    nilai: String,
    onNilaiBerubah: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    pesanError: String? = null
) {
    var terlihat by rememberSaveable { mutableStateOf(false) }
    val touchMin = dimensionResource(R.dimen.size_touch_min)
    val adaError = !pesanError.isNullOrBlank()
    val kurangiAnimasi = LocalReducedMotion.current

    OutlinedTextField(
        value = nilai,
        onValueChange = onNilaiBerubah,
        modifier = modifier
            .fillMaxWidth()
            .then(if (kurangiAnimasi) Modifier else Modifier.animateContentSize())
            .heightIn(min = dimensionResource(R.dimen.height_field)),
        enabled = enabled,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall
            )
        },
        isError = adaError,
        supportingText = if (adaError) {
            { TeksErrorKolom(pesan = pesanError.orEmpty()) }
        } else {
            null
        },
        singleLine = true,
        visualTransformation = if (terlihat) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            IconButton(
                onClick = { terlihat = !terlihat },
                modifier = Modifier.sizeIn(minWidth = touchMin, minHeight = touchMin)
            ) {
                AnimatedContent(
                    targetState = terlihat,
                    transitionSpec = {
                        fadeIn(tween(DURASI_KELUAR_MS)) togetherWith fadeOut(tween(DURASI_KELUAR_MS))
                    },
                    label = "toggle_password_ikon"
                ) { tampil ->
                    Icon(
                        imageVector = if (tampil) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = stringResource(
                            if (tampil) R.string.cd_sembunyikan_password else R.string.cd_tampilkan_password
                        ),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        textStyle = MaterialTheme.typography.bodyLarge,
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium)),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            disabledContainerColor = WarnaMakanYuk.stateDisabledContainer,
            errorContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            focusedBorderColor = MaterialTheme.colorScheme.secondary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            disabledBorderColor = WarnaMakanYuk.transparent,
            errorBorderColor = WarnaMakanYuk.errorText,
            focusedLabelColor = MaterialTheme.colorScheme.secondary,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            disabledLabelColor = WarnaMakanYuk.stateDisabledContent,
            errorLabelColor = WarnaMakanYuk.errorText,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            disabledTextColor = WarnaMakanYuk.stateDisabledContent,
            errorTextColor = MaterialTheme.colorScheme.onSurface,
            cursorColor = MaterialTheme.colorScheme.secondary,
            errorCursorColor = WarnaMakanYuk.errorText,
            errorSupportingTextColor = WarnaMakanYuk.errorText
        )
    )
}

@Composable
fun KolomBacaSaja(
    nilai: String,
    label: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = nilai,
        onValueChange = {},
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = dimensionResource(R.dimen.height_field)),
        readOnly = true,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall
            )
        },
        singleLine = true,
        trailingIcon = {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        textStyle = MaterialTheme.typography.bodyLarge,
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium)),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = WarnaMakanYuk.stateReadonlyContainer,
            unfocusedContainerColor = WarnaMakanYuk.stateReadonlyContainer,
            focusedBorderColor = WarnaMakanYuk.transparent,
            unfocusedBorderColor = WarnaMakanYuk.transparent,
            focusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            focusedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownPilihan(
    label: String,
    pilihan: List<String>,
    terpilih: String,
    onPilih: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    pesanError: String? = null
) {
    var terbuka by remember { mutableStateOf(false) }
    val adaError = !pesanError.isNullOrBlank()

    ExposedDropdownMenuBox(
        expanded = terbuka && enabled,
        onExpandedChange = { if (enabled) terbuka = !terbuka },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = terpilih,
            onValueChange = {},
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
                .heightIn(min = dimensionResource(R.dimen.height_field)),
            enabled = enabled,
            readOnly = true,
            label = {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall
                )
            },
            isError = adaError,
            supportingText = if (adaError) {
                { TeksErrorKolom(pesan = pesanError.orEmpty()) }
            } else {
                null
            },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                    tint = if (enabled) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        WarnaMakanYuk.stateDisabledContent
                    }
                )
            },
            textStyle = MaterialTheme.typography.bodyLarge,
            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium)),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                disabledContainerColor = WarnaMakanYuk.stateDisabledContainer,
                errorContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                disabledBorderColor = WarnaMakanYuk.transparent,
                errorBorderColor = WarnaMakanYuk.errorText,
                focusedLabelColor = MaterialTheme.colorScheme.secondary,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledLabelColor = WarnaMakanYuk.stateDisabledContent,
                errorLabelColor = WarnaMakanYuk.errorText,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                disabledTextColor = WarnaMakanYuk.stateDisabledContent,
                errorTextColor = MaterialTheme.colorScheme.onSurface,
                errorSupportingTextColor = WarnaMakanYuk.errorText
            )
        )

        ExposedDropdownMenu(
            expanded = terbuka && enabled,
            onDismissRequest = { terbuka = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium)),
            border = BorderStroke(
                dimensionResource(R.dimen.border_width),
                MaterialTheme.colorScheme.outlineVariant
            ),
            shadowElevation = dimensionResource(R.dimen.elevation_dialog)
        ) {
            pilihan.forEach { item ->
                val aktif = item == terpilih
                DropdownMenuItem(
                    text = {
                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (aktif) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    },
                    onClick = {
                        onPilih(item)
                        terbuka = false
                    },
                    modifier = Modifier
                        .heightIn(min = dimensionResource(R.dimen.size_touch_min))
                        .background(
                            if (aktif) MaterialTheme.colorScheme.secondaryContainer
                            else WarnaMakanYuk.transparent
                        ),
                    trailingIcon = if (aktif) {
                        {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    } else {
                        null
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> DropdownCari(
    label: String,
    pilihan: List<T>,
    kueri: String,
    teksTerpilih: String,
    onKueriBerubah: (String) -> Unit,
    onPilih: (T) -> Unit,
    labelItem: (T) -> String,
    cocokKueri: (T, String) -> Boolean,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    enabled: Boolean = true,
    pesanError: String? = null
) {
    var terbuka by remember { mutableStateOf(false) }
    val adaError = !pesanError.isNullOrBlank()
    val touchMin = dimensionResource(R.dimen.size_touch_min)
    val kueriBersih = kueri.trim()
    val hasilFilter = if (
        kueriBersih.isEmpty() ||
        (teksTerpilih.isNotBlank() && kueri == teksTerpilih)
    ) {
        pilihan
    } else {
        pilihan.filter { cocokKueri(it, kueriBersih) }
    }

    ExposedDropdownMenuBox(
        expanded = terbuka && enabled,
        onExpandedChange = { if (enabled) terbuka = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = kueri,
            onValueChange = {
                onKueriBerubah(it)
                if (enabled) terbuka = true
            },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable)
                .fillMaxWidth()
                .heightIn(min = dimensionResource(R.dimen.height_field)),
            enabled = enabled,
            readOnly = false,
            singleLine = true,
            label = {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall
                )
            },
            placeholder = placeholder?.let { teksPlaceholder ->
                {
                    Text(
                        text = teksPlaceholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            isError = adaError,
            supportingText = if (adaError) {
                { TeksErrorKolom(pesan = pesanError.orEmpty()) }
            } else {
                null
            },
            trailingIcon = {
                if (enabled && kueri.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            onKueriBerubah("")
                            terbuka = true
                        },
                        modifier = Modifier.sizeIn(minWidth = touchMin, minHeight = touchMin)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.cd_bersihkan_pencarian),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Filled.ArrowDropDown,
                        contentDescription = null,
                        tint = if (enabled) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            WarnaMakanYuk.stateDisabledContent
                        }
                    )
                }
            },
            textStyle = MaterialTheme.typography.bodyLarge,
            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium)),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                disabledContainerColor = WarnaMakanYuk.stateDisabledContainer,
                errorContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                disabledBorderColor = WarnaMakanYuk.transparent,
                errorBorderColor = WarnaMakanYuk.errorText,
                focusedLabelColor = MaterialTheme.colorScheme.secondary,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledLabelColor = WarnaMakanYuk.stateDisabledContent,
                errorLabelColor = WarnaMakanYuk.errorText,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                disabledTextColor = WarnaMakanYuk.stateDisabledContent,
                errorTextColor = MaterialTheme.colorScheme.onSurface,
                cursorColor = MaterialTheme.colorScheme.secondary,
                errorCursorColor = WarnaMakanYuk.errorText,
                errorSupportingTextColor = WarnaMakanYuk.errorText
            )
        )

        ExposedDropdownMenu(
            expanded = terbuka && enabled,
            onDismissRequest = { terbuka = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium)),
            border = BorderStroke(
                dimensionResource(R.dimen.border_width),
                MaterialTheme.colorScheme.outlineVariant
            ),
            shadowElevation = dimensionResource(R.dimen.elevation_dialog)
        ) {
            if (hasilFilter.isEmpty()) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(R.string.pesan_pilihan_tidak_ditemukan),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    onClick = {},
                    enabled = false,
                    modifier = Modifier.heightIn(min = dimensionResource(R.dimen.size_touch_min))
                )
            } else {
                hasilFilter.forEach { item ->
                    val teksItem = labelItem(item)
                    val aktif = teksTerpilih.isNotBlank() && teksItem == teksTerpilih
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = teksItem,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (aktif) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        },
                        onClick = {
                            onPilih(item)
                            terbuka = false
                        },
                        modifier = Modifier
                            .heightIn(min = dimensionResource(R.dimen.size_touch_min))
                            .background(
                                if (aktif) MaterialTheme.colorScheme.secondaryContainer
                                else WarnaMakanYuk.transparent
                            ),
                        trailingIcon = if (aktif) {
                            {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        } else {
                            null
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> DropdownCariMulti(
    label: String,
    pilihan: List<T>,
    daftarTerpilih: List<T>,
    kueri: String,
    onKueriBerubah: (String) -> Unit,
    onTogglePilih: (T) -> Unit,
    onHapusPilihan: (T) -> Unit,
    kunciItem: (T) -> String,
    labelDropdown: (T) -> String,
    labelChip: (T) -> String,
    cocokKueri: (T, String) -> Boolean,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    enabled: Boolean = true,
    pesanError: String? = null
) {
    var terbuka by remember { mutableStateOf(false) }
    val adaError = !pesanError.isNullOrBlank()
    val touchMin = dimensionResource(R.dimen.size_touch_min)
    val paddingSmall = dimensionResource(R.dimen.padding_small)
    val paddingExtraSmall = dimensionResource(R.dimen.padding_extra_small)
    val borderWidth = dimensionResource(R.dimen.border_width)
    val kueriBersih = kueri.trim()
    val hasilFilter = if (kueriBersih.isEmpty()) {
        pilihan
    } else {
        pilihan.filter { cocokKueri(it, kueriBersih) }
    }
    val kunciTerpilih = daftarTerpilih.map(kunciItem).toSet()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(paddingSmall)
    ) {
        ExposedDropdownMenuBox(
            expanded = terbuka && enabled,
            onExpandedChange = { if (enabled) terbuka = it },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = kueri,
                onValueChange = {
                    onKueriBerubah(it)
                    if (enabled) terbuka = true
                },
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable)
                    .fillMaxWidth()
                    .heightIn(min = dimensionResource(R.dimen.height_field)),
                enabled = enabled,
                readOnly = false,
                singleLine = true,
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                placeholder = placeholder?.let { teksPlaceholder ->
                    {
                        Text(
                            text = teksPlaceholder,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                isError = adaError,
                supportingText = if (adaError) {
                    { TeksErrorKolom(pesan = pesanError.orEmpty()) }
                } else {
                    null
                },
                trailingIcon = {
                    if (enabled && kueri.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                onKueriBerubah("")
                                terbuka = true
                            },
                            modifier = Modifier.sizeIn(minWidth = touchMin, minHeight = touchMin)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.cd_bersihkan_pencarian),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Filled.ArrowDropDown,
                            contentDescription = null,
                            tint = if (enabled) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                WarnaMakanYuk.stateDisabledContent
                            }
                        )
                    }
                },
                textStyle = MaterialTheme.typography.bodyLarge,
                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium)),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    disabledContainerColor = WarnaMakanYuk.stateDisabledContainer,
                    errorContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    disabledBorderColor = WarnaMakanYuk.transparent,
                    errorBorderColor = WarnaMakanYuk.errorText,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledLabelColor = WarnaMakanYuk.stateDisabledContent,
                    errorLabelColor = WarnaMakanYuk.errorText,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledTextColor = WarnaMakanYuk.stateDisabledContent,
                    errorTextColor = MaterialTheme.colorScheme.onSurface,
                    cursorColor = MaterialTheme.colorScheme.secondary,
                    errorCursorColor = WarnaMakanYuk.errorText,
                    errorSupportingTextColor = WarnaMakanYuk.errorText
                )
            )

            ExposedDropdownMenu(
                expanded = terbuka && enabled,
                onDismissRequest = { terbuka = false },
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium)),
                border = BorderStroke(borderWidth, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = dimensionResource(R.dimen.elevation_dialog)
            ) {
                if (hasilFilter.isEmpty()) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.pesan_pilihan_tidak_ditemukan),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        onClick = {},
                        enabled = false,
                        modifier = Modifier.heightIn(min = dimensionResource(R.dimen.size_touch_min))
                    )
                } else {
                    hasilFilter.forEach { item ->
                        val aktif = kunciItem(item) in kunciTerpilih
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = labelDropdown(item),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (aktif) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            },
                            onClick = { onTogglePilih(item) },
                            modifier = Modifier
                                .heightIn(min = dimensionResource(R.dimen.size_touch_min))
                                .background(
                                    if (aktif) MaterialTheme.colorScheme.secondaryContainer
                                    else WarnaMakanYuk.transparent
                                ),
                            trailingIcon = if (aktif) {
                                {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            } else {
                                null
                            }
                        )
                    }
                }
            }
        }

        if (daftarTerpilih.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(paddingSmall),
                verticalArrangement = Arrangement.spacedBy(paddingSmall)
            ) {
                daftarTerpilih.forEach { item ->
                    Surface(
                        onClick = { if (enabled) onHapusPilihan(item) },
                        enabled = enabled,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium)),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        border = BorderStroke(borderWidth, MaterialTheme.colorScheme.secondary)
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = paddingSmall,
                                vertical = paddingExtraSmall
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(paddingExtraSmall)
                        ) {
                            Text(
                                text = labelChip(item),
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.cd_hapus_pilihan),
                                modifier = Modifier.size(dimensionResource(R.dimen.size_icon_chip))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PilihanHari(
    hariTerpilih: Set<String>,
    onToggleHari: (String) -> Unit,
    modifier: Modifier = Modifier,
    pesanError: String? = null
) {
    val daftarHari = listOf(
        stringResource(R.string.hari_senin),
        stringResource(R.string.hari_selasa),
        stringResource(R.string.hari_rabu),
        stringResource(R.string.hari_kamis),
        stringResource(R.string.hari_jumat),
        stringResource(R.string.hari_sabtu)
    )
    val jarak = dimensionResource(R.dimen.padding_small)
    val adaError = !pesanError.isNullOrBlank()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(jarak)
    ) {
        Text(
            text = stringResource(R.string.label_hari),
            style = MaterialTheme.typography.bodySmall,
            color = if (adaError) {
                WarnaMakanYuk.errorText
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
        daftarHari.chunked(3).forEach { baris ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(jarak)
            ) {
                baris.forEach { hari ->
                    ChipFilter(
                        teks = hari,
                        terpilih = hari in hariTerpilih,
                        onClick = { onToggleHari(hari) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        if (adaError) {
            TeksErrorKolom(pesan = pesanError.orEmpty())
        }
    }
}

@Composable
fun NavigasiBawahAdmin(
    tabAktif: Int,
    onPilihTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val itemColors = NavigationBarItemDefaults.colors(
        indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
        selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
        selectedTextColor = MaterialTheme.colorScheme.onSurface,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
    val beranda = stringResource(R.string.judul_beranda)
    val harian = stringResource(R.string.tab_harian)
    val data = stringResource(R.string.tab_data)
    val akun = stringResource(R.string.tab_akun)

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(
            thickness = dimensionResource(R.dimen.border_width),
            color = MaterialTheme.colorScheme.outlineVariant
        )
        NavigationBar(
            modifier = Modifier.heightIn(min = dimensionResource(R.dimen.height_bottom_nav)),
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            NavigationBarItem(
                selected = tabAktif == 0,
                onClick = { onPilihTab(0) },
                icon = {
                    Icon(
                        imageVector = if (tabAktif == 0) Icons.Filled.Home else Icons.Outlined.Home,
                        contentDescription = null
                    )
                },
                label = { Text(text = beranda, style = MaterialTheme.typography.labelMedium) },
                alwaysShowLabel = true,
                colors = itemColors
            )
            NavigationBarItem(
                selected = tabAktif == 1,
                onClick = { onPilihTab(1) },
                icon = {
                    Icon(
                        imageVector = if (tabAktif == 1) Icons.Filled.QrCode2 else Icons.Outlined.QrCode2,
                        contentDescription = null
                    )
                },
                label = { Text(text = harian, style = MaterialTheme.typography.labelMedium) },
                alwaysShowLabel = true,
                colors = itemColors
            )
            NavigationBarItem(
                selected = tabAktif == 2,
                onClick = { onPilihTab(2) },
                icon = {
                    Icon(
                        imageVector = if (tabAktif == 2) Icons.Filled.Dataset else Icons.Outlined.Dataset,
                        contentDescription = null
                    )
                },
                label = { Text(text = data, style = MaterialTheme.typography.labelMedium) },
                alwaysShowLabel = true,
                colors = itemColors
            )
            NavigationBarItem(
                selected = tabAktif == 3,
                onClick = { onPilihTab(3) },
                icon = {
                    Icon(
                        imageVector = if (tabAktif == 3) Icons.Filled.Person else Icons.Outlined.Person,
                        contentDescription = null
                    )
                },
                label = { Text(text = akun, style = MaterialTheme.typography.labelMedium) },
                alwaysShowLabel = true,
                colors = itemColors
            )
        }
    }
}

@Composable
fun NavigasiBawah(
    tabAktif: Int,
    onPilihTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val itemColors = NavigationBarItemDefaults.colors(
        indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
        selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
        selectedTextColor = MaterialTheme.colorScheme.onSurface,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
    val beranda = stringResource(R.string.judul_beranda)
    val scan = stringResource(R.string.tab_scan)
    val akun = stringResource(R.string.tab_akun)

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(
            thickness = dimensionResource(R.dimen.border_width),
            color = MaterialTheme.colorScheme.outlineVariant
        )
        NavigationBar(
            modifier = Modifier.heightIn(min = dimensionResource(R.dimen.height_bottom_nav)),
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            NavigationBarItem(
                selected = tabAktif == 0,
                onClick = { onPilihTab(0) },
                icon = {
                    Icon(
                        imageVector = if (tabAktif == 0) Icons.Filled.Home else Icons.Outlined.Home,
                        contentDescription = null
                    )
                },
                label = {
                    Text(
                        text = beranda,
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                alwaysShowLabel = true,
                colors = itemColors
            )
            NavigationBarItem(
                selected = tabAktif == 1,
                onClick = { onPilihTab(1) },
                icon = {
                    Icon(
                        imageVector = if (tabAktif == 1) {
                            Icons.Filled.QrCodeScanner
                        } else {
                            Icons.Outlined.QrCodeScanner
                        },
                        contentDescription = null
                    )
                },
                label = {
                    Text(
                        text = scan,
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                alwaysShowLabel = true,
                colors = itemColors
            )
            NavigationBarItem(
                selected = tabAktif == 2,
                onClick = { onPilihTab(2) },
                icon = {
                    Icon(
                        imageVector = if (tabAktif == 2) Icons.Filled.Person else Icons.Outlined.Person,
                        contentDescription = null
                    )
                },
                label = {
                    Text(
                        text = akun,
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                alwaysShowLabel = true,
                colors = itemColors
            )
        }
    }
}

@Composable
fun StatusKosong(
    ikon: ImageVector,
    judul: String,
    keterangan: String = "",
    modifier: Modifier = Modifier,
    teksTombol: String? = null,
    onTombolClick: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.padding_large)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        Box(
            modifier = Modifier
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card))
                )
                .padding(dimensionResource(R.dimen.padding_medium)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = ikon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(dimensionResource(R.dimen.size_icon_empty))
            )
        }
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
        Text(
            text = judul,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        if (keterangan.isNotBlank()) {
            Text(
                text = keterangan,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        if (teksTombol != null && onTombolClick != null) {
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
            TombolUtama(
                teks = teksTombol,
                onClick = onTombolClick
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KerangkaForm(
    judul: String,
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    onSimpan: () -> Unit = {},
    simpanAktif: Boolean = true,
    sedangMemuat: Boolean = false,
    snackbarHostState: SnackbarHostState? = null,
    isian: @Composable ColumnScope.() -> Unit
) {
    val scrollState = rememberScrollState()
    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)

    LatarKaca(modifier = modifier) {
        Scaffold(
            containerColor = WarnaMakanYuk.transparent,
            topBar = {
                AppBarKelola(
                    judul = judul,
                    onKembali = onKembali,
                    isScrolled = scrollState.canScrollBackward
                )
            },
            bottomBar = {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .imePadding()
                    ) {
                        HorizontalDivider(
                            thickness = dimensionResource(R.dimen.border_width),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier
                                    .widthIn(max = dimensionResource(R.dimen.width_content_max))
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = dimensionResource(R.dimen.padding_screen),
                                        vertical = dimensionResource(R.dimen.padding_row_vertical)
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(paddingSmall)
                            ) {
                                TombolSekunder(
                                    teks = stringResource(R.string.aksi_batal),
                                    onClick = onKembali,
                                    enabled = !sedangMemuat,
                                    compact = true
                                )
                                TombolUtama(
                                    teks = stringResource(R.string.aksi_simpan),
                                    onClick = onSimpan,
                                    modifier = Modifier.weight(1f),
                                    enabled = simpanAktif,
                                    sedangMemuat = sedangMemuat,
                                    compact = true
                                )
                            }
                        }
                    }
                }
            },
            snackbarHost = {
                if (snackbarHostState != null) {
                    PesanHost(hostState = snackbarHostState)
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = dimensionResource(R.dimen.width_content_max))
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .padding(
                            horizontal = dimensionResource(R.dimen.padding_screen),
                            vertical = paddingMedium
                        ),
                    verticalArrangement = Arrangement.spacedBy(paddingMedium)
                ) {
                    KartuKaca {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(paddingMedium),
                            content = isian
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IndikatorMuat(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(dimensionResource(R.dimen.size_progress)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            strokeWidth = dimensionResource(R.dimen.stroke_progress)
        )
    }
}

@Composable
fun PesanHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium))
    SnackbarHost(
        hostState = hostState,
        modifier = modifier
    ) { data ->
        Snackbar(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
            shape = shape,
            containerColor = MaterialTheme.colorScheme.inverseSurface,
            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            action = data.visuals.actionLabel?.let { labelAksi ->
                {
                    TextButton(onClick = { data.performAction() }) {
                        Text(
                            text = labelAksi,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.inversePrimary
                        )
                    }
                }
            }
        ) {
            Text(
                text = data.visuals.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.inverseOnSurface
            )
        }
    }
}

@Composable
fun DialogKonfirmasi(
    judul: String,
    pesan: String,
    teksKonfirmasi: String,
    onKonfirmasi: () -> Unit,
    onBatal: () -> Unit,
    modifier: Modifier = Modifier,
    teksBatal: String = stringResource(R.string.aksi_batal),
    destruktif: Boolean = false,
    sedangMemuat: Boolean = false,
    kontenTambahan: (@Composable ColumnScope.() -> Unit)? = null
) {
    val shape = RoundedCornerShape(dimensionResource(R.dimen.radius_extra_large))
    AlertDialog(
        onDismissRequest = { if (!sedangMemuat) onBatal() },
        modifier = modifier
            .widthIn(max = dimensionResource(R.dimen.width_dialog_max))
            .border(
                width = dimensionResource(R.dimen.border_width),
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = shape
            ),
        shape = shape,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = dimensionResource(R.dimen.elevation_dialog),
        title = {
            Text(
                text = judul,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
            ) {
                if (pesan.isNotBlank()) {
                    Text(
                        text = pesan,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (kontenTambahan != null) {
                    kontenTambahan()
                }
            }
        },
        dismissButton = {
            TombolTeks(
                teks = teksBatal,
                onClick = onBatal,
                enabled = !sedangMemuat
            )
        },
        confirmButton = {
            if (destruktif) {
                Button(
                    onClick = onKonfirmasi,
                    modifier = Modifier.heightIn(
                        min = dimensionResource(R.dimen.height_button_compact)
                    ),
                    enabled = !sedangMemuat,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                        disabledContainerColor = if (sedangMemuat) {
                            MaterialTheme.colorScheme.error
                        } else {
                            WarnaMakanYuk.stateDisabledContainer
                        },
                        disabledContentColor = if (sedangMemuat) {
                            MaterialTheme.colorScheme.onError
                        } else {
                            WarnaMakanYuk.stateDisabledContent
                        }
                    )
                ) {
                    if (sedangMemuat) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(dimensionResource(R.dimen.size_progress_small)),
                            color = MaterialTheme.colorScheme.onError,
                            strokeWidth = dimensionResource(R.dimen.stroke_progress)
                        )
                    } else {
                        IsiTombol(teks = teksKonfirmasi, ikon = null)
                    }
                }
            } else {
                TombolUtama(
                    teks = teksKonfirmasi,
                    onClick = onKonfirmasi,
                    compact = true,
                    sedangMemuat = sedangMemuat
                )
            }
        }
    )
}

@Composable
fun KonfirmasiKeluarAplikasi(aktif: Boolean) {
    val view = LocalView.current
    var tampil by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = aktif) {
        tampil = true
    }

    if (tampil) {
        DialogKonfirmasi(
            judul = stringResource(R.string.dialog_keluar_aplikasi_judul),
            pesan = stringResource(R.string.dialog_keluar_aplikasi_pesan),
            teksKonfirmasi = stringResource(R.string.aksi_keluar),
            destruktif = true,
            onKonfirmasi = {
                tampil = false
                view.context.cariActivityBar()?.finish()
            },
            onBatal = { tampil = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SheetGantiPassword(
    passwordLama: String,
    onUbahPasswordLama: (String) -> Unit,
    passwordBaru: String,
    onUbahPasswordBaru: (String) -> Unit,
    kesalahanField: Map<String, String>,
    errorUmum: String?,
    sedangMenyimpan: Boolean,
    onSimpan: () -> Unit,
    onTutup: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)

    ModalBottomSheet(
        onDismissRequest = onTutup,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(
            topStart = dimensionResource(R.dimen.radius_extra_large),
            topEnd = dimensionResource(R.dimen.radius_extra_large)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(
                    start = paddingMedium,
                    end = paddingMedium,
                    bottom = dimensionResource(R.dimen.padding_large)
                ),
            verticalArrangement = Arrangement.spacedBy(paddingMedium)
        ) {
            Text(
                text = stringResource(R.string.dialog_ganti_password_judul),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            KolomPassword(
                nilai = passwordLama,
                onNilaiBerubah = onUbahPasswordLama,
                label = stringResource(R.string.label_password_lama),
                enabled = !sedangMenyimpan,
                pesanError = kesalahanField["password_lama"]
            )
            KolomPassword(
                nilai = passwordBaru,
                onNilaiBerubah = onUbahPasswordBaru,
                label = stringResource(R.string.label_password_baru),
                enabled = !sedangMenyimpan,
                pesanError = kesalahanField["password_baru"]
            )
            if (!errorUmum.isNullOrBlank()) {
                Text(
                    text = errorUmum,
                    style = MaterialTheme.typography.bodySmall,
                    color = WarnaMakanYuk.errorText
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(paddingSmall)
            ) {
                TombolSekunder(
                    teks = stringResource(R.string.aksi_batal),
                    onClick = onTutup,
                    enabled = !sedangMenyimpan,
                    modifier = Modifier.weight(1f),
                    compact = true
                )
                TombolUtama(
                    teks = stringResource(R.string.aksi_simpan),
                    onClick = onSimpan,
                    sedangMemuat = sedangMenyimpan,
                    modifier = Modifier.weight(1f),
                    compact = true
                )
            }
        }
    }
}
