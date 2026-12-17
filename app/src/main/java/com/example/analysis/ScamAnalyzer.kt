package com.example.analysis

import com.example.model.AppLanguage
import com.example.model.RiskSignal
import com.example.model.ScanAnalysisResult
import com.example.model.ScanSourceType

object ScamAnalyzer {

    private val urlRegex = Regex(
        pattern = """(?i)\b(?:https?://|www\.)[^\s<>"{}|\\^`\[\]]+|\b[a-z0-9.-]+\.(?:xyz|top|tk|ml|ga|cf|gq|click|link|buzz|club|site|online|vip|icu|win|info|live|apk|cc|pw|bid|in|com|org|net)(?:/[^\s<>"{}|\\^`\[\]]*)?""",
        option = RegexOption.IGNORE_CASE
    )

    private val ipUrlRegex = Regex("""https?://\d{1,3}(?:\.\d{1,3}){3}(?::\d+)?(?:/\S*)?""")

    private val upiIdRegex = Regex("""(?i)\b[a-z0-9._-]{2,}@(?:ybl|okaxis|okicici|oksbi|okhdfcbank|paytm|ibl|axl|apl|upi|icici|sbi)\b""")

    private val phoneInTextRegex = Regex("""(?<!\d)(?:\+?\d{1,3}[\s-]?)?(?:\d[\s-]?){8,13}\d(?!\d)""")

    private val shortenerDomains = listOf(
        "bit.ly", "tinyurl.com", "t.co", "cutt.ly", "rb.gy", "shorturl.at",
        "is.gd", "ow.ly", "goo.gl", "tiny.cc", "rebrand.ly", "v.gd"
    )

    private val suspiciousTlds = listOf(
        ".xyz", ".top", ".tk", ".ml", ".ga", ".cf", ".gq", ".click",
        ".link", ".buzz", ".club", ".site", ".online", ".vip", ".icu",
        ".win", ".live", ".apk", ".pw", ".bid"
    )

    private val officialDomains = listOf(
        "sbi.co.in", "onlinesbi.sbi", "hdfcbank.com", "icicibank.com",
        "axisbank.com", "rbi.org.in", "cybercrime.gov.in", "uidai.gov.in",
        "incometax.gov.in", "parivahan.gov.in", "gov.in", "nic.in", "npci.org.in"
    )

    private val redKeywordRules: List<Pair<Regex, String>> = listOf(
        Regex("""(?i)\b(?:otp|one[\s-]?time[\s-]?password)\b|ओटीपी""") to "OTP demand",
        Regex("""(?i)\b(?:upi[\s-]?pin|atm[\s-]?pin|mpin|cvv|card[\s-]?pin|secret[\s-]?pin)\b|सीवीवी|पिन\s*नंबर|पिन\s*टाका""") to "PIN / CVV request",
        Regex("""(?i)\b(?:kyc|e-?kyc|re-?kyc)\b|केवाईसी|केवायसी""") to "KYC threat / update claim",
        Regex("""(?i)\b(?:account\s*(?:will\s*be\s*)?(?:blocked|suspended|frozen|closed|deactivated)|sim\s*(?:will\s*be\s*)?blocked|pan\s*(?:card)?\s*(?:update|link|blocked))\b|खाता\s*बंद|खाते\s*बंद|सिम\s*बंद|पॅन\s*कार्ड""") to "Account / SIM / PAN block threat",
        Regex("""(?i)\b(?:electricity\s*(?:bill|power|connection)\s*(?:disconnect|cut|overdue)|power\s*will\s*be\s*disconnected)\b|बिजली\s*काटी|वीज\s*पुरवठा\s*खंडित""") to "Electricity disconnection scam",
        Regex("""(?i)\b(?:anydesk|teamviewer|quicksupport|rustdesk|screen\s*share|remote\s*access)\b""") to "Remote screen-sharing app request",
        Regex("""(?i)\b(?:digital\s*arrest|arrest\s*warrant|cbi|narcotics|money\s*laundering|customs\s*(?:seized|parcel)|fedex\s*parcel|police\s*verification\s*case)\b|डिजिटल\s*अरेस्ट|अरेस्ट\s*वारंट""") to "Fake police / digital arrest threat",
        Regex("""(?i)\b(?:lottery|jackpot|kbc\s*winner|you\s*(?:have\s*)?won|won\s*(?:rs\.?|₹|\$)\s*\d+|lucky\s*draw|claim\s*(?:your\s*)?prize)\b|लॉटरी|इनाम\s*जीता|बक्षीस\s*जिंकले""") to "Lottery / prize trap",
        Regex("""(?i)\b(?:processing\s*fee|registration\s*fee|advance\s*fee|security\s*deposit|pay\s*(?:rs\.?|₹)\s*\d+\s*to\s*(?:receive|claim|unlock)|scan\s*(?:qr|code)\s*to\s*receive)\b|प्रोसेसिंग\s*फीस""") to "Advance fee / QR receive scam",
        Regex("""(?i)\b(?:password|netbanking\s*id|debit\s*card\s*number|16[\s-]?digit\s*card)\b|पासवर्ड""") to "Credential / card theft attempt",
        Regex("""(?i)\.apk\b|install\s*(?:this\s*)?app\s*(?:link|file)""") to "Suspicious APK download"
    )

    private val yellowKeywordRules: List<Pair<Regex, String>> = listOf(
        Regex("""(?i)\b(?:urgent|immediately|act\s*now|last\s*warning|within\s*\d+\s*hours?|expires?\s*today|final\s*notice|verify\s*now)\b|तुरंत|अंतिम\s*चेतावनी|तातडीने|शेवटची\s*संधी""") to "Artificial urgency / pressure",
        Regex("""(?i)\b(?:cashback|reward\s*points?|refund|bonus|free\s*gift|subsidy|scholarship|pm\s*yojana)\b|कैशबैक|रिफंड|बोनस""") to "Unverified reward / refund claim",
        Regex("""(?i)\b(?:part[\s-]?time\s*job|work\s*from\s*home|earn\s*daily|daily\s*income|telegram\s*task|guaranteed\s*profit|double\s*money|crypto\s*signal)\b|घर\s*बैठे\s*कमाएं|घरबसल्या\s*कमवा""") to "Unverified job / investment offer",
        Regex("""(?i)\b(?:bank|rbi|sbi|hdfc|icici|axis|paytm|phonepe|gpay|aadhaar|pan|courier|parcel|loan\s*approved|credit\s*card\s*limit)\b|बैंक|बँक|आधार|कर्ज""") to "Financial / official entity mention (unverified source)",
        Regex("""(?i)\b(?:click\s*(?:here|link)|tap\s*link|call\s*(?:this|helpline)\s*number|whatsapp\s*(?:us|now)|forward\s*to)\b|लिंक\s*पर\s*क्लिक|लिंकवर\s*क्लिक""") to "Action prompt / call-to-action"
    )

    private val highRiskCountryCodes = mapOf(
        "+92" to "Pakistan (+92) — common origin for lottery/WhatsApp impersonation scams",
        "0092" to "Pakistan (0092) — common origin for lottery/WhatsApp impersonation scams",
        "+234" to "Nigeria (+234) — high-risk advance-fee scam origin",
        "+855" to "Cambodia (+855) — common task/cyber-scam call center origin",
        "+84" to "Vietnam (+84) — frequent international spam/task scam origin",
        "+62" to "Indonesia (+62) — common fake WhatsApp/job scam origin",
        "+375" to "Belarus (+375) — frequent missed-call wangiri fraud prefix",
        "+371" to "Latvia (+371) — frequent missed-call wangiri fraud prefix"
    )

    private val cautionCountryCodes = mapOf(
        "+1" to "North America (+1) — frequently spoofed via VoIP for fake tech/customs calls",
        "+44" to "UK (+44) — verify if unexpected or via WhatsApp",
        "+971" to "UAE (+971) — verify international caller identity",
        "+60" to "Malaysia (+60) — verify unexpected international call",
        "+65" to "Singapore (+65) — verify unexpected international call",
        "+66" to "Thailand (+66) — verify unexpected international call"
    )

    fun analyzeText(
        rawText: String,
        sourceType: ScanSourceType,
        language: AppLanguage
    ): ScanAnalysisResult {
        val text = rawText.trim()
        val redHits = mutableListOf<String>()
        val yellowHits = mutableListOf<String>()

        val urls = urlRegex.findAll(text).map { it.value.trimEnd('.', ',', ';', ')', ']') }.distinct().toList()
        val ipUrls = ipUrlRegex.findAll(text).map { it.value }.distinct().toList()

        for (ipUrl in ipUrls) {
            redHits.add("Raw IP URL: \"$ipUrl\"")
        }

        for (url in urls) {
            val lowerUrl = url.lowercase()
            val isOfficial = officialDomains.any { domain ->
                lowerUrl.contains("://$domain") || lowerUrl.contains(".$domain") || lowerUrl.startsWith(domain)
            }
            val isShortener = shortenerDomains.any { lowerUrl.contains(it) }
            val hasSuspiciousTld = suspiciousTlds.any { lowerUrl.contains(it) }
            val hasBrandSpoof = listOf("sbi", "hdfc", "icici", "rbi", "kyc", "paytm", "phonepe", "uidai", "aadhaar", "pan", "epfo", "pmkisan")
                .any { brand -> lowerUrl.contains(brand) } && !isOfficial

            when {
                hasBrandSpoof || (hasSuspiciousTld && !isOfficial) -> {
                    redHits.add("Suspicious phishing link: \"$url\"")
                }
                isShortener -> {
                    yellowHits.add("Shortened hidden URL: \"$url\"")
                }
                lowerUrl.startsWith("http://") -> {
                    yellowHits.add("Unencrypted HTTP link: \"$url\"")
                }
                !isOfficial -> {
                    yellowHits.add("External link to verify: \"$url\"")
                }
            }
        }

        upiIdRegex.findAll(text).map { it.value }.distinct().forEach { upi ->
            yellowHits.add("UPI handle found: \"$upi\"")
        }

        for ((regex, label) in redKeywordRules) {
            val match = regex.find(text)
            if (match != null) {
                redHits.add("$label: \"${match.value.trim()}\"")
            }
        }

        phoneInTextRegex.findAll(text).map { it.value.trim() }.distinct().forEach { phone ->
            val compact = phone.replace(Regex("[\\s-]"), "")
            highRiskCountryCodes.entries.firstOrNull { compact.startsWith(it.key) }?.let { (prefix, _) ->
                redHits.add("High-risk foreign number ($prefix): \"$phone\"")
            }
        }

        for ((regex, label) in yellowKeywordRules) {
            val match = regex.find(text)
            if (match != null) {
                yellowHits.add("$label: \"${match.value.trim()}\"")
            }
        }

        val allRed = redHits.distinct()
        val allYellow = yellowHits.distinct()

        return when {
            allRed.isNotEmpty() || (allYellow.size >= 3) -> {
                val combined = (allRed + allYellow).distinct()
                buildResult(
                    signal = RiskSignal.RED,
                    sourceType = sourceType,
                    analyzedContent = text,
                    detectedElements = combined,
                    language = language
                )
            }
            allYellow.isNotEmpty() -> {
                buildResult(
                    signal = RiskSignal.YELLOW,
                    sourceType = sourceType,
                    analyzedContent = text,
                    detectedElements = allYellow,
                    language = language
                )
            }
            else -> {
                buildResult(
                    signal = RiskSignal.GREEN,
                    sourceType = sourceType,
                    analyzedContent = text,
                    detectedElements = emptyList(),
                    language = language
                )
            }
        }
    }

    fun analyzePhoneNumber(
        rawNumber: String,
        language: AppLanguage
    ): ScanAnalysisResult {
        val cleaned = rawNumber.trim()
        val compact = cleaned.replace(Regex("[\\s\\-()]"), "")
        val digitsOnly = compact.removePrefix("+")

        val redHits = mutableListOf<String>()
        val yellowHits = mutableListOf<String>()

        highRiskCountryCodes.entries.firstOrNull { compact.startsWith(it.key) }?.let { (_, desc) ->
            redHits.add(desc)
        }

        if (redHits.isEmpty()) {
            cautionCountryCodes.entries.firstOrNull { compact.startsWith(it.key) }?.let { (_, desc) ->
                yellowHits.add(desc)
            }
        }

        if (Regex("[a-zA-Z\\u0900-\\u097F]{3,}").containsMatchIn(cleaned)) {
            val textCheck = analyzeText(cleaned, ScanSourceType.PHONE_NUMBER, language)
            if (textCheck.signal == RiskSignal.RED) {
                redHits.addAll(textCheck.detectedElements)
            } else if (textCheck.signal == RiskSignal.YELLOW) {
                yellowHits.addAll(textCheck.detectedElements)
            }
        }

        when {
            digitsOnly.length < 7 && digitsOnly !in setOf("100", "108", "112", "1930", "181", "1098") -> {
                yellowHits.add("Unusually short or incomplete number: \"$cleaned\"")
            }
            Regex("""(\d)\1{5,}""").containsMatchIn(digitsOnly) -> {
                redHits.add("Spoofed / repeating digit pattern detected in \"$cleaned\"")
            }
            digitsOnly.startsWith("140") && digitsOnly.length == 10 -> {
                yellowHits.add("TRAI 140-series telemarketing / promotional caller: \"$cleaned\"")
            }
            digitsOnly.startsWith("160") && digitsOnly.length == 10 -> {
                yellowHits.add("160-series banking/service number — verify via official bank app before sharing info")
            }
            digitsOnly.startsWith("1800") -> {
                yellowHits.add("Toll-free pattern \"$cleaned\" — confirm it matches your bank's official website")
            }
            compact.startsWith("+") && !compact.startsWith("+91") && redHits.isEmpty() && yellowHits.isEmpty() -> {
                val code = compact.take(4)
                yellowHits.add("Unverified international caller prefix ($code): \"$cleaned\"")
            }
            (compact.startsWith("+91") && digitsOnly.removePrefix("91").length != 10) ||
                (!compact.startsWith("+") && digitsOnly.length == 10 && digitsOnly.first() !in '6'..'9' && !digitsOnly.startsWith("140") && !digitsOnly.startsWith("160")) -> {
                yellowHits.add("Non-standard mobile/VoIP number format: \"$cleaned\"")
            }
        }

        return when {
            redHits.isNotEmpty() -> buildResult(
                signal = RiskSignal.RED,
                sourceType = ScanSourceType.PHONE_NUMBER,
                analyzedContent = cleaned,
                detectedElements = redHits.distinct(),
                language = language
            )
            yellowHits.isNotEmpty() -> buildResult(
                signal = RiskSignal.YELLOW,
                sourceType = ScanSourceType.PHONE_NUMBER,
                analyzedContent = cleaned,
                detectedElements = yellowHits.distinct(),
                language = language
            )
            else -> buildResult(
                signal = RiskSignal.GREEN,
                sourceType = ScanSourceType.PHONE_NUMBER,
                analyzedContent = cleaned,
                detectedElements = listOf("Standard format verified: \"$cleaned\" (no scam country code or spam pattern)"),
                language = language
            )
        }
    }

    private fun buildResult(
        signal: RiskSignal,
        sourceType: ScanSourceType,
        analyzedContent: String,
        detectedElements: List<String>,
        language: AppLanguage
    ): ScanAnalysisResult {
        val count = detectedElements.size
        val previewSnippet = analyzedContent.replace("\n", " ").take(72).let {
            if (analyzedContent.length > 72) "$it..." else it
        }

        val (headline, advice, doNotDo) = when (language) {
            AppLanguage.ENGLISH -> when (signal) {
                RiskSignal.RED -> Triple(
                    "High-risk scam indicators ($count) detected in \"$previewSnippet\"",
                    "Block this sender/caller immediately. If money or OTP was shared, dial 1930 right away.",
                    "Do NOT share any OTP, UPI PIN, or CVV. Do NOT tap unknown links, install APK files, or scan QR codes to 'receive' money."
                )
                RiskSignal.YELLOW -> Triple(
                    "Unverified elements ($count) found — verify carefully before trusting",
                    "Check the official bank/government app or website directly instead of trusting links or claims in this content.",
                    null
                )
                RiskSignal.GREEN -> Triple(
                    "No scam keywords, phishing links, or high-risk threats found in \"$previewSnippet\"",
                    "Content looks safe based on scanned elements. Still stay cautious and never share OTPs or PINs with anyone.",
                    null
                )
            }
            AppLanguage.HINDI -> when (signal) {
                RiskSignal.RED -> Triple(
                    "गंभीर स्कैम संकेत ($count तत्व) मिले: \"$previewSnippet\"",
                    "इस नंबर/संदेश को तुरंत ब्लॉक करें। यदि OTP या पैसे चले गए हैं, तो तुरंत 1930 पर कॉल करें।",
                    "OTP, UPI पिन या CVV कभी साझा न करें। अनजान लिंक न खोलें, APK इंस्टॉल न करें और पैसे पाने के लिए QR कोड स्कैन न करें।"
                )
                RiskSignal.YELLOW -> Triple(
                    "असत्यापित दावे ($count तत्व) मिले — भरोसा करने से पहले जांचें",
                    "इस संदेश के लिंक या नंबर पर भरोसा न करें; सीधे बैंक के आधिकारिक ऐप या वेबसाइट से पुष्टि करें।",
                    null
                )
                RiskSignal.GREEN -> Triple(
                    "कोई स्कैम शब्द, धमकी या फिशिंग लिंक नहीं मिला: \"$previewSnippet\"",
                    "जांचे गए कंटेंट में कोई बड़ा खतरा नहीं मिला। फिर भी किसी को OTP या पिन कभी न बताएं।",
                    null
                )
            }
            AppLanguage.MARATHI -> when (signal) {
                RiskSignal.RED -> Triple(
                    "धोकादायक स्कॅम घटक ($count) आढळले: \"$previewSnippet\"",
                    "हा नंबर/मेसेज लगेच ब्लॉक करा. पैसे किंवा OTP गेला असल्यास ताबडतोब 1930 वर कॉल करा.",
                    "कोणताही OTP, UPI PIN किंवा CVV देऊ नका. अनोळखी लिंक उघडू नका, APK डाउनलोड करू नका किंवा पैसे मिळण्यासाठी QR स्कॅन करू नका."
                )
                RiskSignal.YELLOW -> Triple(
                    "खात्री नसलेले घटक ($count) सापडले — विश्वास ठेवण्यापूर्वी तपासा",
                    "मेसेजमधील लिंक किंवा दाव्यावर विश्वास ठेवू नका; अधिकृत बँक अ‍ॅप किंवा वेबसाइटवरून खात्री करा.",
                    null
                )
                RiskSignal.GREEN -> Triple(
                    "कोणतेही स्कॅम शब्द किंवा फिशिंग लिंक आढळली नाही: \"$previewSnippet\"",
                    "तपासलेल्या मजकुरात धोका आढळला नाही. तरीही कोणालाही OTP किंवा पिन शेअर करू नका.",
                    null
                )
            }
        }

        return ScanAnalysisResult(
            signal = signal,
            riskPercent = signal.percent,
            sourceType = sourceType,
            analyzedContent = analyzedContent,
            headline = headline,
            detectedElements = detectedElements,
            advice = advice,
            doNotDo = doNotDo
        )
    }
}
