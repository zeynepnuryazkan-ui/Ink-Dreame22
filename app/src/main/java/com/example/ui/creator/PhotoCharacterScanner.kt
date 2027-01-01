package com.example.ui.creator

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.BodyFrame
import com.example.data.model.EXTENDED_EYE_COLORS
import com.example.data.model.EXTENDED_HAIR_COLORS
import com.example.data.model.EXTENDED_OUTFIT_COLORS
import com.example.data.model.EXTENDED_SKIN_TONES
import com.example.data.model.GenderIdentity
import com.example.data.model.LIP_COLORS
import com.example.ui.gl.SimAppearanceParams
import com.example.ui.theme.BrassGold
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta
import com.example.ui.world.parseHexColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Result of on-device facial feature, tone, and accessory scanning.
 */
data class ScannedPhotoFeatures(
    val skinToneHex: String,
    val skinToneLabel: String,
    val hairColorHex: String,
    val hairColorLabel: String,
    val estimatedHairStyle: String,
    val hairStyleLabel: String,
    val eyeColorHex: String,
    val eyeColorLabel: String,
    val lipColorHex: String,
    val outfitColorHex: String,
    val outfitColorLabel: String,
    val glassesDetected: Boolean,
    val facialHairType: String,
    val facialHairLabel: String,
    val faceRoundness: Float,
    val estimatedGender: GenderIdentity,
    val summary: String
)

/**
 * On-device perceptual color distance calculation.
 */
private fun perceptualColorDistance(rgb1: Int, rgb2: Int): Double {
    val r1 = (rgb1 shr 16) and 0xFF
    val g1 = (rgb1 shr 8) and 0xFF
    val b1 = rgb1 and 0xFF
    val r2 = (rgb2 shr 16) and 0xFF
    val g2 = (rgb2 shr 8) and 0xFF
    val b2 = rgb2 and 0xFF

    val rMean = (r1 + r2) / 2.0
    val deltaR = (r1 - r2).toDouble()
    val deltaG = (g1 - g2).toDouble()
    val deltaB = (b1 - b2).toDouble()

    // Redmean color difference metric
    val weightR = 2.0 + rMean / 256.0
    val weightG = 4.0
    val weightB = 2.0 + (255.0 - rMean) / 256.0
    return weightR * deltaR * deltaR + weightG * deltaG * deltaG + weightB * deltaB * deltaB
}

private fun parseColorInt(hex: String): Int {
    val clean = hex.removePrefix("#")
    val rgb = clean.toLongOrNull(16) ?: 0L
    return rgb.toInt()
}

/**
 * Analyzes on-device bitmap pixels without cloud upload to generate character likeness.
 */
fun analyzePhotoToFeatures(sourceBitmap: Bitmap): ScannedPhotoFeatures {
    // Downscale for consistent and rapid on-device processing
    val targetSize = 256
    val scaled = if (sourceBitmap.width > targetSize || sourceBitmap.height > targetSize) {
        val aspect = sourceBitmap.width.toFloat() / sourceBitmap.height.toFloat()
        val (tw, th) = if (aspect >= 1f) targetSize to (targetSize / aspect).toInt()
        else (targetSize * aspect).toInt() to targetSize
        Bitmap.createScaledBitmap(sourceBitmap, maxOf(32, tw), maxOf(32, th), true)
    } else {
        sourceBitmap
    }

    val width = scaled.width
    val height = scaled.height

    // 1. Skin tone sampling (Central face area: 35%..65% X, 32%..56% Y)
    var skinR = 0L
    var skinG = 0L
    var skinB = 0L
    var skinCount = 0

    val skinStartX = (width * 0.35f).toInt()
    val skinEndX = (width * 0.65f).toInt()
    val skinStartY = (height * 0.32f).toInt()
    val skinEndY = (height * 0.56f).toInt()

    for (y in skinStartY..skinEndY.coerceAtMost(height - 1)) {
        for (x in skinStartX..skinEndX.coerceAtMost(width - 1)) {
            val pixel = scaled.getPixel(x, y)
            val r = (pixel shr 16) and 0xFF
            val g = (pixel shr 8) and 0xFF
            val b = pixel and 0xFF
            // Exclude extreme glares or deep shadows
            val lum = 0.299 * r + 0.587 * g + 0.114 * b
            if (lum in 35.0..245.0 && r >= g && g >= b - 15) {
                skinR += r
                skinG += g
                skinB += b
                skinCount++
            }
        }
    }

    val avgSkinInt = if (skinCount > 0) {
        val ar = (skinR / skinCount).toInt()
        val ag = (skinG / skinCount).toInt()
        val ab = (skinB / skinCount).toInt()
        (ar shl 16) or (ag shl 8) or ab
    } else {
        0xE4B490
    }

    // Match closest skin tone
    val skinLabels = mapOf(
        "#F6DFD2" to "Porselen Açık Fildişi",
        "#F2CCB4" to "Sıcak Şeftali Açık",
        "#E4B490" to "Açık Buğday / Doğal",
        "#D1976E" to "Altın Karamel Buğday",
        "#B67850" to "Sıcak Bronz",
        "#8D5538" to "Derin Bronz Esmer",
        "#5E3824" to "Koyu Espresso"
    )
    var closestSkin = EXTENDED_SKIN_TONES.first()
    var minSkinDist = Double.MAX_VALUE
    for (tone in EXTENDED_SKIN_TONES) {
        val dist = perceptualColorDistance(avgSkinInt, parseColorInt(tone))
        if (dist < minSkinDist) {
            minSkinDist = dist
            closestSkin = tone
        }
    }

    // 2. Hair Color sampling (Top crown 20%..80% X, 5%..20% Y)
    var hairR = 0L
    var hairG = 0L
    var hairB = 0L
    var hairCount = 0

    val hairStartX = (width * 0.20f).toInt()
    val hairEndX = (width * 0.80f).toInt()
    val hairStartY = (height * 0.05f).toInt()
    val hairEndY = (height * 0.22f).toInt()

    for (y in hairStartY..hairEndY.coerceAtMost(height - 1)) {
        for (x in hairStartX..hairEndX.coerceAtMost(width - 1)) {
            val pixel = scaled.getPixel(x, y)
            val r = (pixel shr 16) and 0xFF
            val g = (pixel shr 8) and 0xFF
            val b = pixel and 0xFF
            val lum = 0.299 * r + 0.587 * g + 0.114 * b
            if (lum < 235.0) { // skip pure white studio backgrounds
                hairR += r
                hairG += g
                hairB += b
                hairCount++
            }
        }
    }

    val avgHairInt = if (hairCount > 0) {
        val ar = (hairR / hairCount).toInt()
        val ag = (hairG / hairCount).toInt()
        val ab = (hairB / hairCount).toInt()
        (ar shl 16) or (ag shl 8) or ab
    } else {
        0x35231B
    }

    val hairLabels = mapOf(
        "#4A1F23" to "Kızıl Kestane / Bordo",
        "#1B1717" to "Gece Siyahı",
        "#35231B" to "Espresso Kahve",
        "#6B432A" to "Sıcak Kestane",
        "#8E3A2E" to "Bakır Kızıl",
        "#C49354" to "Bal Sarısı",
        "#DFD2BA" to "Platin Sarı",
        "#7C7D82" to "Küllü Gümüş Gri"
    )

    var closestHair = EXTENDED_HAIR_COLORS.first()
    var minHairDist = Double.MAX_VALUE
    for (tone in EXTENDED_HAIR_COLORS) {
        val dist = perceptualColorDistance(avgHairInt, parseColorInt(tone))
        if (dist < minHairDist) {
            minHairDist = dist
            closestHair = tone
        }
    }

    // 3. Hair length / style heuristic: check hair presence on side temples
    var leftHairPresence = 0
    val templeYStart = (height * 0.28f).toInt()
    val templeYEnd = (height * 0.55f).toInt()
    for (y in templeYStart..templeYEnd.coerceAtMost(height - 1)) {
        val pixel = scaled.getPixel((width * 0.15f).toInt(), y)
        val r = (pixel shr 16) and 0xFF
        val g = (pixel shr 8) and 0xFF
        val b = pixel and 0xFF
        val lum = 0.299 * r + 0.587 * g + 0.114 * b
        if (lum < 160.0) leftHairPresence++
    }
    val (estimatedHairStyle, hairStyleLabel) = when {
        leftHairPresence > (templeYEnd - templeYStart) * 0.60 -> "WAVY" to "Dalgalı / Uzun Hacimli"
        leftHairPresence > (templeYEnd - templeYStart) * 0.35 -> "BOB" to "Küt / Omuz Hizasında"
        else -> "FADE" to "Kısa / Modern Fade"
    }

    // 4. Eye Color sampling (Iris band: 30%..70% X, 35%..43% Y)
    var eyeR = 0L
    var eyeG = 0L
    var eyeB = 0L
    var eyeCount = 0

    val eyeStartY = (height * 0.35f).toInt()
    val eyeEndY = (height * 0.43f).toInt()
    for (y in eyeStartY..eyeEndY.coerceAtMost(height - 1)) {
        for (x in (width * 0.30f).toInt()..(width * 0.70f).toInt().coerceAtMost(width - 1)) {
            val pixel = scaled.getPixel(x, y)
            val r = (pixel shr 16) and 0xFF
            val g = (pixel shr 8) and 0xFF
            val b = pixel and 0xFF
            val lum = 0.299 * r + 0.587 * g + 0.114 * b
            // Iris is darker than skin, but not pure black eyebrow
            if (lum in 30.0..140.0) {
                eyeR += r
                eyeG += g
                eyeB += b
                eyeCount++
            }
        }
    }

    val avgEyeInt = if (eyeCount > 0) {
        val ar = (eyeR / eyeCount).toInt()
        val ag = (eyeG / eyeCount).toInt()
        val ab = (eyeB / eyeCount).toInt()
        (ar shl 16) or (ag shl 8) or ab
    } else {
        0x523E28
    }

    val eyeLabels = mapOf(
        "#523E28" to "Sıcak Ela",
        "#3B2D22" to "Koyu Kahve",
        "#2F6E5D" to "Zümrüt Yeşili",
        "#3B6B9B" to "Okyanus Mavisi",
        "#6B7C88" to "Duman Grisi",
        "#221C1A" to "Obsidyen Siyah"
    )

    var closestEye = EXTENDED_EYE_COLORS.first()
    var minEyeDist = Double.MAX_VALUE
    for (tone in EXTENDED_EYE_COLORS) {
        val dist = perceptualColorDistance(avgEyeInt, parseColorInt(tone))
        if (dist < minEyeDist) {
            minEyeDist = dist
            closestEye = tone
        }
    }

    // 5. Glasses Detection: check bridge horizontal edge gradient (44%..56% X, 36%..42% Y)
    var bridgeEdges = 0
    val bridgeStartX = (width * 0.44f).toInt()
    val bridgeEndX = (width * 0.56f).toInt()
    val bridgeStartY = (height * 0.36f).toInt()
    val bridgeEndY = (height * 0.42f).toInt()
    for (y in bridgeStartY..bridgeEndY.coerceAtMost(height - 2)) {
        for (x in bridgeStartX..bridgeEndX.coerceAtMost(width - 2)) {
            val p1 = scaled.getPixel(x, y)
            val p2 = scaled.getPixel(x + 1, y)
            val lum1 = 0.299 * ((p1 shr 16) and 0xFF) + 0.587 * ((p1 shr 8) and 0xFF) + 0.114 * (p1 and 0xFF)
            val lum2 = 0.299 * ((p2 shr 16) and 0xFF) + 0.587 * ((p2 shr 8) and 0xFF) + 0.114 * (p2 and 0xFF)
            if (kotlin.math.abs(lum1 - lum2) > 42.0) {
                bridgeEdges++
            }
        }
    }
    val glassesDetected = bridgeEdges > 18

    // 6. Facial Hair detection: compare chin/jaw (68%..82% Y) luminance against cheeks
    var chinLumSum = 0.0
    var chinCount = 0
    val chinStartY = (height * 0.68f).toInt()
    val chinEndY = (height * 0.82f).toInt()
    for (y in chinStartY..chinEndY.coerceAtMost(height - 1)) {
        for (x in (width * 0.38f).toInt()..(width * 0.62f).toInt().coerceAtMost(width - 1)) {
            val pixel = scaled.getPixel(x, y)
            val r = (pixel shr 16) and 0xFF
            val g = (pixel shr 8) and 0xFF
            val b = pixel and 0xFF
            chinLumSum += 0.299 * r + 0.587 * g + 0.114 * b
            chinCount++
        }
    }
    val avgSkinLum = if (skinCount > 0) {
        val ar = (skinR / skinCount).toDouble()
        val ag = (skinG / skinCount).toDouble()
        val ab = (skinB / skinCount).toDouble()
        0.299 * ar + 0.587 * ag + 0.114 * ab
    } else 150.0

    val avgChinLum = if (chinCount > 0) chinLumSum / chinCount else avgSkinLum
    val chinRatio = if (avgSkinLum > 10.0) avgChinLum / avgSkinLum else 1.0

    val (facialHairType, facialHairLabel) = when {
        chinRatio < 0.60 -> "FULL_BEARD" to "Gür Sakal"
        chinRatio < 0.78 -> "STUBBLE" to "Kirli Sakal"
        else -> "NONE" to "Sakalsız"
    }

    // 7. Lip Color sampling (42%..58% X, 60%..67% Y)
    var lipR = 0L
    var lipG = 0L
    var lipB = 0L
    var lipCount = 0
    val lipStartY = (height * 0.60f).toInt()
    val lipEndY = (height * 0.67f).toInt()
    for (y in lipStartY..lipEndY.coerceAtMost(height - 1)) {
        for (x in (width * 0.42f).toInt()..(width * 0.58f).toInt().coerceAtMost(width - 1)) {
            val pixel = scaled.getPixel(x, y)
            val r = (pixel shr 16) and 0xFF
            val g = (pixel shr 8) and 0xFF
            val b = pixel and 0xFF
            if (r > g + 10) {
                lipR += r
                lipG += g
                lipB += b
                lipCount++
            }
        }
    }
    val avgLipInt = if (lipCount > 0) {
        val ar = (lipR / lipCount).toInt()
        val ag = (lipG / lipCount).toInt()
        val ab = (lipB / lipCount).toInt()
        (ar shl 16) or (ag shl 8) or ab
    } else 0x7A2E2E

    var closestLip = LIP_COLORS.first()
    var minLipDist = Double.MAX_VALUE
    for (tone in LIP_COLORS) {
        val dist = perceptualColorDistance(avgLipInt, parseColorInt(tone))
        if (dist < minLipDist) {
            minLipDist = dist
            closestLip = tone
        }
    }

    // 8. Outfit Color sampling (Bottom 15% of photo)
    var outR = 0L
    var outG = 0L
    var outB = 0L
    var outCount = 0
    val outStartY = (height * 0.85f).toInt()
    for (y in outStartY until height) {
        for (x in (width * 0.20f).toInt()..(width * 0.80f).toInt().coerceAtMost(width - 1)) {
            val pixel = scaled.getPixel(x, y)
            outR += (pixel shr 16) and 0xFF
            outG += (pixel shr 8) and 0xFF
            outB += pixel and 0xFF
            outCount++
        }
    }
    val avgOutInt = if (outCount > 0) {
        val ar = (outR / outCount).toInt()
        val ag = (outG / outCount).toInt()
        val ab = (outB / outCount).toInt()
        (ar shl 16) or (ag shl 8) or ab
    } else 0x3B3E31

    val outfitLabels = mapOf(
        "#3B3E31" to "Haki Antrasit Örgü",
        "#EAE5DD" to "Yumuşak Fildişi",
        "#2D3B4E" to "Yıkanmış İndigo Denim",
        "#A84A35" to "Kadıköy Pişmiş Toprak",
        "#2F6E7E" to "Marmara Turkuazı",
        "#1E2D3D" to "Gece Mavisi",
        "#4F6F61" to "Moda Adaçayı",
        "#7A4A5C" to "Mürdüm Şarabı",
        "#1D1D22" to "Klasik Siyah"
    )

    var closestOutfit = EXTENDED_OUTFIT_COLORS.first()
    var minOutfitDist = Double.MAX_VALUE
    for (tone in EXTENDED_OUTFIT_COLORS) {
        val dist = perceptualColorDistance(avgOutInt, parseColorInt(tone))
        if (dist < minOutfitDist) {
            minOutfitDist = dist
            closestOutfit = tone
        }
    }

    // 9. Gender heuristic: presence of facial hair strongly correlates with masculine frame,
    // otherwise if hair is long/wavy and no facial hair -> feminine frame
    val estimatedGender = when {
        facialHairType != "NONE" -> GenderIdentity.MAN
        estimatedHairStyle in setOf("WAVY", "LONG", "BOB") -> GenderIdentity.WOMAN
        else -> GenderIdentity.NON_BINARY
    }

    val faceRoundness = if (facialHairType != "NONE") 0.96f else 1.02f

    return ScannedPhotoFeatures(
        skinToneHex = closestSkin,
        skinToneLabel = skinLabels[closestSkin] ?: "Doğal Ten",
        hairColorHex = closestHair,
        hairColorLabel = hairLabels[closestHair] ?: "Doğal Saç",
        estimatedHairStyle = estimatedHairStyle,
        hairStyleLabel = hairStyleLabel,
        eyeColorHex = closestEye,
        eyeColorLabel = eyeLabels[closestEye] ?: "Doğal Göz",
        lipColorHex = closestLip,
        outfitColorHex = closestOutfit,
        outfitColorLabel = outfitLabels[closestOutfit] ?: "Özel Ton",
        glassesDetected = glassesDetected,
        facialHairType = facialHairType,
        facialHairLabel = facialHairLabel,
        faceRoundness = faceRoundness,
        estimatedGender = estimatedGender,
        summary = "${skinLabels[closestSkin]} ten, ${hairLabels[closestHair]} saç ve ${eyeLabels[closestEye]} göz tonu tespit edildi."
    )
}

/**
 * Interactive Photo & Camera Scanner Card for Character Creator Studio.
 */
@Composable
fun PhotoCharacterScannerCard(
    currentAppear: SimAppearanceParams,
    onApplyFeatures: (SimAppearanceParams, GenderIdentity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var scannedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var scannedFeatures by remember { mutableStateOf<ScannedPhotoFeatures?>(null) }
    var isAnalyzing by remember { mutableStateOf(false) }
    var appliedSuccess by remember { mutableStateOf(false) }

    fun processBitmap(bitmap: Bitmap) {
        isAnalyzing = true
        appliedSuccess = false
        scannedBitmap = bitmap
        coroutineScope.launch {
            val features = withContext(Dispatchers.Default) {
                analyzePhotoToFeatures(bitmap)
            }
            scannedFeatures = features
            isAnalyzing = false
        }
    }

    // Zero-permission Android Photo Picker for Gallery selection
    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val options = BitmapFactory.Options().apply { inSampleSize = 2 }
                val bmp = BitmapFactory.decodeStream(inputStream, null, options)
                inputStream?.close()
                if (bmp != null) {
                    processBitmap(bmp)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Camera selfie snapshot launcher
    val takeSelfieLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp: Bitmap? ->
        if (bmp != null) {
            processBitmap(bmp)
        }
    }

    // Runtime CAMERA permission launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            takeSelfieLauncher.launch(null)
        } else {
            // Fallback to gallery photo picker gracefully if camera denied
            galleryPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.5.dp, BrassGold.copy(alpha = 0.85f)),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Terracotta.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = null,
                        tint = Terracotta,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Fotoğraftan 3D Karakter Tara",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkNavy
                    )
                    Text(
                        text = "Selfie çek veya galeriden yükle; yüzün 3D Sim modeline aktarılsın",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted
                    )
                }
            }

            // Action Buttons: Camera and Gallery
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        val hasCam = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasCam) {
                            takeSelfieLauncher.launch(null)
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = InkNavy),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("camera_scan_button")
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = ParchmentLight, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Selfie Çek", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        galleryPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, InkNavy),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("gallery_scan_button")
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = InkNavy, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Galeriden Seç", style = MaterialTheme.typography.labelMedium, color = InkNavy, fontWeight = FontWeight.Bold)
                }
            }

            // Analysis in progress
            if (isAnalyzing) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Terracotta,
                        strokeWidth = 2.5.dp
                    )
                    Text(
                        text = "Yüz hatları ve renk tonları taranıyor...",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkNavy
                    )
                }
            }

            // Results breakdown
            AnimatedVisibility(
                visible = scannedFeatures != null && !isAnalyzing,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                val feats = scannedFeatures ?: return@AnimatedVisibility
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ParchmentWarm, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        scannedBitmap?.let { bmp ->
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Taranan Fotoğraf",
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.5.dp, BrassGold, RoundedCornerShape(10.dp))
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BrassGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Tespit Edilen Profil",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = InkNavy
                                )
                            }
                            Text(
                                text = feats.summary,
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted
                            )
                        }
                    }

                    // Feature Pill Grid
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FeatureSwatchPill(label = "Ten", hex = feats.skinToneHex, sub = feats.skinToneLabel, modifier = Modifier.weight(1f))
                        FeatureSwatchPill(label = "Saç", hex = feats.hairColorHex, sub = feats.hairColorLabel, modifier = Modifier.weight(1f))
                        FeatureSwatchPill(label = "Göz", hex = feats.eyeColorHex, sub = feats.eyeColorLabel, modifier = Modifier.weight(1f))
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FeatureTextPill(
                            label = "Gözlük",
                            value = if (feats.glassesDetected) "Var 👓" else "Yok",
                            modifier = Modifier.weight(1f)
                        )
                        FeatureTextPill(
                            label = "Sakal/Bıyık",
                            value = feats.facialHairLabel,
                            modifier = Modifier.weight(1f)
                        )
                        FeatureTextPill(
                            label = "Stil",
                            value = feats.hairStyleLabel,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Apply Button
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Button(
                            onClick = {
                                val updatedAppear = currentAppear.copy(
                                    skinTone = feats.skinToneHex,
                                    hairColor = feats.hairColorHex,
                                    hairStyle = feats.estimatedHairStyle,
                                    eyeColor = feats.eyeColorHex,
                                    glassesOn = feats.glassesDetected,
                                    facialHair = feats.facialHairType,
                                    faceRoundness = feats.faceRoundness,
                                    lipColor = feats.lipColorHex,
                                    outfitColor = feats.outfitColorHex,
                                    genderFrame = if (feats.estimatedGender == GenderIdentity.MAN) BodyFrame.MASCULINE.name
                                    else if (feats.estimatedGender == GenderIdentity.WOMAN) BodyFrame.FEMININE.name
                                    else BodyFrame.ANDROGYNOUS.name
                                )
                                onApplyFeatures(updatedAppear, feats.estimatedGender)
                                appliedSuccess = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("apply_scanned_photo_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ParchmentLight, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "3D Karaktere Uygula",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IconButton(
                            onClick = {
                                scannedBitmap = null
                                scannedFeatures = null
                                appliedSuccess = false
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Sıfırla", tint = InkNavy)
                        }
                    }

                    if (appliedSuccess) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MarmaraTeal, modifier = Modifier.size(18.dp))
                            Text(
                                text = "3D modelin canlı olarak güncellendi! Yukarıdan döndürerek incele.",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MarmaraTeal
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureSwatchPill(
    label: String,
    hex: String,
    sub: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, ParchmentBorder),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(parseHexColor(hex, ModaSage))
                    .border(1.dp, InkNavy.copy(alpha = 0.2f), CircleShape)
            )
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = InkNavy)
                Text(sub, style = MaterialTheme.typography.labelSmall, color = InkMuted, maxLines = 1)
            }
        }
    }
}

@Composable
private fun FeatureTextPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, ParchmentBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(6.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = InkMuted)
            Text(
                value,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = InkNavy,
                maxLines = 1
            )
        }
    }
}
