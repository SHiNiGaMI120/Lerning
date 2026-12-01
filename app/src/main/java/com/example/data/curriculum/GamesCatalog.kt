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
tea|شاي
milk|لبن
egg|بيضة
rice|رز
chair|كرسي
table|ترابيزة
door|باب
window|شباك
street|شارع
shop|محل
money|فلوس
work|شغل
read|يقرا
write|يكتب
listen|يسمع
speak|يتكلم
walk|يمشي
buy|يشتري
help|يساعد
wait|يستنى
new|جديد
old|قديم
easy|سهل
difficult|صعب
fast|سريع
slow|بطيء
clean|نضيف
dirty|وسخ
sun|شمس
rain|مطر
family|عيلة
child|طفل
teacher|مدرس
doctor|دكتور
phone|موبايل
city|مدينة
village|قرية
train|قطر
plane|طيارة
key|مفتاح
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
airport|مطار
ticket|تذكرة
luggage|شنط السفر
passport|باسبور
hotel|فندق
booking|حجز
delay|تأخير
arrive|يوصل
depart|يغادر
crowded|زحمة
expensive|غالي
cheap|رخيص
discount|خصم
customer|زبون
manager|مدير
interview|مقابلة
salary|مرتب
deadline|ميعاد نهائي
report|تقرير
meeting|اجتماع
healthy|صحي
tired|تعبان
excited|متحمس
worried|قلقان
borrow|يستلف
lend|يسلف
save|يحوش
spend|يصرف
repair|يصلح
choose|يختار
compare|يقارن
explain|يشرح
describe|يوصف
agree|يوافق
refuse|يرفض
suggest|يقترح
prepare|يحضر
invite|يعزم
apologise|يعتذر
celebrate|يحتفل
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
achieve|يحقق
afford|يقدر يدفع
apply|يتقدم
argue|يجادل
assume|يفترض
avoid|يتجنب
benefit|فايدة
challenge|تحدي
confident|واثق
consider|يفكر في
convince|يقنع
decide|يقرر
encourage|يشجع
environment|بيئة
experience|خبرة
improve|يحسّن
increase|يزيد
influence|يأثر في
manage|يدير
opportunity|فرصة
organise|ينظم
participate|يشارك
patient|صبور
polite|مؤدب
practice|يتدرب
prefer|يفضل
prevent|يمنع
progress|تقدم
realise|يدرك
recommend|ينصح بـ
reduce|يقلل
reliable|موثوق
responsible|مسؤول
solution|حل
success|نجاح
support|يدعم
tradition|تقليد
valuable|قيم
volunteer|متطوع
workshop|ورشة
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
accurate|دقيق
adapt|يتكيف
adequate|كافي
advocate|يدافع عن
allocate|يخصص
anticipate|يتوقع
approach|منهج
assess|يقيّم
capacity|سعة
consistent|متسق
contribute|يساهم
crucial|حاسم
decline|ينخفض
demonstrate|يوضح
distinguish|يفرق
emphasise|يشدد على
establish|يؤسس
evaluate|يقيّم
flexible|مرن
implement|ينفذ
maintain|يحافظ على
negotiate|يتفاوض
objective|هدف
obtain|يحصل على
perspective|منظور
potential|احتمال
principle|مبدأ
recover|يتعافى
relevant|ذو صلة
restrict|يقيد
strategy|استراتيجية
sufficient|كافي
tend|يميل
transform|يحول
transparent|شفاف
undermine|يقوض
utilise|يستخدم
valid|صحيح
verify|يتحقق
welfare|رفاهية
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
adhere|يلتزم بـ
aesthetic|جمالي
albeit|وإن كان
compelling|مقنع
concede|يعترف بـ
constitute|يشكل
contradict|يناقض
conventional|تقليدي
cumulative|تراكمي
deem|يعتبر
deliberate|متعمد
depict|يصوّر
derive|يستمد
discrepancy|تناقض
elicit|يستخلص
empirical|تجريبي
explicit|صريح
exploit|يستغل
formulate|يصوغ
implicit|ضمني
integrate|يدمج
intrinsic|جوهري
legitimate|مشروع
manifest|يتجلى
nonetheless|مع ذلك
paradox|مفارقة
preliminary|مبدئي
presume|يفترض
prohibit|يحظر
prominent|بارز
radical|جذري
refine|يصقل
speculate|يتكهن
subsequent|لاحق
susceptible|عرضة
tentative|متحفظ
underlying|كامن
uphold|يدعم
whereby|بموجبه
ascribe|ينسب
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
