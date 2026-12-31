package com.example.ui.panels

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.OfflineSummary
import com.example.data.model.RING_OPTIONS
import com.example.data.model.RingOption
import com.example.data.model.ShowcaseBook
import com.example.data.model.VenueId
import com.example.ui.theme.BrassGold
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta
import com.example.ui.world.parseHexColor

@Composable
fun ShowcaseSheet(
    books: List<ShowcaseBook>,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    Surface(
        color = ParchmentLight,
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceWhite)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Ortak Online Vitrin", style = MaterialTheme.typography.headlineSmall, color = InkNavy)
                    Text("Moda'da yayımlanan eserler & çok satanlar.", style = MaterialTheme.typography.labelMedium, color = InkMuted)
                }
                IconButton(onClick = onClose, modifier = Modifier.testTag("close_showcase_sheet")) {
                    Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = InkNavy)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (books.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.dp, ParchmentBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Rounded.Storefront, contentDescription = null, tint = BrassGold, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Vitrin ilk kitabını bekliyor", style = MaterialTheme.typography.titleLarge, color = InkNavy)
                                Text(
                                    "Bir dosyayı tüm aşamalardan geçirip yayımladığında tüm oyuncular burada görecek.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkMuted
                                )
                            }
                        }
                    }
                } else {
                    items(books, key = { it.id }) { book ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.dp, ParchmentBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .width(46.dp)
                                        .height(66.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(parseHexColor(book.coverHex))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(book.title, style = MaterialTheme.typography.titleLarge, color = InkNavy)
                                    Text("${book.authorName} · ${book.publisherName}", style = MaterialTheme.typography.labelMedium, color = Terracotta)
                                    Text(
                                        "${book.genre} · Kalite ${book.quality} · ${book.copiesSold} satış · ${book.unitPrice} ₺",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun JewelerDialog(
    money: Long,
    ownedRing: String,
    onBuyRing: (RingOption) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ParchmentLight,
        title = { Text("Lale Kuyumculuk", style = MaterialTheme.typography.headlineSmall, color = InkNavy) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Bakiye: $money ₺ · Yüzük seçip Evlilik İskelesi'nde teklif edebilirsin.", style = MaterialTheme.typography.bodyMedium, color = InkMuted)
                RING_OPTIONS.forEach { ring ->
                    val owned = ownedRing == ring.name || ownedRing == ring.id
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, ParchmentBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ring.name, style = MaterialTheme.typography.titleSmall, color = InkNavy)
                                Text(ring.description, style = MaterialTheme.typography.labelSmall, color = InkMuted)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { onBuyRing(ring) },
                                enabled = !owned && money >= ring.price,
                                colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(if (owned) "Sende" else "${ring.price} ₺", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = InkNavy)) {
                Text("Kapat")
            }
        }
    )
}

@Composable
fun OfflineWelcomeDialog(
    summary: OfflineSummary,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ParchmentLight,
        icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BrassGold) },
        title = { Text("Tekrar Hoş Geldin!", style = MaterialTheme.typography.headlineSmall, color = InkNavy) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Sen yokken Kadıköy–Moda'da ${summary.elapsedMinutes} dakika geçti:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ParchmentWarm,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("• Satılan kitap: ${summary.copiesSold} adet", style = MaterialTheme.typography.bodyMedium, color = InkNavy)
                        Text("• Kazanılan telif: +${summary.royaltyEarned} ₺", style = MaterialTheme.typography.bodyMedium, color = ModaSage)
                        Text("• Yenilenen enerji: +${summary.energyRestored}", style = MaterialTheme.typography.bodyMedium, color = InkNavy)
                        if (summary.advancedStages.isNotEmpty()) {
                            summary.advancedStages.forEach { line ->
                                Text("• $line", style = MaterialTheme.typography.bodyMedium, color = Terracotta)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = Terracotta)) {
                Text("Moda'ya Dön")
            }
        }
    )
}
