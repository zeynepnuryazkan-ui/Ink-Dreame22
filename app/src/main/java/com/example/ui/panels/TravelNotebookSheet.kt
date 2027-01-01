package com.example.ui.panels

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ALL_TRAVEL_POSTCARDS
import com.example.data.model.InternationalTrainRoute
import com.example.data.model.PlayerProfile
import com.example.data.model.TravelPostcard
import com.example.ui.theme.BrassGold
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ModaSageSoft
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta
import com.example.ui.world.parseHexColor

@Composable
fun TravelNotebookSheet(
    profile: PlayerProfile,
    onSelectRouteToBoard: (InternationalTrainRoute) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    val visitedCodes = profile.visitedCountryList().toSet()
    var selectedCategoryTab by remember { mutableIntStateOf(0) } // 0: Uluslararası Başkentler, 1: İstanbul Kıyı & Vapur

    val filteredCards = remember(selectedCategoryTab) {
        if (selectedCategoryTab == 0) {
            ALL_TRAVEL_POSTCARDS.filter { it.isInternational }
        } else {
            ALL_TRAVEL_POSTCARDS.filter { !it.isInternational }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.52f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = ParchmentLight,
            border = BorderStroke(1.dp, ParchmentBorder),
            shadowElevation = 24.dp,
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .testTag("travel_notebook_sheet")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header Bar
                Surface(
                    color = InkNavy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoStories,
                                    contentDescription = null,
                                    tint = BrassGold,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "Yazar Seyahat Defteri & Kartpostallar",
                                    fontFamily = EditorialSerif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = ParchmentLight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Damgalı Ülkeler: ${visitedCodes.size}/${InternationalTrainRoute.entries.size} · İtibar: ${profile.reputation} · Bakiye: ${profile.money} ₺",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("close_travel_notebook_button")
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Kapat",
                                tint = ParchmentLight
                            )
                        }
                    }
                }

                // Filter & Category Tabs Bar
                Surface(
                    color = ParchmentWarm,
                    border = BorderStroke(0.dp, Color.Transparent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = selectedCategoryTab == 0,
                            onClick = { selectedCategoryTab = 0 },
                            label = { Text("Uluslararası Başkentler (6 Sefer)") },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.Train,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = InkNavy,
                                selectedLabelColor = ParchmentLight,
                                selectedLeadingIconColor = BrassGold,
                                containerColor = SurfaceWhite,
                                labelColor = InkNavyDeep
                            ),
                            border = BorderStroke(1.dp, if (selectedCategoryTab == 0) InkNavy else ParchmentBorder),
                            modifier = Modifier.testTag("tab_international_trains")
                        )

                        FilterChip(
                            selected = selectedCategoryTab == 1,
                            onClick = { selectedCategoryTab = 1 },
                            label = { Text("İstanbul Vapurları (5 İskele)") },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.DirectionsBoat,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MarmaraTeal,
                                selectedLabelColor = ParchmentLight,
                                selectedLeadingIconColor = BrassGold,
                                containerColor = SurfaceWhite,
                                labelColor = InkNavyDeep
                            ),
                            border = BorderStroke(1.dp, if (selectedCategoryTab == 1) MarmaraTeal else ParchmentBorder),
                            modifier = Modifier.testTag("tab_istanbul_ferries")
                        )
                    }
                }

                // Postcard & Memory List
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredCards, key = { it.id }) { card ->
                        val matchingRoute = InternationalTrainRoute.entries.firstOrNull { it.name == card.routeKey }
                        val isStamped = card.isInternational && (matchingRoute?.name in visitedCodes)
                        val accentColor = parseHexColor(card.accentHex, MarmaraTeal)

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.4.dp, if (isStamped) ModaSage else ParchmentBorder),
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("postcard_card_${card.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Postcard Top Header
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = accentColor
                                        ) {
                                            Text(
                                                text = if (card.isInternational) "TREN KARTPOSTALI" else "VAPUR HATTI",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ParchmentLight,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = card.title,
                                                fontFamily = EditorialSerif,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp,
                                                color = InkNavy
                                            )
                                            Text(
                                                text = "${card.countryOrRegion} · ${card.destinationSubtitle}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = InkMuted
                                            )
                                        }
                                    }

                                    // Passport Stamp Badge
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isStamped) ModaSageSoft else ParchmentWarm,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isStamped) ModaSage else BrassGold.copy(alpha = 0.6f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isStamped) Icons.Rounded.Verified else Icons.Rounded.Public,
                                                contentDescription = null,
                                                tint = if (isStamped) ModaSage else BrassGold,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = if (isStamped) "Damgalı ✓" else if (card.isInternational) "Damga Bekliyor" else "Marmara Hattı",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isStamped) InkNavyDeep else InkNavy
                                            )
                                        }
                                    }
                                }

                                // Key Highlights
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Explore,
                                            contentDescription = null,
                                            tint = accentColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = card.landmarkHighlight,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkNavyDeep,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            Icons.Rounded.LocalCafe,
                                            contentDescription = null,
                                            tint = accentColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = card.cafeHighlight,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkNavyDeep,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                // Vintage Literary Quote Box
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ParchmentWarm.copy(alpha = 0.8f),
                                    border = BorderStroke(1.dp, ParchmentBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = card.literaryQuote,
                                        fontFamily = EditorialSerif,
                                        fontStyle = FontStyle.Italic,
                                        fontSize = 14.sp,
                                        lineHeight = 19.sp,
                                        color = InkNavyDeep,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }

                                // Action Row
                                if (card.isInternational && matchingRoute != null) {
                                    val unlocked = profile.reputation >= matchingRoute.minReputation
                                    val affordable = profile.money >= matchingRoute.fare
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = when {
                                                !unlocked -> "Kilitli: En az ${matchingRoute.minReputation} İtibar gerekli"
                                                isStamped -> "Pasaporta işlendi · İstediğin zaman tekrar sefere çıkabilirsin"
                                                else -> "Bilet Ücreti: ${matchingRoute.fare} ₺ · İlk ziyarette +14 İtibar"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (!unlocked) Terracotta else if (isStamped) ModaSage else InkMuted,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Button(
                                            onClick = { onSelectRouteToBoard(matchingRoute) },
                                            enabled = unlocked && affordable,
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = accentColor,
                                                contentColor = SurfaceWhite
                                            ),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("board_route_from_notebook_${matchingRoute.name.lowercase()}")
                                        ) {
                                            Icon(
                                                imageVector = if (unlocked) Icons.Rounded.Train else Icons.Rounded.Lock,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isStamped) "Tekrar Sefere Çık" else "Bilet Al & Git",
                                                fontWeight = FontWeight.Bold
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
    }
}
