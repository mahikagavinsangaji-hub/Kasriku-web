package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.domain.model.BusinessTemplates
import com.example.domain.model.TemplateProductItem

const val TEMPLATE_IMAGE_PREFIX = "tpl://"

fun templateImageUri(code: String): String = "$TEMPLATE_IMAGE_PREFIX${code.trim().uppercase()}"

fun isTemplateImageUri(raw: String): Boolean = raw.trim().startsWith(TEMPLATE_IMAGE_PREFIX, ignoreCase = true)

fun extractTemplateCode(raw: String): String = raw.trim().removePrefix(TEMPLATE_IMAGE_PREFIX).trim().uppercase()

data class TemplateProductVisual(
    val code: String,
    val templateId: String,
    @DrawableRes val productDrawable: Int,
    val accent: Color,
    val badgeText: String = "",
    @DrawableRes val categoryDrawable: Int
)

object TemplateProductVisuals {
    private val templateItemsByCode: Map<String, Pair<String, TemplateProductItem>> by lazy {
        buildMap {
            BusinessTemplates.all.forEach { tpl ->
                tpl.items.forEach { item ->
                    put(item.kodeBarcode.uppercase(), tpl.id to item)
                }
            }
        }
    }

    @DrawableRes
    fun categoryDrawableRes(templateId: String): Int = when (templateId) {
        "warung" -> R.drawable.img_tpl_cat_warung
        "rumah_makan" -> R.drawable.img_tpl_cat_rumah_makan
        "minuman" -> R.drawable.img_tpl_cat_minuman
        "bakery_kue" -> R.drawable.img_tpl_cat_bakery_kue
        "minimarket" -> R.drawable.img_tpl_cat_minimarket
        "laundry" -> R.drawable.img_tpl_cat_laundry
        "konter" -> R.drawable.img_tpl_cat_konter
        "apotik" -> R.drawable.img_tpl_cat_apotik
        "fashion" -> R.drawable.img_tpl_cat_fashion
        "skincare_kosmetik" -> R.drawable.img_tpl_cat_skincare_kosmetik
        "petshop" -> R.drawable.img_tpl_cat_petshop
        "bengkel_otomotif" -> R.drawable.img_tpl_cat_bengkel_otomotif
        "material_bangunan" -> R.drawable.img_tpl_cat_material_bangunan
        "atk_fotokopi" -> R.drawable.img_tpl_cat_atk_fotokopi
        "elektronik_aksesoris" -> R.drawable.img_tpl_cat_elektronik_aksesoris
        "jasa_umum" -> R.drawable.img_tpl_cat_jasa_umum
        else -> R.drawable.img_tpl_cat_warung
    }

    fun resolve(codeOrUri: String, fallbackName: String = ""): TemplateProductVisual {
        val code = extractTemplateCode(codeOrUri)
        val entry = templateItemsByCode[code]
        val templateId = entry?.first ?: inferTemplateIdFromCode(code)
        val name = entry?.second?.namaProduk ?: fallbackName
        val category = entry?.second?.kategori.orEmpty()
        val n = name.lowercase()
        val c = category.lowercase()

        val productDrawable = pickPhotoRes(templateId, n, c)
        val accent = Color(pickAccentHex(templateId))
        val badge = extractBadge(code, name)

        return TemplateProductVisual(
            code = code,
            templateId = templateId,
            productDrawable = productDrawable,
            accent = accent,
            badgeText = badge,
            categoryDrawable = categoryDrawableRes(templateId)
        )
    }

    fun allTemplateCodes(): Set<String> = templateItemsByCode.keys

    private fun inferTemplateIdFromCode(code: String): String = when {
        code.startsWith("WRG") -> "warung"
        code.startsWith("RMK") -> "rumah_makan"
        code.startsWith("MNMK") -> "minimarket"
        code.startsWith("MNM") -> "minuman"
        code.startsWith("BKR") -> "bakery_kue"
        code.startsWith("LDR") -> "laundry"
        code.startsWith("KNT") -> "konter"
        code.startsWith("APT") -> "apotik"
        code.startsWith("FSH") -> "fashion"
        code.startsWith("SKN") -> "skincare_kosmetik"
        code.startsWith("PET") -> "petshop"
        code.startsWith("BKL") -> "bengkel_otomotif"
        code.startsWith("TBG") -> "material_bangunan"
        code.startsWith("ATK") -> "atk_fotokopi"
        code.startsWith("ELK") -> "elektronik_aksesoris"
        code.startsWith("JSA") -> "jasa_umum"
        else -> "warung"
    }

    @DrawableRes
    private fun pickPhotoRes(templateId: String, n: String, c: String): Int = when {
        // --- WARUNG & SEMBAKO ---
        "beras" in n -> R.drawable.img_p_beras
        "minyak goreng" in n -> R.drawable.img_p_minyak_goreng
        "margarin" in n -> R.drawable.img_p_minyak_goreng
        "gula merah" in n || "gula aren" in n -> R.drawable.img_p_gula_pasir
        "gula" in n -> R.drawable.img_p_gula_pasir
        "telur" in n && templateId == "warung" -> R.drawable.img_p_telur
        "tepung" in n -> R.drawable.img_p_tepung
        "garam" in n || "penyedap" in n -> R.drawable.img_p_garam
        "kecap" in n -> R.drawable.img_p_kecap
        "saus" in n || "sambal" in n -> R.drawable.img_p_saus_sambal
        "santan" in n -> R.drawable.img_p_susu_uht
        "sarden" in n -> R.drawable.img_p_rendang
        "mie instan" in n -> R.drawable.img_p_mie_instan
        "kopi sachet" in n -> R.drawable.img_p_americano
        "kopi susu gula aren sachet" in n -> R.drawable.img_p_kopi_susu
        "teh celup" in n -> R.drawable.img_p_es_teh
        "galon" in n -> R.drawable.img_p_galon
        "air mineral" in n -> R.drawable.img_p_air_mineral
        "gas lpg" in n -> R.drawable.img_p_gas_lpg
        "bawang merah" in n -> R.drawable.img_p_bawang_merah
        "bawang putih" in n -> R.drawable.img_p_bawang_putih
        "susu kental manis" in n -> R.drawable.img_p_susu_uht
        "obat nyamuk" in n -> R.drawable.img_p_pembersih_lantai

        // --- RUMAH MAKAN & RESTO ---
        "ayam bakar" in n -> R.drawable.img_p_ayam_bakar
        "ayam geprek" in n -> R.drawable.img_p_ayam_geprek
        "ayam kremes" in n || "bebek goreng" in n -> R.drawable.img_p_ayam_geprek
        "pecel lele" in n || "ikan nila" in n -> R.drawable.img_p_pecel_lele
        "soto betawi" in n -> R.drawable.img_p_soto_ayam
        "soto " in n -> R.drawable.img_p_soto_ayam
        "rawon" in n -> R.drawable.img_p_rawon
        "sop iga" in n -> R.drawable.img_p_bakso
        "bakso" in n -> R.drawable.img_p_bakso
        "mie ayam" in n -> R.drawable.img_p_mie_ayam
        "nasi goreng" in n -> R.drawable.img_p_nasi_goreng
        "mie goreng" in n -> R.drawable.img_p_mie_goreng
        "nasi putih" in n -> R.drawable.img_p_beras
        "sate " in n -> R.drawable.img_p_sate_ayam
        "rendang" in n -> R.drawable.img_p_rendang
        "tempe" in n || "tahu" in n || "bakwan" in n || "mendoan" in n -> R.drawable.img_p_tempe_tahu
        "telur dadar" in n || "ceplok" in n -> R.drawable.img_p_telur
        "kerupuk" in n -> R.drawable.img_p_keripik
        "gado-gado" in n || "capcay" in n || "kangkung" in n -> R.drawable.img_p_mie_goreng
        "es teh" in n -> R.drawable.img_p_es_teh
        "es jeruk" in n -> R.drawable.img_p_es_jeruk
        "jus alpukat" in n -> R.drawable.img_p_jus_alpukat
        "es campur" in n || "es teler" in n -> R.drawable.img_p_es_campur

        // --- KEDAI KOPI & BOBA ---
        "caramel macchiato" in n || "butterscotch" in n -> R.drawable.img_p_caramel_macchiato
        "kopi susu" in n -> R.drawable.img_p_kopi_susu
        "americano" in n || "espresso" in n || "v60" in n -> R.drawable.img_p_americano
        "caffe latte" in n || "cappuccino" in n || "vanilla latte" in n || "hazelnut" in n || "kopi latte" in n -> R.drawable.img_p_caffe_latte
        "matcha" in n || "green thai" in n -> R.drawable.img_p_matcha_latte
        "taro" in n -> R.drawable.img_p_taro_latte
        "red velvet" in n || "strawberry" in n || "yogurt drink" in n -> R.drawable.img_p_red_velvet_latte
        "cokelat klasik" in n || "frappe" in n -> R.drawable.img_p_cokelat_es
        "boba" in n || "jelly" in n -> R.drawable.img_p_boba_milk
        "thai tea" in n -> R.drawable.img_p_thai_tea
        "lemon tea" in n -> R.drawable.img_p_lemon_tea
        "lychee" in n || "peach" in n -> R.drawable.img_p_lychee_tea
        "mango" in n -> R.drawable.img_p_mango_yakult
        "mojito" in n || "isotonik" in n -> R.drawable.img_p_mojito
        "cheese cream" in n -> R.drawable.img_p_caffe_latte
        "kentang goreng" in n -> R.drawable.img_p_kentang_goreng
        "roti bakar" in n -> R.drawable.img_p_roti_bakar

        // --- BAKERY & KUE ---
        "roti tawar" in n -> R.drawable.img_p_roti_tawar
        "roti sisir" in n || "roti sobek" in n || "roti abon" in n || "roti sosis" in n || "roti krim" in n -> R.drawable.img_p_roti_sisir
        "croissant" in n || "pain au" in n || "cromboloni" in n -> R.drawable.img_p_croissant
        "bomboloni" in n -> R.drawable.img_p_bomboloni
        "donat" in n -> R.drawable.img_p_donat_gula
        "brownies" in n -> R.drawable.img_p_brownies
        "bolu" in n -> R.drawable.img_p_bolu_gulung
        "cheesecake" in n -> R.drawable.img_p_cheesecake
        "tart" in n || "lilin" in n || "topper" in n -> R.drawable.img_p_kue_tart
        "risoles" in n -> R.drawable.img_p_risoles
        "pastel" in n -> R.drawable.img_p_pastel
        "lemper" in n -> R.drawable.img_p_lemper
        "choux" in n || "soes" in n -> R.drawable.img_p_choux_soes
        "cinnamon" in n -> R.drawable.img_p_cinnamon_roll
        "tiramisu" in n || "pudding" in n -> R.drawable.img_p_tiramisu
        "nastar" in n -> R.drawable.img_p_nastar

        // --- MINIMARKET, HOME CARE & SNACKS ---
        "susu uht" in n -> R.drawable.img_p_susu_uht
        "biskuit" in n -> R.drawable.img_p_biskuit
        "keripik" in n || "kacang atom" in n -> R.drawable.img_p_keripik
        "wafer" in n || "cokelat kacang" in n || "permen" in n -> R.drawable.img_p_cokelat_batang
        "es krim" in n -> R.drawable.img_p_es_krim
        "teh melati" in n -> R.drawable.img_p_es_teh
        "nugget" in n -> R.drawable.img_p_nugget
        "sosis" in n -> R.drawable.img_p_sosis
        "deterjen" in n -> R.drawable.img_p_deterjen
        "cuci piring" in n -> R.drawable.img_p_cuci_piring
        "pewangi" in n || "parfum laundry" in n -> R.drawable.img_p_pewangi
        "sabun mandi" in n -> R.drawable.img_p_sabun_batang
        "shampo" in n && templateId != "petshop" -> R.drawable.img_p_shampo
        "pasta gigi" in n || "sikat gigi" in n -> R.drawable.img_p_pasta_gigi
        "deodorant" in n -> R.drawable.img_p_facial_wash
        "tisu" in n || "pembalut" in n -> R.drawable.img_p_tisu
        "popok" in n -> R.drawable.img_p_popok_bayi
        "baterai" in n -> R.drawable.img_p_baterai_aa
        "pembersih lantai" in n -> R.drawable.img_p_pembersih_lantai
        "kantong sampah" in n -> R.drawable.img_p_kantong_sampah

        // --- LAUNDRY ---
        "setrika" in n && templateId == "laundry" -> R.drawable.img_p_setrika
        "sepatu" in n || "unyellowing" in n -> R.drawable.img_p_sepatu_cuci
        "bedcover" in n || "sprei" in n || "bantal" in n || "gorden" in n || "boneka" in n -> R.drawable.img_p_bedcover
        "karpet" in n || "keset" in n -> R.drawable.img_p_karpet
        "tas ransel" in n -> R.drawable.img_p_tas_ransel
        "helm" in n -> R.drawable.img_p_helm
        "stroller" in n || "antar jemput" in n -> R.drawable.img_p_laundry_lipat
        templateId == "laundry" -> R.drawable.img_p_laundry_lipat

        // --- KONTER & GADGET ---
        "powerbank" in n -> R.drawable.img_p_powerbank
        "adapter" in n || "charger" in n -> R.drawable.img_p_charger_usb
        "tws" in n || "earbuds" in n -> R.drawable.img_p_tws_earbuds
        "earphone" in n || "headset" in n -> R.drawable.img_p_earphone
        "softcase" in n || "tempered" in n || "pelindung" in n -> R.drawable.img_p_case_hp
        "smartwatch" in n -> R.drawable.img_p_smartwatch
        "microsd" in n || "kartu memori" in n || "kartu perdana" in n -> R.drawable.img_p_microsd
        "wifi" in n -> R.drawable.img_p_wifi_router
        "kabel data" in n || "pulsa" in n || "kuota" in n || "token" in n || "pdam" in n || "e-wallet" in n || "holder" in n || "lcd" in n -> R.drawable.img_p_kabel_hp

        // --- APOTEK & KESEHATAN ---
        "termometer" in n -> R.drawable.img_p_termometer
        "tensimeter" in n || "cek tensi" in n -> R.drawable.img_p_tensimeter
        "plester" in n || "kasa" in n || "koyo" in n || "tes kehamilan" in n -> R.drawable.img_p_plester_p3k
        "alkohol" in n || "povidone" in n || "sanitizer" in n -> R.drawable.img_p_alkohol_antiseptik
        "masker medis" in n -> R.drawable.img_p_masker_medis
        "minyak kayu putih" in n || "telon" in n || "minyak angin" in n || "tetes mata" in n -> R.drawable.img_p_minyak_kayu_putih
        "sirup" in n || "madu" in n -> R.drawable.img_p_sirup_obat
        "vitamin" in n || "multivitamin" in n -> R.drawable.img_p_vitamin_botol
        "balsem" in n || "salep" in n -> R.drawable.img_p_moisturizer
        templateId == "apotik" -> R.drawable.img_p_obat_strip

        // --- FASHION ---
        "kaos polo" in n -> R.drawable.img_p_kaos_polo
        "kaos " in n && "kaki" !in n -> R.drawable.img_p_kaos_polos
        "kemeja" in n -> R.drawable.img_p_kemeja_flanel
        "celana" in n || "rok " in n -> R.drawable.img_p_celana_jeans
        "hijab" in n || "pashmina" in n || "ciput" in n || "bros" in n -> R.drawable.img_p_hijab
        "gamis" in n || "tunik" in n || "blouse" in n || "koko" in n || "mukena" in n -> R.drawable.img_p_gamis_tunik
        "hoodie" in n || "cardigan" in n || "jaket" in n || "blazer" in n -> R.drawable.img_p_jaket_hoodie
        "tote bag" in n || "selempang" in n -> R.drawable.img_p_tote_bag
        "ikat pinggang" in n -> R.drawable.img_p_ikat_pinggang
        "sandal" in n || "kaos kaki" in n || "topi" in n -> R.drawable.img_p_sandal
        templateId == "fashion" -> R.drawable.img_p_kaos_polos

        // --- SKINCARE & KOSMETIK ---
        "lip cream" in n || "pensil alis" in n || "mascara" in n || "blush" in n -> R.drawable.img_p_lip_cream
        "cushion" in n || "bedak" in n || "beauty blender" in n -> R.drawable.img_p_cushion
        "serum" in n || "toner" in n || "hair mist" in n || "setting spray" in n -> R.drawable.img_p_serum_botol
        "moisturizer" in n || "balm" in n || "clay mask" in n || "scrub" in n -> R.drawable.img_p_moisturizer
        "creambath" in n || "hair spa" in n || "potong & cuci" in n -> R.drawable.img_p_cukur_rambut
        "manicure" in n || "pedicure" in n || "eyelash" in n || "facial wajah" in n -> R.drawable.img_p_moisturizer
        templateId == "skincare_kosmetik" -> R.drawable.img_p_facial_wash

        // --- PET SHOP ---
        "pasir" in n || "litter" in n -> R.drawable.img_p_pasir_kucing
        "shampo" in n && templateId == "petshop" -> R.drawable.img_p_shampo
        "grooming" in n || "gunting kuku" in n || "sisir" in n -> R.drawable.img_p_cukur_rambut
        "vitamin" in n || "obat" in n -> R.drawable.img_p_vitamin_botol
        "tas pet" in n -> R.drawable.img_p_tas_ransel
        templateId == "petshop" -> R.drawable.img_p_makanan_kucing

        // --- BENGKEL OTOMOTIF ---
        "oli" in n || "minyak rem" in n || "coolant" in n || "pembersih karburator" in n -> R.drawable.img_p_oli_motor
        "busi" in n -> R.drawable.img_p_busi
        "ban " in n || "pentil" in n || "cairan anti bocor" in n -> R.drawable.img_p_ban_motor
        "lampu" in n && templateId == "bengkel_otomotif" -> R.drawable.img_p_lampu_led
        "aki " in n -> R.drawable.img_p_powerbank
        "servis" in n -> R.drawable.img_p_palu_obeng
        templateId == "bengkel_otomotif" -> R.drawable.img_p_kampas_rem

        // --- MATERIAL BANGUNAN ---
        "semen" in n -> R.drawable.img_p_semen
        "cat " in n || "thinner" in n || "kuas" in n || "rol cat" in n || "amplas" in n -> R.drawable.img_p_cat_kuas
        "pipa" in n || "keni" in n || "seal tape" in n || "lem pipa" in n -> R.drawable.img_p_pipa_pvc
        "kran" in n -> R.drawable.img_p_kran_air
        "lampu" in n && templateId == "material_bangunan" -> R.drawable.img_p_lampu_led
        "stop kontak" in n || "saklar" in n || "kabel" in n || "isolasi" in n -> R.drawable.img_p_stop_kontak
        templateId == "material_bangunan" -> R.drawable.img_p_palu_obeng

        // --- ATK & FOTOKOPI ---
        "kertas" in n || "amplop" in n || "sticky" in n || "map" in n || "ordner" in n -> R.drawable.img_p_kertas_hvs
        "tinta printer" in n -> R.drawable.img_p_printer
        templateId == "atk_fotokopi" -> R.drawable.img_p_buku_pulpen

        // --- ELEKTRONIK & PC ---
        "mouse" in n -> R.drawable.img_p_mouse_pc
        "keyboard" in n -> R.drawable.img_p_keyboard_pc
        "flashdisk" in n || "usb hub" in n || "ssd" in n -> R.drawable.img_p_flashdisk
        "hdmi" in n || "kabel lan" in n -> R.drawable.img_p_kabel_hdmi
        "stop kontak" in n -> R.drawable.img_p_stop_kontak
        "speaker" in n -> R.drawable.img_p_speaker_bt
        "headset" in n || "mic " in n -> R.drawable.img_p_earphone
        "rice cooker" in n || "toaster" in n || "teko" in n -> R.drawable.img_p_rice_cooker
        "blender" in n -> R.drawable.img_p_blender
        "setrika" in n -> R.drawable.img_p_setrika
        "wifi" in n -> R.drawable.img_p_wifi_router
        "lampu" in n -> R.drawable.img_p_lampu_led
        "baterai" in n -> R.drawable.img_p_baterai_aa
        templateId == "elektronik_aksesoris" -> R.drawable.img_p_mouse_pc

        // --- JASA UMUM, CETAK & BARBERSHOP ---
        "print" in n || "fotokopi" in n || "scan" in n || "foto" in n || "spanduk" in n ||
            "desain" in n || "undangan" in n || "kartu nama" in n || "stiker" in n -> R.drawable.img_p_printer
        "jilid" in n || "laminating" in n || "pengetikan" in n -> R.drawable.img_p_kertas_hvs
        "potong rambut" in n || "cukur" in n || "semir" in n || "creambath" in n || "pomade" in n -> R.drawable.img_p_cukur_rambut
        "cuci motor" in n || "cuci mobil" in n || "wax" in n || "fogging" in n -> R.drawable.img_p_helm
        "laptop" in n || "servis elektronik" in n -> R.drawable.img_p_keyboard_pc
        templateId == "jasa_umum" -> R.drawable.img_p_palu_obeng

        else -> categoryDrawableRes(templateId)
    }

    private fun pickAccentHex(templateId: String): Long = when (templateId) {
        "warung" -> 0xFFB86214
        "rumah_makan" -> 0xFFC2491F
        "minuman" -> 0xFF7A4B27
        "bakery_kue" -> 0xFFB26A27
        "minimarket" -> 0xFF1565C0
        "laundry" -> 0xFF00798C
        "konter" -> 0xFF3949AB
        "apotik" -> 0xFF1B7F56
        "fashion" -> 0xFF6B5344
        "skincare_kosmetik" -> 0xFFB0436E
        "petshop" -> 0xFFAA7314
        "bengkel_otomotif" -> 0xFF37474F
        "material_bangunan" -> 0xFF6D583F
        "atk_fotokopi" -> 0xFF1E5AA8
        "elektronik_aksesoris" -> 0xFF2B4C7E
        "jasa_umum" -> 0xFF53409E
        else -> 0xFF335075
    }

    private fun extractBadge(code: String, name: String): String {
        val gb = Regex("""(\d+\s*GB)""", RegexOption.IGNORE_CASE).find(name)?.groupValues?.get(1)
        if (gb != null) return gb.replace(" ", "").uppercase()

        val spf = Regex("""(SPF\s*\d+)""", RegexOption.IGNORE_CASE).find(name)?.groupValues?.get(1)
        if (spf != null) return spf.replace(" ", "").uppercase()

        val watt = Regex("""(\d+W)""", RegexOption.IGNORE_CASE).find(name)?.groupValues?.get(1)
        if (watt != null) return watt.uppercase()

        if (code.startsWith("KNT")) {
            val rb = Regex("""(\d+)rb""", RegexOption.IGNORE_CASE).find(name)?.groupValues?.get(1)
            if (rb != null) return "${rb}K"
            val pln = Regex("""PLN\s*(\d+)\.000""", RegexOption.IGNORE_CASE).find(name)?.groupValues?.get(1)
            if (pln != null) return "${pln}K"
        }

        val kg = Regex("""(\d+(?:\.\d+)?)\s*(kg|L|ml|gr|g)\b""", RegexOption.IGNORE_CASE).find(name)
        if (kg != null && (code.startsWith("WRG") || code.startsWith("MNMK") || code.startsWith("BKL") || code.startsWith("TBG"))) {
            return "${kg.groupValues[1]}${kg.groupValues[2].lowercase()}"
        }
        return ""
    }
}
