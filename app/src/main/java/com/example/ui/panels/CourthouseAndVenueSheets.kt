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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CourtCaseChoice
import com.example.data.model.CourthouseSessionState
import com.example.data.model.PlayerProfile
import com.example.data.model.SimCareer
import com.example.ui.theme.BrassGold
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta

@Composable
fun CourthouseSheet(
    profile: PlayerProfile,
    session: CourthouseSessionState,
    onClose: () -> Unit,
    onSubmitVerdict: (CourtCaseChoice) -> Unit,
    onNextCase: () -> Unit,
    onSignPrenup: () -> Unit
) {
    BackHandler { onClose() }
    val isJudge = profile.careerEnum() == SimCareer.JUDGE
    val activeCase = session.currentCase

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InkNavyDeep.copy(alpha = 0.72f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ParchmentLight,
            border = BorderStroke(1.5.dp, BrassGold),
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 580.dp)
                .testTag("courthouse_sheet")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Gavel, contentDescription = null, tint = Color(0xFF8C6B32), modifier = Modifier.size(24.dp))
                        Column {
                            Text("İstanbul Adliyesi · Duruşma", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = InkNavy)
                            Text(
                                text = "${if (isJudge) "Hakim Kürsüsü (Tam Yetki & Ödül)" else "Misafir Gözlemci / Hukukçu"} · ${session.casesSolved} Dava Karara Bağlandı",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted
                            )
                        }
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("courthouse_close_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = InkNavy)
                    }
                }

                // Prenup / Marriage Property Separation Section
                if (profile.spouseName.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = InkNavy,
                        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.Balance, contentDescription = null, tint = BrassGold, modifier = Modifier.size(18.dp))
                                    Text("Mal Ayrılığı Sözleşmesi (TMK m.242)", style = MaterialTheme.typography.titleSmall, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                }
                                if (profile.prenupSigned) {
                                    Icon(Icons.Rounded.VerifiedUser, contentDescription = "Onaylı", tint = ModaSage, modifier = Modifier.size(18.dp))
                                }
                            }
                            Text(
                                text = "Kendi Varlığın: ${profile.money} ₺ · Eşin (${profile.spouseName}) Varlığı: ${profile.spouseMoney} ₺",
                                style = MaterialTheme.typography.labelMedium,
                                color = BrassGold
                            )
                            if (profile.prenupSigned) {
                                Text(
                                    text = "Noter onaylı Mal Ayrılığı Sözleşmesi yürürlükte. Eşinin varlığı ve kendi birikimin birbirinden ayrı güvence altında.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF9DE6B8)
                                )
                            } else {
                                val feeText = if (isJudge) "Ücretsiz (Hakim)" else "650 ₺ Harç"
                                Button(
                                    onClick = onSignPrenup,
                                    colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = InkNavyDeep),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("courthouse_sign_prenup_button")
                                ) {
                                    Text("Mal Ayrılığı Sözleşmesini İmzala ($feeText)", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Active Court Case Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, ParchmentBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(activeCase.category, style = MaterialTheme.typography.labelMedium, color = Terracotta, fontWeight = FontWeight.Bold)
                            Text("Dosya No: ${activeCase.docketNumber}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        }
                        Text(activeCase.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = InkNavy)
                        Text("Davacı: ${activeCase.plaintiff}  •  Davalı: ${activeCase.defendant}", style = MaterialTheme.typography.labelMedium, color = MarmaraTeal)
                        Text(activeCase.summary, style = MaterialTheme.typography.bodyMedium, color = InkNavy)

                        HorizontalDivider(color = ParchmentBorder)
                        Text("Sunulan Deliller:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = InkNavy)
                        activeCase.evidenceList.forEach { ev ->
                            Text("• $ev", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                        }
                    }
                }

                // Verdict Feedback or Choices
                val feedback = session.verdictFeedback
                if (feedback != null && session.selectedChoice != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (session.selectedChoice.isFairVerdict) ModaSage.copy(alpha = 0.18f) else BrassGold.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, if (session.selectedChoice.isFairVerdict) ModaSage else BrassGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = InkNavy, modifier = Modifier.size(18.dp))
                                Text("Karar Mühürlendi: ${session.selectedChoice.label}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = InkNavy)
                            }
                            Text(feedback, style = MaterialTheme.typography.bodySmall, color = InkNavy)
                            Button(
                                onClick = onNextCase,
                                colors = ButtonDefaults.buttonColors(containerColor = InkNavy),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("courthouse_next_case_button")
                            ) {
                                Text("Sıradaki Dava Dosyasını Aç", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    Text("Kürsü Kararını Seç:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = InkNavy)
                    activeCase.choices.forEach { choice ->
                        val displayReward = if (isJudge) choice.rewardMoney else (choice.rewardMoney * 0.55f).toLong().coerceAtLeast(350L)
                        OutlinedButton(
                            onClick = { onSubmitVerdict(choice) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, InkNavy.copy(alpha = 0.65f)),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceWhite, contentColor = InkNavy),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .testTag("court_choice_${choice.id}")
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(choice.label, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("+${displayReward} ₺", fontWeight = FontWeight.Bold, color = ModaSage, fontSize = 12.sp)
                                }
                                Text(choice.summary, fontSize = 11.sp, color = InkMuted, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HospitalSheet(
    profile: PlayerProfile,
    onClose: () -> Unit,
    onTreatStandard: () -> Unit,
    onTreatVip: () -> Unit
) {
    BackHandler { onClose() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InkNavyDeep.copy(alpha = 0.70f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ParchmentLight,
            border = BorderStroke(1.5.dp, Color(0xFFD64545)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 500.dp)
                .testTag("hospital_sheet")
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.LocalHospital, contentDescription = null, tint = Color(0xFFD64545), modifier = Modifier.size(26.dp))
                        Column {
                            Text("Moda Hastanesi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = InkNavy)
                            Text("Bütçe: ${profile.money} ₺ · Enerji %${profile.energy} · Hijyen %${profile.hygiene}", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        }
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("hospital_close_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = InkNavy)
                    }
                }

                VenueServiceCard(
                    title = "Genel Doktor Muayenesi & Serum",
                    subtitle = "+48 Enerji, +30 Hijyen · Hızlı toparlanma",
                    priceLabel = "160 ₺",
                    btnColor = MarmaraTeal,
                    tag = "hospital_standard_btn",
                    onClick = onTreatStandard
                )
                VenueServiceCard(
                    title = "VIP Check-Up & Tam Yenilenme",
                    subtitle = "Açlık, Enerji ve Hijyen %100 doldurulur!",
                    priceLabel = "420 ₺",
                    btnColor = Color(0xFFD64545),
                    tag = "hospital_vip_btn",
                    onClick = onTreatVip
                )
            }
        }
    }
}

@Composable
fun PharmacySheet(
    profile: PlayerProfile,
    onClose: () -> Unit,
    onBuyItem: (String) -> Unit
) {
    BackHandler { onClose() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InkNavyDeep.copy(alpha = 0.70f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = ParchmentLight,
            border = BorderStroke(1.5.dp, Color(0xFF2E8B57)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 500.dp)
                .testTag("pharmacy_sheet")
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Medication, contentDescription = null, tint = Color(0xFF2E8B57), modifier = Modifier.size(26.dp))
                        Column {
                            Text("Moda Eczanesi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = InkNavy)
                            Text("Bütçe: ${profile.money} ₺ · Vitamin & bakım ürünleri", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        }
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("pharmacy_close_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = InkNavy)
                    }
                }

                VenueServiceCard(
                    title = "Yazar Multivitamin Kompleksi",
                    subtitle = "+34 Enerji, +18 İlham · Zihin açıklığı",
                    priceLabel = "110 ₺",
                    btnColor = Color(0xFF2E8B57),
                    tag = "pharmacy_vitamin_btn",
                    onClick = { onBuyItem("vitamin") }
                )
                VenueServiceCard(
                    title = "İstanbul Kolonya & Hijyen Seti",
                    subtitle = "Hijyen %100 yenilenir · Ferah kokulu",
                    priceLabel = "95 ₺",
                    btnColor = MarmaraTeal,
                    tag = "pharmacy_hygiene_btn",
                    onClick = { onBuyItem("hygiene_kit") }
                )
                VenueServiceCard(
                    title = "Bağışıklık & Enerji Şurubu",
                    subtitle = "+45 Enerji, +16 Açlık",
                    priceLabel = "145 ₺",
                    btnColor = Terracotta,
                    tag = "pharmacy_syrup_btn",
                    onClick = { onBuyItem("syrup") }
                )
            }
        }
    }
}

@Composable
fun CinemaSheet(
    profile: PlayerProfile,
    onClose: () -> Unit,
    onWatchMovie: (title: String, genre: String, buyPopcorn: Boolean) -> Unit
) {
    BackHandler { onClose() }
    var buyPopcorn by remember { mutableStateOf(true) }
    val movies = remember {
        listOf(
            Triple("Boğaz'da Son Vapur", "Romantik Dram", "20:00 Seansı"),
            Triple("Adliye Gölgesinde", "Polisiye & Hukuk", "21:15 Seansı"),
            Triple("Piksel Şövalyeleri", "Espor Belgeseli", "22:30 Seansı")
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InkNavyDeep.copy(alpha = 0.72f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = InkNavyDeep,
            border = BorderStroke(1.5.dp, BrassGold),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .testTag("cinema_sheet")
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Movie, contentDescription = null, tint = Color(0xFFE86F82), modifier = Modifier.size(26.dp))
                        Column {
                            Text("Moda Sineması", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ParchmentLight)
                            Text("Bütçe: ${profile.money} ₺ · +Eğlence & +28 İlham", style = MaterialTheme.typography.labelSmall, color = BrassGold)
                        }
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("cinema_close_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = ParchmentLight)
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = buyPopcorn,
                        onCheckedChange = { buyPopcorn = it },
                        colors = CheckboxDefaults.colors(checkedColor = BrassGold, checkmarkColor = InkNavyDeep)
                    )
                    Text("Büyük boy patlamış mısır ekle (+65 ₺, +24 Açlık)", style = MaterialTheme.typography.bodySmall, color = ParchmentLight)
                }

                val ticketCost = 150L + if (buyPopcorn) 65L else 0L
                movies.forEach { (title, genre, timeLabel) ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = InkNavy,
                        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ParchmentLight)
                                Text("$genre · $timeLabel", style = MaterialTheme.typography.labelSmall, color = BrassGold)
                            }
                            Button(
                                onClick = { onWatchMovie(title, genre, buyPopcorn) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8F2438)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("cinema_watch_${title.take(6)}")
                            ) {
                                Text("İzle ($ticketCost₺)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VenueServiceCard(
    title: String,
    subtitle: String,
    priceLabel: String,
    btnColor: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, ParchmentBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = InkNavy)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = InkMuted)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = btnColor),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag(tag)
            ) {
                Text(priceLabel, fontWeight = FontWeight.Bold)
            }
        }
    }
}
