
package com.crowbuilt.lumennotese3vgaa

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

data class Item(val title: String, val category: String,
    val value: String, val detail: String)

class MainActivity : Activity() {
    private lateinit var content: LinearLayout
    private lateinit var bottomBar: LinearLayout
    private val screens = listOf("ملاحظاتي", "إضافة ملاحظة", "البحث", "المفضلة")
    private var screen = 0
    private var category = "الكل"
    private var query = ""
    private val seedItems = listOf(
            "فكرة الصباح|أفكار|اليوم|اكتبها قبل أن تطير",
            "قائمة الأسبوع|تنظيم|الأسبوع|أهم ثلاث مهام أولاً",
            "حلم الطيران|رموز|ليلاً|فوق مدينة مضيئة",
            "باب ذهبي|رموز|ليلاً|يُفتح على نور هادئ",
            "ملاحظة سفر|سفر|قريباً|أماكن تستحق الزيارة",
            "وصفة جدتي|عائلة|دائماً|مقادير لا تُنسى").map { raw ->
        val p = raw.split("|")
        Item(p.getOrElse(0) { raw }, p.getOrElse(1) { "عام" },
            p.getOrElse(2) { "" }, p.getOrElse(3) { "" }) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrowDesign.loadArabicFont(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(CrowDesign.bg)
            CrowDesign.rtl(this) }
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 40, 36, 36) }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        bottomBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(20, 14, 20, 22)
            background = CrowDesign.card() }
        root.addView(bottomBar)
        setContentView(root)
        render()
    }

    private fun prefs() = getSharedPreferences("app",
        MODE_PRIVATE)
    private fun toast(t: String) =
        Toast.makeText(this, t, Toast.LENGTH_SHORT).show()
    private fun customItems(): List<Item> =
        (prefs().getString("custom_items", "") ?: "")
            .split("\n").filter { it.isNotBlank() }.map { raw ->
                val p = raw.split("|")
                Item(p.getOrElse(0) { raw },
                    p.getOrElse(1) { "عام" },
                    p.getOrElse(2) { "" },
                    p.getOrElse(3) { "" }) }
    private fun items(): List<Item> = seedItems + customItems()
    private fun addCustom(title: String, cat: String,
            value: String = "", detail: String = "") {
        val old = prefs().getString("custom_items", "") ?: ""
        val line = listOf(title, cat, value, detail)
            .joinToString("|") { it.replace("|", " ")
                .replace("\n", " ") }
        prefs().edit().putString("custom_items",
            if (old.isBlank()) line else old + "\n" + line)
            .apply() }
    private fun save(item: Item) = addCustom(item.title,
        item.category, item.value, item.detail)
    private fun favourites(): Set<String> =
        prefs().getStringSet("favourites", emptySet())
            ?: emptySet()
    private fun toggleFav(title: String) {
        val favs = favourites().toMutableSet()
        if (!favs.add(title)) favs.remove(title)
        prefs().edit().putStringSet("favourites", favs).apply()
        render() }
    private fun progressDone(): Set<String> =
        prefs().getStringSet("progress", emptySet()) ?: emptySet()
    private fun toggleProgress(title: String) {
        val done = progressDone().toMutableSet()
        if (!done.add(title)) done.remove(title)
        prefs().edit().putStringSet("progress", done).apply()
        render() }

    private fun label(t: String, size: Float = 16f,
                      color: Int = CrowDesign.dim,
                      bold: Boolean = false) =
        TextView(this).apply { text = t; textSize = size
            setTextColor(color)
            typeface = if (bold) CrowDesign.arabicFontBold
                else CrowDesign.arabicFont
            setPadding(0, 10, 0, 6) }
    private fun animateIn(view: View, index: Int) {
        view.alpha = 0f; view.translationY = 46f
        view.animate().alpha(1f).translationY(0f)
            .setDuration(420).setStartDelay(index * 55L).start() }
    private fun coreButton(text: String, icon: String,
            action: () -> Unit) = Button(this).apply {
        this.text = text; textSize = 16f
        typeface = CrowDesign.arabicFontBold
        setTextColor(CrowDesign.text)
        background = CrowDesign.primary()
        setCompoundDrawablesWithIntrinsicBounds(
            CrowDesign.iconDrawable(icon), null, null, null)
        setOnClickListener { action() } }

    private fun detail(item: Item) {
        AlertDialog.Builder(this)
            .setTitle(item.title)
            .setMessage(item.category + " • " + item.value +
                "\n\n" + item.detail)
            .setPositiveButton("إغلاق", null)
            .setNeutralButton(
                if (item.title in favourites())
                    "إزالة من المفضلة" else "أضف للمفضلة") { _, _ ->
                toggleFav(item.title) }
            .show() }

    private fun render() {
        content.removeAllViews()
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = CrowDesign.hero()
            setPadding(40, 44, 40, 44) }
        hero.addView(ImageView(this).apply {
            setImageDrawable(CrowDesign.iconDrawable("spark", 110))
            layoutParams = LinearLayout.LayoutParams(110, 110) })
        hero.addView(label("Lumen Notes", 32f, CrowDesign.text, true))
        hero.addView(label(screens[screen] +
            " • تجربة فخمة سريعة، بحث وتصنيفات وبطاقات احترافية",
            16f, CrowDesign.text))
        content.addView(hero); animateIn(hero, 0)
        when {
            screen == 0 -> renderHome()
            screen == 1 -> renderCore()
            screen == 2 -> renderFavourites()
            else -> renderAdd() }
        renderBottom()
    }

    private fun renderHome() {
        val search = EditText(this).apply {
            hint = "ابحث هنا…"; setText(query)
            setTextColor(CrowDesign.text)
            setHintTextColor(CrowDesign.dim)
            background = CrowDesign.input()
            typeface = CrowDesign.arabicFont
            setPadding(28, 24, 28, 24) }
        val searchRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 22, 0, 6) }
        searchRow.addView(search, LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        searchRow.addView(Button(this).apply {
            text = "بحث"; textSize = 17f
            typeface = CrowDesign.arabicFontBold
            setTextColor(CrowDesign.text)
            background = CrowDesign.primary()
            setCompoundDrawablesWithIntrinsicBounds(
                CrowDesign.iconDrawable("search"), null, null, null)
            setOnClickListener {
                query = search.text.toString().trim(); render() } })
        content.addView(searchRow); animateIn(searchRow, 1)
        val all = items()
        val cats = listOf("الكل") + all.map { it.category }
            .distinct()
        val chipRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL }
        cats.forEach { cat ->
            chipRow.addView(Button(this).apply {
                text = cat; textSize = 15f
                typeface = CrowDesign.arabicFontBold
                setTextColor(CrowDesign.text)
                background = CrowDesign.chip(cat == category)
                setOnClickListener { category = cat; render() } }) }
        content.addView(HorizontalScrollView(this).apply {
            addView(chipRow); setPadding(0, 8, 0, 8) })
        val shown = all.filter {
            (category == "الكل" || it.category == category) &&
                (query.isBlank() ||
                    it.title.contains(query, true) ||
                    it.detail.contains(query, true)) }
        if (shown.isEmpty()) {
            val empty = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = CrowDesign.card()
                setPadding(40, 60, 40, 60)
                gravity = Gravity.CENTER }
            empty.addView(label("✦", 40f, CrowDesign.gold, true)
                .apply { gravity = Gravity.CENTER })
            empty.addView(label(
                "لا عناصر مطابقة — جرّب بحثاً أو تصنيفاً آخر",
                17f, CrowDesign.text, true)
                .apply { gravity = Gravity.CENTER })
            content.addView(empty); animateIn(empty, 2) }
        val icons = listOf("star", "heart", "image", "spark",
            "chart", "history")
        shown.chunked(2).forEachIndexed { rowIndex, pair ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL }
            pair.forEachIndexed { colIndex, item ->
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = CrowDesign.card()
                    setPadding(18, 18, 18, 18)
                    elevation = 8f
                    layoutParams = LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                        .apply { setMargins(8, 8, 8, 8) }
                    setOnClickListener { detail(item) } }
                card.addView(ImageView(this).apply {
                    setImageDrawable(CrowDesign.iconDrawable(
                        icons[(rowIndex * 2 + colIndex) %
                            icons.size], 120))
                    scaleType = ImageView.ScaleType.CENTER
                    background = CrowDesign.art(item.title.hashCode())
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 220) })
                card.addView(label(item.title, 18f,
                    CrowDesign.text, true))
                card.addView(label(item.category + " • " +
                    item.value, 14f, CrowDesign.gold))
                card.addView(Button(this).apply {
                    text = if (item.title in favourites())
                        "✓ في المفضلة" else "أضف للمفضلة"
                    textSize = 15f
                    typeface = CrowDesign.arabicFontBold
                    setTextColor(CrowDesign.text)
                    background = if (item.title in favourites())
                        CrowDesign.primary() else CrowDesign.ghost()
                    setCompoundDrawablesWithIntrinsicBounds(
                        CrowDesign.iconDrawable("heart"),
                        null, null, null)
                    setOnClickListener { toggleFav(item.title) } })
                card.addView(Button(this).apply {
                    text = coreActionLabel()
                    textSize = 15f
                    typeface = CrowDesign.arabicFontBold
                    setTextColor(CrowDesign.text)
                    background = CrowDesign.primary()
                    setCompoundDrawablesWithIntrinsicBounds(
                        CrowDesign.iconDrawable("spark"),
                        null, null, null)
                    setOnClickListener { coreAction(item) } })
                row.addView(card); animateIn(card, rowIndex + 2) }
            if (pair.size == 1) row.addView(View(this),
                LinearLayout.LayoutParams(0, 1, 1f))
            content.addView(row) }
    }

    private fun renderFavourites() {
        content.addView(label("المفضلة والتقدم", 24f,
            CrowDesign.text, true))
        val favs = items().filter { it.title in favourites() }
        if (favs.isEmpty())
            content.addView(label(
                "لا عناصر في المفضلة بعد — اضغط قلب أي بطاقة",
                17f, CrowDesign.dim))
        favs.forEach { item ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                background = CrowDesign.card()
                setPadding(24, 18, 24, 18)
                setOnClickListener { detail(item) } }
            row.addView(ImageView(this).apply {
                setImageDrawable(CrowDesign.iconDrawable("heart", 72))
                layoutParams = LinearLayout.LayoutParams(72, 72) })
            row.addView(label(item.title + " • " + item.value,
                17f, CrowDesign.text, true),
                LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            content.addView(row) }
        val done = progressDone()
        content.addView(label("أنجزت " + done.size + " من " +
            items().size + " — استمر، تقدمك محفوظ",
            17f, CrowDesign.success, true))
        items().take(6).forEach { item ->
            content.addView(coreButton(
                (if (item.title in done) "✓ " else "○ ") +
                    item.title, "star") {
                toggleProgress(item.title) }) }
    }

    private fun renderAdd() {
        content.addView(label("إضافة جديدة", 24f,
            CrowDesign.text, true))
        val title = EditText(this).apply {
            hint = "العنوان…"
            setTextColor(CrowDesign.text)
            setHintTextColor(CrowDesign.dim)
            background = CrowDesign.input()
            typeface = CrowDesign.arabicFont
            setPadding(28, 22, 28, 22) }
        val cat = EditText(this).apply {
            hint = "التصنيف…"
            setTextColor(CrowDesign.text)
            setHintTextColor(CrowDesign.dim)
            background = CrowDesign.input()
            typeface = CrowDesign.arabicFont
            setPadding(28, 22, 28, 22) }
        val value = EditText(this).apply {
            hint = "قيمة أو سعر أو مدة…"
            setTextColor(CrowDesign.text)
            setHintTextColor(CrowDesign.dim)
            background = CrowDesign.input()
            typeface = CrowDesign.arabicFont
            setPadding(28, 22, 28, 22) }
        val detailText = EditText(this).apply {
            hint = "تفاصيل أو ملاحظة…"
            setTextColor(CrowDesign.text)
            setHintTextColor(CrowDesign.dim)
            background = CrowDesign.input()
            typeface = CrowDesign.arabicFont
            setPadding(28, 22, 28, 22) }
        content.addView(title); content.addView(cat)
        content.addView(value); content.addView(detailText)
        content.addView(coreButton("إضافة وحفظ", "spark") {
            val t = title.text.toString().trim()
            if (t.isBlank()) toast("اكتب عنواناً أولاً")
            else {
                addCustom(t,
                    cat.text.toString().trim().ifBlank { "عام" },
                    value.text.toString().trim(),
                    detailText.text.toString().trim())
                toast("انحفظ ✓"); screen = 0; render() } })
        content.addView(label(
            "كل ما تضيفه يُحفظ على جهازك ويبقى بعد الإغلاق.",
            15f, CrowDesign.dim))
    }

    private fun renderBottom() {
        bottomBar.removeAllViews()
        val icons = listOf("home", "spark", "heart", "settings")
        screens.forEachIndexed { i, name ->
            bottomBar.addView(Button(this).apply {
                text = name; textSize = 14f
                typeface = CrowDesign.arabicFontBold
                setTextColor(CrowDesign.text)
                background = if (i == screen)
                    CrowDesign.primary() else CrowDesign.ghost()
                setCompoundDrawablesWithIntrinsicBounds(
                    CrowDesign.iconDrawable(
                        icons[i % icons.size]), null, null, null)
                layoutParams = LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                setOnClickListener { screen = i; render() } }) }
    }


    private fun coreActionLabel() = "فتح"
    private fun coreAction(item: Item) = detail(item)
    

        private fun renderCore() = renderStats()
        private fun renderStats() {
            content.addView(label("مساحتك", 24f,
                CrowDesign.text, true))
            val all = items()
            val total = all.sumOf {
                it.value.toDoubleOrNull() ?: 0.0 }
            content.addView(label("العناصر: " + all.size +
                " • المجموع: " + total +
                " • المفضلة: " + favourites().size,
                18f, CrowDesign.success, true))
            content.addView(label(
                "أضف عنصراً جديداً من شاشة الإضافة، وابحث " +
                "وصنّف من الرئيسية، وكل شيء محفوظ على جهازك.",
                16f, CrowDesign.dim))
            all.groupBy { it.category }.forEach { (cat, list) ->
                content.addView(label(cat + ": " + list.size,
                    17f, CrowDesign.gold, true)) } }
    
}
