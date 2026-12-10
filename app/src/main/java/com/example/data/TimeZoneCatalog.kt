package com.example.data

import java.util.TimeZone

enum class WorldRegion(val titleFa: String, val titleEn: String) {
    ALL("همه", "All"),
    OCEANIA("استرالیا و اقیانوسیه", "Australia & Oceania"),
    ASIA("آسیا و خاورمیانه", "Asia & Middle East"),
    EUROPE("اروپا", "Europe"),
    AMERICAS("آمریکا", "Americas"),
    AFRICA("آفریقا", "Africa");

    fun title(language: AppLanguage): String = when (language) {
        AppLanguage.FA -> titleFa
        AppLanguage.EN -> titleEn
    }
}

data class TimeZoneItem(
    val zoneId: String,
    val cityFa: String,
    val countryFa: String,
    val cityEn: String,
    val region: WorldRegion,
    val searchAliases: String = ""
) {
    val displayTitleFa: String
        get() = if (countryFa.isNotBlank()) "$cityFa، $countryFa" else cityFa

    val countryEn: String
        get() = TimeZoneCatalog.countryFaToEn(countryFa, zoneId)

    val displayTitleEn: String
        get() = if (countryEn.isNotBlank() && !countryEn.equals(cityEn, ignoreCase = true)) {
            "$cityEn, $countryEn"
        } else {
            cityEn
        }

    fun cityName(language: AppLanguage): String = when (language) {
        AppLanguage.FA -> cityFa
        AppLanguage.EN -> cityEn
    }

    fun displayTitle(language: AppLanguage): String = when (language) {
        AppLanguage.FA -> displayTitleFa
        AppLanguage.EN -> displayTitleEn
    }
}

object TimeZoneCatalog {

    private val curatedCities: List<TimeZoneItem> = listOf(
        // Australia & Oceania
        TimeZoneItem("Australia/Sydney", "سیدنی", "استرالیا", "Sydney", WorldRegion.OCEANIA, "استرالیا australia nsw canberra"),
        TimeZoneItem("Australia/Melbourne", "ملبورن", "استرالیا", "Melbourne", WorldRegion.OCEANIA, "استرالیا australia victoria"),
        TimeZoneItem("Australia/Brisbane", "بریزبن", "استرالیا", "Brisbane", WorldRegion.OCEANIA, "استرالیا australia queensland"),
        TimeZoneItem("Australia/Perth", "پرت", "استرالیا", "Perth", WorldRegion.OCEANIA, "استرالیا australia western"),
        TimeZoneItem("Australia/Adelaide", "آدلاید", "استرالیا", "Adelaide", WorldRegion.OCEANIA, "استرالیا australia south"),
        TimeZoneItem("Australia/Darwin", "داروین", "استرالیا", "Darwin", WorldRegion.OCEANIA, "استرالیا australia northern"),
        TimeZoneItem("Australia/Hobart", "هوبارت", "استرالیا", "Hobart", WorldRegion.OCEANIA, "استرالیا australia tasmania"),
        TimeZoneItem("Australia/Canberra", "کانبرا", "استرالیا", "Canberra", WorldRegion.OCEANIA, "استرالیا australia پایتخت"),
        TimeZoneItem("Pacific/Auckland", "اوکلند", "نیوزیلند", "Auckland", WorldRegion.OCEANIA, "نیوزلند new zealand wellington"),
        TimeZoneItem("Pacific/Fiji", "سووا", "فیجی", "Fiji", WorldRegion.OCEANIA, "فیجی fiji"),
        TimeZoneItem("Pacific/Honolulu", "هونولولو", "هاوایی، آمریکا", "Honolulu", WorldRegion.OCEANIA, "هاوایی hawaii usa"),

        // Middle East & Asia
        TimeZoneItem("Asia/Tehran", "تهران", "ایران", "Tehran", WorldRegion.ASIA, "ایران iran شیراز اصفهان مشهد تبریز"),
        TimeZoneItem("Asia/Dubai", "دبی", "امارات", "Dubai", WorldRegion.ASIA, "امارات uae abudhabi ابوظبی"),
        TimeZoneItem("Europe/Istanbul", "استانبول", "ترکیه", "Istanbul", WorldRegion.EUROPE, "ترکیه turkey آنکارا ازمیر"),
        TimeZoneItem("Asia/Riyadh", "ریاض", "عربستان", "Riyadh", WorldRegion.ASIA, "عربستان saudi arabia جده"),
        TimeZoneItem("Asia/Qatar", "دوحه", "قطر", "Doha", WorldRegion.ASIA, "قطر qatar"),
        TimeZoneItem("Asia/Kuwait", "کویت", "کویت", "Kuwait", WorldRegion.ASIA, "کویت kuwait"),
        TimeZoneItem("Asia/Muscat", "مسقط", "عمان", "Muscat", WorldRegion.ASIA, "عمان oman"),
        TimeZoneItem("Asia/Baghdad", "بغداد", "عراق", "Baghdad", WorldRegion.ASIA, "عراق iraq"),
        TimeZoneItem("Asia/Baku", "باکو", "آذربایجان", "Baku", WorldRegion.ASIA, "آذربایجان azerbaijan"),
        TimeZoneItem("Asia/Yerevan", "ایروان", "ارمنستان", "Yerevan", WorldRegion.ASIA, "ارمنستان armenia"),
        TimeZoneItem("Asia/Tbilisi", "تفلیس", "گرجستان", "Tbilisi", WorldRegion.ASIA, "گرجستان georgia"),
        TimeZoneItem("Asia/Kabul", "کابل", "افغانستان", "Kabul", WorldRegion.ASIA, "افغانستان afghanistan"),
        TimeZoneItem("Asia/Karachi", "کراچی", "پاکستان", "Karachi", WorldRegion.ASIA, "پاکستان pakistan"),
        TimeZoneItem("Asia/Kolkata", "دهلی و بمبئی", "هند", "Kolkata", WorldRegion.ASIA, "هند india delhi mumbai bangalore"),
        TimeZoneItem("Asia/Bangkok", "بانکوک", "تایلند", "Bangkok", WorldRegion.ASIA, "تایلند thailand"),
        TimeZoneItem("Asia/Singapore", "سنگاپور", "سنگاپور", "Singapore", WorldRegion.ASIA, "سنگاپور singapore"),
        TimeZoneItem("Asia/Kuala_Lumpur", "کوالالامپور", "مالزی", "Kuala Lumpur", WorldRegion.ASIA, "مالزی malaysia"),
        TimeZoneItem("Asia/Jakarta", "جاکارتا", "اندونزی", "Jakarta", WorldRegion.ASIA, "اندونزی indonesia bali بالی"),
        TimeZoneItem("Asia/Shanghai", "شانگهای و پکن", "چین", "Shanghai", WorldRegion.ASIA, "چین china beijing"),
        TimeZoneItem("Asia/Hong_Kong", "هنگ‌کنگ", "هنگ‌کنگ", "Hong Kong", WorldRegion.ASIA, "هنگ کنگ hong kong"),
        TimeZoneItem("Asia/Taipei", "تایپه", "تایوان", "Taipei", WorldRegion.ASIA, "تایوان taiwan"),
        TimeZoneItem("Asia/Seoul", "سئول", "کره جنوبی", "Seoul", WorldRegion.ASIA, "کره south korea"),
        TimeZoneItem("Asia/Tokyo", "توکیو", "ژاپن", "Tokyo", WorldRegion.ASIA, "ژاپن japan osaka اوساکا"),
        TimeZoneItem("Asia/Manila", "مانیل", "فیلیپین", "Manila", WorldRegion.ASIA, "فیلیپین philippines"),
        TimeZoneItem("Asia/Ho_Chi_Minh", "هوشی‌مین", "ویتنام", "Ho Chi Minh", WorldRegion.ASIA, "ویتنام vietnam"),

        // Europe
        TimeZoneItem("Europe/London", "لندن", "بریتانیا", "London", WorldRegion.EUROPE, "انگلیس uk england britain منچستر"),
        TimeZoneItem("Europe/Paris", "پاریس", "فرانسه", "Paris", WorldRegion.EUROPE, "فرانسه france"),
        TimeZoneItem("Europe/Berlin", "برلین", "آلمان", "Berlin", WorldRegion.EUROPE, "آلمان germany مونیخ فرانکفورت هامبورگ"),
        TimeZoneItem("Europe/Amsterdam", "آمستردام", "هلند", "Amsterdam", WorldRegion.EUROPE, "هلند netherlands"),
        TimeZoneItem("Europe/Brussels", "بروکسل", "بلژیک", "Brussels", WorldRegion.EUROPE, "بلژیک belgium"),
        TimeZoneItem("Europe/Zurich", "زوریخ", "سوئیس", "Zurich", WorldRegion.EUROPE, "سوئیس switzerland ژنو"),
        TimeZoneItem("Europe/Vienna", "وین", "اتریش", "Vienna", WorldRegion.EUROPE, "اتریش austria"),
        TimeZoneItem("Europe/Rome", "رم", "ایتالیا", "Rome", WorldRegion.EUROPE, "ایتالیا italy میلان"),
        TimeZoneItem("Europe/Madrid", "مادرید", "اسپانیا", "Madrid", WorldRegion.EUROPE, "اسپانیا spain بارسلونا"),
        TimeZoneItem("Europe/Lisbon", "لیسبون", "پرتغال", "Lisbon", WorldRegion.EUROPE, "پرتغال portugal"),
        TimeZoneItem("Europe/Dublin", "دوبلین", "ایرلند", "Dublin", WorldRegion.EUROPE, "ایرلند ireland"),
        TimeZoneItem("Europe/Stockholm", "استکهلم", "سوئد", "Stockholm", WorldRegion.EUROPE, "سوئد sweden"),
        TimeZoneItem("Europe/Oslo", "اسلو", "نروژ", "Oslo", WorldRegion.EUROPE, "نروژ norway"),
        TimeZoneItem("Europe/Copenhagen", "کپنهاگ", "دانمارک", "Copenhagen", WorldRegion.EUROPE, "دانمارک denmark"),
        TimeZoneItem("Europe/Helsinki", "هلسینکی", "فنلاند", "Helsinki", WorldRegion.EUROPE, "فنلاند finland"),
        TimeZoneItem("Europe/Warsaw", "ورشو", "لهستان", "Warsaw", WorldRegion.EUROPE, "لهستان poland"),
        TimeZoneItem("Europe/Prague", "پراگ", "جمهوری چک", "Prague", WorldRegion.EUROPE, "چک czech"),
        TimeZoneItem("Europe/Budapest", "بوداپست", "مجارستان", "Budapest", WorldRegion.EUROPE, "مجارستان hungary"),
        TimeZoneItem("Europe/Athens", "آتن", "یونان", "Athens", WorldRegion.EUROPE, "یونان greece"),
        TimeZoneItem("Europe/Moscow", "مسکو", "روسیه", "Moscow", WorldRegion.EUROPE, "روسیه russia"),
        TimeZoneItem("Europe/Kyiv", "کی‌یف", "اوکراین", "Kyiv", WorldRegion.EUROPE, "اوکراین ukraine"),

        // Americas
        TimeZoneItem("America/New_York", "نیویورک", "آمریکا", "New York", WorldRegion.AMERICAS, "آمریکا usa washington miami boston شرق آمریکا est edt"),
        TimeZoneItem("America/Los_Angeles", "لس‌آنجلس", "آمریکا", "Los Angeles", WorldRegion.AMERICAS, "آمریکا usa california san francisco seattle کالیفرنیا غرب آمریکا pst pdt"),
        TimeZoneItem("America/Chicago", "شیکاگو", "آمریکا", "Chicago", WorldRegion.AMERICAS, "آمریکا usa texas dallas houston تگزاس cst cdt"),
        TimeZoneItem("America/Denver", "دنور", "آمریکا", "Denver", WorldRegion.AMERICAS, "آمریکا usa colorado mst mdt"),
        TimeZoneItem("America/Phoenix", "فینیکس", "آمریکا", "Phoenix", WorldRegion.AMERICAS, "آمریکا usa arizona آریزونا"),
        TimeZoneItem("America/Anchorage", "انکوریج", "آلاسکا، آمریکا", "Anchorage", WorldRegion.AMERICAS, "آلاسکا alaska usa"),
        TimeZoneItem("America/Toronto", "تورنتو", "کانادا", "Toronto", WorldRegion.AMERICAS, "کانادا canada ottawa montreal مونترال اتاوا"),
        TimeZoneItem("America/Vancouver", "ونکوور", "کانادا", "Vancouver", WorldRegion.AMERICAS, "کانادا canada"),
        TimeZoneItem("America/Edmonton", "ادمونتون و کلگری", "کانادا", "Edmonton", WorldRegion.AMERICAS, "کانادا canada calgary"),
        TimeZoneItem("America/Halifax", "هالیفاکس", "کانادا", "Halifax", WorldRegion.AMERICAS, "کانادا canada"),
        TimeZoneItem("America/Mexico_City", "مکزیکوسیتی", "مکزیک", "Mexico City", WorldRegion.AMERICAS, "مکزیک mexico"),
        TimeZoneItem("America/Sao_Paulo", "سائوپائولو", "برزیل", "Sao Paulo", WorldRegion.AMERICAS, "برزیل brazil rio"),
        TimeZoneItem("America/Argentina/Buenos_Aires", "بوئنوس‌آیرس", "آرژانتین", "Buenos Aires", WorldRegion.AMERICAS, "آرژانتین argentina"),
        TimeZoneItem("America/Santiago", "سانتیاگو", "شیلی", "Santiago", WorldRegion.AMERICAS, "شیلی chile"),
        TimeZoneItem("America/Bogota", "بوگوتا", "کلمبیا", "Bogota", WorldRegion.AMERICAS, "کلمبیا colombia"),
        TimeZoneItem("America/Lima", "لیما", "پرو", "Lima", WorldRegion.AMERICAS, "پرو peru"),

        // Africa
        TimeZoneItem("Africa/Cairo", "قاهره", "مصر", "Cairo", WorldRegion.AFRICA, "مصر egypt"),
        TimeZoneItem("Africa/Johannesburg", "ژوهانسبورگ", "آفریقای جنوبی", "Johannesburg", WorldRegion.AFRICA, "آفریقای جنوبی south africa cape town"),
        TimeZoneItem("Africa/Casablanca", "کازابلانکا", "مراکش", "Casablanca", WorldRegion.AFRICA, "مراکش morocco"),
        TimeZoneItem("Africa/Nairobi", "نایروبی", "کنیا", "Nairobi", WorldRegion.AFRICA, "کنیا kenya"),
        TimeZoneItem("Africa/Lagos", "لاگوس", "نیجریه", "Lagos", WorldRegion.AFRICA, "نیجریه nigeria"),
        TimeZoneItem("Africa/Algiers", "الجزیره", "الجزایر", "Algiers", WorldRegion.AFRICA, "الجزایر algeria"),
        TimeZoneItem("Africa/Tunis", "تونس", "تونس", "Tunis", WorldRegion.AFRICA, "تونس tunisia"),

        // UTC
        TimeZoneItem("UTC", "زمان هماهنگ جهانی", "UTC", "UTC", WorldRegion.EUROPE, "gmt گرینویچ استاندارد")
    )

    private val curatedById: Map<String, TimeZoneItem> by lazy {
        curatedCities.associateBy { it.zoneId }
    }

    val allZones: List<TimeZoneItem> by lazy {
        val availableIds = TimeZone.getAvailableIDs().toSet()
        val result = ArrayList<TimeZoneItem>(curatedCities.size + 300)
        val seen = HashSet<String>()

        // Curated cities first for top relevance
        for (city in curatedCities) {
            if (city.zoneId in availableIds || city.zoneId == "UTC") {
                result.add(city)
                seen.add(city.zoneId)
            }
        }

        // Add all remaining valid canonical IANA Region/City zones from the Android runtime
        availableIds
            .asSequence()
            .filter { id ->
                id !in seen &&
                    id.contains("/") &&
                    !id.startsWith("Etc/") &&
                    !id.startsWith("SystemV/") &&
                    !id.startsWith("US/") &&
                    !id.startsWith("Canada/") &&
                    !id.startsWith("Brazil/") &&
                    !id.startsWith("Chile/") &&
                    !id.startsWith("Mexico/")
            }
            .sorted()
            .forEach { id ->
                val parts = id.split("/")
                val region = inferRegion(parts.first())
                if (region != null) {
                    val cityRaw = parts.last().replace("_", " ")
                    val regionFa = region.titleFa
                    result.add(
                        TimeZoneItem(
                            zoneId = id,
                            cityFa = cityRaw,
                            countryFa = regionFa,
                            cityEn = cityRaw,
                            region = region,
                            searchAliases = id.replace("/", " ").replace("_", " ")
                        )
                    )
                    seen.add(id)
                }
            }
        result
    }

    fun findById(zoneId: String): TimeZoneItem {
        curatedById[zoneId]?.let { return it }
        allZones.firstOrNull { it.zoneId == zoneId }?.let { return it }
        val parts = zoneId.split("/")
        val cityName = parts.lastOrNull()?.replace("_", " ") ?: zoneId
        val region = inferRegion(parts.firstOrNull().orEmpty()) ?: WorldRegion.ALL
        return TimeZoneItem(
            zoneId = zoneId,
            cityFa = cityName,
            countryFa = "",
            cityEn = cityName,
            region = region
        )
    }

    fun search(query: String, region: WorldRegion, epochMillis: Long): List<TimeZoneItem> {
        val q = query.trim().lowercase()
        return allZones.filter { item ->
            val regionMatches = region == WorldRegion.ALL || item.region == region
            if (!regionMatches) return@filter false
            if (q.isEmpty()) return@filter true

            val offsetStr = TimeZoneEngine.formatUtcOffset(item.zoneId, epochMillis).lowercase()
            item.cityFa.lowercase().contains(q) ||
                item.countryFa.lowercase().contains(q) ||
                item.cityEn.lowercase().contains(q) ||
                item.zoneId.lowercase().contains(q) ||
                item.searchAliases.lowercase().contains(q) ||
                offsetStr.contains(q)
        }
    }

    private fun inferRegion(prefix: String): WorldRegion? = when (prefix) {
        "Australia", "Pacific" -> WorldRegion.OCEANIA
        "Asia", "Indian" -> WorldRegion.ASIA
        "Europe", "Atlantic" -> WorldRegion.EUROPE
        "America" -> WorldRegion.AMERICAS
        "Africa" -> WorldRegion.AFRICA
        else -> null
    }

    private val countryEnMap = mapOf(
        "استرالیا" to "Australia",
        "نیوزیلند" to "New Zealand",
        "فیجی" to "Fiji",
        "هاوایی، آمریکا" to "Hawaii, USA",
        "ایران" to "Iran",
        "امارات" to "UAE",
        "ترکیه" to "Turkey",
        "عربستان" to "Saudi Arabia",
        "قطر" to "Qatar",
        "کویت" to "Kuwait",
        "عمان" to "Oman",
        "عراق" to "Iraq",
        "آذربایجان" to "Azerbaijan",
        "ارمنستان" to "Armenia",
        "گرجستان" to "Georgia",
        "افغانستان" to "Afghanistan",
        "پاکستان" to "Pakistan",
        "هند" to "India",
        "تایلند" to "Thailand",
        "سنگاپور" to "Singapore",
        "مالزی" to "Malaysia",
        "اندونزی" to "Indonesia",
        "چین" to "China",
        "هنگ‌کنگ" to "Hong Kong",
        "تایوان" to "Taiwan",
        "کره جنوبی" to "South Korea",
        "ژاپن" to "Japan",
        "فیلیپین" to "Philippines",
        "ویتنام" to "Vietnam",
        "بریتانیا" to "UK",
        "فرانسه" to "France",
        "آلمان" to "Germany",
        "هلند" to "Netherlands",
        "بلژیک" to "Belgium",
        "سوئیس" to "Switzerland",
        "اتریش" to "Austria",
        "ایتالیا" to "Italy",
        "اسپانیا" to "Spain",
        "پرتغال" to "Portugal",
        "ایرلند" to "Ireland",
        "سوئد" to "Sweden",
        "نروژ" to "Norway",
        "دانمارک" to "Denmark",
        "فنلاند" to "Finland",
        "لهستان" to "Poland",
        "جمهوری چک" to "Czechia",
        "مجارستان" to "Hungary",
        "یونان" to "Greece",
        "روسیه" to "Russia",
        "اوکراین" to "Ukraine",
        "آمریکا" to "USA",
        "آلاسکا، آمریکا" to "Alaska, USA",
        "کانادا" to "Canada",
        "مکزیک" to "Mexico",
        "برزیل" to "Brazil",
        "آرژانتین" to "Argentina",
        "شیلی" to "Chile",
        "کلمبیا" to "Colombia",
        "پرو" to "Peru",
        "مصر" to "Egypt",
        "آفریقای جنوبی" to "South Africa",
        "مراکش" to "Morocco",
        "کنیا" to "Kenya",
        "نیجریه" to "Nigeria",
        "الجزایر" to "Algeria",
        "تونس" to "Tunisia",
        "UTC" to "UTC"
    )

    fun countryFaToEn(countryFa: String, zoneId: String): String {
        countryEnMap[countryFa]?.let { return it }
        val prefix = zoneId.substringBefore("/", "")
        return if (prefix.isNotBlank() && prefix != zoneId) prefix else ""
    }
}
