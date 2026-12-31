package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RotateLeft
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DistrictVenue
import com.example.data.model.PlayerProfile
import com.example.data.model.computeSimMood
import com.example.data.model.computeWritingMoodBonus
import com.example.ui.gl.SimsGLSurfaceView
import com.example.ui.gl.WorldRenderSnapshot
import androidx.compose.material.icons.rounded.LocalTaxi
import com.example.ui.hud.ActiveVehicleHud
import com.example.ui.hud.SimsBottomControlBar
import com.example.ui.hud.SimsDrawerPanel
import com.example.ui.hud.VehicleProximityPill
import com.example.ui.panels.BuildBuyDock
import com.example.ui.panels.CinemaSheet
import com.example.ui.panels.CourthouseSheet
import com.example.ui.panels.HospitalSheet
import com.example.ui.panels.IstanbulDistrictMapSheet
import com.example.ui.panels.OfflineWelcomeDialog
import com.example.ui.panels.PharmacySheet
import com.example.ui.panels.PublisherMeetingSheet
import com.example.ui.panels.PublishingSheet
import com.example.ui.panels.ShowcaseSheet
import com.example.ui.panels.SimsPieActionCard
import com.example.ui.panels.SocialSheet
import com.example.ui.panels.VisualNovelSheet
import com.example.ui.panels.WritingDeskOverlay
import com.example.ui.creator.CharacterCreatorScreen
import com.example.ui.panels.ExpansionSheet
import com.example.ui.theme.BrassGold
import com.example.ui.theme.InkNavy
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.Terracotta
import com.example.ui.world.parseHexColor
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun GameWorldScreen(
    viewModel: GameViewModel,
    profile: PlayerProfile,
    onSignOut: () -> Unit
) {
    val playerX by viewModel.playerX.collectAsStateWithLifecycle()
    val playerZ by viewModel.playerZ.collectAsStateWithLifecycle()
    val playerFacing by viewModel.playerFacing.collectAsStateWithLifecycle()
    val walkPhase by viewModel.walkPhase.collectAsStateWithLifecycle()
    val isMoving by viewModel.isMoving.collectAsStateWithLifecycle()
    val isSprinting by viewModel.isSprinting.collectAsStateWithLifecycle()
    val isSeated by viewModel.isSeated.collectAsStateWithLifecycle()
    val isSleeping by viewModel.isSleeping.collectAsStateWithLifecycle()
    val activeActionLabel by viewModel.activeActionLabel.collectAsStateWithLifecycle()

    val cameraMode by viewModel.cameraMode.collectAsStateWithLifecycle()
    val cameraYaw by viewModel.cameraYaw.collectAsStateWithLifecycle()
    val cameraPitchOffset by viewModel.cameraPitchOffset.collectAsStateWithLifecycle()
    val cameraZoom by viewModel.cameraZoom.collectAsStateWithLifecycle()
    val wallVisibility by viewModel.wallVisibility.collectAsStateWithLifecycle()

    val worldTime by viewModel.worldTime.collectAsStateWithLifecycle()
    val simDay by viewModel.simDay.collectAsStateWithLifecycle()
    val simMinuteOfDay by viewModel.simMinuteOfDay.collectAsStateWithLifecycle()
    val timeMood by viewModel.timeMood.collectAsStateWithLifecycle()
    val simSpeed by viewModel.simSpeed.collectAsStateWithLifecycle()

    val homeFurniture by viewModel.homeFurniture.collectAsStateWithLifecycle()
    val homeWalls by viewModel.homeWalls.collectAsStateWithLifecycle()
    val simNpcs by viewModel.liveNpcs.collectAsStateWithLifecycle()
    val liveCats by viewModel.liveCats.collectAsStateWithLifecycle()
    val inventory by viewModel.inventoryItems.collectAsStateWithLifecycle()

    val activeDrawer by viewModel.activeDrawer.collectAsStateWithLifecycle()
    val isBuildMode by viewModel.isBuildMode.collectAsStateWithLifecycle()
    val buildTool by viewModel.buildTool.collectAsStateWithLifecycle()
    val selectedBuildKind by viewModel.selectedBuildKind.collectAsStateWithLifecycle()
    val selectedRoomPreset by viewModel.selectedRoomPreset.collectAsStateWithLifecycle()
    val buildRotation by viewModel.buildRotation.collectAsStateWithLifecycle()
    val selectedFurnitureId by viewModel.selectedFurnitureId.collectAsStateWithLifecycle()
    val movingFurnitureId by viewModel.movingFurnitureId.collectAsStateWithLifecycle()

    val worldTapTarget by viewModel.worldTapTarget.collectAsStateWithLifecycle()
    val activePanel by viewModel.activePanel.collectAsStateWithLifecycle()
    val manuscripts by viewModel.manuscripts.collectAsStateWithLifecycle()
    val onlinePlayers by viewModel.onlinePlayers.collectAsStateWithLifecycle()
    val lanEndpoint by viewModel.lanEndpoint.collectAsStateWithLifecycle()
    val lanPeerCount by viewModel.lanPeerCount.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val socialEvents by viewModel.socialEvents.collectAsStateWithLifecycle()
    val showcaseBooks by viewModel.showcaseBooks.collectAsStateWithLifecycle()
    val activeDeskVenue by viewModel.activeDeskVenue.collectAsStateWithLifecycle()
    val activeManuscript by viewModel.activeManuscript.collectAsStateWithLifecycle()
    val publisherMeeting by viewModel.publisherMeeting.collectAsStateWithLifecycle()
    val offlineSummary by viewModel.offlineSummary.collectAsStateWithLifecycle()
    val toast by viewModel.toast.collectAsStateWithLifecycle()
    val activeVehicleSession by viewModel.activeVehicleSession.collectAsStateWithLifecycle()
    val vehiclePrompt by viewModel.vehiclePrompt.collectAsStateWithLifecycle()
    val courthouseSession by viewModel.courthouseSession.collectAsStateWithLifecycle()
    val visualNovelState by viewModel.visualNovelState.collectAsStateWithLifecycle()
    val savedCharacters by viewModel.savedCharacters.collectAsStateWithLifecycle()
    val isSavingCharacter by viewModel.isCreatingCharacter.collectAsStateWithLifecycle()
    val creatorError by viewModel.creatorError.collectAsStateWithLifecycle()

    val simMood = remember(profile, activeActionLabel) { computeSimMood(profile, activeActionLabel) }
    val (moodBonusPct, moodBonusLabel) = remember(simMood, simMinuteOfDay) {
        computeWritingMoodBonus(simMood, simMinuteOfDay)
    }
    val selectedFurniture = remember(homeFurniture, selectedFurnitureId) {
        homeFurniture.firstOrNull { it.id == selectedFurnitureId }
    }
    val activeVehicleObj = activeVehicleSession?.let { sess ->
        viewModel.vehicles.firstOrNull { it.id == sess.vehicleId }
    }

    val renderSnapshot = WorldRenderSnapshot(
        profile = profile,
        playerX = playerX,
        playerZ = playerZ,
        playerFacing = playerFacing,
        walkPhase = walkPhase,
        isMoving = isMoving,
        isRunning = isSprinting,
        isSeated = isSeated,
        isSleeping = isSleeping,
        simMood = simMood,
        simNpcs = simNpcs,
        onlineOthers = onlinePlayers,
        cats = liveCats,
        walls = homeWalls,
        furniture = homeFurniture,
        vehicles = viewModel.vehicles,
        cameraMode = cameraMode,
        cameraYaw = cameraYaw,
        cameraPitchOffset = cameraPitchOffset,
        cameraZoom = cameraZoom,
        wallVisibility = wallVisibility,
        isBuildMode = isBuildMode,
        selectedFurnitureId = selectedFurnitureId,
        timeMood = timeMood,
        timeSec = worldTime,
        activeVehicleId = activeVehicleSession?.vehicleId,
        activeVehicleKind = activeVehicleSession?.kind,
        activeVehicleBob = activeVehicleObj?.bobOffset ?: 0f
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // True OpenGL ES 2.0 3D World Engine with 360° camera orbit, pinch zoom, and 3D raycasting
        SimsGLSurfaceView(
            snapshot = renderSnapshot,
            onOrbitDrag = viewModel::onOrbitDrag,
            onPinchZoom = viewModel::onPinchZoom,
            onRayPick = viewModel::onRayPick,
            modifier = Modifier.fillMaxSize()
        )

        // Responsive Two-Row Top-Bar Controls (hidden when inside vehicle cockpit/ferry deck)
        if (activePanel == ActivePanel.NONE && activeVehicleSession == null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Row 1: Primary World Entry Points + Sign-out
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 6.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!isBuildMode) {
                            Surface(
                                onClick = { viewModel.openPanel(ActivePanel.WORLD_MAP) },
                                shape = RoundedCornerShape(50),
                                color = InkNavy.copy(alpha = 0.94f),
                                border = BorderStroke(1.2.dp, BrassGold),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("top_bar_istanbul_map_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Map, contentDescription = "İstanbul Haritası", tint = BrassGold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("İstanbul", style = MaterialTheme.typography.labelMedium, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                }
                            }

                            Surface(
                                onClick = { viewModel.openPanel(ActivePanel.PUBLISHING) },
                                shape = RoundedCornerShape(50),
                                color = InkNavyDeep.copy(alpha = 0.92f),
                                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("top_bar_publishing_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.MenuBook, contentDescription = "Yayıncılık ve Dosyalar", tint = BrassGold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Yayıncılık", style = MaterialTheme.typography.labelMedium, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                }
                            }

                            Surface(
                                onClick = { viewModel.openWritingDesk(com.example.data.model.VenueId.STUDIO, null) },
                                shape = RoundedCornerShape(50),
                                color = Terracotta,
                                border = BorderStroke(1.dp, BrassGold),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("top_bar_writing_desk_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.AutoStories, contentDescription = "Yazı Masası", tint = ParchmentLight, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Yazı Masası", style = MaterialTheme.typography.labelMedium, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                }
                            }

                            Surface(
                                onClick = { viewModel.openPanel(ActivePanel.SOCIAL) },
                                shape = RoundedCornerShape(50),
                                color = InkNavyDeep.copy(alpha = 0.92f),
                                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("top_bar_social_chat_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Forum, contentDescription = "Sohbet ve Çevrimiçi", tint = BrassGold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Sohbet", style = MaterialTheme.typography.labelMedium, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                }
                            }

                            Surface(
                                onClick = viewModel::openVisualNovel,
                                shape = RoundedCornerShape(50),
                                color = Color(0xFF7C3E4F),
                                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.75f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("top_bar_visual_novel_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = "Görsel Roman", tint = BrassGold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Görsel Roman", style = MaterialTheme.typography.labelMedium, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                }
                            }

                            Surface(
                                onClick = viewModel::openCourthouse,
                                shape = RoundedCornerShape(50),
                                color = Color(0xFF5A431B),
                                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.75f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("top_bar_courthouse_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Gavel, contentDescription = "İstanbul Adliyesi", tint = BrassGold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Adliye", style = MaterialTheme.typography.labelMedium, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                }
                            }

                             Surface(
                                 onClick = { viewModel.openPanel(ActivePanel.EXPANSION) },
                                 shape = RoundedCornerShape(50),
                                 color = Color(0xFF2E7D43),
                                 border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.75f)),
                                 modifier = Modifier
                                     .height(48.dp)
                                     .testTag("top_bar_expansion_button")
                             ) {
                                 Row(
                                     modifier = Modifier.padding(horizontal = 12.dp),
                                     verticalAlignment = Alignment.CenterVertically
                                 ) {
                                     Icon(Icons.Rounded.Business, contentDescription = "İş & Emlak", tint = BrassGold, modifier = Modifier.size(18.dp))
                                     Spacer(modifier = Modifier.width(5.dp))
                                     Text("İş & Emlak", style = MaterialTheme.typography.labelMedium, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                 }
                             }

                             Surface(
                                 onClick = { viewModel.openPanel(ActivePanel.CHARACTER_STUDIO) },
                                 shape = RoundedCornerShape(50),
                                 color = Color(0xFF4B3759),
                                 border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.8f)),
                                 modifier = Modifier
                                     .height(48.dp)
                                     .testTag("top_bar_character_studio_button")
                             ) {
                                 Row(
                                     modifier = Modifier.padding(horizontal = 12.dp),
                                     verticalAlignment = Alignment.CenterVertically
                                 ) {
                                     Icon(Icons.Rounded.Face, contentDescription = "Karakter Stüdyosu", tint = BrassGold, modifier = Modifier.size(18.dp))
                                     Spacer(modifier = Modifier.width(5.dp))
                                     Text("Stüdyo", style = MaterialTheme.typography.labelMedium, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                 }
                             }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = InkNavyDeep.copy(alpha = 0.86f),
                                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.6f)),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Home, contentDescription = null, tint = BrassGold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Ev İnşası · 360° Döndür", style = MaterialTheme.typography.labelMedium, color = ParchmentLight)
                                }
                            }
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = InkNavyDeep.copy(alpha = 0.82f),
                        border = BorderStroke(1.dp, ParchmentBorder.copy(alpha = 0.35f))
                    ) {
                        IconButton(onClick = onSignOut, modifier = Modifier.testTag("sign_out_button")) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Çıkış", tint = ParchmentLight, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // Row 2: Movement, Wall Cutaway & Camera Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isBuildMode) {
                        Surface(
                            onClick = viewModel::toggleSprint,
                            shape = RoundedCornerShape(50),
                            color = if (isSprinting) Terracotta else InkNavyDeep.copy(alpha = 0.78f),
                            border = BorderStroke(1.dp, if (isSprinting) BrassGold else ParchmentBorder.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("sprint_toggle_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.DirectionsRun, contentDescription = "Koş", tint = ParchmentLight, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isSprinting) "Koşuyor" else "Yürü / Koş", style = MaterialTheme.typography.labelSmall, color = ParchmentLight)
                            }
                        }

                        Surface(
                            onClick = viewModel::summonAndBoardTaxi,
                            shape = RoundedCornerShape(50),
                            color = InkNavyDeep.copy(alpha = 0.86f),
                            border = BorderStroke(1.dp, BrassGold),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("summon_taxi_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.LocalTaxi, contentDescription = "Taksi Çağır", tint = BrassGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Taksi Çağır", style = MaterialTheme.typography.labelSmall, color = ParchmentLight)
                            }
                        }
                    }

                    Surface(
                        onClick = viewModel::cycleWallVisibility,
                        shape = RoundedCornerShape(50),
                        color = InkNavyDeep.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, ParchmentBorder.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("wall_visibility_button")
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Layers, contentDescription = "Duvar görünümü", tint = BrassGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(wallVisibility.label, style = MaterialTheme.typography.labelSmall, color = ParchmentLight)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = InkNavyDeep.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, ParchmentBorder.copy(alpha = 0.3f))
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { viewModel.rotateCamera(-0.42f) }) {
                                Icon(Icons.Rounded.RotateLeft, contentDescription = "Sola döndür", tint = ParchmentLight, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { viewModel.rotateCamera(0.42f) }) {
                                Icon(Icons.Rounded.RotateRight, contentDescription = "Sağa döndür", tint = ParchmentLight, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { viewModel.adjustZoom(0.22f) }) {
                                Icon(Icons.Rounded.ZoomIn, contentDescription = "Yakınlaş", tint = ParchmentLight, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { viewModel.adjustZoom(-0.22f) }) {
                                Icon(Icons.Rounded.ZoomOut, contentDescription = "Uzaklaş", tint = ParchmentLight, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // Active Driving Cockpit / Ferry Deck HUD vs Normal Sims 4 Bottom HUD
        if (activePanel == ActivePanel.NONE) {
            val currentVehicleSession = activeVehicleSession
            if (currentVehicleSession != null) {
                ActiveVehicleHud(
                    session = currentVehicleSession,
                    onDriveInput = viewModel::setDriveControls,
                    onToggleHeadlights = viewModel::toggleHeadlights,
                    onToggleLaneAssist = viewModel::toggleLaneAssist,
                    onHonkOrWhistle = viewModel::honkOrWhistle,
                    onAutoDriveTo = viewModel::autoDriveToVenue,
                    onSelectFerryRoute = viewModel::selectFerryRoute,
                    onStartFerryNow = viewModel::startFerryVoyageNow,
                    onEnjoyTeaSimit = viewModel::enjoyFerryTeaAndSimit,
                    onExitVehicle = viewModel::exitVehicle,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (isBuildMode) {
                BuildBuyDock(
                    profile = profile,
                    placedFurniture = homeFurniture,
                    buildTool = buildTool,
                    selectedKind = selectedBuildKind,
                    selectedRoomPreset = selectedRoomPreset,
                    buildRotation = buildRotation,
                    selectedItem = selectedFurniture,
                    isMovingSelected = movingFurnitureId != null && movingFurnitureId == selectedFurnitureId,
                    onSelectTool = viewModel::selectBuildTool,
                    onSelectKind = viewModel::selectBuildKind,
                    onSelectRoomPreset = viewModel::selectRoomPreset,
                    onRotateBuild = viewModel::rotateBuild,
                    onStartMoveSelected = viewModel::startMovingSelectedFurniture,
                    onRotateSelectedItem = viewModel::rotateSelectedItem,
                    onStoreSelectedItem = viewModel::storeFurnitureToInventory,
                    onSellSelectedItem = viewModel::sellSelectedItem,
                    onClearSelectedItem = viewModel::clearSelectedFurniture,
                    onApplyFloor = viewModel::applyHomeFloor,
                    onApplyWall = viewModel::applyHomeWall,
                    onUpgradeHomeTier = viewModel::upgradeHomeTier,
                    onExitBuildMode = viewModel::exitBuildMode,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            } else {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (activeDrawer == HudDrawerTab.NONE) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            VirtualJoystick(onMove = viewModel::setJoystick)
                            vehiclePrompt?.let { prompt ->
                                VehicleProximityPill(
                                    prompt = prompt,
                                    onBoard = viewModel::boardVehicleById
                                )
                            }
                        }
                    } else {
                        SimsDrawerPanel(
                            tab = activeDrawer,
                            profile = profile,
                            simMood = simMood,
                            simNpcs = simNpcs,
                            inventory = inventory,
                            onClose = viewModel::closeDrawer,
                            onGoHome = viewModel::goHome,
                            onSelectCareer = viewModel::selectCareer,
                            onGoToWork = viewModel::goToWork,
                            onSelectSimForPie = { sim ->
                                viewModel.onRayPick(com.example.ui.gl.RayPickResult.PickedSim(sim))
                            },
                            onHaveChild = { sim ->
                                viewModel.interactWithNpc(sim, SimInteraction.HAVE_CHILD)
                            },
                            onUseInventoryItem = viewModel::useInventoryItem,
                            onOpenWritingDesk = { viewModel.openWritingDesk(com.example.data.model.VenueId.STUDIO, null) },
                            onOpenPublishing = { viewModel.openPanel(ActivePanel.PUBLISHING) },
                            onOpenCourthouse = viewModel::openCourthouse,
                            onSignPrenup = viewModel::signPrenupAgreement,
                            onUpgradeHomeTier = viewModel::upgradeHomeTier
                        )
                    }

                    SimsBottomControlBar(
                        profile = profile,
                        simMood = simMood,
                        simDay = simDay,
                        simMinuteOfDay = simMinuteOfDay,
                        simSpeed = simSpeed,
                        cameraMode = cameraMode,
                        activeActionLabel = activeActionLabel,
                        activeDrawer = activeDrawer,
                        onToggleDrawer = viewModel::toggleDrawer,
                        onCycleSpeed = viewModel::cycleSimSpeed,
                        onCycleCameraMode = viewModel::cycleCameraMode
                    )
                }
            }

            // World Ray-Picked Pie Action Card
            worldTapTarget?.let { target ->
                SimsPieActionCard(
                    target = target,
                    profile = profile,
                    onDismiss = viewModel::dismissTapTarget,
                    onUseFurniture = viewModel::useFurniture,
                    onEditFurnitureInBuild = { item -> viewModel.enterBuildMode(item.id) },
                    onStoreFurniture = viewModel::storeFurnitureToInventory,
                    onSimInteraction = viewModel::interactWithNpc,
                    onVenueInteract = viewModel::walkToVenueAndUse,
                    onPetCat = viewModel::petCat,
                    onBoardVehicle = { vehicle -> viewModel.boardVehicleById(vehicle.id) },
                    onSwimInPool = viewModel::swimInPool,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 20.dp)
                )
            }

            val pendingIncome by viewModel.pendingBulkIncome.collectAsStateWithLifecycle()
            if (activePanel == ActivePanel.NONE && activeVehicleSession == null && pendingIncome > 0L) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 20.dp, bottom = 120.dp)
                ) {
                    Surface(
                        onClick = viewModel::collectAllPendingIncome,
                        shape = RoundedCornerShape(50),
                        color = BrassGold,
                        border = BorderStroke(1.5.dp, InkNavy),
                        shadowElevation = 8.dp,
                        modifier = Modifier.testTag("fab_collect_all_income")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Business, contentDescription = null, tint = InkNavy, modifier = Modifier.size(20.dp))
                            Text("Hepsini Topla (₺$pendingIncome)", style = MaterialTheme.typography.labelLarge, color = InkNavy, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Toast notification
        AnimatedVisibility(
            visible = toast != null && activePanel == ActivePanel.NONE,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 118.dp, start = 20.dp, end = 20.dp)
        ) {
            toast?.let { t ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = parseHexColor(t.accentHex, InkNavy).copy(alpha = 0.94f),
                    shadowElevation = 6.dp
                ) {
                    Text(
                        text = t.text,
                        color = ParchmentLight,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                    )
                }
            }
        }

        // Optional Deep Overlay Panels (Writing Desk, Publishing, Social, Showcase, Jeweler)
        when (activePanel) {
            ActivePanel.WRITING_DESK -> {
                activeManuscript?.let { ms ->
                    WritingDeskOverlay(
                        venue = activeDeskVenue,
                        manuscript = ms,
                        backgroundBonus = viewModel.backgroundQualityBonus(profile.background),
                        onTypingPulse = { },
                        onSaveText = viewModel::saveManuscriptText,
                        onStandUp = viewModel::standUpFromDesk,
                        onOpenPublishing = { viewModel.openPanel(ActivePanel.PUBLISHING) },
                        moodBonusPct = moodBonusPct,
                        moodBonusLabel = moodBonusLabel
                    )
                }
            }
            ActivePanel.PUBLISHING -> {
                PublishingSheet(
                    money = profile.money,
                    manuscripts = manuscripts,
                    initialTab = 0,
                    onClose = viewModel::closePanel,
                    onCreateDraft = viewModel::createNewDraft,
                    onOpenWritingDesk = { ms -> viewModel.openWritingDesk(activeDeskVenue, ms) },
                    onSubmitToPublisher = viewModel::submitToPublisher,
                    onStartSelfPublish = viewModel::startSelfPublish,
                    onAdvanceStage = viewModel::advanceManuscriptStage,
                    onFastForwardStage = viewModel::fastForwardManuscriptStage,
                    onCompleteRevision = viewModel::completeManuscriptRevision,
                    onHostSigning = viewModel::hostBookSigningEvent,
                    onCollectRoyalty = viewModel::collectRoyaltyPayout,
                    onOrderReprint = viewModel::orderReprint,
                    onSignAuthor = viewModel::signAuthor
                )
            }
            ActivePanel.SOCIAL -> {
                SocialSheet(
                    profile = profile,
                    onlinePlayers = onlinePlayers,
                    chatMessages = chatMessages,
                    socialEvents = socialEvents,
                    isCloudConnected = viewModel.isCloudConnected,
                    lanEndpoint = lanEndpoint,
                    lanPeerCount = lanPeerCount,
                    onConnectManualPeer = viewModel::connectManualLanPeer,
                    onClose = viewModel::closePanel,
                    onSendChat = viewModel::sendChat,
                    onSendFriendRequest = viewModel::sendFriendRequest,
                    onBuyCoffee = viewModel::buyCoffeeFor,
                    onSendMarriageProposal = viewModel::sendMarriageProposal,
                    onRespondEvent = viewModel::respondToSocialEvent
                )
            }
            ActivePanel.SHOWCASE -> {
                ShowcaseSheet(books = showcaseBooks, onClose = viewModel::closePanel)
            }
            ActivePanel.WORLD_MAP -> {
                IstanbulDistrictMapSheet(
                    venues = DistrictVenue.entries,
                    money = profile.money,
                    onClose = viewModel::closePanel,
                    onWalkTo = { venue ->
                        viewModel.closePanel()
                        viewModel.walkToVenueAndUse(venue)
                    },
                    onFastTravel = { venue ->
                        viewModel.closePanel()
                        viewModel.travelToVenue(venue)
                    }
                )
            }
            ActivePanel.PUBLISHER_MEETING -> {
                publisherMeeting?.let { meeting ->
                    PublisherMeetingSheet(
                        meeting = meeting,
                        manuscripts = manuscripts,
                        writerName = profile.penName.ifBlank { profile.fullName },
                        onClose = viewModel::closePanel,
                        onSelectManuscript = viewModel::selectMeetingManuscript,
                        onSelectContractYears = viewModel::selectMeetingContractYears,
                        onAnswerChoice = viewModel::answerMeetingChoice,
                        onAcceptRevision = viewModel::acceptRevisionOffer,
                        onFinalizeDeal = viewModel::finalizePublisherDeal,
                        onOpenWritingDesk = { viewModel.openWritingDesk(activeDeskVenue, null) }
                    )
                }
            }
            ActivePanel.COURTHOUSE -> {
                courthouseSession?.let { session ->
                    CourthouseSheet(
                        profile = profile,
                        session = session,
                        onClose = viewModel::closePanel,
                        onSelectCase = viewModel::selectCourtCase,
                        onAdvanceStage = viewModel::advanceTrialStage,
                        onInspectEvidence = viewModel::inspectCourtEvidence,
                        onAskQuestion = viewModel::askWitnessQuestion,
                        onHireLawyer = viewModel::hireCourtLawyer,
                        onSubmitVerdict = viewModel::submitCourtVerdict,
                        onNextCase = viewModel::nextCourtCase,
                        onSignPrenup = viewModel::signPrenupAgreement
                    )
                }
            }
            ActivePanel.HOSPITAL -> {
                HospitalSheet(
                    profile = profile,
                    onClose = viewModel::closePanel,
                    onTreatStandard = { viewModel.treatAtHospital(false) },
                    onTreatVip = { viewModel.treatAtHospital(true) }
                )
            }
            ActivePanel.PHARMACY -> {
                PharmacySheet(
                    profile = profile,
                    onClose = viewModel::closePanel,
                    onBuyItem = viewModel::buyPharmacyItem
                )
            }
            ActivePanel.CINEMA -> {
                CinemaSheet(
                    profile = profile,
                    onClose = viewModel::closePanel,
                    onWatchMovie = viewModel::watchCinemaMovie
                )
            }
            ActivePanel.VISUAL_NOVEL -> {
                VisualNovelSheet(
                    state = visualNovelState,
                    profile = profile,
                    onClose = viewModel::closePanel,
                    onSelectStory = viewModel::selectVnStory,
                    onChooseOption = viewModel::chooseVnOption,
                    onRestart = viewModel::resetVnStory
                )
            }
            ActivePanel.EXPANSION -> {
                val gameSeason by viewModel.gameSeason.collectAsStateWithLifecycle()
                val ownedRealEstate by viewModel.ownedRealEstate.collectAsStateWithLifecycle()
                val ownedVehicles by viewModel.ownedVehicles.collectAsStateWithLifecycle()
                val ownedBusinesses by viewModel.ownedBusinesses.collectAsStateWithLifecycle()
                val pendingIncome by viewModel.pendingBulkIncome.collectAsStateWithLifecycle()
                ExpansionSheet(
                    viewModel = viewModel,
                    season = gameSeason,
                    ownedRealEstate = ownedRealEstate,
                    ownedVehicles = ownedVehicles,
                    ownedBusinesses = ownedBusinesses,
                    pendingIncome = pendingIncome,
                    onClose = viewModel::closePanel
                )
            }
            ActivePanel.CHARACTER_STUDIO -> {
                CharacterCreatorScreen(
                    currentUserId = profile.userId,
                    initialDisplayName = profile.fullName,
                    isSaving = isSavingCharacter,
                    errorText = creatorError,
                    onCreateProfile = viewModel::saveEditedCharacter,
                    editingProfile = profile,
                    isEditMode = true,
                    savedCharacters = savedCharacters,
                    onCancelEdit = viewModel::closePanel,
                    onSwitchCharacter = viewModel::switchCharacterSlot,
                    onCreateNewSlot = viewModel::createNewCharacterSlot,
                    onDeleteCharacterSlot = viewModel::deleteCharacterSlot
                )
            }
            ActivePanel.JEWELER -> Unit
            ActivePanel.NONE -> Unit
        }

        offlineSummary?.let { summary ->
            OfflineWelcomeDialog(summary = summary, onDismiss = viewModel::dismissOfflineSummary)
        }
    }
}

@Composable
private fun VirtualJoystick(
    onMove: (Float, Float) -> Unit
) {
    var knob by remember { mutableStateOf(Offset.Zero) }
    val maxRadius = with(LocalDensity.current) { 28.dp.toPx() }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(96.dp)
            .clip(CircleShape)
            .background(InkNavyDeep.copy(alpha = 0.56f))
            .border(1.5.dp, BrassGold.copy(alpha = 0.6f), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        knob = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knob = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val next = knob + dragAmount
                        val len = hypot(next.x, next.y)
                        knob = if (len > maxRadius) next * (maxRadius / len) else next
                        onMove(knob.x / maxRadius, knob.y / maxRadius)
                    }
                )
            }
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(knob.x.roundToInt(), knob.y.roundToInt()) }
                .size(40.dp)
                .clip(CircleShape)
                .background(ParchmentLight.copy(alpha = 0.94f))
                .border(2.dp, Terracotta, CircleShape)
        )
    }
}
