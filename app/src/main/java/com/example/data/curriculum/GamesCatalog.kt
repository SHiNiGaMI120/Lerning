package com.example.data.curriculum

import com.example.data.model.CefrLevel

data class GameWord(val en: String, val ar: String)

/** Word sets for the match and letter games. Each set is 5 words; every level has 8 sets. */
object GamesCatalog {
    private const val SET_SIZE = 5

    private val raw: Map<CefrLevel, String> = mapOf(
        CefrLevel.A1 to """
apple|تفاحة
water|مية
house|بيت
book|كتاب
friend|صاحب
mother|أم
father|أب
bread|عيش
school|مدرسة
car|عربية
dog|كلب
cat|قطة
big|كبير
small|صغير
happy|سعيد
sad|حزين
hot|سخن
cold|بارد
eat|ياكل
drink|يشرب
sleep|ينام
run|يجري
open|يفتح
close|يقفل
red|أحمر
blue|أزرق
green|أخضر
white|أبيض
today|النهارده
tomorrow|بكرة
morning|الصبح
night|الليل
food|أكل
milk|لبن
tea|شاي
street|شارع
market|سوق
money|فلوس
phone|تليفون
door|باب
""",
        CefrLevel.A2 to """
buy|يشتري
sell|يبيع
ticket|تذكرة
airport|مطار
hotel|فندق
weather|الجو
rain|مطر
cheap|رخيص
expensive|غالي
early|بدري
late|متأخر
ask|يسأل
answer|يجاوب
wait|يستنى
visit|يزور
travel|يسافر
hungry|جعان
tired|تعبان
busy|مشغول
free|فاضي
kitchen|مطبخ
bedroom|أوضة نوم
doctor|دكتور
hospital|مستشفى
ill|عيان
headache|صداع
dinner|عشا
breakfast|فطار
bring|يجيب
leave|يمشي
arrive|يوصل
borrow|يستلف
lend|يسلّف
miss|يفوّت
choose|يختار
wear|يلبس
clean|نضيف
dirty|وسخ
noisy|دوشة
quiet|هادي
""",
        CefrLevel.B1 to """
achieve|يحقق
advice|نصيحة
agree|يوافق
avoid|يتجنب
borrow|يستلف
century|قرن
comfortable|مريح
compare|يقارن
decide|يقرر
describe|يوصف
experience|خبرة
fail|يفشل
improve|يتحسن
invite|يعزم
manage|يقدر يدير
opinion|رأي
prefer|يفضّل
promise|وعد
protect|يحمي
realize|يدرك
recommend|ينصح بـ
reduce|يقلل
refuse|يرفض
succeed|ينجح
suggest|يقترح
survive|ينجو
unusual|غير عادي
whether|سواء
warn|يحذّر
polite|مؤدب
reliable|يُعتمد عليه
available|متاح
cancel|يلغي
complain|يشتكي
deliver|يوصّل
mention|يذكر
nervous|متوتر
patient|صبور
risk|مخاطرة
support|يدعم
""",
        CefrLevel.B2 to """
adapt|يتأقلم
ambition|طموح
anxious|قلقان
assume|يفترض
benefit|فايدة
challenge|تحدي
conclude|يستنتج
consequence|نتيجة
convince|يقنع
cope|يتعامل مع
demand|طلب
despite|رغم
efficient|كفء
estimate|يقدّر
evidence|دليل
expand|يتوسع
failure|فشل
genuine|حقيقي
hesitate|يتردد
impact|تأثير
involve|يتضمن
justify|يبرر
reputation|سمعة
reluctant|متردد
resolve|يحل
scarce|نادر
tendency|ميل
threat|تهديد
undertake|يتولى
vague|غامض
widespread|منتشر
yield|ينتج
burden|عبء
fundamental|أساسي
significant|مهم
therefore|لذلك
whereas|بينما
reveal|يكشف
overcome|يتغلب على
priority|أولوية
""",
        CefrLevel.C1 to """
ambiguous|ملتبس
coherent|متماسك
comprehensive|شامل
contemplate|يتأمل
deteriorate|يتدهور
diminish|يقل
elaborate|يفصّل
inevitable|لا مفر منه
inherent|متأصل
mitigate|يخفف
notorious|سيئ السمعة
obsolete|قديم متخطى
perceive|يدرك
plausible|معقول
profound|عميق
reinforce|يعزز
scrutiny|تدقيق
substantial|كبير جوهري
sustain|يحافظ على
trivial|تافه
unprecedented|غير مسبوق
vulnerable|هش
viable|قابل للتطبيق
withstand|يتحمل
alleviate|يخفف
arbitrary|تعسفي
candid|صريح
dilemma|مأزق
endorse|يؤيد
feasible|ممكن عمليًا
hinder|يعرقل
incentive|حافز
leverage|يستغل
meticulous|دقيق جدًا
nuance|فرق دقيق
pragmatic|عملي
resilient|مرن
skeptical|متشكك
thrive|يزدهر
volatile|متقلب
"""
    )

    fun sets(level: CefrLevel): List<List<GameWord>> {
        val text = raw[level] ?: return emptyList()
        val words = text.lines()
            .map { it.trim() }
            .filter { it.contains("|") }
            .map { line -> GameWord(line.substringBefore("|").trim(), line.substringAfter("|").trim()) }
            .distinctBy { it.en }
        return words.chunked(SET_SIZE).filter { it.size == SET_SIZE }
    }
}
