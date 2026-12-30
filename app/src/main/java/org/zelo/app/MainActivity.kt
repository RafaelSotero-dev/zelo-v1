package org.zelo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HomePreview() }
    }
}

@Composable
private fun HomePreview() {
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            background = Color(0xFFFAFAFA),
            onBackground = Color(0xFF171717),
            primary = Color(0xFF315A45),
            onPrimary = Color.White,
            error = Color(0xFF971B1B),
            onError = Color.White,
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
        ) {
            Column(
                modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(stringResource(R.string.home_clock), fontSize = 32.sp, lineHeight = 38.sp)
                        Text(stringResource(R.string.home_day), fontSize = 18.sp)
                    }
                    OutlinedButton(onClick = {}, modifier = Modifier.heightIn(min = 56.dp)) {
                        Text(stringResource(R.string.home_admin), fontSize = 16.sp)
                    }
                }
                Text(stringResource(R.string.preview_notice), fontSize = 14.sp)
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 132.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(
                        listOf(
                            R.string.preview_phone, R.string.preview_messages,
                            R.string.preview_camera, R.string.preview_gallery,
                            R.string.preview_whatsapp, R.string.preview_youtube,
                        )
                    ) { label ->
                        HomeAppTile(label)
                    }
                }
                Button(
                    onClick = {},
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF971B1B), contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                ) { Text(stringResource(R.string.preview_emergency), fontSize = 20.sp, textAlign = TextAlign.Center) }
            }
        }
    }
}

@Composable
private fun HomeAppTile(label: Int) {
    OutlinedButton(
        onClick = {},
        modifier = Modifier.fillMaxWidth().aspectRatio(1.08f).heightIn(min = 104.dp),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(8.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier.padding(bottom = 6.dp).background(
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    RoundedCornerShape(14.dp),
                ).padding(horizontal = 14.dp, vertical = 8.dp),
            ) { Text("●", fontSize = 30.sp, color = MaterialTheme.colorScheme.primary) }
            Text(stringResource(label), fontSize = 20.sp, lineHeight = 24.sp, textAlign = TextAlign.Center)
        }
    }
}
