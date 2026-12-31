package com.example.ui.creator

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.BodyFrame
import com.example.data.model.ClothingPreference
import com.example.data.model.EYE_COLORS
import com.example.data.model.FACIAL_HAIR_STYLES
import com.example.data.model.GenderIdentity
import com.example.data.model.HAIR_COLORS
import com.example.data.model.HAIR_STYLES
import com.example.data.model.LiteraryBackground
import com.example.data.model.OUTFIT_COLORS
import com.example.data.model.OUTFIT_STYLES
import com.example.data.model.PlayerProfile
import com.example.data.model.SKIN_TONES
import com.example.data.model.SimAspiration
import com.example.data.model.SimCareer
import com.example.data.model.SimTrait
import com.example.ui.gl.CharacterCreatorGLView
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

@Composable
fun CharacterCreatorScreen(
    currentUserId: String,
    initialDisplayName: String,
    initialGender: GenderIdentity = GenderIdentity.WOMAN,
    isSaving: Boolean,
    errorText: String?,
    onCreateProfile: (PlayerProfile) -> Unit
) {
    val isInitialMan = initialGender == GenderIdentity.MAN
    val defaultName = when {
        initialDisplayName.isNotBlank() && initialDisplayName != "Yazar" -> initialDisplayName.take(40)
        isInitialMan -> "Kerem Kaya"
        else -> "Elif Yılmaz"
    }
    var fullName by remember(initialDisplayName, initialGender) { mutableStateOf(defaultName) }
    var penName by remember(fullName) { mutableStateOf(fullName.split(" ").firstOrNull().orEmpty().ifBlank { if (isInitialMan) "Kerem" else "Elif" }) }
    var gender by remember(initialGender) { mutableStateOf(initialGender) }
    var bodyFrame by remember(initialGender) {
        mutableStateOf(
            when (initialGender) {
                GenderIdentity.MAN -> BodyFrame.MASCULINE
                GenderIdentity.NON_BINARY, GenderIdentity.FLUID -> BodyFrame.ANDROGYNOUS
                GenderIdentity.WOMAN -> BodyFrame.FEMININE
            }
        )
    }
    var clothingPreference by remember(initialGender) {
        mutableStateOf(
            when (initialGender) {
                GenderIdentity.MAN -> ClothingPreference.MASCULINE
                GenderIdentity.WOMAN -> ClothingPreference.FEMININE
                else -> ClothingPreference.EVERYTHING
            }
        )
    }
    var facialHair by remember(initialGender) { mutableStateOf(if (isInitialMan) "STUBBLE" else "NONE") }

    var background by remember { mutableStateOf(LiteraryBackground.ROMANCI) }
    var aspiration by remember { mutableStateOf(SimAspiration.SOULMATE) }
    var career by remember { mutableStateOf(SimCareer.WRITER) }
    var selectedTraits by remember {
        mutableStateOf(listOf(SimTrait.CREATIVE, SimTrait.SOCIAL_BUTTERFLY, SimTrait.ROMANTIC))
    }

    var skinTone by remember { mutableStateOf(SKIN_TONES[1]) }
    var hairStyle by remember(initialGender) { mutableStateOf(if (isInitialMan) "FADE" else "WAVY") }
    var hairColor by remember { mutableStateOf(HAIR_COLORS[1]) }
    var eyeColor by remember { mutableStateOf(EYE_COLORS[2]) }
    var outfitStyle by remember(initialGender) { mutableStateOf(if (isInitialMan) "BLAZER" else "TRENCH") }
    var outfitColor by remember(initialGender) { mutableStateOf(if (isInitialMan) OUTFIT_COLORS[2] else OUTFIT_COLORS[0]) }
    var glassesOn by remember { mutableStateOf(false) }

    // 3D Anatomical Body & Face Sliders
    var bodyHeight by remember(initialGender) { mutableFloatStateOf(if (isInitialMan) 1.04f else 0.98f) }
    var bodyBuild by remember { mutableFloatStateOf(1.0f) }
    var shoulderWidth by remember(initialGender) { mutableFloatStateOf(if (isInitialMan) 1.08f else 0.96f) }
    var faceRoundness by remember(initialGender) { mutableFloatStateOf(if (isInitialMan) 0.96f else 1.02f) }
    var closeupFace by remember { mutableStateOf(false) }

    val appearance = remember(
        skinTone, hairStyle, hairColor, eyeColor, outfitStyle, outfitColor,
        glassesOn, bodyHeight, bodyBuild, shoulderWidth, faceRoundness,
        bodyFrame, facialHair
    ) {
        SimAppearanceParams(
            skinTone = skinTone,
            hairStyle = hairStyle,
            hairColor = hairColor,
            eyeColor = eyeColor,
            outfitStyle = outfitStyle,
            outfitColor = outfitColor,
            glassesOn = glassesOn,
            bodyHeight = bodyHeight,
            bodyBuild = bodyBuild,
            shoulderWidth = shoulderWidth,
            faceRoundness = faceRoundness,
            genderFrame = bodyFrame.name,
            facialHair = facialHair
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ParchmentLight)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Real OpenGL ES 3D Character Studio Preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(275.dp)
        ) {
            CharacterCreatorGLView(
                appearance = appearance,
                closeupFace = closeupFace,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
            ) {
                Text(
                    text = "3D Sim Stüdyosu",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = InkNavy
                )
                Text(
                    text = "Beden, yüz, kişilik ve hayatını tasarla.",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkNavy.copy(alpha = 0.78f)
                )
            }

            // Face Closeup vs Full Body camera toggle
            Surface(
                onClick = { closeupFace = !closeupFace },
                shape = RoundedCornerShape(50),
                color = InkNavy.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.7f)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
                    .height(48.dp)
                    .testTag("creator_camera_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (closeupFace) Icons.Rounded.AccessibilityNew else Icons.Rounded.Face,
                        contentDescription = null,
                        tint = BrassGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (closeupFace) "Tam Boy" else "Yüz Yakın",
                        style = MaterialTheme.typography.labelMedium,
                        color = ParchmentLight
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = InkNavy.copy(alpha = 0.78f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Icon(Icons.Rounded.RotateRight, contentDescription = null, tint = BrassGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("360° döndürmek için karakteri sürükle", style = MaterialTheme.typography.labelSmall, color = ParchmentLight)
                }
            }
        }

        // Scrollable Customization Form
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { if (it.length <= 50) fullName = it },
                    label = { Text("Ad Soyad") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("creator_full_name")
                )
                OutlinedTextField(
                    value = penName,
                    onValueChange = { if (it.length <= 50) penName = it },
                    label = { Text("Görünen Ad") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("creator_pen_name")
                )
            }

            // Gender Identity & Expression (The Sims 4 style diversity)
            SectionTitle("Cinsiyet Kimliği")
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                GenderIdentity.entries.forEach { g ->
                    val isSel = gender == g
                    FilterChip(
                        selected = isSel,
                        onClick = {
                            gender = g
                            when (g) {
                                GenderIdentity.WOMAN -> {
                                    bodyFrame = BodyFrame.FEMININE
                                    clothingPreference = ClothingPreference.FEMININE
                                    if (hairStyle in setOf("SHORT", "FADE")) hairStyle = "WAVY"
                                    if (outfitStyle in setOf("BLAZER", "VEST", "SPORT")) outfitStyle = "TRENCH"
                                    if (outfitColor.equals(OUTFIT_COLORS[2], ignoreCase = true)) outfitColor = OUTFIT_COLORS[0]
                                    facialHair = "NONE"
                                    bodyHeight = 0.98f
                                    shoulderWidth = 0.96f
                                    faceRoundness = 1.02f
                                    if (fullName == "Kerem Kaya" || fullName == "Yazar") {
                                        fullName = "Elif Yılmaz"
                                        penName = "Elif"
                                    }
                                }
                                GenderIdentity.MAN -> {
                                    bodyFrame = BodyFrame.MASCULINE
                                    clothingPreference = ClothingPreference.MASCULINE
                                    if (hairStyle in setOf("WAVY", "LONG", "BUN", "BOB", "PONYTAIL")) hairStyle = "FADE"
                                    if (outfitStyle in setOf("TRENCH", "DRESS", "BOHEMIAN")) outfitStyle = "BLAZER"
                                    if (outfitColor.equals(OUTFIT_COLORS[0], ignoreCase = true)) outfitColor = OUTFIT_COLORS[2]
                                    if (facialHair == "NONE") facialHair = "STUBBLE"
                                    bodyHeight = 1.04f
                                    shoulderWidth = 1.08f
                                    faceRoundness = 0.96f
                                    if (fullName == "Elif Yılmaz" || fullName == "Yazar") {
                                        fullName = "Kerem Kaya"
                                        penName = "Kerem"
                                    }
                                }
                                GenderIdentity.NON_BINARY, GenderIdentity.FLUID -> {
                                    bodyFrame = BodyFrame.ANDROGYNOUS
                                    clothingPreference = ClothingPreference.EVERYTHING
                                    facialHair = "NONE"
                                    bodyHeight = 1.0f
                                    shoulderWidth = 1.0f
                                    faceRoundness = 1.0f
                                }
                            }
                        },
                        label = { Text("${g.icon} ${g.label}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = InkNavy,
                            selectedLabelColor = ParchmentLight
                        ),
                        modifier = Modifier.testTag("gender_chip_${g.name.lowercase()}")
                    )
                }
            }
            Text(
                text = "Zamir / Hitap: ${gender.pronoun}",
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted
            )

            SectionTitle("Fiziksel Beden Hatları")
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                BodyFrame.entries.forEach { frame ->
                    val isSel = bodyFrame == frame
                    FilterChip(
                        selected = isSel,
                        onClick = { bodyFrame = frame },
                        label = { Text(frame.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Terracotta,
                            selectedLabelColor = ParchmentLight
                        )
                    )
                }
            }
            Text(
                text = bodyFrame.desc,
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted
            )

            SectionTitle("Kıyafet Tercihi")
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                ClothingPreference.entries.forEach { pref ->
                    FilterChip(
                        selected = clothingPreference == pref,
                        onClick = { clothingPreference = pref },
                        label = { Text(pref.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MarmaraTeal,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("clothing_pref_${pref.name.lowercase()}")
                    )
                }
            }
            Text(
                text = "Tercihine göre öne çıkan stiller gösterilir, yine de tüm kıyafetleri giyebilirsin.",
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted
            )

            SectionTitle("Sakal & Bıyık")
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                FACIAL_HAIR_STYLES.forEach { (label, code) ->
                    FilterChip(
                        selected = facialHair == code,
                        onClick = { facialHair = code },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrassGold,
                            selectedLabelColor = InkNavy
                        )
                    )
                }
            }

            // 3D Body & Facial Proportions
            SectionTitle("3D Vücut & Yüz Ölçüleri")
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, ParchmentBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    MorphSlider("Boy", bodyHeight, 0.90f..1.12f) { bodyHeight = it }
                    MorphSlider("Vücut Yapısı", bodyBuild, 0.88f..1.18f) { bodyBuild = it }
                    MorphSlider("Omuz Genişliği", shoulderWidth, 0.92f..1.14f) { shoulderWidth = it }
                    MorphSlider("Yüz Hatları", faceRoundness, 0.90f..1.12f) { faceRoundness = it }
                }
            }

            // Personality Traits (Pick up to 3)
            SectionTitle("Kişilik Özellikleri (${selectedTraits.size}/3)")
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                SimTrait.entries.forEach { trait ->
                    val isSel = selectedTraits.contains(trait)
                    FilterChip(
                        selected = isSel,
                        onClick = {
                            selectedTraits = when {
                                isSel && selectedTraits.size > 1 -> selectedTraits - trait
                                !isSel && selectedTraits.size < 3 -> selectedTraits + trait
                                !isSel -> selectedTraits.drop(1) + trait
                                else -> selectedTraits
                            }
                        },
                        label = { Text(trait.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = parseHexColor(trait.hex, ModaSage),
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
            Text(
                text = selectedTraits.joinToString(" • ") { "${it.label}: ${it.description}" },
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted
            )

            // Life Aspiration & Career
            SectionTitle("Hayat Amacı & Başlangıç Kariyeri")
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                SimAspiration.entries.forEach { asp ->
                    val isSel = aspiration == asp
                    Surface(
                        onClick = { aspiration = asp },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSel) Terracotta.copy(alpha = 0.12f) else SurfaceWhite,
                        border = BorderStroke(if (isSel) 2.dp else 1.dp, if (isSel) Terracotta else ParchmentBorder),
                        modifier = Modifier.width(190.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(asp.label, style = MaterialTheme.typography.titleSmall, color = InkNavy)
                            Text(asp.subtitle, style = MaterialTheme.typography.labelSmall, color = InkMuted, maxLines = 2)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(asp.bonusHint, style = MaterialTheme.typography.labelSmall, color = Terracotta, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                SimCareer.entries.forEach { c ->
                    val isSel = career == c
                    FilterChip(
                        selected = isSel,
                        onClick = { career = c },
                        label = { Text("${c.title} (${c.baseSalary}₺)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MarmaraTeal,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            // Appearance Swatches
            SectionTitle("Ten Rengi")
            ColorSwatchRow(SKIN_TONES, skinTone) { skinTone = it }

            SectionTitle("Saç Stili")
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                HAIR_STYLES.forEach { (label, code) ->
                    FilterChip(
                        selected = hairStyle == code,
                        onClick = { hairStyle = code },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = InkNavy,
                            selectedLabelColor = ParchmentLight
                        )
                    )
                }
            }

            SectionTitle("Saç Rengi")
            ColorSwatchRow(HAIR_COLORS, hairColor) { hairColor = it }

            SectionTitle("Göz Rengi")
            ColorSwatchRow(EYE_COLORS, eyeColor) { eyeColor = it }

            SectionTitle("Kıyafet Stili")
            val orderedOutfits = remember(clothingPreference) {
                when (clothingPreference) {
                    ClothingPreference.FEMININE -> {
                        val pref = setOf("DRESS", "BOHEMIAN", "TRENCH", "CASUAL")
                        OUTFIT_STYLES.sortedBy { if (it.second in pref) 0 else 1 }
                    }
                    ClothingPreference.MASCULINE -> {
                        val pref = setOf("VEST", "BLAZER", "CASUAL", "SPORT")
                        OUTFIT_STYLES.sortedBy { if (it.second in pref) 0 else 1 }
                    }
                    ClothingPreference.EVERYTHING -> OUTFIT_STYLES
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                orderedOutfits.forEach { (label, code) ->
                    FilterChip(
                        selected = outfitStyle == code,
                        onClick = { outfitStyle = code },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Terracotta,
                            selectedLabelColor = ParchmentLight
                        )
                    )
                }
            }

            SectionTitle("Kıyafet Rengi")
            ColorSwatchRow(OUTFIT_COLORS, outfitColor) { outfitColor = it }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, ParchmentBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Pirinç Çerçeve Gözlük", style = MaterialTheme.typography.titleSmall, color = InkNavy)
                        Text("Karakter yüzünde 3D gözlük takar", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                    }
                    Switch(checked = glassesOn, onCheckedChange = { glassesOn = it })
                }
            }

            if (errorText != null) {
                Text(
                    text = errorText,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
        }

        // Bottom CTA
        Surface(
            color = ParchmentWarm,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = {
                        val profile = PlayerProfile(
                            userId = currentUserId,
                            fullName = fullName.trim().ifBlank { "Elif Yılmaz" },
                            penName = penName.trim().ifBlank { fullName.trim().ifBlank { "Elif" } },
                            gender = gender.name,
                            bodyFrame = bodyFrame.name,
                            clothingPreference = clothingPreference.name,
                            facialHair = facialHair,
                            background = background.name,
                            aspiration = aspiration.name,
                            personalityTraits = selectedTraits.joinToString(",") { it.name },
                            careerId = career.name,
                            careerLevel = 1,
                            money = background.startMoney,
                            hunger = 90,
                            energy = 94,
                            inspiration = 84,
                            hygiene = 90,
                            funNeed = 82,
                            socialNeed = 80,
                            reputation = background.startReputation,
                            readers = 30,
                            posX = 0.0,
                            posZ = 5.5,
                            facing = 0.0,
                            bodyHeight = bodyHeight,
                            bodyBuild = bodyBuild,
                            shoulderWidth = shoulderWidth,
                            faceRoundness = faceRoundness,
                            skinTone = skinTone,
                            hairStyle = hairStyle,
                            hairColor = hairColor,
                            eyeColor = eyeColor,
                            outfitStyle = outfitStyle,
                            outfitColor = outfitColor,
                            glassesOn = glassesOn
                        )
                        onCreateProfile(profile)
                    },
                    enabled = !isSaving && fullName.isNotBlank() && penName.isNotBlank(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .height(54.dp)
                        .testTag("start_game_button")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = SurfaceWhite,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Text(
                            text = "3D Yaşamı Başlat",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                    }
                }
            }
        }
    }
}

@Composable
private fun MorphSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = InkNavy, modifier = Modifier.width(106.dp))
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = Terracotta, activeTrackColor = Terracotta),
            modifier = Modifier.weight(1f)
        )
        Text("${((value - 1f) * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = InkMuted, modifier = Modifier.width(38.dp))
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = InkNavy,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun ColorSwatchRow(
    colors: List<String>,
    selectedHex: String,
    onSelect: (String) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        colors.forEach { hex ->
            val selected = hex.equals(selectedHex, ignoreCase = true)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(parseHexColor(hex))
                    .border(
                        width = if (selected) 3.dp else 1.5.dp,
                        color = if (selected) InkNavy else ParchmentBorder,
                        shape = CircleShape
                    )
                    .clickable { onSelect(hex) }
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Seçili",
                        tint = if (hex.startsWith("#F") || hex.startsWith("#E")) InkNavy else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
