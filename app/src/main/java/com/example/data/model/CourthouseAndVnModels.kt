package com.example.data.model

// --- Courthouse Legal Cases, Multi-Stage Trials & Judge System ---

enum class TrialStage(val stepIndex: Int, val label: String, val subtitle: String) {
    DOCKET_OPENING(1, "Açılış", "Dilekçe & Esas Kaydı"),
    EVIDENCE_EXAM(2, "Deliller", "Belge & Bilirkişi İncelemesi"),
    WITNESS_EXAM(3, "Sorgu", "Tanık & Taraf Dinleme"),
    VERDICT(4, "Karar", "Gerekçeli Hüküm & Zabıt")
}

enum class CourthouseRole(val label: String, val badgeHex: String) {
    HAKIM("Hakim Kürsüsü", "#8C6B32"),
    DAVACI("Davacı Taraf", "#2F6E7E"),
    DAVALI("Davalı / Savunma", "#A84A35"),
    DANISMAN("Hukuk Gözlemcisi", "#4F6F61")
}

enum class AppellateOutcome(val label: String, val badgeHex: String) {
    ONANDI("İstinaf Onandı (Emsal)", "#4F6F61"),
    KESINLESTI("Karar Kesinleşti", "#2F6E7E"),
    BOZULDU("İstinaf Bozdu!", "#C83E3B")
}

enum class JudicialRank(val title: String, val minPoints: Int) {
    STAJYER("Stajyer Hakim", 0),
    SULH("Sulh Hukuk Hakimi", 35),
    ASLIYE("Asliye Hukuk Hakimi", 90),
    AGIR_CEZA("Ağır Ceza Mahkemesi Reisi", 175),
    YARGITAY("Yargıtay Yüksek Üyesi", 300);

    companion object {
        fun forPoints(points: Int): JudicialRank =
            entries.lastOrNull { points >= it.minPoints } ?: STAJYER
    }
}

data class CourtEvidenceItem(
    val id: String,
    val title: String,
    val documentType: String,
    val summary: String,
    val inspectionNote: String,
    val isContradiction: Boolean = false,
    val weightPoints: Int = 20
)

data class WitnessQuestion(
    val id: String,
    val prompt: String,
    val answer: String,
    val isBreakthrough: Boolean = false,
    val weightPoints: Int = 15
)

data class CourtWitness(
    val id: String,
    val name: String,
    val roleTitle: String,
    val initialStatement: String,
    val questions: List<WitnessQuestion>
)

data class CourtCaseChoice(
    val id: String,
    val label: String,
    val summary: String,
    val legalBasis: String = "",
    val isFairVerdict: Boolean,
    val rewardMoney: Long,
    val reputationDelta: Int,
    val worldIncomeDelta: Long = 0L,
    val outcomeNote: String
)

data class CourtCase(
    val id: String,
    val docketNumber: String,
    val courtDivision: String,
    val salonLabel: String,
    val scheduledTimeLabel: String,
    val title: String,
    val category: String,
    val lawReference: String,
    val plaintiff: String,
    val defendant: String,
    val summary: String,
    val worldEffectHint: String,
    val isPersonalPlayerCase: Boolean = false,
    val lawyerRetainerCost: Long = 450L,
    val evidenceItems: List<CourtEvidenceItem>,
    val witnesses: List<CourtWitness>,
    val evidenceList: List<String>,
    val choices: List<CourtCaseChoice>
)

data class CourtMinutesEntry(
    val docketNumber: String,
    val caseTitle: String,
    val courtDivision: String,
    val roleLabel: String,
    val verdictLabel: String,
    val legalBasis: String,
    val appellateOutcome: AppellateOutcome,
    val netMoneyDelta: Long,
    val reputationDelta: Int,
    val simDay: Int
)

data class CourthouseSessionState(
    val docketCases: List<CourtCase>,
    val currentCase: CourtCase,
    val role: CourthouseRole = CourthouseRole.HAKIM,
    val trialStage: TrialStage = TrialStage.DOCKET_OPENING,
    val inspectedEvidenceIds: Set<String> = emptySet(),
    val askedQuestionIds: Set<String> = emptySet(),
    val activeSpeakerName: String = "",
    val lastTestimonyReply: String? = null,
    val lawyerHired: Boolean = false,
    val casesSolved: Int = 0,
    val judgePoints: Int = 0,
    val appealsAffirmed: Int = 0,
    val appealsOverturned: Int = 0,
    val scheduledDay: Int = 1,
    val scheduledTimeLabel: String = "10:30",
    val selectedChoice: CourtCaseChoice? = null,
    val lastAppellateOutcome: AppellateOutcome? = null,
    val verdictFeedback: String? = null,
    val minutesArchive: List<CourtMinutesEntry> = emptyList()
) {
    val totalEvidenceScore: Int
        get() = currentCase.evidenceItems
            .filter { inspectedEvidenceIds.contains(it.id) }
            .sumOf { it.weightPoints }

    val totalWitnessScore: Int
        get() = currentCase.witnesses.flatMap { it.questions }
            .filter { askedQuestionIds.contains(it.id) }
            .sumOf { it.weightPoints }

    val discoveredContradictions: Int
        get() = currentCase.evidenceItems.count {
            it.isContradiction && inspectedEvidenceIds.contains(it.id)
        } + currentCase.witnesses.flatMap { it.questions }.count {
            it.isBreakthrough && askedQuestionIds.contains(it.id)
        }

    val preparationScore: Int
        get() = (totalEvidenceScore + totalWitnessScore + if (lawyerHired) 20 else 0).coerceIn(0, 100)
}

val ISTANBUL_COURT_CASES = listOf(
    CourtCase(
        id = "case_copyright",
        docketNumber = "2026/142-E",
        courtDivision = "İstanbul 3. Fikri ve Sınai Haklar Mahkemesi",
        salonLabel = "1. Duruşma Salonu",
        scheduledTimeLabel = "10:00",
        title = "Moda Sahaf Telif İhlali Davası",
        category = "Fikri Mülkiyet",
        lawReference = "FSEK m.68 & m.71",
        plaintiff = "Defne Karahan",
        defendant = "Korsan Matbaa Ltd.",
        summary = "Davacının yayımlanmış romanının izinsiz çoğaltılıp Kadıköy tezgahlarında bandrolsüz satıldığı iddia ediliyor.",
        worldEffectHint = "Yayıncılık ve yazar telif güvenliğini doğrudan etkiler.",
        evidenceItems = listOf(
            CourtEvidenceItem(
                id = "ev_cp_1",
                title = "Bandrolsüz 420 Adet Kitap Zaptı",
                documentType = "Zabıta Tutanağı",
                summary = "Kadıköy İskele Meydanı deposunda ele geçirilen 420 nüsha kitap.",
                inspectionNote = "İnceleme: Kitapların hiçbirinde Kültür Bakanlığı hologram bandrolü bulunmuyor.",
                isContradiction = false,
                weightPoints = 25
            ),
            CourtEvidenceItem(
                id = "ev_cp_2",
                title = "Matbaa Fatura & Sevk İrsaliyesi",
                documentType = "Muhasebe Belgesi",
                summary = "Matbaanın 'katalog basımı' olarak kestiği 18.500 ₺'lik irsaliye.",
                inspectionNote = "ÇELİŞKİ YAKALANDI: İrsaliye saat 03:10'da kesilmiş ve ağırlık 420 ciltlik roman kolisiyle birebir örtüşüyor!",
                isContradiction = true,
                weightPoints = 30
            ),
            CourtEvidenceItem(
                id = "ev_cp_3",
                title = "Bilirkişi Dizgi & Kapak Raporu",
                documentType = "Bilirkişi Raporu",
                summary = "İç sayfa mizanpajı ve tipografi eşleşme oranı incelemesi.",
                inspectionNote = "Rapor Sonucu: Orijinal baskıyla %99.4 oranında birebir fotokopi ofset eşleşmesi tespit edildi.",
                isContradiction = false,
                weightPoints = 20
            )
        ),
        witnesses = listOf(
            CourtWitness(
                id = "w_cp_1",
                name = "Sahaf Ali Usta",
                roleTitle = "Tanık · Cağaloğlu Esnafı",
                initialStatement = "Bana kolileri indirimli fazla stok diye getirdiler, korsan olduğunu bilmiyordum.",
                questions = listOf(
                    WitnessQuestion(
                        id = "q_cp_1",
                        prompt = "Kolileri hangi saatte ve kimden teslim aldınız?",
                        answer = "Gece 03:30 sularında Korsan Matbaa'nın beyaz minibüsünden indirdiler; irsaliyede 'katalog' yazıyordu.",
                        isBreakthrough = true,
                        weightPoints = 25
                    ),
                    WitnessQuestion(
                        id = "q_cp_2",
                        prompt = "Satış fiyatını neden etiket fiyatının yarısına koydunuz?",
                        answer = "Matbaa temsilcisi hızlı elden çıkarmamı, yayınevinin haberi olmayacağını söyledi.",
                        isBreakthrough = false,
                        weightPoints = 15
                    )
                )
            ),
            CourtWitness(
                id = "w_cp_2",
                name = "Selim Kaya (Matbaa Vekili)",
                roleTitle = "Davalı Temsilcisi",
                initialStatement = "Biz sadece broşür bastık, kitapların tarafımızla ilgisi yoktur.",
                questions = listOf(
                    WitnessQuestion(
                        id = "q_cp_3",
                        prompt = "Broşür irsaliyesi neden 280 kilogram kağıt ağırlığında görünüyor?",
                        answer = "(Tereddüt ediyor) Kalın karton broşür sanmıştık Sayın Hakim, müvekkilim yanlış kayıt girmiş olabilir...",
                        isBreakthrough = true,
                        weightPoints = 25
                    )
                )
            )
        ),
        evidenceList = listOf(
            "Bandrolsüz 420 adet kitap tutanağı",
            "Bilirkişi dizgi ve kapak karşılaştırma raporu",
            "Tanık: Sahaf Ali Usta'nın teslimat beyanı"
        ),
        choices = listOf(
            CourtCaseChoice(
                id = "verdict_full_damages",
                label = "Tam Tazminat & Toplatma Kararı",
                summary = "Eser sahibini koru, korsan baskılara el koy ve FSEK m.68 tazminatına hükmet.",
                legalBasis = "FSEK m.68 (3 Kat Telif Tazminatı) ve m.71",
                isFairVerdict = true,
                rewardMoney = 1650L,
                reputationDelta = 18,
                worldIncomeDelta = 450L,
                outcomeNote = "Adil ve emsal niteliğinde karar! Yazarlar camiası ve sahaflar kararını alkışladı."
            ),
            CourtCaseChoice(
                id = "verdict_fine_only",
                label = "Sadece İdari Para Cezası",
                summary = "Matbaaya hafif para cezası kes, el konulan nüshaları iade et.",
                legalBasis = "Kabahatler Kanunu Genel Hükümler",
                isFairVerdict = false,
                rewardMoney = 620L,
                reputationDelta = -4,
                outcomeNote = "Karar yayıncılar tarafından zayıf bulundu; davacı İstinaf yoluna başvurdu."
            ),
            CourtCaseChoice(
                id = "verdict_dismiss",
                label = "Delil Yetersizliğinden Ret",
                summary = "Davanın reddine karar ver.",
                legalBasis = "HMK m.190 İspat Yükü",
                isFairVerdict = false,
                rewardMoney = 250L,
                reputationDelta = -10,
                outcomeNote = "Somut bandrol tutanağı ve irsaliye çelişkisine rağmen ret kararı ağır tepki çekti."
            )
        )
    ),
    CourtCase(
        id = "case_prenup_asset",
        docketNumber = "2026/219-A",
        courtDivision = "Kadıköy 2. Aile Mahkemesi",
        salonLabel = "2. Duruşma Salonu",
        scheduledTimeLabel = "11:15",
        title = "Boğaz Yalısı Mal Rejimi & Mal Ayrılığı Davası",
        category = "Aile & Medeni Hukuk",
        lawReference = "TMK m.242 & m.203",
        plaintiff = "Selin Vural",
        defendant = "Kaan Vural",
        summary = "Evlilik öncesi edinilen telif hakları ve Boğaz konut hisselerinin paylaşımı hakkında mal ayrılığı sözleşmesi uyuşmazlığı.",
        worldEffectHint = "Aile mahkemesi içtihatları ve mal ayrılığı sözleşmesi güvencesini belirler.",
        evidenceItems = listOf(
            CourtEvidenceItem(
                id = "ev_pr_1",
                title = "Noter Tasdikli Mal Ayrılığı Sözleşmesi",
                documentType = "Resmi Senet",
                summary = "Kadıköy 4. Noterliği tarih ve yevmiye numaralı sözleşme.",
                inspectionNote = "İnceleme: Her iki eşin ıslak imzası ve evlilik öncesi tarih mührü eksiksiz ve geçerli.",
                isContradiction = false,
                weightPoints = 30
            ),
            CourtEvidenceItem(
                id = "ev_pr_2",
                title = "Tapu Sicil & Telif Kayıt Sureti",
                documentType = "Tapu Kaydı",
                summary = "Boğaz konut hissesi ve roman telif haklarının tescil tarihi.",
                inspectionNote = "ÇELİŞKİ YAKALANDI: Davacının 'evlilik içinde alındı' iddiasına rağmen tapu 3 yıl önce tescillenmiş!",
                isContradiction = true,
                weightPoints = 30
            ),
            CourtEvidenceItem(
                id = "ev_pr_3",
                title = "Ortak Banka Hesap Özeti",
                documentType = "Banka Dekontu",
                summary = "Evlilik süresince yapılan ortak ev gideri havaleleri.",
                inspectionNote = "İnceleme: Konut kredisi değil, yalnızca günlük mutfak ve aidat ödemeleri ortak hesaptan yapılmış.",
                isContradiction = false,
                weightPoints = 15
            )
        ),
        witnesses = listOf(
            CourtWitness(
                id = "w_pr_1",
                name = "Noter Katibi Hakan Bey",
                roleTitle = "Tanık · Kadıköy 4. Noterliği",
                initialStatement = "Taraflar sözleşmeyi hiçbir baskı altında kalmadan kendi rızalarıyla imzaladılar.",
                questions = listOf(
                    WitnessQuestion(
                        id = "q_pr_1",
                        prompt = "Sözleşmede mal ayrılığı rejimi açıkça yazılmış mıydı?",
                        answer = "Evet, TMK m.242 gereğince evlilik öncesi ve sonrası tüm kişisel kazançların ayrı kalacağı okunup imzalandı.",
                        isBreakthrough = true,
                        weightPoints = 25
                    )
                )
            )
        ),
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
                legalBasis = "TMK m.242 (Mal Ayrılığı Rejimi)",
                isFairVerdict = true,
                rewardMoney = 1750L,
                reputationDelta = 20,
                outcomeNote = "TMK madde 242 uyarınca mal ayrılığı esas alındı; karar hukuk fakültelerinde örnek gösterildi!"
            ),
            CourtCaseChoice(
                id = "verdict_split_half",
                label = "Eşit Paylaşıma Hükmet",
                summary = "Sözleşmeye rağmen tüm varlığı yarı yarıya böl.",
                legalBasis = "TMK m.218 (Edinilmiş Mallara Katılma)",
                isFairVerdict = false,
                rewardMoney = 700L,
                reputationDelta = -6,
                outcomeNote = "Geçerli noter sözleşmesi göz ardı edildiği için İstinaf bozma kararı verdi."
            )
        )
    ),
    CourtCase(
        id = "case_noise_cafeteria",
        docketNumber = "2026/308-H",
        courtDivision = "Kadıköy 1. Sulh Hukuk Mahkemesi",
        salonLabel = "3. Duruşma Salonu",
        scheduledTimeLabel = "13:30",
        title = "Moda Sahil Gece Gürültüsü ve Komşuluk Davası",
        category = "Sulh Hukuk",
        lawReference = "TMK m.737 & Çevre Kanunu",
        plaintiff = "Bahariye Apartman Yönetimi",
        defendant = "Sahil Espor & Kafe",
        summary = "Gece 23:00 sonrası yüksek sesli gamer turnuvaları ve sokak taşması nedeniyle tedbir talebi.",
        worldEffectHint = "Moda esnafının çalışma saatleri ile mahalle huzuru arasındaki dengeyi belirler.",
        evidenceItems = listOf(
            CourtEvidenceItem(
                id = "ev_ns_1",
                title = "Belediye Desibel Ölçüm Tutanağı",
                documentType = "Zabıta Ölçümü",
                summary = "Gece 23:45'te apartman penceresinden yapılan akustik ölçüm.",
                inspectionNote = "İnceleme: Ölçülen değer 78 dB; yasal gece konut sınırı olan 55 dB'nin oldukça üzerinde.",
                isContradiction = false,
                weightPoints = 25
            ),
            CourtEvidenceItem(
                id = "ev_ns_2",
                title = "Ses Yalıtımı Taahhüt Projesi",
                documentType = "Mühendislik Raporu",
                summary = "Kafe işletmecisinin sunduğu akustik sünger ve çift cam projesi.",
                inspectionNote = "ÇELİŞKİ / BULGU: İşletme projeyi sundu ancak akustik kurulum henüz başlatılmamış, sadece teklif alınmış.",
                isContradiction = true,
                weightPoints = 25
            ),
            CourtEvidenceItem(
                id = "ev_ns_3",
                title = "Apartman Sakinleri Dilekçesi",
                documentType = "Tanık Beyanı",
                summary = "14 daire sakininin imzasını taşıyan ortak şikayet dilekçesi.",
                inspectionNote = "İnceleme: Sadece 23:00 sonrası turnuva akşamlarında uyku düzeninin bozulduğu belirtilmiş.",
                isContradiction = false,
                weightPoints = 15
            )
        ),
        witnesses = listOf(
            CourtWitness(
                id = "w_ns_1",
                name = "Kafe Sahibi Burak",
                roleTitle = "Davalı İşletmeci",
                initialStatement = "Gençlerin turnuva alanı burası, tamamen kapatılırsak 6 çalışan işsiz kalır.",
                questions = listOf(
                    WitnessQuestion(
                        id = "q_ns_1",
                        prompt = "Akustik yalıtım yapıp 23:00'ten sonra sesi kısmaya hazır mısınız?",
                        answer = "Evet Sayın Hakim! 15 gün içinde ses yalıtımını tamamlayıp 23:00 sonrası sadece kulaklıkla yayın yapabiliriz.",
                        isBreakthrough = true,
                        weightPoints = 30
                    )
                )
            )
        ),
        evidenceList = listOf(
            "Desibel ölçüm tutanağı: 78 dB (Sınır: 55 dB)",
            "Ses yalıtımı teklif projesi (Sanık tarafından sunuldu)",
            "Mahalle sakinleri imza dilekçesi"
        ),
        choices = listOf(
            CourtCaseChoice(
                id = "verdict_soundproof_deadline",
                label = "Ses Yalıtımı Zorunluluğu + 23:00 Sınırı",
                summary = "Kafeyi kapatma; 15 gün yalıtım şartı ve 23:00 saat sınırı getir.",
                legalBasis = "TMK m.737 Ölçülülük İlkesi",
                isFairVerdict = true,
                rewardMoney = 1480L,
                reputationDelta = 16,
                worldIncomeDelta = 300L,
                outcomeNote = "Hem esnafın ekmeği hem komşuların huzuru ölçülü şekilde korundu!"
            ),
            CourtCaseChoice(
                id = "verdict_shutdown",
                label = "Süresiz Kapatma Kararı",
                summary = "Mekanı tamamen mühürle.",
                legalBasis = "İşyeri Açma Yönetmeliği İptali",
                isFairVerdict = false,
                rewardMoney = 800L,
                reputationDelta = -2,
                outcomeNote = "Orantısız bulunan mühür kararı üst mahkemede ölçülülükten eleştirildi."
            )
        )
    ),
    CourtCase(
        id = "case_construction_safety",
        docketNumber = "2026/411-İ",
        courtDivision = "İstanbul 7. İş Mahkemesi",
        salonLabel = "4. Duruşma Salonu",
        scheduledTimeLabel = "14:45",
        title = "Şantiye İşçisi Fazla Mesai & Güvenlik Davası",
        category = "İş Mahkemesi",
        lawReference = "4857 Sayılı İş Kanunu m.41",
        plaintiff = "Usta Hasan Çelik",
        defendant = "Marmara Yapı A.Ş.",
        summary = "İşçinin ödenmeyen hafta sonu mesaileri ve iş güvenliği ekipmanı eksikliği tazminat davası.",
        worldEffectHint = "Şantiye ve atölye çalışanlarının haklarını ve işveren standartlarını güçlendirir.",
        evidenceItems = listOf(
            CourtEvidenceItem(
                id = "ev_wk_1",
                title = "Parmak İzi Puantaj Kayıtları",
                documentType = "Dijital Giriş-Çıkış",
                summary = "Son 6 aylık şantiye giriş-çıkış turnike verileri.",
                inspectionNote = "İnceleme: Aylık ortalama 64 saat hafta sonu fazla mesai net biçimde kayıtlı.",
                isContradiction = false,
                weightPoints = 25
            ),
            CourtEvidenceItem(
                id = "ev_wk_2",
                title = "Bordro 'Fazla Mesai Sıfır' Çizelgesi",
                documentType = "Ücret Bordrosu",
                summary = "Şirketin mahkemeye sunduğu imzasız standart maaş bordrosu.",
                inspectionNote = "ÇELİŞKİ YAKALANDI: Bordroda fazla mesai 0 saat görünüyor ama şantiye şefi WhatsApp onayları tersini kanıtlıyor!",
                isContradiction = true,
                weightPoints = 30
            ),
            CourtEvidenceItem(
                id = "ev_wk_3",
                title = "İSG Denetim Tutanağı",
                documentType = "Resmi Denetim",
                summary = "Yüksekte çalışma kemeri ve baret teslim eksikliği raporu.",
                inspectionNote = "İnceleme: Şantiyede 4 işçinin koruyucu ekipmanı yenilenmemiş.",
                isContradiction = false,
                weightPoints = 20
            )
        ),
        witnesses = listOf(
            CourtWitness(
                id = "w_wk_1",
                name = "Şantiye Şefi Tarık",
                roleTitle = "Tanık · Saha Sorumlusu",
                initialStatement = "Beton dökümü gecikince hafta sonu kalmalarını ben rica ettim.",
                questions = listOf(
                    WitnessQuestion(
                        id = "q_wk_1",
                        prompt = "Fazla mesai ücretlerinin ödeneceği sözünü şirketten aldınız mı?",
                        answer = "Evet, muhasebe ay sonunda ekleyeceğini söyledi ama bordroya hiç yansıtılmamış.",
                        isBreakthrough = true,
                        weightPoints = 25
                    )
                )
            )
        ),
        evidenceList = listOf(
            "Puantaj kartları: Aylık 64 saat fazla mesai",
            "Şantiye şefi onay mesajları",
            "İş güvenliği denetim tutanağı"
        ),
        choices = listOf(
            CourtCaseChoice(
                id = "verdict_worker_justice",
                label = "Alacakları Faiziyle Ödet + İSG Tedbiri",
                summary = "İşçinin tüm mesai hakkını ve iş güvenliği önlemini onayla.",
                legalBasis = "İş Kanunu m.41 & İSG Kanunu m.4",
                isFairVerdict = true,
                rewardMoney = 1850L,
                reputationDelta = 22,
                worldIncomeDelta = 400L,
                outcomeNote = "Emeğin hakkı teslim edildi! İstanbul Adliyesi önünde alkışlarla karşılandın."
            ),
            CourtCaseChoice(
                id = "verdict_compromise_low",
                label = "Sembolik Cüzi Tazminat",
                summary = "Talep edilen tutarın %20'sine hükmet.",
                legalBasis = "Takdiri İndirim",
                isFairVerdict = false,
                rewardMoney = 550L,
                reputationDelta = -8,
                outcomeNote = "Puantaj kayıtları net olmasına rağmen düşük hüküm İstinaf'ta bozuldu."
            )
        )
    ),
    CourtCase(
        id = "case_esports_contract",
        docketNumber = "2026/505-T",
        courtDivision = "İstanbul 4. Asliye Ticaret Mahkemesi",
        salonLabel = "1. Duruşma Salonu",
        scheduledTimeLabel = "16:00",
        title = "Espor Takımı Turnuva Ödülü Paylaşım Davası",
        category = "Ticaret Mahkemesi",
        lawReference = "TBK m.112 & Sözleşme Hukuku",
        plaintiff = "Emre 'Vortex' Kaya",
        defendant = "Bosphorus Gaming Club",
        summary = "Final turnuvasında kazanılan 120.000₺ ödülün sözleşmeye aykırı şekilde kesintiye uğraması.",
        worldEffectHint = "Şehirdeki dijital sözleşme ve espor kulübü standartlarını belirler.",
        evidenceItems = listOf(
            CourtEvidenceItem(
                id = "ev_es_1",
                title = "İmzalı Oyuncu Sözleşmesi",
                documentType = "Ticari Sözleşme",
                summary = "Turnuva ödüllerinin %70 oyuncu / %30 kulüp paylaşımını düzenleyen sözleşme.",
                inspectionNote = "İnceleme: Madde 6 uyarınca ekipman ve antrenman giderleri tamamen kulübe aittir.",
                isContradiction = false,
                weightPoints = 25
            ),
            CourtEvidenceItem(
                id = "ev_es_2",
                title = "Kulüp Muhasebe Kesinti Dekontu",
                documentType = "Finans Belgesi",
                summary = "Ödülden 'monitör ve ekipman payı' olarak %45 kesildiğini gösteren dekont.",
                inspectionNote = "ÇELİŞKİ YAKALANDI: Sözleşmenin 6. maddesi kulübün ekipman kesintisi yapmasını açıkça yasaklıyor!",
                isContradiction = true,
                weightPoints = 30
            )
        ),
        witnesses = listOf(
            CourtWitness(
                id = "w_es_1",
                name = "Emre 'Vortex' Kaya",
                roleTitle = "Davacı · Espor Oyuncusu",
                initialStatement = "Kupa maçını kazandıktan sonra payım yarı yarıya kırpıldı.",
                questions = listOf(
                    WitnessQuestion(
                        id = "q_es_1",
                        prompt = "Ekipman gideri için sonradan ek bir protokol imzaladınız mı?",
                        answer = "Hayır Sayın Hakim, elimdeki sözleşme dışında tek bir imza atmadım.",
                        isBreakthrough = true,
                        weightPoints = 25
                    )
                )
            )
        ),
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
                legalBasis = "TBK m.112 Ahde Vefa İlkesi",
                isFairVerdict = true,
                rewardMoney = 1580L,
                reputationDelta = 17,
                outcomeNote = "Genç esporcular için emsal sözleşme güvencesi sağlandı!"
            ),
            CourtCaseChoice(
                id = "verdict_club_favor",
                label = "Kulüp Kesintisini Haklı Bul",
                summary = "Ekipman gideri gerekçesiyle kesintiyi onayla.",
                legalBasis = "Kulüp İç Yönetmeliği",
                isFairVerdict = false,
                rewardMoney = 680L,
                reputationDelta = -5,
                outcomeNote = "Sözleşmede ekipman kesintisi maddesi olmadığı için karar bozuldu."
            )
        )
    )
)

fun buildDynamicCourtCases(
    profile: PlayerProfile,
    manuscripts: List<Manuscript>,
    ownedRealEstate: List<String>,
    ownedBusinesses: List<String>,
    simDay: Int
): List<CourtCase> {
    val playerName = profile.penName.ifBlank { profile.fullName }.ifBlank { "Moda Sakini" }
    val dynamicList = mutableListOf<CourtCase>()

    // 1. Personal Author Royalty / Piracy case if player has published or printing books
    val publishedBook = manuscripts.firstOrNull {
        it.stageEnum() == PublishingStage.PUBLISHED || it.stageEnum() == PublishingStage.DISTRIBUTION
    }
    if (publishedBook != null) {
        val publisherLabel = publishedBook.publisherName.ifBlank { "Boğaz Dağıtım A.Ş." }
        dynamicList += CourtCase(
            id = "dyn_book_royalty_${publishedBook.id}",
            docketNumber = "2026/${180 + simDay}-T",
            courtDivision = "İstanbul 1. Fikri Haklar Mahkemesi",
            salonLabel = "Özel Duruşma Salonu",
            scheduledTimeLabel = "09:30",
            title = "“${publishedBook.title}” Eksik Telif Hesabı Davan",
            category = "Kişisel Dava · Telif",
            lawReference = "FSEK m.48 & Sözleşme Hukuku",
            plaintiff = playerName,
            defendant = publisherLabel,
            summary = "Yayımlanan kitabının satış raporunda ${publishedBook.copiesSold} adet yerine düşük gösterilen telif farkının tahsili talebin.",
            worldEffectHint = "Kazanırsan bekleyen telif & kira kasana ekstra tazminat eklenir.",
            isPersonalPlayerCase = true,
            lawyerRetainerCost = 550L,
            evidenceItems = listOf(
                CourtEvidenceItem(
                    id = "ev_dyn_bk_1",
                    title = "ISBN & Bandrol Satış Dökümü",
                    documentType = "Kültür Kaydı",
                    summary = "Kitabın ${publishedBook.isbn.ifBlank { "978-605" }} numaralı resmi bandrol çıkışı.",
                    inspectionNote = "İnceleme: Dağıtıma çıkan baskı sayısı beyan edilenden 340 adet fazla!",
                    isContradiction = true,
                    weightPoints = 35
                ),
                CourtEvidenceItem(
                    id = "ev_dyn_bk_2",
                    title = "Yayınevi Telif Sözleşmesi (%${publishedBook.royaltyRate})",
                    documentType = "İmzalı Sözleşme",
                    summary = "Üç aylık dönemlerde şeffaf satış raporu şartı.",
                    inspectionNote = "İnceleme: Yüzde ${publishedBook.royaltyRate} telif oranı net ve kesintisiz tanımlanmış.",
                    isContradiction = false,
                    weightPoints = 25
                )
            ),
            witnesses = listOf(
                CourtWitness(
                    id = "w_dyn_bk_1",
                    name = "Dağıtım Sorumlusu Kemal",
                    roleTitle = "Tanık · Kitabevi Zinciri",
                    initialStatement = "Son sevkiyatta tüm vitrin kolileri tükendi, ek sipariş geçtik.",
                    questions = listOf(
                        WitnessQuestion(
                            id = "q_dyn_bk_1",
                            prompt = "Son parti teslimat faturaları yayınevine ulaştı mı?",
                            answer = "Evet, geçen ay 340 adetlik ek irsaliyeyi bizzat muhasebeye teslim ettik.",
                            isBreakthrough = true,
                            weightPoints = 30
                        )
                    )
                )
            ),
            evidenceList = listOf(
                "ISBN & Bandrol resmi çıkış belgesi",
                "Yayınevi telif sözleşmesi (%${publishedBook.royaltyRate})"
            ),
            choices = listOf(
                CourtCaseChoice(
                    id = "dyn_bk_win",
                    label = "Tam Telif Farkı & Faiz Talebi",
                    summary = "Bandrol kayıtlarını sunarak eksik ödenen telif farkını talep et.",
                    legalBasis = "FSEK m.48 & TBK m.112",
                    isFairVerdict = true,
                    rewardMoney = 2400L,
                    reputationDelta = 15,
                    worldIncomeDelta = 1200L,
                    outcomeNote = "Kitabının eksik telif farkı tahsil edildi ve bekleyen gelir kasana aktarıldı!"
                ),
                CourtCaseChoice(
                    id = "dyn_bk_settle",
                    label = "Uzlaşma ile Kısmi Tahsilat",
                    summary = "Hızlı sulh anlaşmasıyla yargılamayı uzatmadan tahsil et.",
                    legalBasis = "HMK m.313 Sulh",
                    isFairVerdict = true,
                    rewardMoney = 1250L,
                    reputationDelta = 6,
                    worldIncomeDelta = 500L,
                    outcomeNote = "Taraflar duruşmada uzlaştı; kısmi telif farkı ödendi."
                )
            )
        )
    }

    // 2. Real estate tenant / property dispute if player owns real estate beyond starter
    if (ownedRealEstate.isNotEmpty()) {
        val estateName = RealEstateType.entries.firstOrNull { ownedRealEstate.contains(it.name) }?.label ?: "Moda Villası"
        dynamicList += CourtCase(
            id = "dyn_rent_dispute_$simDay",
            docketNumber = "2026/${240 + simDay}-S",
            courtDivision = "Kadıköy 3. Sulh Hukuk Mahkemesi",
            salonLabel = "2. Duruşma Salonu",
            scheduledTimeLabel = "13:15",
            title = "$estateName Kira & Aidat Uyuşmazlığı",
            category = "Kişisel Dava · Kira",
            lawReference = "TBK m.315 & m.344",
            plaintiff = playerName,
            defendant = "Kiracı Demir Lojistik",
            summary = "$estateName mülkünde 2 aydır geciken kira ve ortak gider aidatlarının tahsili ya da tahliye davası.",
            worldEffectHint = "Mülk kira gelirlerini ve semtteki kiracı güvenilirliğini etkiler.",
            isPersonalPlayerCase = true,
            lawyerRetainerCost = 450L,
            evidenceItems = listOf(
                CourtEvidenceItem(
                    id = "ev_dyn_re_1",
                    title = "Noter İhtarname & Kira Kontratı",
                    documentType = "Resmi İhtar",
                    summary = "30 günlük yasal ödeme süresi veren noter ihtarnamesi.",
                    inspectionNote = "İnceleme: Tebligat kiracıya usulüne uygun ulaşmış ve 30 günlük süre dolmuş.",
                    isContradiction = false,
                    weightPoints = 25
                ),
                CourtEvidenceItem(
                    id = "ev_dyn_re_2",
                    title = "Kiracının 'Ödeme Yapıldı' Dekontu",
                    documentType = "Banka Fişi",
                    summary = "Kiracının sunduğu havale dekontu kopyası.",
                    inspectionNote = "ÇELİŞKİ YAKALANDI: Dekonttaki IBAN farklı bir hesaba ait ve işlem 'iptal edildi' damgalı!",
                    isContradiction = true,
                    weightPoints = 35
                )
            ),
            witnesses = listOf(
                CourtWitness(
                    id = "w_dyn_re_1",
                    name = "Site Yöneticisi Nermin Hanım",
                    roleTitle = "Tanık · Apartman Yönetimi",
                    initialStatement = "Son iki ayın aidatını da site hesabına yatırmadılar.",
                    questions = listOf(
                        WitnessQuestion(
                            id = "q_dyn_re_1",
                            prompt = "Kiracıya yönetim tarafından da borç bildirimi yapıldı mı?",
                            answer = "Evet, yazılı tutanakla iki kez bildirdik ama ödeme gelmedi.",
                            isBreakthrough = true,
                            weightPoints = 25
                        )
                    )
                )
            ),
            evidenceList = listOf(
                "Noter ihtarname ve kira kontratı",
                "Banka dekontu inceleme kaydı"
            ),
            choices = listOf(
                CourtCaseChoice(
                    id = "dyn_re_collect",
                    label = "Gecikmiş Kira + Faiz Tahsili & İhtar",
                    summary = "Sahte dekontu çürütüp tüm kira birikimini tahsil et.",
                    legalBasis = "TBK m.315 Temerrüt",
                    isFairVerdict = true,
                    rewardMoney = 2150L,
                    reputationDelta = 12,
                    worldIncomeDelta = 950L,
                    outcomeNote = "Sahte dekont çürütüldü! Gecikmiş kiralar ve faiz kasana yatırıldı."
                ),
                CourtCaseChoice(
                    id = "dyn_re_grace",
                    label = "Son 15 Gün Ödeme Süresi Tanı",
                    summary = "Kiracıya taksit imkanı verip tahliyeyi ertele.",
                    legalBasis = "HMK Sulh & Hakkaniyet",
                    isFairVerdict = true,
                    rewardMoney = 950L,
                    reputationDelta = 8,
                    worldIncomeDelta = 400L,
                    outcomeNote = "Uzlaşmacı tavrın mahallede takdir topladı; ilk taksit yatırıldı."
                )
            )
        )
    }

    // 3. Business inspection / labor compliance case if player owns a business
    if (ownedBusinesses.isNotEmpty()) {
        val bizName = BusinessIndustry.entries.firstOrNull { ownedBusinesses.contains(it.name) }?.label ?: "Moda İşletmesi"
        dynamicList += CourtCase(
            id = "dyn_biz_audit_$simDay",
            docketNumber = "2026/${310 + simDay}-İ",
            courtDivision = "İstanbul 2. İdare & İş Mahkemesi",
            salonLabel = "4. Duruşma Salonu",
            scheduledTimeLabel = "15:15",
            title = "$bizName Ruhsat & Denetim İtirazı",
            category = "Kişisel Dava · Ticaret",
            lawReference = "2577 İYUK & İşyeri Yönetmeliği",
            plaintiff = playerName,
            defendant = "Kadıköy Belediye Encümeni",
            summary = "$bizName işletmene kesilen yüksek gürültü ve tabela cezasının iptali başvurusu.",
            worldEffectHint = "İşletme kâr marjını ve ticari itibarını etkiler.",
            isPersonalPlayerCase = true,
            lawyerRetainerCost = 500L,
            evidenceItems = listOf(
                CourtEvidenceItem(
                    id = "ev_dyn_bz_1",
                    title = "Yetkili Akustik & Hijyen Uygunluk Belgesi",
                    documentType = "Ruhsat Eki",
                    summary = "İşletmenin geçen ay aldığı TSE uygunluk sertifikası.",
                    inspectionNote = "ÇELİŞKİ YAKALANDI: Ceza tutanağında 'ölçüm cihazı kalibrasyon tarihi' 2 yıl geçmiş görünüyor!",
                    isContradiction = true,
                    weightPoints = 35
                )
            ),
            witnesses = listOf(
                CourtWitness(
                    id = "w_dyn_bz_1",
                    name = "İşletme Müdürü Sinan",
                    roleTitle = "Tanık · İşletme Yetkilisi",
                    initialStatement = "Denetim sırasında tüm ruhsatlarımız ve ses yalıtımımız tamdı.",
                    questions = listOf(
                        WitnessQuestion(
                            id = "q_dyn_bz_1",
                            prompt = "Ölçüm tutanağına itiraz şerhi düştünüz mü?",
                            answer = "Evet, cihazın kalibrasyon etiketinin eski olduğunu tutanağın altına yazdırdım.",
                            isBreakthrough = true,
                            weightPoints = 30
                        )
                    )
                )
            ),
            evidenceList = listOf(
                "TSE uygunluk sertifikası",
                "Kalibrasyon tarihli zabıta ölçüm tutanağı"
            ),
            choices = listOf(
                CourtCaseChoice(
                    id = "dyn_bz_annul",
                    label = "Usulsüz Cezanın İptali & İade",
                    summary = "Kalibrasyonsuz ölçümü gerekçe göstererek cezayı iptal ettir.",
                    legalBasis = "İYUK m.2 İdari İşlemin İptali",
                    isFairVerdict = true,
                    rewardMoney = 1900L,
                    reputationDelta = 14,
                    worldIncomeDelta = 800L,
                    outcomeNote = "İdari para cezası iptal edildi ve işletme kâr payın artırıldı!"
                ),
                CourtCaseChoice(
                    id = "dyn_bz_reduce",
                    label = "Uzlaşma ile Yarı İndirim",
                    summary = "İdari süreci hızlandırıp yarı bedelle kapat.",
                    legalBasis = "Kabahatler Kanunu m.17",
                    isFairVerdict = true,
                    rewardMoney = 880L,
                    reputationDelta = 5,
                    outcomeNote = "Dosya uzlaşmayla kapandı; işletme faaliyetine kesintisiz devam ediyor."
                )
            )
        )
    }

    // 4. Marriage / Prenup verification case if player is married
    if (profile.spouseName.isNotBlank()) {
        dynamicList += CourtCase(
            id = "dyn_spouse_prenup_$simDay",
            docketNumber = "2026/${402 + simDay}-A",
            courtDivision = "Kadıköy 1. Aile Mahkemesi",
            salonLabel = "2. Duruşma Salonu",
            scheduledTimeLabel = "11:45",
            title = "Aile Varlığı & Mal Rejimi Tespit Başvurusu",
            category = "Kişisel Dava · Aile",
            lawReference = "TMK m.242 & m.202",
            plaintiff = playerName,
            defendant = "${profile.spouseName} (Aile Varlığı Tespiti)",
            summary = if (profile.prenupSigned) {
                "Noter onaylı Mal Ayrılığı Sözleşmesi kapsamında kişisel telif ve mal varlıklarının tescil tespiti."
            } else {
                "Mal Ayrılığı Sözleşmesi bulunmadığı için evlilik içi birikimlerin paylaşım oranının tespiti."
            },
            worldEffectHint = "TMK m.242 sözleşmenin evlilik içi varlıkları gerçek koruma gücünü test eder.",
            isPersonalPlayerCase = true,
            lawyerRetainerCost = 400L,
            evidenceItems = listOf(
                CourtEvidenceItem(
                    id = "ev_dyn_sp_1",
                    title = if (profile.prenupSigned) "Noter Tasdikli Mal Ayrılığı Sözleşmesi" else "Evlilik Cüzdanı (Yasal Mal Rejimi)",
                    documentType = "Nüfus & Noter Kaydı",
                    summary = "Kişisel birikim (${profile.money} ₺) ve eş varlığı (${profile.spouseMoney} ₺) beyanı.",
                    inspectionNote = if (profile.prenupSigned) {
                        "İnceleme: Sözleşme yürürlükte! Kişisel telif ve gayrimenkuller tamamen senin güvencende."
                    } else {
                        "BULGU: Noter sözleşmesi imzalanmamış! Adliye'den TMK m.242 sözleşmesi imzalamak varlığını korur."
                    },
                    isContradiction = !profile.prenupSigned,
                    weightPoints = 35
                )
            ),
            witnesses = listOf(
                CourtWitness(
                    id = "w_dyn_sp_1",
                    name = profile.spouseName,
                    roleTitle = "Eş · Beyan Sahibi",
                    initialStatement = if (profile.prenupSigned) {
                        "Mal ayrılığı sözleşmemize ikimiz de saygı duyuyoruz."
                    } else {
                        "Ortak gelir ve giderlerimizin yasal çerçevede netleşmesini istiyorum."
                    },
                    questions = listOf(
                        WitnessQuestion(
                            id = "q_dyn_sp_1",
                            prompt = "Kişisel yazarlık ve yatırım gelirlerinin ayrı kalmasında mutabık mısınız?",
                            answer = if (profile.prenupSigned) {
                                "Elbette, sözleşmemiz bu konuda çok net."
                            } else {
                                "Noter onaylı sözleşme imzalarsak resmi olarak da ayrı kalabilir."
                            },
                            isBreakthrough = true,
                            weightPoints = 30
                        )
                    )
                )
            ),
            evidenceList = listOf(
                if (profile.prenupSigned) "Yürürlükteki TMK m.242 Mal Ayrılığı Sözleşmesi" else "Yasal Edinilmiş Mallara Katılma Kaydı"
            ),
            choices = listOf(
                CourtCaseChoice(
                    id = "dyn_sp_protect",
                    label = if (profile.prenupSigned) "Mal Ayrılığı Tescilini Onayla" else "Kişisel Mal Beyanını Kayda Geçir",
                    summary = if (profile.prenupSigned) "TMK m.242 korumasıyla varlıkları tescille." else "Önceki birikimlerini kişisel mal olarak şerh düş.",
                    legalBasis = "TMK m.242 & m.220",
                    isFairVerdict = true,
                    rewardMoney = if (profile.prenupSigned) 1800L else 950L,
                    reputationDelta = if (profile.prenupSigned) 14 else 6,
                    outcomeNote = if (profile.prenupSigned) {
                        "Noter onaylı Mal Ayrılığı Sözleşmen tam koruma sağladı!"
                    } else {
                        "Kişisel varlık şerhi işlendi; tam koruma için yukarıdaki Mal Ayrılığı Sözleşmesi'ni imzalayabilirsin."
                    }
                )
            )
        )
    }

    return dynamicList + ISTANBUL_COURT_CASES
}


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
