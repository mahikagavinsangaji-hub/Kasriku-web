package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.Blender
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Cable
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Carpenter
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DryCleaning
import androidx.compose.material.icons.rounded.Earbuds
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.ElectricalServices
import androidx.compose.material.icons.rounded.EmojiFoodBeverage
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FormatPaint
import androidx.compose.material.icons.rounded.GasMeter
import androidx.compose.material.icons.rounded.Hardware
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Icecream
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Iron
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalCarWash
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalLaundryService
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LunchDining
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.OilBarrel
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Plumbing
import androidx.compose.material.icons.rounded.Power
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.PropaneTank
import androidx.compose.material.icons.rounded.RamenDining
import androidx.compose.material.icons.rounded.RiceBowl
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Sanitizer
import androidx.compose.material.icons.rounded.Scanner
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SetMeal
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.Soap
import androidx.compose.material.icons.rounded.SoupKitchen
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.SportsHandball
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.TireRepair
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
    val icon: ImageVector,
    val bgTop: Color,
    val bgBottom: Color,
    val accent: Color,
    val badgeText: String = "",
    @DrawableRes val categoryDrawable: Int
)

private data class Palette(val top: Long, val bottom: Long, val accent: Long)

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

        val icon = pickIcon(templateId, n, c)
        val palette = pickPalette(templateId, n, c)
        val badge = extractBadge(code, name)

        return TemplateProductVisual(
            code = code,
            templateId = templateId,
            icon = icon,
            bgTop = Color(palette.top),
            bgBottom = Color(palette.bottom),
            accent = Color(palette.accent),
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

    private fun pickIcon(templateId: String, n: String, c: String): ImageVector = when {
        // Warung & Groceries
        "telur" in n -> Icons.Rounded.Egg
        "gas lpg" in n -> Icons.Rounded.PropaneTank
        "galon" in n -> Icons.Rounded.WaterDrop
        "air mineral" in n -> Icons.Rounded.WaterDrop
        "beras" in n -> Icons.Rounded.RiceBowl
        "minyak goreng" in n || "margarin" in n || "santan" in n -> Icons.Rounded.WaterDrop
        "gula" in n || "garam" in n || "tepung" in n || "penyedap" in n -> Icons.Rounded.Inventory2
        "kecap" in n || "saus" in n -> Icons.Rounded.LocalDrink
        "bawang" in n -> Icons.Rounded.Spa
        "sarden" in n -> Icons.Rounded.SetMeal
        "mie " in n -> Icons.Rounded.RamenDining
        "deterjen" in n || "pewangi" in n || "pembersih lantai" in n || "cuci piring" in n -> Icons.Rounded.CleaningServices
        "sabun" in n || "shampo" in n || "pasta gigi" in n || "sikat gigi" in n || "deodorant" in n -> Icons.Rounded.Soap
        "obat nyamuk" in n -> Icons.Rounded.Security
        "tisu" in n || "popok" in n || "pembalut" in n || "kantong sampah" in n -> Icons.Rounded.Layers

        // Restaurant & Food
        "soto" in n || "rawon" in n || "bakso" in n || "sop " in n -> Icons.Rounded.SoupKitchen
        "mie ayam" in n || "mie goreng" in n -> Icons.Rounded.RamenDining
        "nasi" in n || "rendang" in n || "bebek" in n || "ikan nila" in n || "pecel" in n -> Icons.Rounded.RiceBowl
        "sate" in n || "gado" in n || "capcay" in n || "kangkung" in n -> Icons.Rounded.SetMeal
        "tempe" in n || "bakwan" in n || "kerupuk" in n || "sambal" in n -> Icons.Rounded.LunchDining
        "es campur" in n || "es teler" in n -> Icons.Rounded.Icecream
        "jus " in n || "jeruk" in n || "yogurt" in n -> Icons.Rounded.LocalDrink

        // Drinks / Coffee / Boba / Tea
        "matcha" in n || "teh " in n || "thai tea" in n || "lemon tea" in n || "lychee" in n || "peach" in n -> Icons.Rounded.EmojiFoodBeverage
        "boba" in n -> Icons.Rounded.LocalDrink
        "espresso" in n || "americano" in n || "v60" in n || "kopi" in n || "latte" in n || "cappuccino" in n || "macchiato" in n -> Icons.Rounded.Coffee
        "frappe" in n || "smoothie" in n || "cokelat" in n || "mojito" in n || "mango yakult" in n || "susu" in n -> Icons.Rounded.LocalCafe
        "roti bakar" in n || "kentang goreng" in n -> Icons.Rounded.Fastfood
        "topping" in c || "cheese cream" in n || "jelly" in n -> Icons.Rounded.AutoAwesome

        // Bakery & Cakes
        "tart" in n || "ulang tahun" in n || "red velvet slice" in n || "tiramisu" in n || "cheesecake" in n -> Icons.Rounded.Cake
        "lilin" in n || "topper" in n -> Icons.Rounded.LocalFireDepartment
        "croissant" in n || "donat" in n || "bomboloni" in n || "roti" in n || "bolu" in n || "brownies" in n ||
            "choux" in n || "pain au" in n || "cromboloni" in n || "cinnamon" in n || "risoles" in n ||
            "pastel" in n || "lemper" in n || "nastar" in n -> Icons.Rounded.BakeryDining
        "pudding" in n -> Icons.Rounded.Icecream

        // Minimarket / Frozen / Snacks
        "es krim" in n -> Icons.Rounded.Icecream
        "nugget" in n || "sosis" in n || "beku" in c -> Icons.Rounded.AcUnit
        "biskuit" in n || "keripik" in n || "kacang" in n || "wafer" in n || "permen" in n -> Icons.Rounded.Fastfood
        "baterai" in n -> Icons.Rounded.BatteryStd

        // Laundry
        "bedcover" in n || "sprei" in n || "bantal" in n || "boneka" in n || "gorden" in n -> Icons.Rounded.Bed
        "karpet" in n || "keset" in n -> Icons.Rounded.Layers
        "jas " in n || "gaun" in n || "gamis" in n || "kemeja" in n || "jaket" in n -> Icons.Rounded.DryCleaning
        "sepatu" in n || "unyellowing" in n -> Icons.Rounded.SportsHandball
        "tas " in n && templateId == "laundry" -> Icons.Rounded.Work
        "setrika" in n -> Icons.Rounded.Iron
        "helm" in n -> Icons.Rounded.TwoWheeler
        "antar jemput" in n -> Icons.Rounded.LocalShipping
        "parfum" in n || "noda" in n -> Icons.Rounded.AutoFixHigh
        templateId == "laundry" -> Icons.Rounded.LocalLaundryService

        // Konter & Gadget
        "kartu perdana" in n || "microsd" in n || "kartu memori" in n -> Icons.Rounded.SimCard
        "kuota" in n || "wifi" in n -> Icons.Rounded.Wifi
        "pulsa" in n -> Icons.Rounded.PhoneAndroid
        "token listrik" in n || "pln" in n -> Icons.Rounded.Bolt
        "pdam" in n || "bpjs" in n || "tagihan" in n -> Icons.Rounded.CreditCard
        "e-wallet" in n || "top up" in n -> Icons.Rounded.AccountBalanceWallet
        "kabel" in n -> Icons.Rounded.Cable
        "adapter" in n || "charger" in n -> Icons.Rounded.Power
        "powerbank" in n -> Icons.Rounded.BatteryChargingFull
        "earbuds" in n || "tws" in n -> Icons.Rounded.Earbuds
        "earphone" in n || "headset" in n -> Icons.Rounded.HeadsetMic
        "tempered" in n || "softcase" in n || "pelindung" in n -> Icons.Rounded.Security
        "smartwatch" in n -> Icons.Rounded.Watch
        "holder" in n -> Icons.Rounded.PhoneAndroid

        // Apotek & Kesehatan
        "termometer" in n -> Icons.Rounded.Thermostat
        "tensimeter" in n || "cek tensi" in n -> Icons.Rounded.MonitorHeart
        "plester" in n || "kasa" in n || "alkohol" in n || "povidone" in n || "koyo" in n -> Icons.Rounded.MedicalServices
        "sanitizer" in n -> Icons.Rounded.Sanitizer
        "masker medis" in n -> Icons.Rounded.HealthAndSafety
        "tetes mata" in n || "minyak" in n && templateId == "apotik" || "madu" in n || "sirup" in n -> Icons.Rounded.WaterDrop
        "tes kehamilan" in n -> Icons.Rounded.Science
        "vitamin" in n || "herbal" in c -> Icons.Rounded.HealthAndSafety
        templateId == "apotik" -> Icons.Rounded.LocalPharmacy

        // Fashion
        "hijab" in n || "pashmina" in n || "bergo" in n || "ciput" in n || "mukena" in n -> Icons.Rounded.Style
        "tote bag" in n || "selempang" in n -> Icons.Rounded.ShoppingBag
        "ikat pinggang" in n || "topi" in n || "bros" in n || "kaos kaki" in n -> Icons.Rounded.Diamond
        "sandal" in n -> Icons.Rounded.SportsHandball
        templateId == "fashion" -> Icons.Rounded.Checkroom

        // Skincare & Salon
        "serum" in n || "toner" in n || "micellar" in n || "setting spray" in n || "hair mist" in n -> Icons.Rounded.WaterDrop
        "lip cream" in n || "blush" in n || "pensil alis" in n || "mascara" in n -> Icons.Rounded.AutoFixHigh
        "cushion" in n || "bedak" in n || "sponge" in n || "blender" in n && templateId == "skincare_kosmetik" -> Icons.Rounded.Palette
        "sunscreen" in n -> Icons.Rounded.LightMode
        "creambath" in n || "hair spa" in n || "potong & cuci" in n || "pedicure" in n || "manicure" in n || "eyelash" in n -> Icons.Rounded.ContentCut
        "facial" in n && "salon" in c -> Icons.Rounded.Face
        templateId == "skincare_kosmetik" -> Icons.Rounded.Spa

        // Pet Shop
        "makanan" in n || "snack" in n && templateId == "petshop" || "susu formula" in n -> Icons.Rounded.Pets
        "kalung" in n || "harness" in n || "mainan" in n || "garukan" in n -> Icons.Rounded.AutoAwesome
        "gunting kuku" in n || "sisir" in n || "grooming" in n || "penitipan" in n -> Icons.Rounded.ContentCut
        "pasir" in n || "litter" in n -> Icons.Rounded.CleaningServices
        templateId == "petshop" -> Icons.Rounded.Pets

        // Bengkel Otomotif
        "oli" in n || "minyak rem" in n || "coolant" in n || "semprot" in n || "spray" in n -> Icons.Rounded.OilBarrel
        "ban " in n || "pentil" in n || "tambal ban" in n -> Icons.Rounded.TireRepair
        "aki " in n -> Icons.Rounded.BatteryChargingFull
        "lampu" in n && templateId == "bengkel_otomotif" -> Icons.Rounded.Lightbulb
        "busi" in n -> Icons.Rounded.ElectricBolt
        "kampas" in n || "v-belt" in n || "roller" in n || "gir " in n || "bearing" in n || "seal" in n || "filter" in n -> Icons.Rounded.Settings
        "servis" in n || "ecu" in n -> Icons.Rounded.Build
        templateId == "bengkel_otomotif" -> Icons.Rounded.TwoWheeler

        // Material Bangunan
        "cat " in n || "thinner" in n -> Icons.Rounded.FormatPaint
        "kuas" in n || "rol cat" in n -> Icons.Rounded.Brush
        "amplas" in n -> Icons.Rounded.Layers
        "pipa" in n || "kran" in n || "keni" in n || "seal tape" in n || "lem pipa" in n -> Icons.Rounded.Plumbing
        "lampu" in n -> Icons.Rounded.Lightbulb
        "stop kontak" in n || "saklar" in n -> Icons.Rounded.Power
        "kabel" in n -> Icons.Rounded.ElectricalServices
        "isolasi" in n -> Icons.Rounded.GasMeter
        "meteran" in n -> Icons.Rounded.Straighten
        "gergaji" in n -> Icons.Rounded.Carpenter
        "palu" in n || "obeng" in n || "paku" in n || "sekrup" in n || "kunci pintu" in n -> Icons.Rounded.Hardware
        templateId == "material_bangunan" -> Icons.Rounded.Inventory2

        // ATK & Fotokopi
        "buku" in n -> Icons.Rounded.MenuBook
        "kertas" in n || "amplop" in n || "sticky" in n -> Icons.Rounded.Description
        "map" in n || "ordner" in n -> Icons.Rounded.Folder
        "kalkulator" in n -> Icons.Rounded.Calculate
        "tinta" in n -> Icons.Rounded.WaterDrop
        "gunting" in n || "cutter" in n -> Icons.Rounded.ContentCut
        "penggaris" in n -> Icons.Rounded.Straighten
        "crayon" in n || "stabilo" in n || "spidol" in n -> Icons.Rounded.ColorLens
        "stapler" in n || "staples" in n || "binder clip" in n -> Icons.Rounded.Inventory2
        templateId == "atk_fotokopi" -> Icons.Rounded.Edit

        // Elektronik & PC
        "mouse" in n -> Icons.Rounded.Mouse
        "keyboard" in n -> Icons.Rounded.Keyboard
        "flashdisk" in n || "ssd" in n || "usb hub" in n -> Icons.Rounded.Usb
        "hdmi" in n || "kabel lan" in n -> Icons.Rounded.Cable
        "wifi" in n -> Icons.Rounded.Router
        "webcam" in n -> Icons.Rounded.Videocam
        "speaker" in n -> Icons.Rounded.Speaker
        "ring light" in n -> Icons.Rounded.CameraAlt
        "mic " in n -> Icons.Rounded.Mic
        "tripod" in n -> Icons.Rounded.PhotoCamera
        "kipas" in n || "cooling pad" in n -> Icons.Rounded.Air
        "rice cooker" in n || "toaster" in n || "teko" in n -> Icons.Rounded.Kitchen
        "blender" in n -> Icons.Rounded.Blender
        "setrika" in n -> Icons.Rounded.Iron
        "lampu" in n -> Icons.Rounded.Lightbulb
        "hair dryer" in n -> Icons.Rounded.Air
        templateId == "elektronik_aksesoris" -> Icons.Rounded.Devices

        // Jasa Umum, Cetak & Barbershop
        "print" in n || "fotokopi" in n || "undangan" in n || "kartu nama" in n || "stiker" in n -> Icons.Rounded.Print
        "scan" in n -> Icons.Rounded.Scanner
        "foto" in n -> Icons.Rounded.Image
        "spanduk" in n || "banner" in n -> Icons.Rounded.Layers
        "desain" in n -> Icons.Rounded.Palette
        "jilid" in n || "laminating" in n || "pengetikan" in n -> Icons.Rounded.Description
        "potong rambut" in n || "cukur" in n || "semir" in n || "creambath" in n || "pomade" in n -> Icons.Rounded.ContentCut
        "cuci motor" in n || "cuci mobil" in n || "wax" in n || "fogging" in n -> Icons.Rounded.LocalCarWash
        "install ulang" in n || "laptop" in n -> Icons.Rounded.Memory
        templateId == "jasa_umum" -> Icons.Rounded.Build

        else -> Icons.Rounded.Inventory2
    }

    private fun pickPalette(templateId: String, n: String, c: String): Palette = when {
        // Distinctive beverage & food colors first!
        "matcha" in n || "green thai" in n || "kangkung" in n -> Palette(0xFFE5F6E3, 0xFFC5E8C0, 0xFF2D7A3E)
        "taro" in n || "lavender" in n -> Palette(0xFFF1E8FA, 0xFFDFCCF2, 0xFF6B3FA0)
        "red velvet" in n || "stroberi" in n || "strawberry" in n || "sambal" in n || "tomat" in n -> Palette(0xFFFCE6E8, 0xFFF5C6CC, 0xFFC0394B)
        "cokelat" in n || "brown sugar" in n || "kopi" in n || "espresso" in n || "americano" in n || "latte" in n || "cappuccino" in n ->
            Palette(0xFFF4E8DC, 0xFFE3CCB5, 0xFF6D4325)
        "thai tea" in n || "jeruk" in n || "mango" in n || "madu" in n || "karamel" in n || "caramel" in n || "peach" in n ->
            Palette(0xFFFFEED9, 0xFFF9D5AA, 0xFFC96A1B)
        "lemon" in n || "telur" in n || "pisang" in n || "margarin" in n -> Palette(0xFFFFF8D9, 0xFFF7E7A4, 0xFFB08400)
        "air mineral" in n || "es krim" in n || "beku" in c || "susu uht full" in n -> Palette(0xFFE3F2FD, 0xFFBBDEFB, 0xFF1565C0)
        "gas lpg" in n -> Palette(0xFFE2F5E9, 0xFFBDE6CB, 0xFF1E7E45)
        "lychee" in n || "pink" in n || "lip cream" in n || "blush" in n || "makeup" in c -> Palette(0xFFFCE4EC, 0xFFF4C2D3, 0xFFAD2E5E)

        // Template-consistent editorial pastel palettes
        templateId == "warung" -> Palette(0xFFFFF3E0, 0xFFF7DFBE, 0xFFB86214)
        templateId == "rumah_makan" -> Palette(0xFFFFECE2, 0xFFF8CFB9, 0xFFC2491F)
        templateId == "minuman" -> Palette(0xFFF5E9DC, 0xFFE5CEB6, 0xFF7A4B27)
        templateId == "bakery_kue" -> Palette(0xFFFFF4E6, 0xFFF8DCC0, 0xFFB26A27)
        templateId == "minimarket" -> Palette(0xFFE3F2FD, 0xFFC7E2FA, 0xFF1565C0)
        templateId == "laundry" -> Palette(0xFFE0F7FA, 0xFFBCEAF0, 0xFF00798C)
        templateId == "konter" -> Palette(0xFFE8EAF6, 0xFFCBD1EE, 0xFF3949AB)
        templateId == "apotik" -> Palette(0xFFE3F6EE, 0xFFC0E9D8, 0xFF1B7F56)
        templateId == "fashion" -> Palette(0xFFF5EFE8, 0xFFE5D7C8, 0xFF6B5344)
        templateId == "skincare_kosmetik" -> Palette(0xFFFDEAF0, 0xFFF6CEDC, 0xFFB0436E)
        templateId == "petshop" -> Palette(0xFFFFF5D9, 0xFFF7E4AD, 0xFFAA7314)
        templateId == "bengkel_otomotif" -> Palette(0xFFECEFF1, 0xFFD4DCE0, 0xFF37474F)
        templateId == "material_bangunan" -> Palette(0xFFEFECE6, 0xFFDAD3C6, 0xFF6D583F)
        templateId == "atk_fotokopi" -> Palette(0xFFE6F0FA, 0xFFC8DDF5, 0xFF1E5AA8)
        templateId == "elektronik_aksesoris" -> Palette(0xFFE8EEF5, 0xFFCCD9E8, 0xFF2B4C7E)
        templateId == "jasa_umum" -> Palette(0xFFEDEAF6, 0xFFD6CFF0, 0xFF53409E)
        else -> Palette(0xFFEFF3F8, 0xFFDCE4EE, 0xFF335075)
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
