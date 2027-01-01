package com.example.ui.panels

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.EmojiFoodBeverage
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.DistrictVenue
import com.example.data.model.InventoryCategory
import com.example.data.model.PlayerProfile
import com.example.ui.theme.BrassGold
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ModaSage
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Terracotta
import com.example.ui.world.parseHexColor

enum class VenueSpecialAction {
    NONE,
    OPEN_WRITING_DESK_CAFE,
    OPEN_WRITING_DESK_LIBRARY,
    BOARD_FERRY,
    GO_TO_WORK
}

data class VenueInteriorAction(
    val id: String,
    val category: String,
    val title: String,
    val description: String,
    val buttonLabel: String,
    val cost: Long,
    val icon: ImageVector,
    val accentHex: String,
    val feedbackText: String,
    val hungerDelta: Int = 0,
    val energyDelta: Int = 0,
    val inspirationDelta: Int = 0,
    val hygieneDelta: Int = 0,
    val funDelta: Int = 0,
    val socialDelta: Int = 0,
    val reputationDelta: Int = 0,
    val inventoryCategory: InventoryCategory? = null,
    val inventoryTitle: String? = null,
    val specialAction: VenueSpecialAction = VenueSpecialAction.NONE
) {
    fun statBadges(): List<Pair<String, Color>> = buildList {
        if (hungerDelta != 0) add("${if (hungerDelta > 0) "+" else ""}$hungerDelta Açlık" to Color(0xFFB56E22))
        if (energyDelta != 0) add("${if (energyDelta > 0) "+" else ""}$energyDelta Enerji" to Color(0xFF2E7D43))
        if (inspirationDelta != 0) add("${if (inspirationDelta > 0) "+" else ""}$inspirationDelta İlham" to Color(0xFF7C3E4F))
        if (hygieneDelta != 0) add("${if (hygieneDelta > 0) "+" else ""}$hygieneDelta Hijyen" to MarmaraTeal)
        if (funDelta != 0) add("${if (funDelta > 0) "+" else ""}$funDelta Eğlence" to Color(0xFF3B6B9B))
        if (socialDelta != 0) add("${if (socialDelta > 0) "+" else ""}$socialDelta Sosyal" to Terracotta)
        if (reputationDelta != 0) add("${if (reputationDelta > 0) "+" else ""}$reputationDelta İtibar" to Color(0xFF8C6B32))
        if (inventoryTitle != null) add("Envantere Eklenir" to InkNavy)
    }
}

data class VenueInteriorSpec(
    val venue: DistrictVenue,
    val headerTitle: String,
    val ambianceSubtitle: String,
    val staffName: String,
    val staffRole: String,
    val greetingQuote: String,
    val accentHex: String,
    val headerIcon: ImageVector,
    val actions: List<VenueInteriorAction>
)

fun buildVenueInteriorSpec(venue: DistrictVenue): VenueInteriorSpec = when (venue) {
    DistrictVenue.CAFE -> VenueInteriorSpec(
        venue = venue,
        headerTitle = "Moda Kafe İç Mekânı",
        ambianceSubtitle = "Taze çekilmiş espresso kokusu, ahşap masalar ve hafif caz plakları",
        staffName = "Barista Kerem",
        staffRole = "Baş Barista",
        greetingQuote = "Hoş geldin! Bugün köpüklü bir Türk kahvesi mi, yoksa pencere kenarında yeni bir bölüm yazmak için latte mi istersin?",
        accentHex = "#A84A35",
        headerIcon = Icons.Rounded.LocalCafe,
        actions = listOf(
            VenueInteriorAction(
                id = "cafe_turkish_coffee",
                category = "Çay & Kahve",
                title = "Geleneksel Türk Kahvesi",
                description = "Bakır cezvede köz tadında pişmiş kahve, lokum ve soğuk su eşliğinde",
                buttonLabel = "Sipariş Ver",
                cost = 55L,
                icon = Icons.Rounded.Coffee,
                accentHex = "#6F3B27",
                feedbackText = "Barista Kerem köpüklü Türk kahveni güllü lokumla masana getirdi. Mis gibi koku ilhamını tazeledi!",
                energyDelta = 20,
                inspirationDelta = 16,
                socialDelta = 8
            ),
            VenueInteriorAction(
                id = "cafe_rize_tea",
                category = "Çay & Kahve",
                title = "İnce Belli Rize Çayı",
                description = "Yeni demlenmiş, tavşan kanı sıcacık siyah çay",
                buttonLabel = "Çay Söyle",
                cost = 30L,
                icon = Icons.Rounded.EmojiFoodBeverage,
                accentHex = "#A84A35",
                feedbackText = "İnce belli bardakta sıcak çayından ilk yudumu aldın; yorgunluğun bir anda hafifledi.",
                energyDelta = 12,
                funDelta = 10,
                inspirationDelta = 8
            ),
            VenueInteriorAction(
                id = "cafe_flat_white",
                category = "Çay & Kahve",
                title = "Flat White / Cortado",
                description = "Çift shot Etiyopya çekirdeği ve kadifemsi süt köpüğü",
                buttonLabel = "Hazırlat",
                cost = 78L,
                icon = Icons.Rounded.LocalCafe,
                accentHex = "#8A5229",
                feedbackText = "Latte art yapılmış yoğun kahveni yudumlarken zihnin berraklaştı.",
                energyDelta = 28,
                inspirationDelta = 12
            ),
            VenueInteriorAction(
                id = "cafe_herbal_tea",
                category = "Çay & Kahve",
                title = "Ihlamur & Adaçayı Demlemesi",
                description = "Boğazı yumuşatan, sakinleştirici doğal bitki çayı",
                buttonLabel = "Demlet",
                cost = 48L,
                icon = Icons.Rounded.EmojiFoodBeverage,
                accentHex = "#4F6F61",
                feedbackText = "Tarçınlı ıhlamur kokusu ruhunu dinlendirdi; kendini daha ferah hissediyorsun.",
                energyDelta = 14,
                hygieneDelta = 8,
                funDelta = 12
            ),
            VenueInteriorAction(
                id = "cafe_croissant",
                category = "Fırın & Tatlı",
                title = "Tereyağlı Kruvasan & Reçel",
                description = "Fırından yeni çıkmış çıtır kruvasan, çilek reçeli ve tereyağı",
                buttonLabel = "Ye",
                cost = 85L,
                icon = Icons.Rounded.BakeryDining,
                accentHex = "#C99A4E",
                feedbackText = "Sıcak tereyağlı kruvasan nefis! Kahvenin yanında günün en güzel molası oldu.",
                hungerDelta = 34,
                energyDelta = 10,
                funDelta = 12
            ),
            VenueInteriorAction(
                id = "cafe_cheesecake",
                category = "Fırın & Tatlı",
                title = "San Sebastian Cheesecake",
                description = "Karabuk üstlü, akışkan içli dilim ve sıcak çikolata sosu",
                buttonLabel = "Tatlı Al",
                cost = 115L,
                icon = Icons.Rounded.BakeryDining,
                accentHex = "#7C3E4F",
                feedbackText = "İlk kaşıkta mutluluk hormonu tavan yaptı! Keyfin yerine geldi.",
                hungerDelta = 26,
                funDelta = 24,
                inspirationDelta = 10
            ),
            VenueInteriorAction(
                id = "cafe_toast",
                category = "Fırın & Tatlı",
                title = "Avokadolu Ekşi Maya Tost",
                description = "Izgara ekşi maya ekmek, poşe yumurta ve taze yeşillik",
                buttonLabel = "Sipariş Ver",
                cost = 120L,
                icon = Icons.Rounded.BakeryDining,
                accentHex = "#4F6F61",
                feedbackText = "Doyurucu ve sağlıklı tabağını bitirdin; çalışmaya hazırsın!",
                hungerDelta = 44,
                energyDelta = 16
            ),
            VenueInteriorAction(
                id = "cafe_chat",
                category = "Masa & Edebiyat",
                title = "Barista & Müdavimlerle Sohbet",
                description = "Mahalle dedikoduları, yeni kitap önerileri ve sıcak muhabbet",
                buttonLabel = "Sohbete Katıl",
                cost = 0L,
                icon = Icons.Rounded.Forum,
                accentHex = "#2F6E7E",
                feedbackText = "Kerem ve yan masadaki okurlarla koyu bir İstanbul muhabbeti ettin.",
                socialDelta = 28,
                funDelta = 16,
                inspirationDelta = 10
            ),
            VenueInteriorAction(
                id = "cafe_music",
                category = "Masa & Edebiyat",
                title = "Plak Köşesinde Dinlen",
                description = "Eski Türkçe caz ve akustik plaklarla kafa boşalt",
                buttonLabel = "Dinle",
                cost = 0L,
                icon = Icons.Rounded.MusicNote,
                accentHex = "#3B6B9B",
                feedbackText = "Pikaptan yükselen melodiler kafandaki tüm stresi alıp götürdü.",
                funDelta = 22,
                inspirationDelta = 18
            ),
            VenueInteriorAction(
                id = "cafe_write_window",
                category = "Masa & Edebiyat",
                title = "Pencere Kenarında Yaz",
                description = "Kafe masasına kurulup kitabına devam et (+%12 ilham bonusu)",
                buttonLabel = "Masaya Geç",
                cost = 0L,
                icon = Icons.Rounded.AutoStories,
                accentHex = "#A84A35",
                feedbackText = "Kahve eşliğinde yazı masası açıldı.",
                specialAction = VenueSpecialAction.OPEN_WRITING_DESK_CAFE
            )
        )
    )

    DistrictVenue.TEA_GARDEN -> VenueInteriorSpec(
        venue = venue,
        headerTitle = "Moda Çay Bahçesi",
        ambianceSubtitle = "Marmara'ya nazır çınar gölgesi, semaver dumanı ve martı sesleri",
        staffName = "Rıza Usta",
        staffRole = "Çay Ocağı Ustası",
        greetingQuote = "Deniz esiyor, semaver yeni fokurdadı! İki ince belliyle beraber çıtır simit de bırakayım mı?",
        accentHex = "#2F6E7E",
        headerIcon = Icons.Rounded.EmojiFoodBeverage,
        actions = listOf(
            VenueInteriorAction(
                id = "tea_semaver",
                category = "Semaver & Çay",
                title = "Bakır Semaverde Çay",
                description = "Masaya kurulan közde demli semaver ile bol bardak keyfi",
                buttonLabel = "Semaver Söyle",
                cost = 95L,
                icon = Icons.Rounded.EmojiFoodBeverage,
                accentHex = "#A84A35",
                feedbackText = "Rıza Usta sıcak semaveri masana koydu; deniz havasında çay üstüne çay içtin!",
                energyDelta = 24,
                socialDelta = 22,
                inspirationDelta = 24,
                funDelta = 18
            ),
            VenueInteriorAction(
                id = "tea_single",
                category = "Semaver & Çay",
                title = "Tek İnce Belli Çay",
                description = "Hızlı, ekonomik ve sıcak demli çay",
                buttonLabel = "İç",
                cost = 25L,
                icon = Icons.Rounded.EmojiFoodBeverage,
                accentHex = "#2F6E7E",
                feedbackText = "Denize karşı ince belli çayını yudumladın; huzur doldu.",
                energyDelta = 12,
                inspirationDelta = 12
            ),
            VenueInteriorAction(
                id = "tea_kusburnu",
                category = "Semaver & Çay",
                title = "Kuşburnu & Nane-Limon",
                description = "C vitamini deposu sıcak bahçe çayı",
                buttonLabel = "İç",
                cost = 40L,
                icon = Icons.Rounded.EmojiFoodBeverage,
                accentHex = "#8F2438",
                feedbackText = "Nane-limon kokusuyla boğazın ve zihnin açıldı.",
                energyDelta = 16,
                hygieneDelta = 8
            ),
            VenueInteriorAction(
                id = "tea_simit",
                category = "Bahçe Lezzetleri",
                title = "Susamlı Simit & Peynir",
                description = "Taze Kadıköy simidi, üçgen peynir ve domates-salatalık",
                buttonLabel = "Sipariş Ver",
                cost = 50L,
                icon = Icons.Rounded.BakeryDining,
                accentHex = "#C99A4E",
                feedbackText = "Çıtır simit ve peynir tam İstanbul klasiği! Karnın güzelce doydu.",
                hungerDelta = 32,
                funDelta = 10
            ),
            VenueInteriorAction(
                id = "tea_gozleme",
                category = "Bahçe Lezzetleri",
                title = "Sacda Kaşarlı Gözleme",
                description = "El açması sıcak gözleme ve köpüklü ayran",
                buttonLabel = "Sipariş Ver",
                cost = 105L,
                icon = Icons.Rounded.BakeryDining,
                accentHex = "#B56E22",
                feedbackText = "Sıcacık sac gözlemesini ayranla bitirdin; enerjin yerine geldi!",
                hungerDelta = 46,
                energyDelta = 14
            ),
            VenueInteriorAction(
                id = "tea_backgammon",
                category = "Deniz Keyfi",
                title = "Tavla & Çekirdek Keyfi",
                description = "Komşularla şenlikli bir tavla partisi çevir",
                buttonLabel = "Tavla At",
                cost = 0L,
                icon = Icons.Rounded.Forum,
                accentHex = "#4F6F61",
                feedbackText = "Düşeş üstüne düşeş attın! Tüm çay bahçesi kahkahaya boğuldu.",
                funDelta = 28,
                socialDelta = 26
            ),
            VenueInteriorAction(
                id = "tea_sea_watch",
                category = "Deniz Keyfi",
                title = "Marmara'yı Seyret",
                description = "Ufuk çizgisine ve geçen vapurlara dalarak düşün",
                buttonLabel = "Seyret",
                cost = 0L,
                icon = Icons.Rounded.DirectionsBoat,
                accentHex = "#2F6E7E",
                feedbackText = "Dalgaların ritmi yeni bir roman sahnesini kafanda canlandırdı.",
                inspirationDelta = 28,
                funDelta = 14
            )
        )
    )

    DistrictVenue.PARK -> VenueInteriorSpec(
        venue = venue,
        headerTitle = "Sahil Parkı",
        ambianceSubtitle = "Çınar ağaçları, yürüyüş parkuru, çimenler ve iyotlu deniz rüzgârı",
        staffName = "Antrenör Barış",
        staffRole = "Park Spor Rehberi",
        greetingQuote = "Hava harika! İster sahilde tempolu bir koşu yap, ister çınar altında kitabını okuyup nefeslen.",
        accentHex = "#4F6F61",
        headerIcon = Icons.Rounded.Park,
        actions = listOf(
            VenueInteriorAction(
                id = "park_jog",
                category = "Spor & Sağlık",
                title = "Sahil Boyu Tempolu Koşu",
                description = "20 dakikalık ferahlatıcı deniz kenarı parkuru",
                buttonLabel = "Koşuya Çık",
                cost = 0L,
                icon = Icons.Rounded.DirectionsRun,
                accentHex = "#4F6F61",
                feedbackText = "Rüzgârı arkana alıp sahil boyunca koştun! Kanın hızlandı, stresin uçtu.",
                energyDelta = 18,
                funDelta = 24,
                hygieneDelta = -6,
                inspirationDelta = 14
            ),
            VenueInteriorAction(
                id = "park_breathing",
                category = "Spor & Sağlık",
                title = "Açık Hava Yoga & Nefes",
                description = "Çimlerde esneme, meditasyon ve derin nefes egzersizi",
                buttonLabel = "Uygula",
                cost = 0L,
                icon = Icons.Rounded.Park,
                accentHex = "#2F6E7E",
                feedbackText = "Derin nefeslerle zihnini boşalttın; dinginlik ve yüksek odak kazandın.",
                energyDelta = 24,
                inspirationDelta = 22,
                funDelta = 14
            ),
            VenueInteriorAction(
                id = "park_read",
                category = "Dinlenme",
                title = "Çınar Altı Bankta Kitap Oku",
                description = "Kuş sesleri eşliğinde edebiyat molası ver",
                buttonLabel = "Oku",
                cost = 0L,
                icon = Icons.Rounded.MenuBook,
                accentHex = "#3A5A6B",
                feedbackText = "Ağaç gölgesinde birkaç bölüm okudun; yeni cümleler zihnine aktı.",
                inspirationDelta = 26,
                funDelta = 18
            ),
            VenueInteriorAction(
                id = "park_seagulls",
                category = "Dinlenme",
                title = "Martılara Simit Parçası At",
                description = "Sahil kayalıklarında martıları besleyip gülümse",
                buttonLabel = "Besle",
                cost = 25L,
                icon = Icons.Rounded.BakeryDining,
                accentHex = "#C99A4E",
                feedbackText = "Havada simit kapan martıları izlemek seni çocukluğuna götürdü!",
                funDelta = 30,
                socialDelta = 12
            ),
            VenueInteriorAction(
                id = "park_picnic",
                category = "Dinlenme",
                title = "Çimlerde Gün Batımı Pikniği",
                description = "Termos çay, taze meyve ve atıştırmalıklarla açık hava keyfi",
                buttonLabel = "Piknik Yap",
                cost = 70L,
                icon = Icons.Rounded.Park,
                accentHex = "#A84A35",
                feedbackText = "Gün batımında çimlere uzanıp keyifli bir piknik yaptın!",
                hungerDelta = 30,
                funDelta = 28,
                socialDelta = 18,
                inspirationDelta = 16
            )
        )
    )

    DistrictVenue.BOOKSTORE -> VenueInteriorSpec(
        venue = venue,
        headerTitle = "Sahaflar & Kütüphane",
        ambianceSubtitle = "Eski kâğıt kokusu, tavana uzanan ahşap raflar ve sessiz okuma lambaları",
        staffName = "Sahaf Necati Bey",
        staffRole = "Usta Sahaf & Kütüphaneci",
        greetingQuote = "Sessiz salonda bugün yerimiz var. İstersen nadir bir ilk baskı incele, istersen +%25 kalite bonusuyla yazmaya koyul!",
        accentHex = "#3A5A6B",
        headerIcon = Icons.Rounded.MenuBook,
        actions = listOf(
            VenueInteriorAction(
                id = "book_write_quiet",
                category = "Okuma & Araştırma",
                title = "Sessiz Salonda Yaz (+%25 Bonus)",
                description = "Ansiklopediler ve arşiv kaynaklarıyla kitabını güçlendir",
                buttonLabel = "Masaya Geç",
                cost = 0L,
                icon = Icons.Rounded.AutoStories,
                accentHex = "#3A5A6B",
                feedbackText = "Kütüphane yazı masası açıldı.",
                specialAction = VenueSpecialAction.OPEN_WRITING_DESK_LIBRARY
            ),
            VenueInteriorAction(
                id = "book_first_edition",
                category = "Okuma & Araştırma",
                title = "Nadir İlk Baskı Roman İncele",
                description = "Cam vitrinden çıkarılan eski İstanbul romanlarını oku",
                buttonLabel = "İncele",
                cost = 35L,
                icon = Icons.Rounded.MenuBook,
                accentHex = "#7C3E4F",
                feedbackText = "Sararmış sayfalardan eşsiz betimlemeler not aldın; itibarın ve ilhamın arttı!",
                inspirationDelta = 32,
                reputationDelta = 4
            ),
            VenueInteriorAction(
                id = "book_maps",
                category = "Okuma & Araştırma",
                title = "Eski İstanbul Haritalarını Araştır",
                description = "Tarihi semtleri ve eski sokak isimlerini keşfet",
                buttonLabel = "Araştır",
                cost = 0L,
                icon = Icons.Rounded.MenuBook,
                accentHex = "#2F6E7E",
                feedbackText = "Arşiv haritalarından romanın için yepyeni mekân detayları buldun.",
                inspirationDelta = 26,
                funDelta = 12
            ),
            VenueInteriorAction(
                id = "book_buy_poetry",
                category = "Satın Alma",
                title = "İkinci El Şiir Kitabı Al",
                description = "İmzalı, özel bir şiir antolojisini envanterine ekle",
                buttonLabel = "Satın Al",
                cost = 120L,
                icon = Icons.Rounded.ShoppingBag,
                accentHex = "#A84A35",
                feedbackText = "Nadir şiir kitabı çantana ve envanterine eklendi!",
                inspirationDelta = 24,
                reputationDelta = 3,
                inventoryCategory = InventoryCategory.ART,
                inventoryTitle = "Nadir İmzalı Şiir Kitabı"
            ),
            VenueInteriorAction(
                id = "book_buy_notebook",
                category = "Satın Alma",
                title = "Deri Defter & Dolma Kalem",
                description = "Usta işi el yapımı yazar defteri ve mürekkepli kalem",
                buttonLabel = "Satın Al",
                cost = 180L,
                icon = Icons.Rounded.ShoppingBag,
                accentHex = "#8C6B32",
                feedbackText = "Deri ciltli defter ve dolma kalem setin envanterine eklendi!",
                inspirationDelta = 28,
                funDelta = 16,
                inventoryCategory = InventoryCategory.ART,
                inventoryTitle = "Deri Defter & Dolma Kalem"
            )
        )
    )

    DistrictVenue.MARKET -> VenueInteriorSpec(
        venue = venue,
        headerTitle = "Tasarım & Kuyumcu Çarşısı",
        ambianceSubtitle = "Butik vitrinler, çiçek kokuları, el işçiliği takılar ve taze fırın ürünleri",
        staffName = "Zanaatkâr Aylin",
        staffRole = "Tasarım & Takı Uzmanı",
        greetingQuote = "Hoş geldin! Sevdiklerin için zarif bir hediye mi arıyorsun, yoksa eve taze bir şeyler mi alacaksın?",
        accentHex = "#C99A4E",
        headerIcon = Icons.Rounded.LocalFlorist,
        actions = listOf(
            VenueInteriorAction(
                id = "market_roses",
                category = "Çiçek & Hediye",
                title = "Kırmızı Gül Buketi",
                description = "Kurdeleli taze çiçek buketi — sevgili/eşe hediye et",
                buttonLabel = "Satın Al",
                cost = 160L,
                icon = Icons.Rounded.LocalFlorist,
                accentHex = "#C86475",
                feedbackText = "Mis kokulu kırmızı gül buketi envanterine eklendi!",
                socialDelta = 10,
                inventoryCategory = InventoryCategory.GIFT,
                inventoryTitle = "Kırmızı Gül Buketi"
            ),
            VenueInteriorAction(
                id = "market_ceramic",
                category = "Çiçek & Hediye",
                title = "El Yapımı Seramik Kupa",
                description = "Bahariye atölyesinden özel tasarım yazar kupası",
                buttonLabel = "Satın Al",
                cost = 135L,
                icon = Icons.Rounded.ShoppingBag,
                accentHex = "#2F6E7E",
                feedbackText = "El yapımı seramik kupa envanterine eklendi!",
                funDelta = 16,
                inventoryCategory = InventoryCategory.GIFT,
                inventoryTitle = "El Yapımı Seramik Kupa"
            ),
            VenueInteriorAction(
                id = "market_silver_ring",
                category = "Kuyumcu",
                title = "Zarif Gümüş Yüzük",
                description = "İnce işlemeli gümüş hediye yüzüğü",
                buttonLabel = "Satın Al",
                cost = 350L,
                icon = Icons.Rounded.ShoppingBag,
                accentHex = "#6B7C88",
                feedbackText = "Kadife kutulu gümüş yüzük envanterine eklendi!",
                reputationDelta = 4,
                inventoryCategory = InventoryCategory.GIFT,
                inventoryTitle = "Gümüş Yüzük"
            ),
            VenueInteriorAction(
                id = "market_diamond_ring",
                category = "Kuyumcu",
                title = "Pırlanta Söz & Evlilik Yüzüğü",
                description = "Marmara İskelesi'nde teklif etmek için göz alıcı tektaş",
                buttonLabel = "Satın Al",
                cost = 950L,
                icon = Icons.Rounded.ShoppingBag,
                accentHex = "#C99A4E",
                feedbackText = "Göz kamaştıran tektaş yüzük envanterine eklendi! Evlilik teklifine hazırsın.",
                reputationDelta = 10,
                inventoryCategory = InventoryCategory.GIFT,
                inventoryTitle = "Pırlanta Tektaş Yüzük"
            ),
            VenueInteriorAction(
                id = "market_bread",
                category = "Taze Gıda",
                title = "Ekşi Maya Ekmek & Peynir",
                description = "Günlük taze köy ekmeği ve Ezine peyniri paketi",
                buttonLabel = "Al & Tüket",
                cost = 80L,
                icon = Icons.Rounded.BakeryDining,
                accentHex = "#8A5229",
                feedbackText = "Taptaze ekmek ve peynir harika geldi; karnın doydu!",
                hungerDelta = 42,
                energyDelta = 10
            ),
            VenueInteriorAction(
                id = "market_fruits",
                category = "Taze Gıda",
                title = "Mevsim Meyveleri Sepeti",
                description = "Taze çilek, incir ve şeftali dolu vitamin sepeti",
                buttonLabel = "Al & Ye",
                cost = 65L,
                icon = Icons.Rounded.LocalFlorist,
                accentHex = "#4F6F61",
                feedbackText = "Taze meyveler seni ferahlattı; enerjin yükseldi.",
                hungerDelta = 28,
                energyDelta = 20,
                hygieneDelta = 8
            )
        )
    )

    DistrictVenue.PIER -> VenueInteriorSpec(
        venue = venue,
        headerTitle = "Marmara İskelesi",
        ambianceSubtitle = "Halat gıcırtıları, vapur düdüğü, kızaran balık ekmek kokusu ve gün batımı",
        staffName = "Kaptan Haluk",
        staffRole = "İskele & Vapur Amiri",
        greetingQuote = "İskele açık! İstersen Karaköy veya Adalar vapuruna bin, istersen büfede balık ekmek yiyip gün batımını izle.",
        accentHex = "#2F6E7E",
        headerIcon = Icons.Rounded.DirectionsBoat,
        actions = listOf(
            VenueInteriorAction(
                id = "pier_ferry",
                category = "Vapur & Deniz",
                title = "Şehir Hatları Vapuruna Bin",
                description = "Karaköy, Beşiktaş veya Büyükada seferine geç",
                buttonLabel = "Vapura Geç",
                cost = 0L,
                icon = Icons.Rounded.DirectionsBoat,
                accentHex = "#2F6E7E",
                feedbackText = "Vapur iskelesine geçiliyor...",
                specialAction = VenueSpecialAction.BOARD_FERRY
            ),
            VenueInteriorAction(
                id = "pier_fish_bread",
                category = "Vapur & Deniz",
                title = "İskele Balık Ekmek & Şalgam",
                description = "Taze ızgara uskumru, soğan-marul ve acısız şalgam",
                buttonLabel = "Sipariş Ver",
                cost = 95L,
                icon = Icons.Rounded.BakeryDining,
                accentHex = "#A84A35",
                feedbackText = "Deniz kenarında sıcacık balık ekmeğin tadı bir başka! İştahla bitirdin.",
                hungerDelta = 52,
                energyDelta = 16,
                funDelta = 14
            ),
            VenueInteriorAction(
                id = "pier_tea_simit",
                category = "Vapur & Deniz",
                title = "Vapur Çayı & Simit",
                description = "Kalkış beklerken klasik ince belli çay ve çıtır simit",
                buttonLabel = "Al",
                cost = 40L,
                icon = Icons.Rounded.EmojiFoodBeverage,
                accentHex = "#C99A4E",
                feedbackText = "Sıcak çay ve simitle vapur keyfi şahane!",
                hungerDelta = 24,
                energyDelta = 16,
                inspirationDelta = 14
            ),
            VenueInteriorAction(
                id = "pier_sunset",
                category = "Manzara",
                title = "Gün Batımını Seyret",
                description = "Kızıllığa boyanan Marmara ufkunu izle",
                buttonLabel = "Seyret",
                cost = 0L,
                icon = Icons.Rounded.DirectionsBoat,
                accentHex = "#7C3E4F",
                feedbackText = "Güneş denize batarken aklına unutulmaz bir hikâye girişi geldi!",
                inspirationDelta = 30,
                funDelta = 22
            ),
            VenueInteriorAction(
                id = "pier_photo",
                category = "Manzara",
                title = "Deniz Fenerinde Fotoğraf Çek",
                description = "İskele hatırası paylaş ve okurlarınla etkileşim kur",
                buttonLabel = "Fotoğraf Çek",
                cost = 0L,
                icon = Icons.Rounded.PhotoCamera,
                accentHex = "#1B2A38",
                feedbackText = "Harika bir Kadıköy karesi yakaladın! İtibarın ve sosyal bağın yükseldi.",
                reputationDelta = 3,
                socialDelta = 18,
                funDelta = 16
            )
        )
    )

    DistrictVenue.OFFICE, DistrictVenue.WORKPLACE -> VenueInteriorSpec(
        venue = venue,
        headerTitle = if (venue == DistrictVenue.OFFICE) "Kariyer Merkezi" else "İş & Teknoloji Plazası",
        ambianceSubtitle = "Cam cepheli çalışma katları, toplantı odaları ve hareketli ofis kantini",
        staffName = if (venue == DistrictVenue.OFFICE) "Deniz Hanım" else "Mert Bey",
        staffRole = if (venue == DistrictVenue.OFFICE) "Kariyer & İK Müdürü" else "Takım Lideri",
        greetingQuote = "Bugün verimli bir vardiya mı yapalım, yoksa önce ofis kantininde bir filtre kahveyle mola mı verelim?",
        accentHex = "#2F4E68",
        headerIcon = Icons.Rounded.Business,
        actions = listOf(
            VenueInteriorAction(
                id = "office_shift",
                category = "Mesai & Kariyer",
                title = "İşe Başla & Günlük Mesai Yap",
                description = "Aktif kariyerinde çalışarak maaş ve terfi puanı kazan",
                buttonLabel = "Çalış",
                cost = 0L,
                icon = Icons.Rounded.Work,
                accentHex = "#2F4E68",
                feedbackText = "Mesai başlatıldı!",
                specialAction = VenueSpecialAction.GO_TO_WORK
            ),
            VenueInteriorAction(
                id = "office_network",
                category = "Mesai & Kariyer",
                title = "Ekip Arkadaşlarıyla Sunum",
                description = "Fikirlerini paylaşarak iş çevreni ve itibarını güçlendir",
                buttonLabel = "Sunum Yap",
                cost = 0L,
                icon = Icons.Rounded.Forum,
                accentHex = "#2F6E7E",
                feedbackText = "Sunumun alkış aldı! Ekip içinde saygınlığın ve sosyal puanın yükseldi.",
                socialDelta = 24,
                reputationDelta = 5,
                energyDelta = -8
            ),
            VenueInteriorAction(
                id = "office_coffee",
                category = "Ofis Kantini",
                title = "Kantin Filtre Kahvesi & Poğaça",
                description = "Kısa çalışma molasında hızlı enerji takviyesi",
                buttonLabel = "Mola Ver",
                cost = 35L,
                icon = Icons.Rounded.LocalCafe,
                accentHex = "#A84A35",
                feedbackText = "Ofis kantininde sıcak kahve ve poğaça molası verip masana döndün.",
                hungerDelta = 24,
                energyDelta = 22
            ),
            VenueInteriorAction(
                id = "office_lounge",
                category = "Ofis Kantini",
                title = "Teras Dinlenme Alanı",
                description = "Boğaz manzaralı ofis terasında 10 dakika nefes al",
                buttonLabel = "Dinlen",
                cost = 0L,
                icon = Icons.Rounded.Park,
                accentHex = "#4F6F61",
                feedbackText = "Teras esintisi gözlerini ve zihnini dinlendirdi.",
                funDelta = 16,
                energyDelta = 14
            )
        )
    )

    else -> VenueInteriorSpec(
        venue = venue,
        headerTitle = venue.title,
        ambianceSubtitle = venue.subtitle,
        staffName = "Görevli",
        staffRole = venue.districtLabel,
        greetingQuote = "Hoş geldin! Mekânı inceleyebilir veya dinlenebilirsin.",
        accentHex = venue.roofHex,
        headerIcon = Icons.Rounded.Business,
        actions = listOf(
            VenueInteriorAction(
                id = "generic_explore",
                category = "Genel",
                title = "Çevreyi Keşfet",
                description = "Mekânın atmosferini inceleyip ilham topla",
                buttonLabel = "Keşfet",
                cost = 0L,
                icon = Icons.Rounded.AutoStories,
                accentHex = venue.roofHex,
                feedbackText = "Mekânda güzel vakit geçirdin ve notlar aldın.",
                inspirationDelta = 18,
                funDelta = 14
            )
        )
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VenueInteriorSheet(
    venue: DistrictVenue,
    profile: PlayerProfile,
    lastFeedback: String?,
    onPerformAction: (VenueInteriorAction) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    val spec = remember(venue) { buildVenueInteriorSpec(venue) }
    val accentColor = remember(spec.accentHex) { parseHexColor(spec.accentHex, Terracotta) }
    val categories = remember(spec) { listOf("Tümü") + spec.actions.map { it.category }.distinct() }
    var selectedCategory by remember(venue) { mutableStateOf("Tümü") }

    val filteredActions = remember(spec, selectedCategory) {
        if (selectedCategory == "Tümü") spec.actions
        else spec.actions.filter { it.category == selectedCategory }
    }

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
            shape = RoundedCornerShape(24.dp),
            color = ParchmentLight,
            border = BorderStroke(1.5.dp, accentColor),
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .heightIn(max = 680.dp)
                .testTag("venue_interior_sheet")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Atmospheric Header
                Surface(
                    color = InkNavyDeep,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(accentColor)
                                ) {
                                    Icon(
                                        imageVector = spec.headerIcon,
                                        contentDescription = null,
                                        tint = ParchmentLight,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = spec.headerTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ParchmentLight
                                    )
                                    Text(
                                        text = spec.ambianceSubtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrassGold,
                                        maxLines = 2
                                    )
                                }
                            }
                            IconButton(
                                onClick = onClose,
                                modifier = Modifier.testTag("venue_interior_close_button")
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Çıkış", tint = ParchmentLight)
                            }
                        }

                        // Live Player Vitals Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            VitalChip("₺${profile.money}", BrassGold, InkNavyDeep)
                            VitalChip("Açlık %${profile.hunger}", Color(0xFFB56E22).copy(alpha = 0.25f), ParchmentLight)
                            VitalChip("Enerji %${profile.energy}", Color(0xFF2E7D43).copy(alpha = 0.30f), ParchmentLight)
                            VitalChip("İlham %${profile.inspiration}", Color(0xFF7C3E4F).copy(alpha = 0.34f), ParchmentLight)
                            VitalChip("Hijyen %${profile.hygiene}", MarmaraTeal.copy(alpha = 0.32f), ParchmentLight)
                            VitalChip("Eğlence %${profile.funNeed}", Color(0xFF3B6B9B).copy(alpha = 0.32f), ParchmentLight)
                            VitalChip("Sosyal %${profile.socialNeed}", Terracotta.copy(alpha = 0.30f), ParchmentLight)
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Staff Greeting Card
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ParchmentWarm,
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${spec.staffName} · ${spec.staffRole}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = accentColor
                            )
                            Text(
                                text = "“${spec.greetingQuote}”",
                                style = MaterialTheme.typography.bodySmall,
                                fontStyle = FontStyle.Italic,
                                color = InkNavy
                            )
                        }
                    }

                    // Live Action Feedback Banner
                    AnimatedVisibility(
                        visible = lastFeedback != null,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ModaSage.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, ModaSage),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ModaSage, modifier = Modifier.size(18.dp))
                                Text(
                                    text = lastFeedback.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkNavy,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Category Filter Row
                    if (categories.size > 2) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            categories.forEach { cat ->
                                val isSel = selectedCategory == cat
                                FilterChip(
                                    selected = isSel,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = accentColor,
                                        selectedLabelColor = ParchmentLight
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("venue_cat_${cat.lowercase().replace(" ", "_")}")
                                )
                            }
                        }
                    }

                    // Actions Grid (2 columns on PC landscape, 1 column on narrow phone)
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val twoColumns = maxWidth >= 560.dp
                        if (twoColumns) {
                            val pairs = filteredActions.chunked(2)
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                pairs.forEach { rowItems ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        rowItems.forEach { action ->
                                            VenueActionCard(
                                                action = action,
                                                canAfford = profile.money >= action.cost,
                                                onClick = { onPerformAction(action) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (rowItems.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                filteredActions.forEach { action ->
                                    VenueActionCard(
                                        action = action,
                                        canAfford = profile.money >= action.cost,
                                        onClick = { onPerformAction(action) },
                                        modifier = Modifier.fillMaxWidth()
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
private fun VitalChip(label: String, bg: Color, fg: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VenueActionCard(
    action: VenueInteriorAction,
    canAfford: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val actColor = remember(action.accentHex) { parseHexColor(action.accentHex, Terracotta) }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, ParchmentBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(actColor.copy(alpha = 0.14f))
                ) {
                    Icon(
                        imageVector = action.icon,
                        contentDescription = null,
                        tint = actColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = action.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkNavy
                    )
                    Text(
                        text = action.description,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (action.cost == 0L) ModaSage.copy(alpha = 0.16f) else BrassGold.copy(alpha = 0.24f)
                ) {
                    Text(
                        text = if (action.cost == 0L) "Ücretsiz" else "${action.cost} ₺",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (action.cost == 0L) ModaSage else InkNavy,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                action.statBadges().forEach { (txt, col) ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = col.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = txt,
                            style = MaterialTheme.typography.labelSmall,
                            color = col,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Button(
                onClick = onClick,
                enabled = canAfford,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = actColor,
                    contentColor = ParchmentLight
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("venue_action_${action.id}")
            ) {
                Text(
                    text = if (canAfford) action.buttonLabel else "Yetersiz Bütçe (${action.cost} ₺)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
