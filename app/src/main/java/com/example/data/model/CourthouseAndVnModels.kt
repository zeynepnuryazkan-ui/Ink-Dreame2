package com.example.data.model

// --- Courthouse Legal Cases & Judge System ---

data class CourtCaseChoice(
    val id: String,
    val label: String,
    val summary: String,
    val isFairVerdict: Boolean,
    val rewardMoney: Long,
    val reputationDelta: Int,
    val outcomeNote: String
)

data class CourtCase(
    val id: String,
    val docketNumber: String,
    val title: String,
    val category: String,
    val plaintiff: String,
    val defendant: String,
    val summary: String,
    val evidenceList: List<String>,
    val choices: List<CourtCaseChoice>
)

data class CourthouseSessionState(
    val currentCase: CourtCase,
    val casesSolved: Int = 0,
    val selectedChoice: CourtCaseChoice? = null,
    val verdictFeedback: String? = null
)

val ISTANBUL_COURT_CASES = listOf(
    CourtCase(
        id = "case_copyright",
        docketNumber = "2026/142-E",
        title = "Moda Sahaf Telif İhlali Davası",
        category = "Fikri Mülkiyet",
        plaintiff = "Defne Karahan",
        defendant = "Korsan Matbaa Ltd.",
        summary = "Davacının yayımlanmış romanının izinsiz çoğaltılıp Kadıköy tezgahlarında satıldığı iddia ediliyor.",
        evidenceList = listOf(
            "Bandrolsüz 420 adet kitap tutanağı",
            "Bilirkişi dizgi ve kapak karşılaştırma raporu",
            "Tanık: Sahaf Ali Usta'nın teslimat beyanı"
        ),
        choices = listOf(
            CourtCaseChoice(
                id = "verdict_full_damages",
                label = "Tam Tazminat & Toplatma Kararı",
                summary = "Eser sahibini koru, korsan baskılara el koy.",
                isFairVerdict = true,
                rewardMoney = 1450L,
                reputationDelta = 18,
                outcomeNote = "Adil ve emsal niteliğinde karar! Yazarlar camiası kararını alkışladı."
            ),
            CourtCaseChoice(
                id = "verdict_fine_only",
                label = "Sadece İdari Para Cezası",
                summary = "Matbaaya hafif para cezası kes, kitapları bırak.",
                isFairVerdict = false,
                rewardMoney = 620L,
                reputationDelta = -4,
                outcomeNote = "Karar yayıncılar tarafından zayıf bulundu; davacı itiraz etti."
            ),
            CourtCaseChoice(
                id = "verdict_dismiss",
                label = "Delil Yetersizliğinden Ret",
                summary = "Davanın reddine karar ver.",
                isFairVerdict = false,
                rewardMoney = 250L,
                reputationDelta = -10,
                outcomeNote = "Somut bandrol tutanağına rağmen ret kararı tepki çekti."
            )
        )
    ),
    CourtCase(
        id = "case_prenup_asset",
        docketNumber = "2026/219-A",
        title = "Boğaz Yalısı Mal Rejimi & Mal Ayrılığı Davası",
        category = "Aile & Medeni Hukuk",
        plaintiff = "Selin Vural",
        defendant = "Kaan Vural",
        summary = "Evlilik öncesi edinilen telif hakları ve Boğaz konut hisselerinin paylaşımı hakkında mal ayrılığı sözleşmesi uyuşmazlığı.",
        evidenceList = listOf(
            "Noter tasdikli Mal Ayrılığı Sözleşmesi sureti",
            "Tapu kaydı: Evlilik tarihinden 3 yıl önce alım",
            "Banka hesap hareketleri özeti"
        ),
        choices = listOf(
            CourtCaseChoice(
                id = "verdict_honor_contract",
                label = "Mal Ayrılığı Sözleşmesini Onayla",
                summary = "Noter sözleşmesi ve kişisel birikimleri koru.",
                isFairVerdict = true,
                rewardMoney = 1600L,
                reputationDelta = 20,
                outcomeNote = "TMK madde 242 uyarınca mal ayrılığı esas alındı; karar hukuk fakültelerinde örnek gösterildi!"
            ),
            CourtCaseChoice(
                id = "verdict_split_half",
                label = "Eşit Paylaşıma Hükmet",
                summary = "Sözleşmeye rağmen tüm varlığı yarı yarıya böl.",
                isFairVerdict = false,
                rewardMoney = 700L,
                reputationDelta = -6,
                outcomeNote = "Yazılı noter sözleşmesi göz ardı edildiği için temyiz başvurusu yapıldı."
            )
        )
    ),
    CourtCase(
        id = "case_noise_cafeteria",
        docketNumber = "2026/308-H",
        title = "Moda Sahil Gece Gürültüsü ve Komşuluk Davası",
        category = "Sulh Hukuk",
        plaintiff = "Bahariye Apartman Yönetimi",
        defendant = "Sahil Espor & Kafe",
        summary = "Gece 23:00 sonrası yüksek sesli gamer turnuvaları ve sokak taşması nedeniyle tedbir talebi.",
        evidenceList = listOf(
            "Desibel ölçüm tutanağı: 78 dB (Sınır: 55 dB)",
            "Ses yalıtımı teklif projesi (Sanık tarafından sunuldu)",
            "Mahalle sakinleri imza dilekçesi"
        ),
        choices = listOf(
            CourtCaseChoice(
                id = "verdict_soundproof_deadline",
                label = "Ses Yalıtımı Zorunluluğu + Gece Sınırı",
                summary = "Kafeyi kapatma; yalıtım şartı ve 23:00 saat sınırı getir.",
                isFairVerdict = true,
                rewardMoney = 1350L,
                reputationDelta = 16,
                outcomeNote = "Hem esnafın ekmeği hem komşuların huzuru korundu!"
            ),
            CourtCaseChoice(
                id = "verdict_shutdown",
                label = "Süresiz Kapatma Kararı",
                summary = "Mekanı tamamen mühürle.",
                isFairVerdict = false,
                rewardMoney = 800L,
                reputationDelta = 2,
                outcomeNote = "Orantısız bulunan mühür kararı gençler arasında tartışma yarattı."
            )
        )
    ),
    CourtCase(
        id = "case_construction_safety",
        docketNumber = "2026/411-İ",
        title = "Şantiye İşçisi Fazla Mesai & Güvenlik Davası",
        category = "İş Mahkemesi",
        plaintiff = "Usta Hasan Çelik",
        defendant = "Marmara Yapı A.Ş.",
        summary = "İşçinin ödenmeyen hafta sonu mesaileri ve iş güvenliği ekipmanı eksikliği tazminat davası.",
        evidenceList = listOf(
            "Puantaj kartları: Aylık 64 saat fazla mesai",
            "Şantiye şefi onay mesajları",
            "İş güvenliği denetim tutanağı"
        ),
        choices = listOf(
            CourtCaseChoice(
                id = "verdict_worker_justice",
                label = "Alacakları Faiziyle Ödet + Güvenlik Tedbiri",
                summary = "İşçinin tüm mesai hakkını ve iş güvenliği önlemini onayla.",
                isFairVerdict = true,
                rewardMoney = 1750L,
                reputationDelta = 22,
                outcomeNote = "Emeğin hakkı teslim edildi! İstanbul Adliyesi önünde alkışlarla karşılandın."
            ),
            CourtCaseChoice(
                id = "verdict_compromise_low",
                label = "Sembolik Cüzi Tazminat",
                summary = "Talep edilen tutarın %20'sine hükmet.",
                isFairVerdict = false,
                rewardMoney = 550L,
                reputationDelta = -8,
                outcomeNote = "Puantaj kayıtları net olmasına rağmen düşük hüküm eleştirildi."
            )
        )
    ),
    CourtCase(
        id = "case_esports_contract",
        docketNumber = "2026/505-T",
        title = "Espor Takımı Turnuva Ödülü Paylaşım Davası",
        category = "Ticaret Mahkemesi",
        plaintiff = "Emre 'Vortex' Kaya",
        defendant = "Bosphorus Gaming Club",
        summary = "Final turnuvasında kazanılan 120.000₺ ödülün sözleşmeye aykırı şekilde kesintiye uğraması.",
        evidenceList = listOf(
            "İmzalı oyuncu sözleşmesi (%70 oyuncu / %30 kulüp)",
            "Kulüp muhasebe kesinti dekontu",
            "Turnuva organizasyon resmi ödül belgesi"
        ),
        choices = listOf(
            CourtCaseChoice(
                id = "verdict_contract_ratio",
                label = "Sözleşme Oranı (%70) Ödensin",
                summary = "Yazılı sözleşmeye uyarak oyuncunun payını iade et.",
                isFairVerdict = true,
                rewardMoney = 1520L,
                reputationDelta = 17,
                outcomeNote = "Genç esporcular için emsal sözleşme güvencesi sağlandı!"
            ),
            CourtCaseChoice(
                id = "verdict_club_favor",
                label = "Kulüp Kesintisini Haklı Bul",
                summary = "Ekipman gideri gerekçesiyle kesintiyi onayla.",
                isFairVerdict = false,
                rewardMoney = 680L,
                reputationDelta = -5,
                outcomeNote = "Sözleşmede ekipman kesintisi maddesi olmadığı için karar eleştirildi."
            )
        )
    )
)

// --- Interactive Visual Novel (Görsel Roman) Engine ---

data class VnChoice(
    val id: String,
    val label: String,
    val nextNodeId: String,
    val romanceDelta: Int = 0,
    val inspirationDelta: Int = 0
)

data class VnNode(
    val id: String,
    val speaker: String,
    val speakerTitle: String,
    val scenePlace: String,
    val accentHex: String,
    val dialogue: String,
    val choices: List<VnChoice> = emptyList(),
    val isEnding: Boolean = false
)

data class VisualNovelStory(
    val id: String,
    val title: String,
    val genre: String,
    val subtitle: String,
    val coverHex: String,
    val startNodeId: String,
    val nodes: Map<String, VnNode>
)

data class VisualNovelUiState(
    val selectedStoryId: String,
    val currentNodeId: String,
    val completedStories: Set<String> = emptySet()
)

val VISUAL_NOVEL_STORIES: List<VisualNovelStory> = listOf(
    VisualNovelStory(
        id = "vn_vapur_mektubu",
        title = "Vapur İskelesinde Kayıp Mektup",
        genre = "Romantik & Gizem",
        subtitle = "Sisli bir Moda sabahında bulunan mühürlü zarf seni nereye götürecek?",
        coverHex = "#2F6E7E",
        startNodeId = "n1",
        nodes = mapOf(
            "n1" to VnNode(
                id = "n1",
                speaker = "Anlatıcı",
                speakerTitle = "Marmara İskelesi · 08:15",
                scenePlace = "Vapur İskelesi",
                accentHex = "#2F6E7E",
                dialogue = "Karaköy vapuru yanaşırken ahşap bankın üzerinde balmumu mühürlü, üzerinde yalnızca 'Moda'daki Yazar'a' yazan bir zarf görüyorsun. Yanında duran Defne de zarfa merakla bakıyor.",
                choices = listOf(
                    VnChoice("c1a", "Zarfı dikkatle açıp Defne ile birlikte oku", "n2_open", romanceDelta = 12, inspirationDelta = 10),
                    VnChoice("c1b", "Önce iskele çaycısına sahibini sor", "n2_ask", inspirationDelta = 8)
                )
            ),
            "n2_open" to VnNode(
                id = "n2_open",
                speaker = "Defne Karahan",
                speakerTitle = "Moda Sahili · Editör & Yazar",
                scenePlace = "Moda Kafe Penceresi",
                accentHex = "#A84A35",
                dialogue = "Satırlarda 1960'ların Kadıköy'ünde yarım kalmış bir romanın son sayfasından söz ediliyor! 'Son bölümü Moda Çay Bahçesi'ndeki çınarın altında yazacak cesur bir kalem aranıyor.'",
                choices = listOf(
                    VnChoice("c2a", "Defne'yle beraber hikayenin devamını yaz (+İlham)", "n3_finale_collab", romanceDelta = 18, inspirationDelta = 20),
                    VnChoice("c2b", "Mektubu Sahaflar'daki sergiye bağışla", "n3_finale_archive", inspirationDelta = 12)
                )
            ),
            "n2_ask" to VnNode(
                id = "n2_ask",
                speaker = "Çaycı İhsan Usta",
                speakerTitle = "İskele Büfesi",
                scenePlace = "Marmara Kıyısı",
                accentHex = "#C99A4E",
                dialogue = "O zarfı her sonbahar yaşlı bir şair bırakır evlat. İçinde yeni nesil yazarlar için gizli bir edebiyat daveti ve ilham veren dizeler vardır.",
                choices = listOf(
                    VnChoice("c2c", "Daveti kabul edip şiir akşamına katıl", "n3_finale_poetry", inspirationDelta = 22),
                    VnChoice("c2d", "Dizeleri mahalle kütüphanesiyle paylaş", "n3_finale_archive", inspirationDelta = 14)
                )
            ),
            "n3_finale_collab" to VnNode(
                id = "n3_finale_collab",
                speaker = "Defne Karahan",
                speakerTitle = "Final Sahnesi",
                scenePlace = "Moda Çay Bahçesi",
                accentHex = "#4F6F61",
                dialogue = "İki kalemin buluştuğu bu bölüm dergide kapak oldu! Defne gülümseyerek çayını kaldırdı: 'İstanbul bizim hikayemizle daha güzel.'",
                isEnding = true
            ),
            "n3_finale_archive" to VnNode(
                id = "n3_finale_archive",
                speaker = "Sahaf Kemal",
                speakerTitle = "Final Sahnesi",
                scenePlace = "Cağaloğlu Sahaflar",
                accentHex = "#3A5A6B",
                dialogue = "Kayıp mektup şimdi vitrinin en değerli köşesinde sergileniyor. Adın İstanbul edebiyat kroniğine altın harflerle yazıldı.",
                isEnding = true
            ),
            "n3_finale_poetry" to VnNode(
                id = "n3_finale_poetry",
                speaker = "Anlatıcı",
                speakerTitle = "Final Sahnesi",
                scenePlace = "Pera Salonu",
                accentHex = "#7C3E4F",
                dialogue = "Martı sesleri eşliğinde okuduğun dizeler ayakta alkışlandı. İlham barın ve okuyucu kitlen güçlendi!",
                isEnding = true
            )
        )
    ),
    VisualNovelStory(
        id = "vn_adliye_sirri",
        title = "Adliye Koridorunda Gece Nöbeti",
        genre = "Mahkeme & Gerilim",
        subtitle = "İstanbul Adliyesi'nde kayıp bir mal ayrılığı sözleşmesi tüm dengeleri değiştiriyor.",
        coverHex = "#8C6B32",
        startNodeId = "a1",
        nodes = mapOf(
            "a1" to VnNode(
                id = "a1",
                speaker = "Başkatip Selim",
                speakerTitle = "İstanbul Adliyesi · 21:40",
                scenePlace = "Arşiv Koridoru",
                accentHex = "#8C6B32",
                dialogue = "Sayın Hakim/Yazar, yarın sabahki büyük Boğaz Yalısı ve telif davasının ek delil klasörü masadan eksilmiş. Güvenlik kamerasında iki gölge var.",
                choices = listOf(
                    VnChoice("ac1", "Arşiv kayıtlarını tek tek inceleyip ipucunu bul", "a2_archive", inspirationDelta = 10),
                    VnChoice("ac2", "Şüpheli müteahhit temsilcisini çapraz sorguya çağır", "a2_interrogate", inspirationDelta = 12)
                )
            ),
            "a2_archive" to VnNode(
                id = "a2_archive",
                speaker = "Anlatıcı",
                speakerTitle = "Dijital Sicil Odası",
                scenePlace = "Adliye Arşivi",
                accentHex = "#2F6E7E",
                dialogue = "Yedek mühür defterinde ıslak imzalı mal ayrılığı sözleşmesinin kopyasını buldun! Gerçek artık inkâr edilemez.",
                choices = listOf(
                    VnChoice("ac3", "Duruşmayı açıp adaleti tesis et", "a3_win", inspirationDelta = 14)
                )
            ),
            "a2_interrogate" to VnNode(
                id = "a2_interrogate",
                speaker = "Avukat Mert",
                speakerTitle = "Duruşma Salonu 3",
                scenePlace = "İstanbul Adliyesi",
                accentHex = "#A84A35",
                dialogue = "Soruların karşısında terleyen temsilci, dosyanın kasa arkasına saklandığını itiraf etti. Haklıların hakkı kurtuldu!",
                choices = listOf(
                    VnChoice("ac4", "Kararı mühürle ve basına açıkla", "a3_win", inspirationDelta = 14)
                )
            ),
            "a3_win" to VnNode(
                id = "a3_win",
                speaker = "Adliye Sözcüsü",
                speakerTitle = "Final Sahnesi",
                scenePlace = "Adliye Merdivenleri",
                accentHex = "#4F6F61",
                dialogue = "Sabah gazeteleri 'İstanbul'da Örnek Adalet' manşetiyle çıktı. Hem itibarın hem ilhamın zirveye ulaştı!",
                isEnding = true
            )
        )
    ),
    VisualNovelStory(
        id = "vn_sinema_espor",
        title = "Moda Sineması'nda Son Gösterim",
        genre = "Şehir Yaşamı & Komedi",
        subtitle = "Boğaz esintili bir akşamda sinema galası mı yoksa büyük espor finali mi?",
        coverHex = "#8F2438",
        startNodeId = "s1",
        nodes = mapOf(
            "s1" to VnNode(
                id = "s1",
                speaker = "Emre Kaya",
                speakerTitle = "Moda Sineması Fuayesi",
                scenePlace = "Moda Sineması",
                accentHex = "#8F2438",
                dialogue = "İki bilet var: İçeride kitabından uyarlanan kısa filmin ön gösterimi başlıyor, yan salonda ise İstanbul Gamer Turnuvası finali var!",
                choices = listOf(
                    VnChoice("sc1", "Kısa film galasına gir ve yönetmenle tanış", "s2_film", romanceDelta = 10, inspirationDelta = 18),
                    VnChoice("sc2", "Gamer turnuvasına katılıp takıma destek ol", "s2_game", inspirationDelta = 14)
                )
            ),
            "s2_film" to VnNode(
                id = "s2_film",
                speaker = "Yönetmen Zeynep",
                speakerTitle = "Final Sahnesi",
                scenePlace = "Kırmızı Koltuklar",
                accentHex = "#C99A4E",
                dialogue = "Perde kapandığında salon alkışla doldu! Yeni senaryo projen için hemen anlaşma masaya kondu.",
                isEnding = true
            ),
            "s2_game" to VnNode(
                id = "s2_game",
                speaker = "Caner & Emre",
                speakerTitle = "Final Sahnesi",
                scenePlace = "Espor Arenası",
                accentHex = "#7A42D8",
                dialogue = "Son saniye hamlenle kupa Moda ekibinin oldu! Seyirciler tezahürat yapıyor.",
                isEnding = true
            )
        )
    )
)
