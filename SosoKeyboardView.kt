package com.sosokeyboard.app

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
import android.text.InputType

class SosoKeyboardView(context: Context, private val ime: SosoInputMethodService) : LinearLayout(context) {
    private val pink = Color.rgb(204, 76, 151)
    private val purple = Color.rgb(111, 65, 143)
    private val pale = Color.rgb(255, 235, 246)
    private var language = KeyboardPreferences.language(context)
    private var shifted = false
    private var page = "keys"
    private lateinit var body: LinearLayout
    private lateinit var tabs: HorizontalScrollView
    private val tashkeel = listOf("َ", "ُ", "ِ", "ْ", "ّ", "ً", "ٌ", "ٍ", "ٰ", "ٓ", "ۡ", "۞", "۩", "ـ")
    private val numbersAr = listOf("١","٢","٣","٤","٥","٦","٧","٨","٩","٠","+","−","×","÷","=","%")
    private val numbersEn = listOf("1","2","3","4","5","6","7","8","9","0","+","-","×","÷","=","%")
    private val punctuation = listOf("،", ",", ".", "؛", ":", "!", "؟", "?", "(", ")", "[", "]", "\"", "-", "_", "...", "/", "…", "«", "»")
    private val emojiGroups = linkedMapOf(
        "وجوه" to "😀 😃 😄 😁 😆 😅 😂 🙂 🙃 😉 😊 😍 🥰 😘 😎 😭 😢 😡 🤔 🤗",
        "حب" to "❤️ 🩷 🧡 💛 💚 💙 💜 🤎 🖤 🤍 💕 💞 💓 💗 💖 💘 💝",
        "حيوانات" to "🐱 🐶 🐰 🦊 🐻 🐼 🐨 🐯 🦁 🐸 🐵 🐥 🦋 🐢 🐬 🐳",
        "طبيعة" to "🌸 🌺 🌷 🌹 🌻 🌼 🍀 🌿 🌴 🌈 ☀️ 🌙 ⭐ ❄️ 🔥",
        "طعام" to "🍎 🍓 🍒 🍉 🍇 🍑 🍍 🍕 🍔 🍟 🍫 🍰 ☕ 🥤",
        "سفر" to "✈️ 🚗 🚕 🚆 🚀 🏖️ 🏝️ 🗺️ 🧳 🏙️",
        "رياضة" to "⚽ 🏀 🏈 🎾 🏐 🏓 🏆 🥇 🏋️ 🚴",
        "رموز" to "✨ 💫 💎 👑 🎀 🎁 💌 🔔 ✅ ❌ ⚠️ ♾️",
        "أعلام" to "🇸🇾 🇵🇸 🇯🇴 🇱🇧 🇸🇦 🇦🇪 🇪🇬 🇩🇪 🇺🇸 🇬🇧"
    )
    private val duas = listOf("اللهم إني أسألك خير هذا اليوم وفتحه ونصره ونوره وبركته وهداه", "اللهم بك أصبحنا وبك أمسينا وبك نحيا وبك نموت وإليك النشور", "رب اشرح لي صدري ويسر لي أمري", "اللهم ارزقني رزقاً حلالاً طيباً واسعاً", "اللهم وفقني لما تحب وترضى", "اللهم فرّج همي ويسّر أمري", "اللهم احفظني وأهلي ومن أحب", "اللهم اشفِ كل مريض شفاءً لا يغادر سقماً", "أستغفر الله العظيم وأتوب إليه", "اللهم صل وسلم على نبينا محمد", "سبحان الله وبحمده، سبحان الله العظيم", "لا حول ولا قوة إلا بالله")
    private val love = listOf(
        "أنت أجمل تفاصيل أيامي.", "وجودك يجعل الحياة ألطف.", "أحبك أكثر مما تستطيع الكلمات وصفه.",
        "قلبي يبتسم كلما تذكرتك.", "أنت حكاية جميلة لا أملّها.", "قربك أمان وراحة لقلبي.",
        "كل يوم معك بداية جميلة.", "أحب تفاصيلك الصغيرة قبل الكبيرة.", "أنت نبضي وطمأنينة قلبي.",
        "لو عاد بي الزمن لاخترتك في كل مرة."
    )
    private val ghazal = listOf(
        "يا أجمل من مرّ على القلب.", "عيونك حكاية من الجمال.", "يا زين حضورك ويا حلو طلتك.",
        "فيك من الحلا ما يكفي العمر كله.", "يا بعد روحي وكل دنيتي.", "ضحكتك ترد الروح.",
        "يا محلى شوفتك ويا حلو كلامك.", "حضورك يشرح الخاطر.", "يا كل الزين في عيوني.",
        "من شاف حسنك نسى كل جميل."
    )

    init {
        orientation = VERTICAL
        setPadding(4, 5, 4, 5)
        background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(Color.rgb(255,239,248), Color.rgb(239,228,250))).apply { cornerRadius = 18f }
        tabs = HorizontalScrollView(context).apply { isHorizontalScrollBarEnabled = false }
        addView(tabs, LayoutParams(-1, 42))
        body = LinearLayout(context).apply { orientation = VERTICAL }
        val scroll = ScrollView(context).apply { isFillViewport = false; addView(body) }
        addView(scroll, LayoutParams(-1, 0, 1f))
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, dp(KeyboardPreferences.height(context)))
        refresh()
    }
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
    fun refresh() {
        language = KeyboardPreferences.language(context)
        layoutParams = (layoutParams ?: LayoutParams(LayoutParams.MATCH_PARENT, dp(KeyboardPreferences.height(context)))).apply {
            height = dp(KeyboardPreferences.height(context))
        }
        requestLayout()
        renderTabs(); renderBody()
    }
    private fun renderTabs() {
        val bar = LinearLayout(context).apply { orientation = HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        listOf("⌨" to "keys", "تشكيل" to "tashkeel", "أرقام" to "numbers", "ترقيم" to "punct", "استفهام" to "questions", "إيموجي" to "emoji", "أدعية" to "duas", "حب" to "love", "غزل" to "ghazal", "زخرفة" to "decorate", "حافظة" to "clipboard", "اختصارات" to "shortcuts", "⚙" to "settings").forEach { (label, id) ->
            val b = Button(context).apply { text = label; textSize = 11f; isAllCaps = false; setTextColor(if (page == id) Color.WHITE else purple); background = rounded(if (page == id) purple else Color.WHITE, 18f); setPadding(10, 0, 10, 0); setOnClickListener { page = id; renderTabs(); renderBody() } }
            bar.addView(b, LayoutParams(LayoutParams.WRAP_CONTENT, 38).apply { marginEnd = 4 })
        }
        tabs.removeAllViews(); tabs.addView(bar)
    }
    private fun renderBody() {
        body.removeAllViews()
        when (page) {
            "keys" -> renderKeys()
            "tashkeel" -> { addTitle("التشكيل والحركات"); addGrid(tashkeel, 7) { ime.commit(it) } }
            "numbers" -> { addTitle("الأرقام والعمليات الحسابية"); addGrid(numbersAr + numbersEn, 5) { ime.commit(it) } }
            "punct" -> { addTitle("علامات الترقيم"); addGrid(punctuation, 5) { ime.commit(it) } }
            "questions" -> { addTitle("علامات الاستفهام والسؤال والجواب"); addGrid(listOf("؟", "?", "؟؟", "؟؟؟", "؟!", "?!", "س:", "ج:", "نعم", "لا"), 5) { ime.commit(it) } }
            "emoji" -> renderEmoji()
            "duas" -> renderDuas()
            "love" -> renderPhrases("عبارات الحب", love)
            "ghazal" -> renderPhrases("عبارات الغزل", ghazal)
            "decorate" -> renderDecorator()
            "clipboard" -> renderClipboard()
            "shortcuts" -> renderShortcuts()
            "settings" -> renderSettings()
        }
    }
    private fun renderKeys() {
        val switch = Button(context).apply { text = if (language == "ar") "العربية  ⇄  English" else "English  ⇄  العربية"; isAllCaps = false; textSize = 12f; setOnClickListener { language = if (language == "ar") "en" else "ar"; KeyboardPreferences.setLanguage(context, language); renderBody() } }
        body.addView(switch, LayoutParams(-1, 34))
        val rows = if (language == "ar") listOf(listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج"), listOf("ش","س","ي","ب","ل","ا","ت","ن","م","ك","ط"), listOf("ئ","ء","ؤ","ر","لا","ى","ة","و","ز","ظ","د","ذ")) else listOf(listOf("q","w","e","r","t","y","u","i","o","p"), listOf("a","s","d","f","g","h","j","k","l"), listOf("z","x","c","v","b","n","m"))
        rows.forEach { row -> keyRow(row.map { if (shifted && language == "en") it.uppercase() else it }) }
        val controls = LinearLayout(context).apply { orientation = HORIZONTAL; gravity = Gravity.CENTER }
        controls.addView(keyButton("⇧", 0) { shifted = !shifted; renderBody() }, weight(1f))
        controls.addView(keyButton("?123", 0) { page = "numbers"; refresh() }, weight(1.3f))
        controls.addView(keyButton("🌐", 0) { language = if (language == "ar") "en" else "ar"; KeyboardPreferences.setLanguage(context, language); renderBody() }, weight(1f))
        controls.addView(keyButton("،", 0) { ime.commit(if (language == "ar") "،" else ",") }, weight(0.8f))
        controls.addView(keyButton("سوسو الجولانية", 0) { ime.commit(" ") }, weight(3.2f))
        controls.addView(keyButton("⌫", 0) { ime.deleteOne() }, weight(1f))
        controls.addView(keyButton("↵", 0) { ime.enter() }, weight(1f))
        body.addView(controls, LayoutParams(-1, 46))
        val emoji = Button(context).apply { text = "😊   فتح الإيموجي والأقسام"; isAllCaps = false; setOnClickListener { page = "emoji"; refresh() } }
        body.addView(emoji, LayoutParams(-1, 34))
    }
    private fun keyRow(keys: List<String>) {
        val row = LinearLayout(context).apply { orientation = HORIZONTAL; gravity = Gravity.CENTER }
        keys.forEach { key -> row.addView(keyButton(key, KeyboardPreferences.keySize(context)) {
            ime.commit(key)
            if (shifted && language == "en") { shifted = false; renderBody() }
        }, weight(1f)) }
        body.addView(row, LayoutParams(-1, 43))
    }
    private fun keyButton(label: String, size: Int, action: () -> Unit): TextView = TextView(context).apply {
        text = label; textSize = if (size == 0) 13f else size.toFloat(); gravity = Gravity.CENTER; setTextColor(purple); typeface = Typeface.DEFAULT_BOLD
        background = rounded(Color.WHITE, 9f); elevation = 2f; setPadding(1, 1, 1, 1); setOnClickListener { action() }
    }
    private fun addTitle(text: String) { body.addView(TextView(context).apply { this.text = text; textSize = 16f; gravity = Gravity.CENTER; setTextColor(purple); setPadding(4, 7, 4, 7); typeface = Typeface.DEFAULT_BOLD }) }
    private fun addGrid(items: List<String>, columns: Int, click: (String) -> Unit) {
        items.chunked(columns).forEach { chunk ->
            val row = LinearLayout(context).apply { orientation = HORIZONTAL }
            chunk.forEach { item -> row.addView(keyButton(item, 20) { click(item) }, weight(1f).apply { height = 42; setMargins(2, 2, 2, 2) }) }
            repeat(columns - chunk.size) { row.addView(View(context), weight(1f)) }
            body.addView(row, LayoutParams(-1, 46))
        }
    }
    private fun renderEmoji() {
        addTitle("الإيموجي حسب التصنيف")
        emojiGroups.forEach { (name, value) ->
            body.addView(TextView(context).apply { text = name; setTextColor(pink); textSize = 14f; typeface = Typeface.DEFAULT_BOLD; setPadding(5, 6, 5, 2) })
            val emojis = value.split(" ").filter { it.isNotBlank() }
            addGrid(emojis, 7) { ime.commit(it) }
        }
    }
    private fun renderDuas() {
        addTitle("الأدعية والأذكار")
        val groups = linkedMapOf(
            "أدعية الصباح" to listOf("اللهم بك أصبحنا وبك أمسينا وبك نحيا وبك نموت وإليك النشور", "أصبحنا وأصبح الملك لله والحمد لله", "اللهم إني أسألك خير هذا اليوم وفتحه ونصره ونوره وبركته وهداه"),
            "أدعية المساء" to listOf("أمسينا وأمسى الملك لله والحمد لله", "اللهم بك أمسينا وبك أصبحنا وبك نحيا وبك نموت وإليك المصير", "اللهم إني أسألك خير هذه الليلة وأعوذ بك من شرها"),
            "أدعية الرزق" to listOf("اللهم ارزقني رزقاً حلالاً طيباً واسعاً", "اللهم اكفني بحلالك عن حرامك وأغنني بفضلك عمن سواك", "رب إني لما أنزلت إلي من خير فقير"),
            "أدعية التوفيق" to listOf("رب اشرح لي صدري ويسر لي أمري", "اللهم وفقني لما تحب وترضى", "اللهم لا سهل إلا ما جعلته سهلاً وأنت تجعل الحزن إذا شئت سهلاً"),
            "أدعية الفرج والحفظ" to listOf("اللهم فرّج همي ويسّر أمري", "حسبي الله لا إله إلا هو عليه توكلت وهو رب العرش العظيم", "اللهم احفظني وأهلي ومن أحب", "لا إله إلا أنت سبحانك إني كنت من الظالمين"),
            "أدعية الشفاء" to listOf("اللهم اشفِ كل مريض شفاءً لا يغادر سقماً", "أسأل الله العظيم رب العرش العظيم أن يشفيك", "اللهم رب الناس أذهب البأس واشفِ أنت الشافي"),
            "الاستغفار والأذكار" to listOf("أستغفر الله العظيم وأتوب إليه", "سبحان الله وبحمده، سبحان الله العظيم", "لا حول ولا قوة إلا بالله", "سبحان الله، والحمد لله، ولا إله إلا الله، والله أكبر", "اللهم صل وسلم على نبينا محمد")
        )
        groups.forEach { (heading, phrases) ->
            addTitle(heading)
            renderPhraseRows(phrases)
        }
    }
    private fun renderPhrases(title: String, values: List<String>) {
        addTitle(title)
        renderPhraseRows(values)
    }
    private fun renderPhraseRows(values: List<String>) {
        values.forEach { value ->
            val row = LinearLayout(context).apply { orientation = HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; background = rounded(Color.WHITE, 10f); setPadding(7, 4, 7, 4) }
            val text = TextView(context).apply { this.text = value; textSize = 13f; setTextColor(purple); gravity = Gravity.CENTER_VERTICAL }
            row.addView(text, LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f))
            row.addView(smallButton("إدراج") { ime.commit(value) })
            row.addView(smallButton("نسخ") { ime.copyToClipboard(value) })
            body.addView(row, LayoutParams(-1, LayoutParams.WRAP_CONTENT).apply { setMargins(2, 3, 2, 3) })
        }
    }
    private fun renderDecorator() {
        addTitle("زخرفة الأسماء والنصوص")
        val input = EditText(context).apply { hint = "اكتبي الاسم أو النص هنا"; textSize = 15f; singleLine = true; setTextColor(purple); background = rounded(Color.WHITE, 10f); setPadding(10, 5, 10, 5) }
        body.addView(input, LayoutParams(-1, 44))
        val styles = listOf<(String)->String>(
            { "꧁༺ ${it} ༻꧂" }, { "『 ${it} 』" }, { "♡ ${it} ♡" },
            { "★彡 ${it} 彡★" }, { "✧･ﾟ: ${it} :･ﾟ✧" }, { "『${it}』" }
        )
        val labels = listOf("عربي 1", "عربي 2", "عربي 3", "English 1", "English 2", "English 3")
        styles.forEachIndexed { index, style ->
            val row = LinearLayout(context).apply { orientation = HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            row.addView(TextView(context).apply { text = labels[index]; setTextColor(purple) }, LayoutParams(0, 42, 1f))
            row.addView(smallButton("زخرفة ونسخ") { val value = style(input.text.toString()); if (input.text.isNotBlank()) ime.copyToClipboard(value) })
            row.addView(smallButton("إدراج") { if (input.text.isNotBlank()) ime.commit(style(input.text.toString())) })
            body.addView(row)
        }
        body.addView(TextView(context).apply { text = "تُستخدم رموز Unicode للزخرفة؛ قد يختلف شكل بعض الحروف باختلاف التطبيق والخط."; textSize = 11f; setTextColor(Color.DKGRAY); setPadding(5, 6, 5, 4) })
    }
    private fun renderClipboard() {
        addTitle("الحافظة — حفظ يدوي ومحلي")
        val current = ime.getClipboardText()
        body.addView(TextView(context).apply {
            text = if (current.isBlank()) "لا يوجد نص متاح حالياً في حافظة النظام" else current
            textSize = 14f; setTextColor(purple); setPadding(8, 8, 8, 8); background = rounded(Color.WHITE, 10f)
        })
        val actions = LinearLayout(context).apply { orientation = HORIZONTAL }
        actions.addView(smallButton("تحديث حافظة النظام") { page = "clipboard"; renderBody() })
        actions.addView(smallButton("إدراج الحالي") { if (current.isNotBlank()) ime.commit(current) })
        actions.addView(smallButton("حفظ في السجل") {
            if (current.isNotBlank()) KeyboardPreferences.saveClipboardItem(context, current)
            renderBody()
        })
        body.addView(actions)
        addTitle("العناصر المحفوظة على هذا الجهاز")
        val saved = KeyboardPreferences.clipboardItems(context)
        if (saved.isEmpty()) body.addView(TextView(context).apply {
            text = "لا توجد عناصر محفوظة. اضغطي «حفظ في السجل» لحفظ النص الحالي يدوياً."
            textSize = 12f; setTextColor(Color.DKGRAY); setPadding(8, 6, 8, 6)
        })
        saved.forEach { item ->
            val row = LinearLayout(context).apply { orientation = HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; background = rounded(Color.WHITE, 9f); setPadding(5, 3, 5, 3) }
            row.addView(TextView(context).apply { text = item; textSize = 12f; setTextColor(purple) }, LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f))
            row.addView(smallButton("إدراج") { ime.commit(item) })
            row.addView(smallButton("نسخ") { ime.copyToClipboard(item) })
            row.addView(smallButton("حذف") { KeyboardPreferences.deleteClipboardItem(context, item); renderBody() })
            body.addView(row, LayoutParams(-1, LayoutParams.WRAP_CONTENT).apply { setMargins(2, 3, 2, 3) })
        }
        body.addView(smallButton("حذف كل العناصر المحفوظة") { KeyboardPreferences.clearClipboard(context); renderBody() })
        body.addView(TextView(context).apply {
            text = "الخصوصية: لا يتم جمع سجل الحافظة تلقائياً. لا يُحفظ أي نص إلا عند اختيار الحفظ يدوياً، وتبقى العناصر محلياً على الجهاز. وقد يقيّد Android قراءة حافظة النظام حسب إصدار النظام وسياق الاستخدام."
            textSize = 11f; setTextColor(Color.DKGRAY); setPadding(5, 6, 5, 4)
        })
    }
    private fun renderSettings() {
        addTitle("إعدادات سوسو الجولانية")
        body.addView(TextView(context).apply {
            text = "ارتفاع اللوحة: ${KeyboardPreferences.height(context)} dp\nحجم الحروف: ${KeyboardPreferences.keySize(context)}\nالصوت: ${if (KeyboardPreferences.sound(context)) "مفعّل" else "متوقف"}\nالاهتزاز: ${if (KeyboardPreferences.vibration(context)) "مفعّل" else "متوقف"}"
            textSize = 14f; setTextColor(purple); setPadding(12, 10, 12, 10)
        })
        body.addView(smallButton("فتح إعدادات التطبيق" ) {
            page = "keys"
            ime.openAppSettings()
        })
        body.addView(TextView(context).apply {
            text = "تُحفظ الإعدادات محلياً. قد يتطلب تغيير ارتفاع اللوحة إعادة فتح لوحة المفاتيح حتى يظهر المقاس الجديد."
            textSize = 11f; setTextColor(Color.DKGRAY); setPadding(6, 8, 6, 6)
        })
    }
    private fun renderShortcuts() {
        addTitle("الاختصارات الذكية")
        KeyboardPreferences.shortcuts(context).forEach { (key, value) ->
            val row = LinearLayout(context).apply { orientation = HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            row.addView(TextView(context).apply { text = "$key  ←  $value"; textSize = 12f; setTextColor(purple) }, LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f))
            row.addView(smallButton("إدراج") { ime.commit(value) })
            row.addView(smallButton("نسخ") { ime.copyToClipboard(value) })
            row.addView(smallButton("حذف") { KeyboardPreferences.deleteShortcut(context, key); renderBody() })
            body.addView(row, LayoutParams(-1, LayoutParams.WRAP_CONTENT).apply { setMargins(2, 3, 2, 3) })
        }
        body.addView(TextView(context).apply { text = "يمكن إضافة الاختصارات وتعديلها من التطبيق الرئيسي. اضغطي حذف لإزالة أي اختصار."; textSize = 11f; setTextColor(Color.DKGRAY); setPadding(5, 6, 5, 4) })
    }
    private fun smallButton(label: String, action: () -> Unit) = Button(context).apply { text = label; textSize = 10f; isAllCaps = false; setTextColor(Color.WHITE); backgroundTintList = android.content.res.ColorStateList.valueOf(pink); setOnClickListener { action() } }
    private fun rounded(color: Int, radius: Float) = GradientDrawable().apply { setColor(color); cornerRadius = radius }
    private fun weight(value: Float) = LayoutParams(0, LayoutParams.MATCH_PARENT, value).apply { setMargins(2, 2, 2, 2) }
}
