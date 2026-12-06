package com.example.makanyuk.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.makanyuk.R

@Composable
fun LoginScreen(
    onNavigateSuperAdmin: () -> Unit,
    onNavigateAdmin: () -> Unit,
    onNavigateAsisten: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.background))
            .systemBarsPadding()
            .padding(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.title_login),
            color = colorResource(R.color.text_primary)
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_large)))
        Button(
            onClick = onNavigateSuperAdmin,
            colors = ButtonDefaults.buttonColors(
                containerColor = colorResource(R.color.primary),
                contentColor = colorResource(R.color.on_primary)
            )
        ) { Text(stringResource(R.string.nav_to_home_super_admin)) }
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
        Button(
            onClick = onNavigateAdmin,
            colors = ButtonDefaults.buttonColors(
                containerColor = colorResource(R.color.primary),
                contentColor = colorResource(R.color.on_primary)
            )
        ) { Text(stringResource(R.string.nav_to_home_admin)) }
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
        Button(
            onClick = onNavigateAsisten,
            colors = ButtonDefaults.buttonColors(
                containerColor = colorResource(R.color.primary),
                contentColor = colorResource(R.color.on_primary)
            )
        ) { Text(stringResource(R.string.nav_to_home_asisten)) }
    }
}