package com.example.makanyuk.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CoPresent
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.makanyuk.R
import com.example.makanyuk.ui.theme.WarnaMakanYuk

enum class VarianStatusChip {
    ASISTEN,
    INSTRUKTUR,
    SUKSES,
    MENUNGGU,
    GAGAL
}

@Composable
fun LatarKaca(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val backgroundStart = MaterialTheme.colorScheme.background
    val backgroundEnd = WarnaMakanYuk.backgroundEnd
    val glowPrimary = WarnaMakanYuk.glowPrimary
    val glowSecondary = WarnaMakanYuk.glowSecondary
    val transparent = WarnaMakanYuk.transparent
    val sizeGlow = dimensionResource(R.dimen.size_glow)
    val offsetGlow = dimensionResource(R.dimen.offset_glow)

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to backgroundStart,
                        1f to backgroundEnd
                    )
                )
                val glowDiameter = sizeGlow.toPx()
                val glowRadius = glowDiameter / 2f
                val offsetPx = offsetGlow.toPx()

                val topLeftCenter = Offset(
                    x = glowRadius - offsetPx,
                    y = glowRadius - offsetPx
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        0f to glowPrimary,
                        1f to transparent,
                        center = topLeftCenter,
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = topLeftCenter
                )

                val bottomRightCenter = Offset(
                    x = size.width - glowRadius + offsetPx,
                    y = size.height - glowRadius + offsetPx
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        0f to glowSecondary,
                        1f to transparent,
                        center = bottomRightCenter,
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = bottomRightCenter
                )
            }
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
    val containerColor = if (isScrolled) WarnaMakanYuk.surfaceSolid else WarnaMakanYuk.transparent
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
            scrolledContainerColor = WarnaMakanYuk.surfaceSolid,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.onSurface
        ),
        scrollBehavior = scrollBehavior
    )
}

@Composable
fun KartuKaca(
    modifier: Modifier = Modifier,
    fluted: Boolean = false,
    penonjolan: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card))
    val containerColor = if (penonjolan) WarnaMakanYuk.glassSurfaceStrong else WarnaMakanYuk.glassSurface
    val borderColor = if (penonjolan) WarnaMakanYuk.glassBorderHighlight else WarnaMakanYuk.glassBorder
    val border = BorderStroke(dimensionResource(R.dimen.border_width), borderColor)
    val elevation = CardDefaults.cardElevation(
        defaultElevation = dimensionResource(R.dimen.elevation_card)
    )
    val colors = CardDefaults.cardColors(
        containerColor = containerColor,
        contentColor = MaterialTheme.colorScheme.onSurface
    )

    val fluteLine = WarnaMakanYuk.fluteLine
    val fluteShade = WarnaMakanYuk.fluteShade
    val transparent = WarnaMakanYuk.transparent
    val fluteWidth = dimensionResource(R.dimen.size_flute)
    val paddingMedium = dimensionResource(R.dimen.padding_medium)

    val innerModifier = if (fluted) {
        Modifier
            .fillMaxWidth()
            .drawBehind {
                val w = fluteWidth.toPx()
                var x = 0f
                while (x < size.width) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            0f to fluteLine,
                            0.5f to transparent,
                            1f to fluteShade,
                            startX = x,
                            endX = x + w
                        ),
                        topLeft = Offset(x, 0f),
                        size = Size(minOf(w, size.width - x), size.height)
                    )
                    x += w
                }
            }
            .padding(paddingMedium)
    } else {
        Modifier
            .fillMaxWidth()
            .padding(paddingMedium)
    }

    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            colors = colors,
            elevation = elevation,
            border = border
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
                    shape = CircleShape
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
    content: @Composable ColumnScope.() -> Unit
) {
    KartuKaca(
        modifier = modifier,
        fluted = true,
        penonjolan = true,
        content = content
    )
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
            focusedContainerColor = WarnaMakanYuk.glassField,
            unfocusedContainerColor = WarnaMakanYuk.glassField,
            focusedBorderColor = WarnaMakanYuk.primaryText,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            cursorColor = WarnaMakanYuk.primaryText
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
            containerColor = WarnaMakanYuk.transparent,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = terpilih,
            borderColor = MaterialTheme.colorScheme.outline,
            selectedBorderColor = MaterialTheme.colorScheme.primary,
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
        VarianStatusChip.INSTRUKTUR -> MaterialTheme.colorScheme.secondaryContainer
        VarianStatusChip.SUKSES -> MaterialTheme.colorScheme.primaryContainer
        VarianStatusChip.MENUNGGU -> WarnaMakanYuk.transparent
        VarianStatusChip.GAGAL -> MaterialTheme.colorScheme.errorContainer
    }
    val contentColor = when (varian) {
        VarianStatusChip.ASISTEN -> MaterialTheme.colorScheme.onPrimaryContainer
        VarianStatusChip.INSTRUKTUR -> MaterialTheme.colorScheme.onSecondaryContainer
        VarianStatusChip.SUKSES -> WarnaMakanYuk.statusSuccess
        VarianStatusChip.MENUNGGU -> WarnaMakanYuk.statusPending
        VarianStatusChip.GAGAL -> WarnaMakanYuk.statusError
    }
    val icon = when (varian) {
        VarianStatusChip.ASISTEN -> Icons.Outlined.School
        VarianStatusChip.INSTRUKTUR -> Icons.Outlined.CoPresent
        VarianStatusChip.SUKSES -> Icons.Filled.CheckCircle
        VarianStatusChip.MENUNGGU -> Icons.Outlined.Schedule
        VarianStatusChip.GAGAL -> Icons.Outlined.ErrorOutline
    }
    val border = if (varian == VarianStatusChip.MENUNGGU) {
        BorderStroke(dimensionResource(R.dimen.border_width), WarnaMakanYuk.statusPending)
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
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = minHeight),
        enabled = enabled && !sedangMemuat,
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium)),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.tertiary,
            contentColor = MaterialTheme.colorScheme.onTertiary,
            disabledContainerColor = if (sedangMemuat) {
                MaterialTheme.colorScheme.tertiary
            } else {
                WarnaMakanYuk.stateDisabledContainer
            },
            disabledContentColor = if (sedangMemuat) {
                MaterialTheme.colorScheme.onTertiary
            } else {
                WarnaMakanYuk.stateDisabledContent
            }
        )
    ) {
        if (sedangMemuat) {
            CircularProgressIndicator(
                modifier = Modifier.size(dimensionResource(R.dimen.size_progress_small)),
                color = MaterialTheme.colorScheme.onTertiary,
                strokeWidth = dimensionResource(R.dimen.stroke_progress)
            )
        } else {
            IsiTombol(teks = teks, ikon = ikon)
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
        BorderStroke(dimensionResource(R.dimen.border_width), MaterialTheme.colorScheme.secondary)
    } else {
        null
    }
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = minHeight),
        enabled = enabled,
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium)),
        border = border,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = WarnaMakanYuk.transparent,
            contentColor = WarnaMakanYuk.secondaryText,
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
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = minHeight),
        enabled = enabled,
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
    ExtendedFloatingActionButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = dimensionResource(R.dimen.size_fab)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card)),
        containerColor = MaterialTheme.colorScheme.tertiary,
        contentColor = MaterialTheme.colorScheme.onTertiary,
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
    OutlinedTextField(
        value = nilai,
        onValueChange = onNilaiBerubah,
        modifier = modifier
            .fillMaxWidth()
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
            focusedContainerColor = WarnaMakanYuk.glassField,
            unfocusedContainerColor = WarnaMakanYuk.glassField,
            disabledContainerColor = WarnaMakanYuk.stateDisabledContainer,
            errorContainerColor = WarnaMakanYuk.glassField,
            focusedBorderColor = WarnaMakanYuk.primaryText,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            disabledBorderColor = WarnaMakanYuk.transparent,
            errorBorderColor = WarnaMakanYuk.errorText,
            focusedLabelColor = WarnaMakanYuk.primaryText,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            disabledLabelColor = WarnaMakanYuk.stateDisabledContent,
            errorLabelColor = WarnaMakanYuk.errorText,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            disabledTextColor = WarnaMakanYuk.stateDisabledContent,
            errorTextColor = MaterialTheme.colorScheme.onSurface,
            cursorColor = WarnaMakanYuk.primaryText,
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

    OutlinedTextField(
        value = nilai,
        onValueChange = onNilaiBerubah,
        modifier = modifier
            .fillMaxWidth()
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
                Icon(
                    imageVector = if (terlihat) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = stringResource(
                        if (terlihat) R.string.cd_sembunyikan_password else R.string.cd_tampilkan_password
                    ),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        textStyle = MaterialTheme.typography.bodyLarge,
        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium)),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = WarnaMakanYuk.glassField,
            unfocusedContainerColor = WarnaMakanYuk.glassField,
            disabledContainerColor = WarnaMakanYuk.stateDisabledContainer,
            errorContainerColor = WarnaMakanYuk.glassField,
            focusedBorderColor = WarnaMakanYuk.primaryText,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            disabledBorderColor = WarnaMakanYuk.transparent,
            errorBorderColor = WarnaMakanYuk.errorText,
            focusedLabelColor = WarnaMakanYuk.primaryText,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            disabledLabelColor = WarnaMakanYuk.stateDisabledContent,
            errorLabelColor = WarnaMakanYuk.errorText,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            disabledTextColor = WarnaMakanYuk.stateDisabledContent,
            errorTextColor = MaterialTheme.colorScheme.onSurface,
            cursorColor = WarnaMakanYuk.primaryText,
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
                focusedContainerColor = WarnaMakanYuk.glassField,
                unfocusedContainerColor = WarnaMakanYuk.glassField,
                disabledContainerColor = WarnaMakanYuk.stateDisabledContainer,
                errorContainerColor = WarnaMakanYuk.glassField,
                focusedBorderColor = WarnaMakanYuk.primaryText,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                disabledBorderColor = WarnaMakanYuk.transparent,
                errorBorderColor = WarnaMakanYuk.errorText,
                focusedLabelColor = WarnaMakanYuk.primaryText,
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
            containerColor = WarnaMakanYuk.surfaceSolid,
            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium)),
            border = BorderStroke(dimensionResource(R.dimen.border_width), WarnaMakanYuk.glassBorder),
            shadowElevation = dimensionResource(R.dimen.elevation_dialog)
        ) {
            pilihan.forEach { item ->
                val aktif = item == terpilih
                DropdownMenuItem(
                    text = {
                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    },
                    onClick = {
                        onPilih(item)
                        terbuka = false
                    },
                    modifier = Modifier
                        .heightIn(min = dimensionResource(R.dimen.size_touch_min))
                        .background(
                            if (aktif) MaterialTheme.colorScheme.primaryContainer
                            else WarnaMakanYuk.transparent
                        ),
                    trailingIcon = if (aktif) {
                        {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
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

@Composable
fun PilihanHari(
    hariTerpilih: String,
    onPilihHari: (String) -> Unit,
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
                        terpilih = hari == hariTerpilih,
                        onClick = { onPilihHari(hari) },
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
fun NavigasiBawah(
    tabAktif: Int,
    onPilihTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val itemColors = NavigationBarItemDefaults.colors(
        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
        selectedTextColor = MaterialTheme.colorScheme.onSurface,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
    val beranda = stringResource(R.string.judul_beranda)
    val informasi = stringResource(R.string.judul_informasi)

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(
            thickness = dimensionResource(R.dimen.border_width),
            color = WarnaMakanYuk.glassBorder
        )
        NavigationBar(
            modifier = Modifier.heightIn(min = dimensionResource(R.dimen.height_bottom_nav)),
            containerColor = WarnaMakanYuk.surfaceSolid,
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
                        imageVector = if (tabAktif == 1) Icons.Filled.Info else Icons.Outlined.Info,
                        contentDescription = null
                    )
                },
                label = {
                    Text(
                        text = informasi,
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
    keterangan: String,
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
                    shape = CircleShape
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
        Text(
            text = keterangan,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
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
                    .consumeWindowInsets(innerPadding)
                    .imePadding(),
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
                    TombolUtama(
                        teks = stringResource(R.string.aksi_simpan),
                        onClick = onSimpan,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = simpanAktif,
                        sedangMemuat = sedangMemuat
                    )
                    TombolSekunder(
                        teks = stringResource(R.string.aksi_batal),
                        onClick = onKembali,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !sedangMemuat
                    )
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
            trackColor = MaterialTheme.colorScheme.outlineVariant,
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
            modifier = Modifier
                .padding(dimensionResource(R.dimen.padding_medium))
                .border(
                    width = dimensionResource(R.dimen.border_width),
                    color = WarnaMakanYuk.glassBorder,
                    shape = shape
                ),
            shape = shape,
            containerColor = WarnaMakanYuk.surfaceSolid,
            contentColor = MaterialTheme.colorScheme.onSurface,
            action = data.visuals.actionLabel?.let { labelAksi ->
                {
                    TextButton(onClick = { data.performAction() }) {
                        Text(
                            text = labelAksi,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }
        ) {
            Text(
                text = data.visuals.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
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
                color = WarnaMakanYuk.glassBorder,
                shape = shape
            ),
        shape = shape,
        containerColor = WarnaMakanYuk.surfaceSolid,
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
