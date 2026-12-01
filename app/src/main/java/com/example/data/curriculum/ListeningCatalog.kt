package com.example.data.curriculum

import com.example.data.model.CefrLevel

data class ListeningQuestion(val questionAr: String, val options: List<String>, val correctIndex: Int)

data class Dialogue(
    val id: String,
    val titleAr: String,
    val enLines: List<String>,
    val arLines: List<String>,
    val questions: List<ListeningQuestion>
) {
    val fullText: String get() = enLines.joinToString(" ")
}

/**
 * Real listening content: 15 short dialogues per level, Arabic translation, and
 * comprehension questions. Audio is spoken by the device text-to-speech (free, offline-friendly).
 *
 * Raw format per dialogue block:
 *   ## <arabic title>
 *   en> line | line | ...
 *   ar> سطر | سطر | ...
 *   q> سؤال | اختيار1 | اختيار2 | اختيار3 | <index of correct 0..2>
 */
object ListeningCatalog {

    fun dialogues(level: CefrLevel): List<Dialogue> {
        val text = raw[level] ?: return emptyList()
        return text.split(Regex("(?m)^## ")).map { it.trim() }.filter { it.isNotEmpty() }
            .mapIndexed { i, block -> parseDialogue("$level-$i", block) }
            .filter { it.enLines.isNotEmpty() }
    }

    private fun parseDialogue(id: String, block: String): Dialogue {
        val lines = block.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val title = lines.firstOrNull { !it.startsWith("en>") && !it.startsWith("ar>") && !it.startsWith("q>") } ?: "حوار"
        val en = lines.firstOrNull { it.startsWith("en>") }?.removePrefix("en>")?.split("|")?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()
        val ar = lines.firstOrNull { it.startsWith("ar>") }?.removePrefix("ar>")?.split("|")?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()
        val questions = lines.filter { it.startsWith("q>") }.mapNotNull { q ->
            val parts = q.removePrefix("q>").split("|").map { it.trim() }
            val correct = parts.lastOrNull()?.toIntOrNull() ?: return@mapNotNull null
            if (parts.size < 5) return@mapNotNull null
            ListeningQuestion(parts[0], parts.subList(1, parts.size - 1), correct.coerceIn(0, parts.size - 3))
        }
        return Dialogue(id, title, en, ar, questions)
    }

    private val raw: Map<CefrLevel, String> = mapOf(
        CefrLevel.A1 to A1,
        CefrLevel.A2 to A2,
        CefrLevel.B1 to B1,
        CefrLevel.B2 to B2,
        CefrLevel.C1 to C1
    )
}

private const val A1 = """
## في المطار
en> Excuse me, where is the check-in desk? | It is over there, near the door. | Thank you. Is the flight on time? | Yes, boarding starts at nine.
ar> معذرة، فين مكتب تسجيل الدخول؟ | هو هناك، جنب الباب. | شكرًا. الرحلة في معادها؟ | أيوه، الصعود يبدأ الساعة تسعة.
q> فين مكتب تسجيل الدخول؟ | Near the door | On the plane | In the car | 0
q> الصعود يبدأ الساعة كام؟ | At nine | At ten | At eight | 0
q> الرحلة متأخرة؟ | No, it is on time | Yes, one hour | Yes, two hours | 0
## في المطعم
en> Good evening. A table for two, please. | Of course. Here is the menu. | I would like chicken and rice, please. | And to drink? | Water, please.
ar> مساء الخير. ترابيزة لاتنين لو سمحت. | اتفضل. ده المنيو. | عايز فراخ ورز لو سمحت. | وتشرب إيه؟ | مية لو سمحت.
q> طالب ترابيزة لكام واحد؟ | Two | Three | Four | 0
q> طلب ياكل إيه؟ | Chicken and rice | Fish and salad | Pizza | 0
q> طلب يشرب إيه؟ | Water | Tea | Juice | 0
## في الفندق
en> Hello, I have a reservation. My name is Omar. | Welcome, Mr. Omar. Your room is on the third floor. | Thank you. What time is breakfast? | From seven to ten, in the restaurant.
ar> أهلاً، أنا حاجز. اسمي عمر. | أهلاً بيك يا أستاذ عمر. أوضتك في الدور التالت. | شكرًا. الفطار الساعة كام؟ | من سبعة لعشرة، في المطعم.
q> عمر عنده إيه في الفندق؟ | A reservation | A car | A meeting | 0
q> الأوضة في الدور الكام؟ | Third | Second | First | 0
q> الفطار من الساعة كام لكام؟ | From seven to ten | From six to nine | From eight to eleven | 0
## في السوق
en> How much is this shirt? | It is two hundred pounds. | That is expensive! Can you make it cheaper? | Okay, one hundred and eighty. | Deal.
ar> التيشيرت ده بكام؟ | بمتين جنيه. | ده غالي! ممكن تقلل؟ | ماشي، مية وتمانين. | اتفقنا.
q> البائع طلب كام في التيشيرت الأول؟ | Two hundred pounds | One hundred pounds | Three hundred pounds | 0
q> اتفقوا في الآخر على كام؟ | One hundred and eighty | Two hundred | One hundred | 0
q> المشتري شايف السعر إيه في الأول؟ | Expensive | Cheap | Free | 0
## في التاكسي
en> To the train station, please. | Sure. It is about fifteen minutes. | Please hurry, my train is at four. | No problem, we will be there on time.
ar> لمحطة القطر لو سمحت. | تحت أمرك. حوالي ربع ساعة. | لو سمحت بسرعة، القطر بتاعي الساعة أربعة. | مفيش مشكلة، هنوصل في المعاد.
q> رايح فين؟ | The train station | The airport | The hospital | 0
q> المشوار حوالي قد إيه؟ | Fifteen minutes | Fifty minutes | Five minutes | 0
q> القطر الساعة كام؟ | At four | At five | At three | 0
## في المدرسة
en> Good morning, teacher. | Good morning, Sara. Open your book to page ten. | I am sorry, I forgot my book at home. | No problem. Share with Mona, please.
ar> صباح الخير يا ميس. | صباح النور يا سارة. افتحي كتابك صفحة عشرة. | أنا آسفة، نسيت كتابي في البيت. | مفيش مشكلة. شاركي مع منى لو سمحتي.
q> سارة نسيت إيه؟ | Her book | Her bag | Her pen | 0
q> الصفحة كام؟ | Page ten | Page twenty | Page five | 0
q> هتشارك مين؟ | Mona | The teacher | Her brother | 0
## عند الدكتور
en> What is the matter? | I have a headache and I feel tired. | Since when? | Since yesterday. | Take this medicine twice a day and sleep well.
ar> بتشتكي من إيه؟ | عندي صداع وحاسس إني تعبان. | من إمتى؟ | من إمبارح. | خد الدوا ده مرتين في اليوم ونام كويس.
q> المريض عنده إيه؟ | A headache | A fever | A broken leg | 0
q> بقاله قد إيه كده؟ | Since yesterday | For a month | For a year | 0
q> الدوا مرتين في إيه؟ | A day | A week | A month | 0
## العيلة
en> Do you have any brothers or sisters? | Yes, I have one brother and two sisters. | What does your brother do? | He is a doctor. And my sisters are students.
ar> عندك إخوات؟ | أيوه، عندي أخ واحد وأختين. | أخوك بيشتغل إيه؟ | هو دكتور. وأخواتي لسه بيدرسوا.
q> عنده كام أخ؟ | One brother | Two brothers | Three brothers | 0
q> أخوه بيشتغل إيه؟ | A doctor | A teacher | An engineer | 0
q> أخواته بيعملوا إيه؟ | They are students | They are doctors | They work in a bank | 0
## في محل الملابس
en> Can I help you? | Yes, I am looking for a blue jacket, size medium. | Here you are. The fitting room is over there. | It fits perfectly. I will take it.
ar> أقدر أساعدك؟ | أيوه، بدور على جاكيت أزرق مقاس ميديم. | اتفضل. أوضة القياس هناك. | مقاسه مظبوط عليا. هاخده.
q> بيدور على إيه؟ | A blue jacket | A red shirt | Black shoes | 0
q> المقاس إيه؟ | Medium | Large | Small | 0
q> في الآخر عمل إيه؟ | He bought it | He left it | He asked for a discount | 0
## في الكافيه
en> A small Turkish coffee, please, with medium sugar. | Anything to eat? | Yes, one piece of cake, please. | That is forty pounds. | Here you go. Thank you.
ar> قهوة تركي صغيرة لو سمحت، سكر مظبوط. | حاجة تاكلها؟ | أيوه، قطعة جاتوه لو سمحت. | كده أربعين جنيه. | اتفضل. شكرًا.
q> طلب إيه يشرب؟ | Turkish coffee | Tea | Hot chocolate | 0
q> طلب معاها إيه؟ | A piece of cake | A sandwich | Nothing | 0
q> الحساب كام؟ | Forty pounds | Fourteen pounds | Fifty pounds | 0
## مكالمة تليفون
en> Hello, is Ahmed there? | No, he is at work. Who is calling? | This is his friend, Karim. Please tell him the match is at six today. | Okay, I will tell him.
ar> ألو، أحمد موجود؟ | لأ، هو في الشغل. مين معايا؟ | أنا كريم صاحبه. لو سمحت قوله الماتش النهارده الساعة ستة. | ماشي، هقوله.
q> أحمد فين دلوقتي؟ | At work | At home | At the match | 0
q> مين اللي بيكلم؟ | Karim | Ahmed's brother | The boss | 0
q> الماتش الساعة كام؟ | At six | At seven | At five | 0
## الطقس
en> How is the weather today? | It is hot and sunny, about thirty-five degrees. | Too hot! I want to go to the beach. | Good idea. Do not forget your hat and water.
ar> الجو عامل إيه النهارده؟ | سخن ومشمس، حوالي خمسة وتلاتين درجة. | سخن أوي! عايز أروح الشط. | فكرة حلوة. متنساش الطاقية والمية.
q> الجو النهارده إيه؟ | Hot and sunny | Cold and rainy | Cloudy | 0
q> درجة الحرارة حوالي كام؟ | Thirty-five | Twenty-five | Forty-five | 0
q> عايز يروح فين؟ | The beach | The mall | The cinema | 0
## الويكند
en> What are you doing this weekend? | On Friday I am visiting my grandmother, and on Saturday I am playing football with my friends. | Sounds fun. Can I come to the game? | Sure, we meet at the club at five.
ar> هتعمل إيه الويكند ده؟ | يوم الجمعة هزور تيتة، ويوم السبت هلعب كورة مع صحابي. | جامد. ممكن أجي معاكم؟ | أكيد، بنتقابل في النادي الساعة خمسة.
q> يوم الجمعة هيعمل إيه؟ | Visit his grandmother | Play football | Study | 0
q> يوم السبت هيلعب إيه؟ | Football | Basketball | Tennis | 0
q> هيتقابلوا فين؟ | At the club | At school | At home | 0
## في محطة القطر
en> One ticket to Alexandria, please. | First class or second? | Second class, please. When is the next train? | It leaves at two thirty from platform four.
ar> تذكرة لإسكندرية لو سمحت. | درجة أولى ولا تانية؟ | درجة تانية لو سمحت. القطر الجاي الساعة كام؟ | بيتحرك الساعة اتنين ونص من رصيف أربعة.
q> التذكرة لفين؟ | Alexandria | Cairo | Aswan | 0
q> القطر بيتحرك الساعة كام؟ | Two thirty | Three thirty | Two fifteen | 0
q> من رصيف كام؟ | Platform four | Platform two | Platform five | 0
## في البيت
en> Mom, where are my keys? | They are on the table in the kitchen. | And my phone? | It is in your room, on the bed. And hurry up, you are late!
ar> ماما، فين مفاتيحي؟ | على الترابيزة في المطبخ. | وتليفوني؟ | في أوضتك، على السرير. وبسرعة، انت اتأخرت!
q> المفاتيح فين؟ | On the table in the kitchen | In the car | In his pocket | 0
q> التليفون فين؟ | On the bed in his room | On the sofa | In the kitchen | 0
q> ليه لازم يبسرع؟ | He is late | He is hungry | He is tired | 0
"""

private const val A2 = """
## حجز فندق بالتليفون
en> Good morning, I would like to book a double room for two nights, from the fifteenth. | Let me check. Yes, we have a sea-view room for eight hundred pounds a night. | Does the price include breakfast? | Yes, breakfast and Wi-Fi are included. | Great, please book it under the name Hassan.
ar> صباح الخير، عايز أحجز أوضة دبل لليلتين، من يوم خمستاشر. | ثانية أشوف. أيوه، عندنا أوضة بإطلالة على البحر بتمنمية جنيه في الليلة. | السعر شامل الفطار؟ | أيوه، الفطار والواي فاي شاملين. | تمام، احجزها باسم حسن لو سمحت.
q> عايز أوضة لكام ليلة؟ | Two nights | Three nights | One night | 0
q> سعر الليلة كام؟ | Eight hundred pounds | Five hundred pounds | A thousand pounds | 0
q> إيه اللي شامل السعر؟ | Breakfast and Wi-Fi | Lunch and dinner | Parking only | 0
## في المطار: الرحلة اتأخرت
en> Attention please, flight MS seven eighty-five to London is delayed by two hours. | Excuse me, why is the flight delayed? | There is bad weather in London. We apologize. | Will we get a meal voucher? | Yes, you can take one from the counter.
ar> تنبيه، رحلة إم إس سبعة خمسة وتمانين للندن اتأخرت ساعتين. | لو سمحت، الرحلة اتأخرت ليه؟ | في طقس وحش في لندن. إحنا آسفين. | هيدونا قسيمة أكل؟ | أيوه، تقدر تاخدها من الكونتوار.
q> الرحلة اتأخرت قد إيه؟ | Two hours | One hour | Three hours | 0
q> سبب التأخير إيه؟ | Bad weather | A technical problem | Too many passengers | 0
q> هيدوا الركاب إيه؟ | A meal voucher | A free ticket | A hotel room | 0
## عند دكتور الأسنان
en> Open your mouth, please. Which tooth hurts? | This one, at the back. It hurts when I drink cold water. | I see. There is a small cavity. I can fix it today. | Will it hurt? | No, I will give you an injection first.
ar> افتح بؤك لو سمحت. سنة أنهي اللي بتوجعك؟ | دي، اللي ورا. بتوجعني لما بشرب مية ساقعة. | فهمت. في تسوس صغير. أقدر أصلحه النهارده. | هيوجع؟ | لأ، هديلك بنج الأول.
q> السنة بتوجعه لما يعمل إيه؟ | Drink cold water | Eat bread | Sleep | 0
q> المشكلة إيه؟ | A small cavity | A broken tooth | Nothing | 0
q> الدكتور هيديله إيه الأول؟ | An injection | A pill | Water | 0
## مقابلة شغل بسيطة
en> Tell me about yourself. | I am twenty-four years old. I studied commerce, and I worked in a shop for two years. | Why do you want this job? | I like working with people, and your company has a good name. | Okay. Can you start next week? | Yes, of course.
ar> حكيلي عن نفسك. | عندي أربعة وعشرين سنة. درست تجارة، واشتغلت في محل سنتين. | ليه عايز الشغلانة دي؟ | بحب الشغل مع الناس، وشركتكم اسمها كويس. | تمام. تقدر تبدأ الأسبوع الجاي؟ | أيوه طبعًا.
q> درس إيه؟ | Commerce | Medicine | Engineering | 0
q> اشتغل قبل كده فين؟ | In a shop | In a bank | In a school | 0
q> هيبدأ إمتى؟ | Next week | Tomorrow | Next month | 0
## في البنك
en> I would like to open a savings account, please. | Sure. Do you have your ID card? | Yes, here it is. What is the interest rate? | It is ten percent a year. You need five thousand pounds to start. | Okay, I will bring the money tomorrow.
ar> عايز أفتح حساب توفير لو سمحت. | تحت أمرك. معاك بطاقة الرقم القومي؟ | أيوه، اتفضل. الفايدة كام؟ | عشرة في المية في السنة. محتاج خمس تلاف جنيه عشان تبدأ. | تمام، هجيب الفلوس بكرة.
q> عايز يعمل إيه في البنك؟ | Open a savings account | Buy a car | Pay a fine | 0
q> الفايدة كام في السنة؟ | Ten percent | Five percent | Twenty percent | 0
q> محتاج كام عشان يبدأ؟ | Five thousand pounds | Five hundred pounds | Fifty thousand pounds | 0
## دعوة على العشا
en> Are you free on Thursday evening? We are having dinner at our place. | Thank you! What time should I come? | Around eight. We are making stuffed pigeon. | Wonderful. Can I bring something? | Just bring yourself. Maybe some dessert.
ar> فاضي يوم الخميس بالليل؟ بنعمل عشا عندنا. | شكرًا! أجي الساعة كام؟ | حوالي تمانية. بنعمل حمام محشي. | يا سلام. أجيب حاجة معايا؟ | تجيب نفسك وبس. ممكن حاجة حلوة.
q> العشا يوم إيه؟ | Thursday | Friday | Sunday | 0
q> بيعملوا إيه في الأكل؟ | Stuffed pigeon | Grilled fish | Pizza | 0
q> قالوا له يجيب إيه؟ | Some dessert | The drinks | Nothing at all, not even himself | 0
## تأجير شقة
en> I saw your ad about the flat. Is it still available? | Yes. It has two bedrooms, a big kitchen, and it is near the metro. | How much is the rent? | Four thousand a month, plus one month as a deposit. | Can I see it today? | Sure, come at six.
ar> شفت الإعلان بتاعك عن الشقة. لسه فاضية؟ | أيوه. فيها أوضتين نوم ومطبخ كبير، وهي جنب المترو. | الإيجار كام؟ | أربعة تلاف في الشهر، ومعاهم شهر تأمين. | ممكن أشوفها النهارده؟ | أكيد، تعالى الساعة ستة.
q> الشقة فيها كام أوضة نوم؟ | Two | Three | One | 0
q> الإيجار كام في الشهر؟ | Four thousand | Three thousand | Six thousand | 0
q> إيه الميزة الكبيرة في مكانها؟ | Near the metro | Near the sea | Near the airport | 0
## طلب توصيل أكل
en> Hello, I want to order one large pizza with cheese and mushrooms. | Anything else? | Yes, a bottle of cola. How long will it take? | About forty minutes. What is your address? | Twelve, Garden Street, third floor.
ar> أهلاً، عايز أطلب بيتزا كبيرة بالجبنة والمشروم. | حاجة تانية؟ | أيوه، زجاجة كولا. هتاخدوا قد إيه؟ | حوالي أربعين دقيقة. العنوان إيه؟ | اتناشر شارع الجاردن، الدور التالت.
q> طلب بيتزا بإيه؟ | Cheese and mushrooms | Chicken | Seafood | 0
q> التوصيل هياخد قد إيه؟ | Forty minutes | Fourteen minutes | One hour | 0
q> الدور الكام؟ | Third | Second | Fourth | 0
## شكوى في محل
en> Excuse me, I bought this phone yesterday and the screen does not work. | Do you have the receipt? | Yes, here it is. | We can fix it for free, or you can take a new one. | I prefer a new one, please.
ar> معذرة، اشتريت التليفون ده إمبارح والشاشة مش شغالة. | معاك الفاتورة؟ | أيوه، اتفضل. | نقدر نصلحهولك مجانًا، أو تاخد واحد جديد. | أفضّل واحد جديد لو سمحت.
q> اشترى التليفون إمتى؟ | Yesterday | Last month | A week ago | 0
q> المشكلة في إيه؟ | The screen | The battery | The camera | 0
q> اختار إيه في الآخر؟ | A new phone | To fix it | His money back | 0
## الاتجاهات
en> Excuse me, how do I get to the museum from here? | Go straight for two streets, then turn left at the bank. The museum is next to a big garden. | Is it far? | No, about ten minutes on foot. | Thank you very much.
ar> لو سمحت، أروح المتحف من هنا إزاي؟ | امشي على طول شارعين، وبعدين خش شمال عند البنك. المتحف جنب جنينة كبيرة. | ده بعيد؟ | لأ، حوالي عشر دقايق ماشي. | شكرًا جدًا.
q> يمشي على طول قد إيه؟ | Two streets | Five streets | One street | 0
q> يخش شمال عند إيه؟ | The bank | The school | The pharmacy | 0
q> المشوار قد إيه ماشي؟ | Ten minutes | Half an hour | Two minutes | 0
## يوم في الشغل
en> You look tired. What happened? | I woke up late, missed the bus, and my manager was angry. | That is a bad morning. Did you have lunch? | Not yet. I had three meetings in a row. | Come on, I will buy you a sandwich.
ar> شكلك تعبان. مالك؟ | صحيت متأخر، فاتني الأتوبيس، والمدير زعل. | صباح وحش ده. فطرت؟ | لسه لأ. كان عندي تلات اجتماعات ورا بعض. | تعالى، هاشتريلك ساندوتش.
q> صاحبنا فاته إيه الصبح؟ | The bus | The train | His keys | 0
q> كان عنده كام اجتماع؟ | Three in a row | One | Five | 0
q> صاحبه هيعمله إيه؟ | Buy him a sandwich | Give him money | Drive him home | 0
## عيد ميلاد
en> Happy birthday, Monya! This gift is for you. | Thank you, Hany! You did not have to. | Open it. Do you like it? | A watch! It is beautiful. I love it. | Now let us cut the cake before the guests arrive.
ar> كل سنة وانتي طيبة يا منية! الهدية دي ليكي. | شكرًا يا هاني! مكنش لازم. | افتحيها. عجبتك؟ | ساعة! جميلة أوي. عجبتني جدًا. | يلا نقسم التورتة قبل ما الضيوف ييجوا.
q> الهدية كانت إيه؟ | A watch | A bag | A phone | 0
q> منية حاسة بإيه؟ | She loves it | She is sad | She does not like it | 0
q> هيعملوا إيه قبل ما الضيوف ييجوا؟ | Cut the cake | Sleep | Dance | 0
## التخطيط لرحلة
en> Let us plan a short trip for the holiday. | Good idea. What about Dahab? We can swim and climb the mountain. | How much will it cost? | The bus is three hundred, and the camp is two hundred a night. | Perfect. Book for three nights, please.
ar> يلا نخطط لرحلة صغيرة في الأجازة. | فكرة حلوة. رأيك في دهب؟ نقدر نعوم ونطلع الجبل. | هتكلف كام؟ | الأتوبيس بتلتمية، والمخيم بمتين في الليلة. | تمام. احجز تلات ليالي لو سمحت.
q> الرحلة لفين؟ | Dahab | Alexandria | Luxor | 0
q> سعر الأتوبيس كام؟ | Three hundred | Two hundred | Five hundred | 0
q> هيحجزوا كام ليلة؟ | Three nights | Two nights | A week | 0
## في الجيم
en> I want to lose some weight. Can you help me? | Of course. How many days a week can you train? | Three days, in the evening. | Great. We will start with thirty minutes of walking and some light weights. | And what about food? | More water, less sugar. Simple.
ar> عايز أخس شوية. تقدر تساعدني؟ | طبعًا. تقدر تتمرن كام يوم في الأسبوع؟ | تلات أيام، بالليل. | جميل. هنبدأ بتلتين دقيقة مشي وأوزان خفيفة. | والأكل؟ | مية أكتر، سكر أقل. ببساطة.
q> هيتمرن كام يوم في الأسبوع؟ | Three days | Every day | Two days | 0
q> هيبدأ بإيه؟ | Walking and light weights | Heavy weights | Swimming | 0
q> النصيحة في الأكل إيه؟ | More water, less sugar | Eat more bread | No water | 0
## زيارة صاحب مريض
en> Hi Samy, how are you feeling? | Much better, thank you. The doctor said I can leave the hospital tomorrow. | That is great news. Did they say why you got sick? | Just a bad cold and no rest. I should sleep more and stop smoking. | True. I will come to pick you up tomorrow morning.
ar> أهلاً يا سامي، عامل إيه؟ | أحسن بكتير، شكرًا. الدكتور قال أقدر أخرج من المستشفى بكرة. | خبر جميل. قالولك تعبت ليه؟ | برد شديد وقلة نوم بس. لازم أنام أكتر وأبطل تدخين. | صح. هاجي أخدك بكرة الصبح.
q> سامي هايخرج من المستشفى إمتى؟ | Tomorrow | Next week | Today | 0
q> ليه تعب؟ | A bad cold and no rest | A car accident | Bad food | 0
q> لازم يعمل إيه؟ | Sleep more and stop smoking | Travel | Work more | 0
"""

private const val B1 = """
## مقابلة عمل
en> Your CV says you managed a small team. Tell me about a problem you solved there. | Last year two of my team members disagreed about a client project, so I sat with both of them, listened to each side, and we split the work by their strengths. | And what was the result? | We delivered on time, and the client asked to work with us again. | Impressive. We will call you by Friday with our decision.
ar> السي في بتاعك بيقول إنك أدرت فريق صغير. حكيلي عن مشكلة حليتها هناك. | السنة اللي فاتت كان في اتنين من الفريق مختلفين على مشروع عميل، فقعدت مع الاتنين، سمعت كل طرف، وقسمنا الشغل حسب نقاط قوة كل واحد. | وإيه كانت النتيجة؟ | سلمنا في المعاد، والعميل طلب يشتغل معانا تاني. | ممتاز. هنكلمك قبل الجمعة بالقرار.
q> What problem did the candidate solve? | A disagreement between two team members | A lost client | A computer failure | 0
q> How did he solve it? | He listened to both sides and split the work by strengths | He fired one of them | He did the work alone | 0
q> When will they call him? | By Friday | Tomorrow | Next month | 0
## مشكلة في الشغل
en> I need to talk to you about the report. There are three mistakes in the numbers. | I am sorry, I was in a hurry because of the deadline. | I understand, but the client noticed them. From now on, check your work twice, and ask someone to review it before you send. | You are right. It will not happen again.
ar> محتاج أكلمك عن التقرير. في تلات غلطات في الأرقام. | أنا آسف، كنت مستعجل بسبب ميعاد التسليم. | فاهم، بس العميل لاحظهم. من دلوقتي ورايح، راجع شغلك مرتين، وخلي حد يراجعه قبل ما تبعت. | معاك حق. مش هيتكرر تاني.
q> How many mistakes were in the report? | Three | Five | One | 0
q> Why did he make the mistakes? | He was in a hurry because of the deadline | He does not know math | He was sick | 0
q> What must he do from now on? | Check twice and have someone review before sending | Work at night | Copy others' work | 0
## نقاش عن الدراسة
en> Are you still thinking about studying abroad? | Yes, I applied to two universities in Canada. The problem is the cost. | Did you look for scholarships? | I found one that covers half the fees, but I still need money for living there. | You could work part-time. Many students do that. | That is true. I will send my papers this week.
ar> لسه بتفكر تدرس برا؟ | أيوه، قدمت في جامعتين في كندا. المشكلة في التكلفة. | دورت على منح؟ | لقيت واحدة بتغطي نص المصاريف، بس لسه محتاج فلوس المعيشة هناك. | ممكن تشتغل جزئي. طلبة كتير بتعمل كده. | ده صح. هبعت أوراقي الأسبوع ده.
q> Where did he apply? | Two universities in Canada | One university in Egypt | A school in France | 0
q> What does the scholarship cover? | Half the fees | Everything | Nothing | 0
q> What is the friend's suggestion? | Work part-time | Stay home | Borrow a car | 0
## عند ميكانيكي العربية
en> My car makes a strange noise when I brake. | Let me look. Yes, the brake pads are finished. You must change them today. | How much will it cost? | Nine hundred pounds including the work. It takes about an hour. | Okay, do it. Safety first.
ar> عربيتي بتطلع صوت غريب لما بدوص فرامل. | ثانية أبص. أيوه، تيل الفرامل خلص. لازم تتغير النهارده. | هتكلف كام؟ | تسعمية جنيه شاملة الشغل. بتاخد حوالي ساعة. | ماشي، اعملها. السلامة الأول.
q> When does the car make the noise? | When he brakes | When he starts it | At night | 0
q> What must be changed? | The brake pads | The engine | The tires | 0
q> How long does the work take? | About an hour | A whole day | Ten minutes | 0
## مشروع التخرج
en> We have to choose our graduation project this month. Any ideas? | What about a mobile app that helps people find blood donors near them? | That could really help people. But it needs a database and a map. | We can use free tools. I know a doctor who can test it with us. | Let us write the plan and show it to Dr. Salma on Sunday.
ar> لازم نختار مشروع التخرج الشهر ده. عندك أفكار؟ | رأيك في تطبيق موبايل يساعد الناس يلاقوا متبرعين بالدم قريبين منهم؟ | ده ممكن يساعد ناس فعلاً. بس محتاج قاعدة بيانات وخريطة. | نقدر نستخدم أدوات مجانية. أنا أعرف دكتور ممكن يجربه معانا. | يلا نكتب الخطة ونوريها للدكتورة سلمى يوم الحد.
q> What is the project idea? | An app that finds nearby blood donors | A shopping website | A game | 0
q> What does it need? | A database and a map | A restaurant | A car | 0
q> When will they show the plan to the doctor? | On Sunday | On Friday | Next year | 0
## عادات صحية
en> The doctor told me my blood pressure is a little high. | Did he give you medicine? | Not yet. He said to try three months of sport and less salt first. | Walking every morning really helped my father. | That is what I plan to do. Thirty minutes before work. | Good. And try to sleep before midnight.
ar> الدكتور قالي ضغطي عالي شوية. | دالك دوا؟ | لسه لأ. قال نجرب تلات شهور رياضة وملح أقل الأول. | المشي كل صبح ساعد بابا جدًا. | ده اللي ناوي أعمله. تلتين دقيقة قبل الشغل. | كويس. وحاول تنام قبل نص الليل.
q> What is a little high? | His blood pressure | His temperature | His weight | 0
q> What did the doctor suggest first? | Three months of sport and less salt | An operation | Strong medicine | 0
q> When will he walk? | Thirty minutes before work | At night | Only on Friday | 0
## الانتقال لمدينة جديدة
en> So you are moving to Alexandria next month. Are you excited? | Excited and worried. I found a job there, but I do not know anyone. | You will make friends quickly, you always do. What about a flat? | I will stay with my cousin for the first two months, then look for my own place. | Smart. Visit us before you travel.
ar> يعني هتنتقل لإسكندرية الشهر الجاي. متحمس؟ | متحمس وقلقان. لقيت شغل هناك، بس معرفش حد. | هتعمل صحاب بسرعة، انت دايمًا كده. والسكن؟ | هقعد عند ابن خالي أول شهرين، وبعدين أدور على مكان لوحدي. | ذكي. زورنا قبل ما تسافر.
q> Why is he moving? | He found a job there | He wants to study | He bought a house | 0
q> Where will he stay at first? | With his cousin | In a hotel | Alone | 0
q> How does he feel? | Excited and worried | Only happy | Angry | 0
## شراء عربية مستعملة
en> I am selling my car for two hundred thousand. It is three years old, and I have all the service papers. | Can I take it for a test drive and show it to my mechanic? | Of course. The engine is perfect, but there are two small scratches on the door. | If the mechanic says it is fine, can we agree on one hundred and ninety? | Let us see what the mechanic says first.
ar> ببيع عربيتي بمتين ألف. عمرها تلات سنين، ومعايا كل أوراق الصيانة. | ممكن أجربها وأوريها للميكانيكي بتاعي؟ | أكيد. الموتور زي الفل، بس في خدشين صغيرين في الباب. | لو الميكانيكي قال تمام، ممكن نتفق على مية وتسعين؟ | نشوف الأول الميكانيكي هايقول إيه.
q> How old is the car? | Three years | Ten years | One year | 0
q> What is wrong with it? | Two small scratches on the door | A broken engine | No papers | 0
q> What price did the buyer suggest? | One hundred and ninety | Two hundred | One hundred | 0
## التأمين الصحي
en> Our company now offers health insurance for all workers. | What does it cover? | Hospitals, medicine, and one free check every year. Your family can join for a small extra cost. | And teeth? | Teeth and eyes are in a different plan, but you can add them. | Good. Please send me the papers today.
ar> شركتنا دلوقتي بتقدم تأمين صحي لكل الموظفين. | بيغطي إيه؟ | المستشفيات والدوا وكشف مجاني مرة في السنة. عيلتك تقدر تنضم بمبلغ بسيط زيادة. | والأسنان؟ | الأسنان والعيون في خطة تانية، بس تقدر تضيفهم. | كويس. ابعتلي الأوراق النهارده لو سمحت.
q> What does the insurance cover? | Hospitals, medicine and one yearly check | Only teeth | Nothing | 0
q> Can his family join? | Yes, for a small extra cost | No | Yes, for free | 0
q> What is in a different plan? | Teeth and eyes | Hospitals | Medicine | 0
## شكوى رسمية
en> I want to complain about your internet service. It has been slow for two weeks. | I am sorry to hear that. What is your account number? | Four, seven, one, two, nine. | I see the problem. We will send an engineer tomorrow between ten and twelve. If it is not fixed, you will not pay for this month. | That is fair. Thank you.
ar> عايز أشتكي من خدمة الإنترنت. بطيئة بقالها أسبوعين. | آسفة أسمع كده. رقم الحساب كام؟ | أربعة، سبعة، واحد، اتنين، تسعة. | شايفة المشكلة. هنبعت فني بكرة من عشرة لاتناشر. لو متصلحتش، مش هتدفع فلوس الشهر ده. | ده عادل. شكرًا.
q> How long has the internet been slow? | Two weeks | Two days | A year | 0
q> When will the engineer come? | Tomorrow between ten and twelve | Next week | At night | 0
q> What happens if it is not fixed? | He will not pay for the month | He will pay double | Nothing | 0
## رياضة
en> Did you watch the match last night? | Of course! We were losing until the eightieth minute, then we scored twice. | I missed it. Who scored? | The new player, number eleven. He is only nineteen but he plays like a star. | I will watch the replay today then.
ar> شفت الماتش إمبارح بالليل؟ | طبعًا! كنا خسرانين لحد الدقيقة تمانين، وبعدين جبنا جونين. | أنا فاتني. مين اللي جاب؟ | اللاعب الجديد، رقم حداشر. عنده تسعتاشر سنة بس بيلعب زي النجوم. | هتفرج على الإعادة النهارده بقى.
q> What happened in the eightieth minute? | They scored twice after losing | The match ended | A player got hurt | 0
q> Who scored? | The new player, number eleven | The goalkeeper | Number nine | 0
q> How old is the new player? | Nineteen | Twenty-nine | Sixteen | 0
## العلاقات والجيران
en> Our new neighbors play loud music every night. I cannot sleep. | Did you talk to them? | I tried once, and they said sorry, but nothing changed. | Try again politely and tell them exactly which hours are the problem. If that fails, talk to the building manager. | You are right. Fighting with them will only make it worse.
ar> جيراننا الجداد بيشغلوا مزيكا عالية كل ليلة. مش قادر أنام. | كلمتهم؟ | جربت مرة، وقالوا آسفين، بس مفيش حاجة اتغيرت. | جرب تاني بأدب وقولهم بالظبط الساعات اللي فيها المشكلة. لو مفيش فايدة، كلم مدير العمارة. | معاك حق. الخناق معاهم هيخليها أسوأ بس.
q> What is the problem? | Neighbors play loud music every night | A broken door | No water | 0
q> What happened when he talked to them? | They said sorry but nothing changed | They stopped forever | They called the police | 0
q> What is the last suggestion? | Talk to the building manager | Move out | Play louder music | 0
## يوم الأم
en> I have no idea what to get my mother for her birthday. | What does she like? | She loves reading, but she has hundreds of books already. | Then do not buy a book. Take her to a nice dinner and write her a letter by hand. Mothers keep letters forever. | You know what, that is much better than anything from a shop.
ar> مش عارف أجيب إيه لماما في عيد ميلادها. | بتحب إيه؟ | بتحب القراية، بس عندها مئات الكتب خلاص. | يبقى متجبش كتاب. ودها عشا حلو واكتبلها خطاب بإيدك. الأمهات بيحتفظوا بالخطابات للأبد. | والله، ده أحسن من أي حاجة من المحلات.
q> What does his mother love? | Reading | Cooking | Travelling | 0
q> Why not a book? | She already has hundreds of books | She cannot read | Books are expensive | 0
q> What does the friend suggest? | A nice dinner and a handwritten letter | A new phone | Flowers only | 0
## الدراسة والامتحانات
en> I failed the math exam again. I study for hours but I forget everything in the exam. | Maybe the way you study is the problem. Do you just read, or do you solve problems? | Mostly I read the book. | Reading is not enough for math. Solve five problems a day without looking at the answers, and your brain will remember. | Okay, I will try that for the next exam in June.
ar> سقطت في امتحان الرياضة تاني. بذاكر ساعات بس بينسى كل حاجة في الامتحان. | يمكن طريقة مذاكرتك هي المشكلة. انت بتقرا بس ولا بتحل مسائل؟ | غالبًا بقرا الكتاب. | القراية مش كفاية في الرياضة. حل خمس مسائل في اليوم من غير ما تبص على الحل، ودماغك هتفتكر. | ماشي، هجرب كده للامتحان الجاي في يونيو.
q> What exam did he fail? | Math | English | History | 0
q> How does he usually study? | He mostly reads the book | He solves problems | He watches videos | 0
q> What is the advice? | Solve five problems a day without looking at answers | Read more books | Sleep in the exam | 0
## الحجوزات والسفر بالطيارة
en> My flight to Dubai leaves at six in the morning. When should I be at the airport? | For international flights, be there three hours before. | Three hours! And what can I carry in my bag? | No liquids over one hundred milliliters, and keep your passport and ticket in your hand, not in the bag. | Anything else? | Yes, weigh your bag at home. The limit is twenty-three kilos and extra weight costs a lot.
ar> طيارتي لدبي بتقوم الساعة ستة الصبح. لازم أكون في المطار إمتى؟ | للرحلات الدولية، كن هناك قبلها بتلت ساعات. | تلت ساعات! وأقدر أشيل إيه في شنطتي؟ | ممنوع سوائل أكتر من مية ملي، وخلي الباسبور والتذكرة في إيدك مش في الشنطة. | حاجة تانية؟ | أيوه، اوزن شنطتك في البيت. الحد تلاتة وعشرين كيلو والوزن الزيادة بيكلف كتير.
q> When should he arrive at the airport? | Three hours before the flight | Ten minutes before | The night before | 0
q> What is the liquid limit? | One hundred milliliters | One liter | No limit | 0
q> What is the bag weight limit? | Twenty-three kilos | Ten kilos | Fifty kilos | 0
"""

private const val B2 = """
## اجتماع عمل
en> Let us start. Sales fell twelve percent last quarter, and I want to know why. | Our main competitor dropped their prices in March, and two of our biggest clients followed them. | Then cutting our price is not the answer; it only starts a race we cannot win. What else? | We could offer a service package they do not have: free training and faster support. | Good. Build the numbers and present them on Monday.
ar> يلا نبدأ. المبيعات نزلت اتناشر في المية الربع اللي فات، وعايز أعرف ليه. | المنافس الأساسي بتاعنا نزل أسعاره في مارس، واتنين من أكبر عملائنا مشيوا وراه. | يبقى تخفيض سعرنا مش هو الحل؛ ده بس بيبدأ سباق مش هنعرف نكسبه. إيه تاني؟ | نقدر نقدم باكدج خدمة مش موجودة عندهم: تدريب مجاني ودعم أسرع. | كويس. جهز الأرقام واعرضها يوم الاتنين.
q> How much did sales fall? | Twelve percent | Twenty percent | Two percent | 0
q> Why did two big clients leave? | The competitor dropped prices in March | The product broke | The manager left | 0
q> What solution do they choose? | A service package with free training and faster support | Lower prices | New offices | 0
## التفاوض على المرتب
en> Thanks for meeting me. I want to discuss my salary. | Go ahead. | In the last year I took over the night shift, trained three new engineers, and our line's errors dropped by a third. I believe that deserves a raise of fifteen percent. | Your results are strong, but the budget only allows eight percent this year. I can, however, add two extra vacation days and review again in six months. | I can accept that if the review is written into the letter.
ar> شكرًا على المقابلة. عايز أتكلم في مرتبي. | اتفضل. | في السنة اللي فاتت خدت الوردية الليلية، دربت تلات مهندسين جداد، وأخطاء خط الإنتاج بتاعنا نزلت التلت. أنا شايف إن ده يستاهل زيادة خمستاشر في المية. | نتايجك قوية، بس الميزانية بتسمح بتمانية في المية بس السنة دي. أقدر أضيفلك يومين أجازة زيادة ومراجعة بعد ست شهور. | أقدر أوافق لو المراجعة متكتبة في الخطاب.
q> What raise did he ask for? | Fifteen percent | Eight percent | Fifty percent | 0
q> What did the company offer? | Eight percent, two extra vacation days, and a review in six months | Nothing | Double salary | 0
q> What condition does he set? | The review must be written into the letter | More money now | A new car | 0
## أزمة في مشروع
en> The supplier just called; the parts will arrive two weeks late. | That kills our launch date. Did you ask about another supplier? | I checked three. Only one can deliver in time, but they cost twenty percent more. | Compare the cost of the delay against the extra twenty percent, including what we would pay the client for being late. Then decide by five today. | On it. I will also ask them to guarantee the date in writing.
ar> المورد بيكلم دلوقتي؛ القطع هتوصل متأخر أسبوعين. | ده بيضيع ميعاد الإطلاق. سألت عن مورد تاني؟ | دورت في تلاتة. واحد بس يقدر يسلم في الوقت، بس أغلى عشرين في المية. | قارن تكلفة التأخير بالعشرين في المية الزيادة، بما فيها اللي هندفعه للعميل لو اتأخرنا. وبعدين قرر قبل الساعة خمسة النهارده. | تحت أمرك. وهطلب منهم كمان يضمنوا الميعاد كتابة.
q> What is the problem? | The parts will arrive two weeks late | The factory burned | The client cancelled | 0
q> How much more does the fast supplier cost? | Twenty percent | Fifty percent | Five percent | 0
q> What must the decision compare? | The cost of delay versus the extra twenty percent | The colors of the parts | The weather | 0
## نقاش عن البيئة
en> The city announced it will ban plastic bags next year. Do you think it will work? | Partially. Bans work when there is a cheap alternative, and cloth bags are now affordable. | But people forget them at home. | That is why shops should sell them cheap at the counter and give a small discount when you bring your own. Habits change when the easy choice is the green one. | Agreed. Rules alone rarely change habits; design does.
ar> المدينة أعلنت إنها هتمنع أكياس البلاستيك السنة الجاية. تعتقد هتنجح؟ | جزئيًا. المنع بينجح لما يكون في بديل رخيص، والأكياس القماش بقت في المتناول. | بس الناس بتنساها في البيت. | عشان كده المحلات المفروض تبيعها رخيصة عند الكاشير وتعمل خصم صغير لما تجيب شنطتك. العادات بتتغير لما الاختيار السهل يكون هو الأخضر. | متفق معاك. القوانين لوحدها نادرًا بتغير العادات؛ التصميم هو اللي بيغيرها.
q> What will the city ban? | Plastic bags | Cars | Bottled water | 0
q> When do bans work, according to the speaker? | When there is a cheap alternative | Never | When police are strict | 0
q> What should shops do? | Sell cloth bags cheap at the counter and discount for bringing your own | Close early | Raise prices | 0
## التعليم عن بعد
en> Our university is moving thirty percent of lectures online. Many professors are unhappy. | Understandably. But the data says students rewatch recorded lectures an average of two times, which helps weak students most. | Yet some students disappear completely online. | True, so the plan keeps labs and small discussion groups in person. The online part is mostly lectures, which work fine recorded. | So it is a hybrid, not a replacement. That I can support.
ar> جامعتنا نقلت تلاتين في المية من المحاضرات أونلاين. دكاترة كتير مش مبسوطين. | ده مفهوم. بس البيانات بتقول إن الطلبة بتعيد المحاضرات المسجلة مرتين في المتوسط، وده بيساعد الطلبة الضعاف أكتر حاجة. | بس في طلبة بتختفي تمامًا أونلاين. | صح، عشان كده الخطة بتخلي المعامل ومجموعات المناقشة الصغيرة حضوري. الجزء الأونلاين غالبًا محاضرات، وهي شغالة كويس مسجلة. | يبقى ده نظام هجين مش استبدال. ده أقدر أدعمه.
q> How much is moving online? | Thirty percent of lectures | Everything | Nothing | 0
q> What helps weak students most? | Rewatching recorded lectures | Longer exams | More homework | 0
q> What stays in person? | Labs and small discussion groups | Only exams | Nothing | 0
## ريادة الأعمال
en> I want to start my own business, but everyone says nine out of ten fail. | That number scares people, but look closer: most failures skip two steps, testing the idea with real customers and counting costs honestly. | So before I quit my job? | Sell to twenty strangers first. If they pay and come back, you have a business. If they only say nice idea, you have a hobby. | Twenty real customers. That is a test I can actually run this month.
ar> عايز أبدأ مشروعي الخاص، بس كل الناس بتقول تسعة من عشرة بيفشلوا. | الرقم ده بيخوف الناس، بس بص كويس: معظم الفشل بيتخطى خطوتين، تجربة الفكرة مع عملاء حقيقيين وحساب التكاليف بصراحة. | يعني قبل ما أسيب شغلي؟ | بيع لعشرين شخص غريب الأول. لو دفعوا ورجعوا، يبقى عندك مشروع. لو قالوا بس فكرة حلوة، يبقى عندك هواية. | عشرين عميل حقيقي. ده اختبار أقدر أعمله الشهر ده فعلاً.
q> What do most failing businesses skip? | Testing with real customers and counting costs honestly | Advertising | Hiring staff | 0
q> What is the advice before quitting the job? | Sell to twenty strangers first | Write a long plan | Rent an office | 0
q> If customers only say nice idea? | Then you have a hobby, not a business | You are rich | Quit anyway | 0
## الصحة النفسية
en> I have noticed you leave the office at six now. New rule? | Yes. I was working eleven hours and producing less every month. My doctor called it burnout, not laziness. | And leaving early fixed it? | Partly. Sleep, sport, and a hard stop at six. Strange thing: my work got better when my hours got shorter. | The team noticed. Your reports are sharper than they were in the long-hour months.
ar> لاحظت إنك بتسيب المكتب الساعة ستة دلوقتي. قاعدة جديدة؟ | أيوه. كنت بشتغل حداشر ساعة وبنتج أقل كل شهر. دكتورتي سمت ده احتراق وظيفي، مش كسل. | والمشي بدري حلها؟ | جزئيًا. نوم ورياضة ووقفة قاطعة الساعة ستة. الغريبة: شغلي بقى أحسن لما ساعاتي قلت. | الفريق لاحظ. تقاريرك بقت أدق من شهور الساعات الطويلة.
q> What did the doctor call it? | Burnout | Laziness | A cold | 0
q> What changed? | Sleep, sport, and a hard stop at six | A new job | More coffee | 0
q> What was the strange result? | His work got better with shorter hours | He got worse | Nothing changed | 0
## الذكاء الاصطناعي في الشغل
en> Our department will start using an AI tool to draft customer replies. Some people are worried. | Worried about losing jobs? | Exactly. | The tool drafts; humans still check tone, facts, and exceptions. In the pilot, reply time dropped forty percent and nobody was let go; two people moved to quality review. | Then the honest message is: the job changes before it disappears. We should train everyone on the tool early.
ar> قسمنا هيبدأ يستخدم أداة ذكاء اصطناعي تكتب مسودات ردود العملاء. في ناس قلقانة. | قلقانة من فقدان الوظايف؟ | بالظبط. | الأداة بتكتب مسودة؛ البشر لسه بيراجعوا النبرة والحقايق والاستثناءات. في التجربة، زمن الرد نزل أربعين في المية ومحصلش فصل لحد؛ اتنين اتنقلوا لمراجعة الجودة. | يبقى الرسالة الصادقة: الوظيفة بتتغير قبل ما تختفي. المفروض ندرب الكل على الأداة بدري.
q> What will the AI tool do? | Draft customer replies | Hire people | Drive cars | 0
q> What happened in the pilot? | Reply time dropped forty percent and nobody was let go | Everyone was fired | It failed | 0
q> What is the honest message? | The job changes before it disappears | AI is a toy | Stop learning | 0
## العمل الحر
en> You quit your job to freelance. Was it worth it? | Financially, yes after year one. But nobody warns you about the loneliness and the unpaid hours: finding clients, chasing invoices, doing taxes. | So the skill is only half the job. | Less than half. Marketing myself took more time than the work itself at first. | Would you go back? | Not now. But I tell beginners: build six months of savings first. Freedom without a cushion is just stress with a nicer name.
ar> انت سبت شغلك عشان تشتغل حر. كان يستاهل؟ | ماديًا، أيوه بعد أول سنة. بس محدش بيحذرك من الوحدة والساعات اللي ببلاش: تلاقي عملاء، تجري ورا الفواتير، تعمل الضرايب. | يعني المهارة نص الشغل بس؟ | أقل من النص. تسويق نفسي كان بياخد وقت أكتر من الشغل نفسه في الأول. | ممكن ترجع؟ | مش دلوقتي. بس بقول للمبتدئين: وفر ست شهور مصاريف الأول. الحرية من غير مخزون أمان هي بس ضغط باسم أحلى.
q> When did it become financially worth it? | After year one | On day one | Never | 0
q> What took more time than the work itself at first? | Marketing himself | Sleeping | Meetings | 0
q> What does he tell beginners? | Build six months of savings first | Quit immediately | Work for free | 0
## التخطيط المالي
en> I get a good salary but reach the end of the month with nothing. Where does it go? | Try this for one month: the day you get paid, move twenty percent to a savings account you cannot touch easily. | Twenty percent is a lot. | Then start with ten. The number matters less than the order. Most people save what remains after spending; the trick is to spend what remains after saving. | Pay myself first. I have heard it a hundred times, but never actually done it.
ar> مرتبي كويس بس بوصل آخر الشهر من غير حاجة. بتروح فين؟ | جرب ده لمدة شهر: يوم ما تستلم المرتب، حول عشرين في المية لحساب توفير مش سهل تمسه. | عشرين في المية كتير. | يبقى ابدأ بعشرة. الرقم أقل أهمية من الترتيب. معظم الناس بتوفر اللي بيفضل بعد الصرف؛ الحيلة إنك تصرف اللي بيفضل بعد التوفير. | أدفع لنفسي الأول. سمعتها مية مرة، بس عمري ما عملتها فعلًا.
q> What is his problem? | Good salary but nothing left at month end | No job | Too much savings | 0
q> What is the first suggestion? | Move twenty percent to savings on payday | Buy gold | Stop eating | 0
q> What is the real trick? | Spend what remains after saving | Save what remains after spending | Never spend | 0
## الهجرة
en> My cousin moved to Germany last year, and now he tells everyone to follow him. | And? | His videos show clean streets and good pay. What they do not show: one year of language exams, documents, and eating alone in a small room. | Migration is a trade, not a movie. You pay with comfort and people before you collect the salary and the system. | So the question is not is it good, but what am I willing to pay. | Exactly. And only you can answer that.
ar> ابن خالي سافر ألمانيا السنة اللي فاتت، ودلوقتي بيقول للكل يلحقوه. | و؟ | الفيديوهات بتاعته بتوري شوارع نضيفة ومرتبات كويسة. اللي مش باين: سنة امتحانات لغة وأوراق وأكل لوحدك في أوضة صغيرة. | الهجرة صفقة مش فيلم. بتدفع الراحة والناس قبل ما تحصل المرتب والنظام. | يبقى السؤال مش هل هي كويسة، لكن أنا مستعد أدفع إيه. | بالظبط. وده محدش يقدر يجاوب عليه غيرك.
q> What do the cousin's videos not show? | A year of language exams, documents, and eating alone | Free money | Big parties | 0
q> Migration is described as what? | A trade, not a movie | A holiday | A mistake always | 0
q> What is the real question? | What am I willing to pay | Which country is richest | How fast can I go | 0
## العقارات
en> Everyone tells me to buy a flat before prices rise again. | Everyone said the same in two thousand and eight. Ask different questions: can you pay the installments if you lose your job for six months? | Probably not. | Then the flat buys you stress, not safety. Rent near work, save the difference, and buy when the payment would still be easy on a bad month. | So the right time is not about the market. | It is about your cushion. A good deal you cannot survive is a bad deal.
ar> كل الناس بتقولي اشتري شقة قبل ما الأسعار تزيد تاني. | كل الناس قالت نفس الكلام في ألفين وتمانية. اسأل أسئلة تانية: تقدر تدفع الأقساط لو شغلك راح ست شهور؟ | غالبًا لأ. | يبقى الشقة بتشتريلك قلق مش أمان. اجر جنب شغلك، وفر الفرق، واشتري لما القسط يفضل سهل حتى في شهر وحش. | يعني التوقيت الصح مش مرتبط بالسوق. | مرتبط بمخزونك. الصفقة الكويسة اللي مش هتعيشها هي صفقة وحشة.
q> What does everyone advise? | Buy a flat before prices rise | Travel | Sell everything | 0
q> What question should he ask first? | Can I pay installments if I lose my job for six months | What color is the flat | Is it near the sea | 0
q> When should he buy? | When the payment stays easy even on a bad month | Immediately | Never | 0
## الأخبار والمعلومات
en> I read the news for an hour every morning and I feel worse every year. | Because most news is written to keep you angry, not informed. Outrage is free content. | So stop reading? | Stop scrolling. Pick one weekly summary, read it on Sunday, and use the saved hour for a book. You will know less noise and more world. | One hour of depth instead of sixty of headlines. | Exactly. The goal is to understand events, not to collect them.
ar> بقرا الأخبار ساعة كل صبح وبتحسن أقل كل سنة. | عشان معظم الأخبار متكتوبة تخليك زعلان مش عشان تفهمك. الغضب محتوى مجاني. | يعني أبطل قراية؟ | أبطل سكرولينج. اختار ملخص أسبوعي واحد، اقراه يوم الحد، واستغل الساعة اللي وفرتها في كتاب. هتعرف ضوضا أقل ودنيا أكتر. | ساعة عمق بدل ستين عنوان. | بالظبط. الهدف إنك تفهم الأحداث مش تجمعها.
q> Why does he feel worse? | Most news is written to keep you angry | He reads too little | The news is in French | 0
q> What is the suggestion? | One weekly summary on Sunday and a book instead | Read more news | Watch TV all day | 0
q> What is the goal? | To understand events, not collect them | To know every headline | To argue more | 0
## التعلم بالممارسة
en> How did your English get so good? You never took a course. | Courses teach about the language. I needed to use it, so I made the internet my classroom: every day one video, one article, and ten sentences I say out loud. | That is it? | That, plus embarrassment. I spoke to tourists at work even when my sentences came out broken. Broken sentences taught me more than perfect notebooks. | So the secret is using it badly until you use it well. | There is no other road. Perfection is just practice that stopped too early.
ar> إنجليزيتك بقت حلوة أوي إزاي؟ انت مخدتش كورسات أصلاً. | الكورسات بتعلم عن اللغة. أنا كنت محتاج أستخدمها، فخليت الإنترنت فصلي: كل يوم فيديو واحد ومقال واحد وعشر جمل أقولهم بصوت عالي. | وبس؟ | ده، زائد الإحراج. كنت بكلم السياح في الشغل حتى لما جملي بتطلع مكسورة. الجمل المكسورة علمتني أكتر من الكراسات المظبوطة. | يبقى السر إنك تستخدمها غلط لحد ما تستخدمها صح. | مفيش طريق تاني. الكمال هو بس ممارسة وقفت بدري أوي.
q> What was his daily practice? | One video, one article, and ten sentences out loud | Ten books | Nothing | 0
q> What taught him more than perfect notebooks? | Broken sentences with tourists | Exams | Grammar rules | 0
q> What is perfection, in his words? | Practice that stopped too early | A gift | Luck | 0
## إدارة الوقت
en> You run a team, study at night, and still read books. How? | I do not manage time; nobody can. I manage attention. Two hours of deep work beat eight hours of half-looking at a phone. | So what is your system? | Every evening I write the three things that matter tomorrow. In the morning I do the hardest one before opening any messages. Messages are other people's plans for your day. | And the books? | Twenty pages with morning coffee. Small numbers, never zero. That is the whole system.
ar> انت بتدير فريق وبتذاكر بالليل ولسه بتقرا كتب. إزاي؟ | أنا مش بدير الوقت؛ محدش يقدر. أنا بدير انتباهي. ساعتين شغل عميق أحسن من تمان ساعات نص عين على التليفون. | يعني إيه نظامك؟ | كل ليلة بكتب التلات حاجات المهمين بكرة. الصبح بعمل أصعبهم قبل ما أفتح أي رسايل. الرسايل هي خطط الناس التانية ليومك. | والكتب؟ | عشرين صفحة مع قهوة الصبح. أرقام صغيرة، أبدًا مش صفر. ده النظام كله.
q> What does he manage instead of time? | His attention | His employees' salaries | Nothing | 0
q> What does he do before opening messages? | The hardest task of the day | Breakfast | Exercise | 0
q> What are messages, in his view? | Other people's plans for your day | Important news | Fun | 0
"""

private const val C1 = """
## اللغة والتفكير
en> Do you believe the language we speak shapes how we think? | The strong version of that idea, that grammar imprisons thought, has largely been abandoned. But a weaker version survives: the words a community keeps using do pull its attention toward some distinctions and away from others. | An example? | A language with one word for blue and green does not stop its speakers from seeing the difference, but it makes the difference slightly less present in daily talk. | So language nudges attention rather than building walls. | Precisely. It is a current, not a cage.
ar> بتؤمن إن اللغة اللي بنتكلمها بتشكل طريقة تفكيرنا؟ | النسخة القوية من الفكرة دي، إن القواعد بتحبس الفكر، اتهجرت إلى حد كبير. بس في نسخة أضعف لسه عايشة: الكلمات اللي مجتمع بيفضل يستخدمها فعلاً بتشد انتباهه ناحية فروق معينة وبعيد عن غيرها. | مثال؟ | لغة عندها كلمة واحدة للأزرق والأخضر مش بتمنع أهلها يشوفوا الفرق، بس بتخلي الفرق أقل حضورًا في الكلام اليومي. | يعني اللغة بتوجه الانتباه مش بتبني حيطان. | بالظبط. هي تيار مش قفص.
q> What happened to the strong version of the idea? | It has largely been abandoned | It was proven true | It became law | 0
q> What does the weaker version claim? | Frequently used words pull attention toward some distinctions | Grammar controls all thought | Language does nothing | 0
q> What metaphor does the speaker end with? | A current, not a cage | A wall, not a door | A mirror, not a window | 0
## أخلاقيات الذكاء الاصطناعي
en> Your committee rejected the hospital's diagnostic algorithm. It was accurate, so why? | Accurate on average, yes. But its errors clustered on rural patients, whose scans come from older machines. A tool that is right for the city and wrong for the countryside is not accurate; it is selectively accurate. | Could more data fix it? | Possibly, but the hospital wanted to deploy first and collect later. That order is the ethical failure: the patients who correct the model would be the ones harmed by it. | So the committee said not yet, not never. | Exactly. Speed is a choice, and so is who pays for it.
ar> اللجنة بتاعتك رفضت خوارزمية التشخيص بتاعة المستشفى. كانت دقيقة، ليه؟ | دقيقة في المتوسط، أيوه. بس أخطاءها كانت متجمعه على مرضى الأرياف، اللي أشعتهم بتتعمل بأجهزة أقدم. أداة صح في المدينة وغلط في الريف مش دقيقة؛ دي دقيقة بشكل انتقائي. | ممكن بيانات أكتر تصلحها؟ | محتمل، بس المستشفى كانت عايزة تنزلها الأول وتجمع البيانات بعدين. الترتيب ده هو الفشل الأخلاقي: المرضى اللي هيصححوا الموديل هم نفسهم اللي هيتأذوا منه. | يعني اللجنة قالت لسه مش لا أبدًا. | بالظبط. السرعة اختيار، ومين اللي بيدفع تمنها اختيار كمان.
q> Why was the algorithm rejected? | Its errors clustered on rural patients with older machines | It was too slow | It was expensive | 0
q> What was the ethical failure? | Deploying first and collecting data later, harming those who would correct it | Using computers at all | Hiring doctors | 0
q> What did the committee actually say? | Not yet, not never | Never again | Yes immediately | 0
## سياسات المناخ
en> Carbon taxes are popular with economists and unpopular with voters. Why the gap? | Because the tax is visible every morning at the petrol pump, while the benefit, a slower warming in thirty years, is invisible and shared with everyone, including those who paid nothing. | Is there a design that survives politics? | Canada tried one: collect the tax, then mail it back to citizens as a quarterly cheque before any election talk starts. Same tax, but now the voter sees the money, not just the cost. | And did it hold? | It survived longer than most. The lesson generalizes: policies with invisible benefits must make their payments visible first.
ar> ضرايب الكربون محبوبة عند الاقتصاديين ومكروهة عند الناخبين. ليه الفجوة؟ | عشان الضريبة باينة كل صبح على محطة البنزين، أما الفايدة، احترار أبطأ بعد تلاتين سنة، غير مرئية ومتقسمة على الكل، بما فيهم اللي مدفعوش حاجة. | في تصميم ينجو سياسيًا؟ | كندا جربت واحد: اجمع الضريبة، وبعدين ابعتها للمواطنين شيك كل تلات شهور قبل أي كلام انتخابات. نفس الضريبة، بس دلوقتي الناخب شايف الفلوس مش التكلفة بس. | وصمدت؟ | عاشت أطول من معظمها. الدرس بيتعمم: السياسات اللي فوايدها غير مرئية لازم تبين فلوسها الأول.
q> Why do voters dislike carbon taxes? | The tax is visible daily while the benefit is invisible and shared | Taxes are new | Economists are disliked | 0
q> What did Canada's design do? | Mailed the tax back as quarterly cheques | Removed the tax | Doubled it | 0
q> What is the general lesson? | Policies with invisible benefits must make payments visible first | Never tax | Voters are always wrong | 0
## الإعلام والتضليل
en> Your study tracked a false rumor that reached two million people. What surprised you? | The correction reached more accounts than the rumor and changed almost nothing. People who saw both mostly kept the first version. | Why? | The rumor arrived as emotion, fear about water safety, and the correction arrived as a table of numbers. Feelings are not corrected by tables; they are corrected by feelings. The campaigns that worked showed real families testing their own water. | So truth needs better storytelling, not just better data. | Right. A lie that fits a fear travels first class; a fact in a spreadsheet walks.
ar> دراستك بتتبعت إشاعة كاذبة وصلت لمليونين شخص. إيه اللي فاجأك؟ | التصحيح وصل لحسابات أكتر من الإشاعة وغير حاجة بسيطة أوي. اللي شافوا الاتنين غالبًا فضلوا متمسكين بالنسخة الأولى. | ليه؟ | الإشاعة وصلت كمشاعر، خوف على أمان المية، والتصحيح وصل كجدول أرقام. المشاعر مش بتتصحح بالجداول؛ بتتصحح بمشاعر. الحملات اللي نجحت ورّت عائلات حقيقية بتختبر ميتها بنفسها. | يعني الحقيقة محتاجة سرد أحسن مش بس بيانات أحسن. | صح. الكدبة اللي بتلائم خوف بتركب درجة أولى؛ والحقيقة في إكسل بتمشي على رجليها.
q> What surprised the researcher? | The correction reached more accounts but changed almost nothing | The rumor was true | Nobody saw the rumor | 0
q> Why did corrections fail? | The rumor arrived as emotion and the correction as numbers | People cannot read | The internet was down | 0
q> What worked? | Campaigns showing real families testing their own water | More tables | Deleting the internet | 0
## البحث العلمي
en> Your lab spent four years on a result that turned out negative. Was it wasted? | Negative results are the compost of science; nothing grows without them. We now know three mechanisms that do not work, and two papers from other labs were built on exactly that knowledge. | But the system rewards positive findings. | It does, and that distorts the literature. Journals fill with small, lucky positives while solid negatives sit in drawers. Some funders now require publishing whatever the outcome. | Will that fix it? | Not alone. Careers also need to reward the careful no, not just the flashy yes.
ar> المعمل بتاعك صرف أربع سنين على نتيجة طلعت سلبية. كانت ضايعة؟ | النتايج السلبية هي كومبوست العلم؛ مفيش حاجة بتنمو من غيرها. بقينا عارفين تلات ميكانيزمات مش شغالة، وبحثين من معامل تانية اتبنوا بالظبط على المعلومة دي. | بس النظام بيكافئ النتايج الإيجابية. | بيكافئها فعلاً، وده بيشوه الأدبيات. المجلات بتتملي إيجابيات صغيرة ومحظوظة، والسلبيات المتينة قاعدة في الأدراج. في ممولين دلوقتي بيشترطوا النشر مهما كانت النتيجة. | ده هيصلح الموضوع؟ | مش لوحده. المسارات المهنية كمان لازم تكافئ اللاء المتأنية مش بس الأيوه اللامعة.
q> What does the speaker call negative results? | The compost of science | Wasted time | Failures to hide | 0
q> What distorts the literature? | Journals fill with small lucky positives while solid negatives stay unpublished | Too many scientists | Too much funding | 0
q> What else must change besides publishing rules? | Careers must reward the careful no, not only the flashy yes | Nothing | Fewer experiments | 0
## العولمة والهوية
en> You argue that globalization made local identity stronger, not weaker. How? | When everything on the shelf is global, the local thing becomes a choice and a statement. My grandmother cooked molokhia because it was dinner; my niece cooks it because it says who she is. | So the tradition changed meaning. | It changed from default to declaration. That is why global cities invent food festivals and dialect weeks: when culture stops being automatic, people start performing it on purpose. | Is the performed version still authentic? | It is different, not fake. A tradition you must defend is one you now understand.
ar> انت بتقول إن العولمة قوّت الهوية المحلية مش ضعفتها. إزاي؟ | لما كل حاجة على الرف تبقى عالمية، الحاجة المحلية بتبقى اختيار ورسالة. تيتة كانت بتطبخ ملوخية عشان دي العشا؛ بنت أختي بتطبخها عشان بتقول هي مين. | يعني التقليد اتغير معناه. | اتغير من الوضع الافتراضي لإعلان. عشان كده المدن العالمية بتخترع مهرجانات أكل وأسابيع لهجة: لما الثقافة بتبطل تكون أوتوماتيك، الناس بتبدأ تمثلها بقصد. | والنسخة المتعملة لسه أصلية؟ | مختلفة مش مزيفة. التقليد اللي لازم تدافع عنه هو اللي بقيت فاهمه.
q> What happens to the local thing when everything is global? | It becomes a choice and a statement | It disappears | It becomes cheaper | 0
q> Why do global cities invent food festivals? | Because when culture stops being automatic, people perform it on purpose | For tourists only | By accident | 0
q> Is the performed tradition fake, according to the speaker? | It is different, not fake | Completely fake | Identical to before | 0
## الأدب والقراءة
en> Reading fiction has fallen for thirty years. Does it matter? | It matters for a specific reason: novels are the only technology that trains us to live inside another person's mind for three hundred pages. Films show you a face; a novel hands you the thoughts behind it. | People say they get stories from series now. | And series are good at plot. But plot teaches what happened; interior narration teaches what it cost. Societies that stop practicing inner lives do not become crueler immediately; they become more certain, which is worse. | More certain? | Certainty is empathy's first casualty. Doubt is a muscle, and fiction is its gym.
ar> قراية الروايات بتقل من تلاتين سنة. ده مهم؟ | مهم لسبب محدد: الروايات هي التكنولوجيا الوحيدة اللي بتدربنا نعيش جوه عقل شخص تاني تلتمية صفحة. الفيلم بيوريك وش؛ الرواية بتديك الأفكار اللي وراه. | الناس بتقول إنها بتاخد الحكايات من المسلسلات دلوقتي. | والمسلسلات كويسة في الحبكة. بس الحبكة بتعلم إيه اللي حصل؛ السرد الداخلي بيعلم ده كلف قد إيه. المجتمعات اللي بتبطل تتمرن على الحيوات الداخلية مش بتبقى أقسى فورًا؛ بتبقى أكتر يقين، وده أسوأ. | أكتر يقين؟ | اليقين أول ضحايا التعاطف. الشك عضلة، والرواية هي الجيم بتاعها.
q> What does the speaker call novels? | The only technology that trains us to live inside another mind | Old entertainment | A waste of time | 0
q> What do series teach versus novels? | Plot teaches what happened; interior narration teaches what it cost | Series are always better | Both are identical | 0
q> What becomes worse than cruelty, in this argument? | Becoming more certain, since certainty is empathy's first casualty | Reading more | Watching films | 0
## القانون والتكنولوجيا
en> Courts now accept phone location data as evidence. Where is the problem? | The data feels objective, but it records where the phone was, not where the person was, and juries rarely hear the difference. A device lent to a cousin, a forgotten work phone in a car: the map looks identical. | Should the data be banned? | No, contextualized. The problem is not the evidence but its costume: it arrives wearing the clothes of certainty. Judges should require experts to state the error radius and the human possibilities, every time. | Treat certainty as a claim, not a property. | Precisely. Every technology of proof deserves a cross-examination.
ar> المحاكم دلوقتي بتقبل بيانات مكان التليفون كدليل. فين المشكلة؟ | البيانات حاسة إنها موضوعية، بس هي بتسجل التليفون كان فين مش الشخص، والمحلفين نادرًا بيسمعوا الفرق. جهاز اتسلف لابن العم، تليفون شغل منسي في عربية: الخريطة بتطلع نفسها. | يبقى البيانات تتمنع؟ | لأ، تتحط في سياقها. المشكلة مش في الدليل بس في زيه: بيوصل لابس هدوم اليقين. القضاة المفروض يلزموا الخبراء يذكروا نطاق الخطأ والاحتمالات البشرية، كل مرة. | نعامل اليقين كادعاء مش كخاصية. | بالظبط. كل تكنولوجيا إثبات تستاهل استجواب مضاد.
q> What does phone location data actually record? | Where the phone was, not where the person was | Exactly where the person was | Nothing useful | 0
q> What is the problem called metaphorically? | The evidence arrives wearing the clothes of certainty | The phone is broken | Courts are too fast | 0
q> What should judges require? | Experts to state the error radius and human possibilities every time | Ban all data | Longer trials | 0
## التاريخ والذاكرة
en> Why do two neighboring countries teach the same war as opposite stories? | Because a history textbook is not a record of the past; it is a tool for building the future citizen. Each side selects the facts that make its children brave and its dead meaningful. | Is one side simply lying? | Usually both are telling selected truths. The lie is in the silence, not the sentence. Reading both books side by side is the fastest education in how nations think. | So what should a student do? | Never ask which book is true. Ask what each book needs its readers to feel, and the omissions light up.
ar> ليه دولتين جارين بيدرسوا نفس الحرب كقصتين متعاكستين؟ | عشان كتاب التاريخ مش سجل للماضي؛ ده أداة لبناء مواطن المستقبل. كل طرف بيختار الحقايق اللي بتخلي ولاده شجعان وموتاه ليهم معنى. | يعني طرف بيكدب ببساطة؟ | غالبًا الاتنين بيقولوا حقايق منتقاة. الكدب في الصمت مش في الجملة. قراية الكتابين جنب بعض هي أسرع تعليم في إزاي الأمم بتفكر. | يبقى الطالب يعمل إيه؟ | ميسألش أنهي كتاب صح. اسأل كل كتاب محتاج قرائه يحسوا بإيه، والمحذوفات هتنور.
q> What is a history textbook, in this view? | A tool for building the future citizen | A pure record of the past | Entertainment | 0
q> Where is the lie usually found? | In the silence, not the sentence | Everywhere | In the pictures | 0
q> What should a student ask? | What each book needs its readers to feel | Which book is simply true | Who wrote it | 0
## الابتكار
en> Companies keep asking for innovation, then punishing the first failed experiment. What happens next? | The smartest people learn the real rule quickly: never be the one who tried. Ideas are then presented only when they are already safe, which means small, late, and borrowed from competitors. | How do you break that? | Change what the failure costs. One firm I advise publishes a yearly list of honorable failures with the lesson each bought. The message: a well-run experiment that fails is a purchase of information, not a crime. | And innovation returned? | Within two years their pipeline doubled. People do not fear failure; they fear the funeral that follows it.
ar> الشركات بتفضل تطلب ابتكار، وبعدين تعاقب أول تجربة فاشلة. بيحصل إيه بعد كده؟ | أذكى ناس بتتعلم القاعدة الحقيقية بسرعة: متكونش انت اللي جرب. الأفكار بعدها بتتعرض بس لما تبقى آمنة خلاص، يعني صغيرة ومتأخرة ومسروقة من المنافسين. | بتكسروا ده إزاي؟ | غير تكلفة الفشل. شركة بستشارها بتنشر قايمة سنوية بالفشل المشرف والدرس اللي كل واحد اشتراه. الرسالة: التجربة المظبوطة اللي بتفشل هي شرا معلومة مش جريمة. | والابتكار رجع؟ | في سنتين خط الأفكار بتاعهم اتضاعف. الناس مش بتخاف من الفشل؛ بتخاف من الجنازة اللي بعده.
q> What do the smartest people learn? | Never be the one who tried | To innovate more | To leave immediately | 0
q> What does the advised firm publish? | A yearly list of honorable failures and the lesson each bought | A list of fired staff | Nothing | 0
q> What do people actually fear? | The funeral that follows failure | Failure itself | New ideas | 0
## الخطابة والإقناع
en> You teach persuasion to engineers, people who believe facts speak for themselves. What is their first lesson? | That facts are mute. Data has no voice; every number needs a human to decide what it means, and that decision is always a story. Engineers lose arguments not because their data is wrong but because their story is missing. | But stories can mislead. | They always do, in a direction. The honest storyteller is not the one without a story; it is the one who tells you which way their story leans. Beware the person who claims to bring only facts. | So the warning sign is neutrality itself. | Claimed neutrality, yes. Real neutrality does not need to announce itself.
ar> انت بتدرس الإقناع لمهندسين، ناس مؤمنة إن الحقايق بتتكلم عن نفسها. أول درس ليهم إيه؟ | إن الحقايق صمّاء. البيانات مالهاش صوت؛ كل رقم محتاج إنسان يقرر معناه إيه، والقرار ده دايمًا قصة. المهندسين بيخسروا الجدالات مش عشان بياناتهم غلط لكن عشان قصتهم مش موجودة. | بس القصص ممكن تضلل. | دايمًا بتضلل، في اتجاه ما. الراوي الصادق مش اللي من غير قصة؛ هو اللي بيقولك قصته بتميل لفين. احذر من اللي بيدعي إنه جايبلك حقايق بس. | يعني علامة التحذير هي الحياد نفسه. | ادعاء الحياد، أيوه. الحياد الحقيقي مش محتاج يعلن عن نفسه.
q> What is the first lesson for engineers? | Facts are mute; every number needs a human story | Data is everything | Never speak | 0
q> Who is the honest storyteller? | The one who tells you which way their story leans | The one without any story | The loudest one | 0
q> What is the warning sign? | Claimed neutrality | Strong data | Good slides | 0
## علم النفس والعادات
en> Why do resolutions die by February? | Because they are written as identities against the self: stop eating sugar, stop being lazy. The brain reads stop as a threat and fights back. | What survives instead? | Replacement, not removal. The person who keeps a resolution does not fight the old habit; they make it boring by giving its trigger a new job. The evening sweet tooth gets fruit first, not a lecture. | So willpower is overrated. | Willpower is a sprinter; the environment is a marathon runner. Arrange the room, and the room does the resolving for you.
ar> ليه قرارات السنة الجديدة بتموت بحلول فبراير؟ | عشان متكتوبة كهويات ضد الذات: بطل سكر، بطل كسل. الدماغ بتقرا بطل كتهديد وبترجع تهاجم. | إيه اللي بيعيش بدلها؟ | الاستبدال مش الإزالة. اللي بيحافظ على قراره مش بيحارب العادة القديمة؛ بيخليها مملة لما بيدي لمثيرها شغلانة جديدة. نفس السكر بتاع بالليل بياخد فاكهة الأول مش محاضرة. | يعني قوة الإرادة مبالغ فيها. | الإرادة عدّاءة سرعة؛ البيئة عدّاءة ماراثون. رتب الأوضة، والأوضة هتعمل العزيمة عنك.
q> Why do resolutions die? | They are written as threats the brain fights back against | People are lazy by nature | February is cold | 0
q> What survives instead? | Replacement: giving the trigger a new job | Total removal | Stronger promises | 0
q> What is the final metaphor? | Willpower is a sprinter; the environment is a marathon runner | Sugar is poison | The brain is a computer | 0
## التعليم والذاكرة
en> Students now photograph the whiteboard instead of writing notes. Harmless? | The photograph saves the board but skips the brain. Writing is slow, and that slowness is the point: to write a sentence you must first compress the idea, and compression is where learning happens. | Are photos useless then? | Useful as a backup, harmful as a replacement. The best students I see photograph nothing; they write, then test themselves a week later when forgetting has begun. That difficulty is not a bug in memory; it is the workout. | So struggle is the mechanism. | Desirable difficulty, yes. Easy in, easy out.
ar> الطلبة دلوقتي بيصوروا السبورة بدل ما يكتبوا نوتس. حاجة غير مؤذية؟ | الصورة بتحفظ السبورة بس بتتخطى الدماغ. الكتابة بطيئة، والبطء ده هو الهدف: عشان تكتب جملة لازم تضغط الفكرة الأول، والضغط ده هو اللي بيحصل فيه التعلم. | يعني الصور بلا فايدة؟ | مفيدة كنسخة احتياطية، مضرة كبديل. أحسن طلبة بشوفهم مش بيصوروا حاجة؛ بيكتبوا، وبعدين بيختبروا نفسهم بعد أسبوع لما النسيان يكون بدأ. الصعوبة دي مش عيب في الذاكرة؛ هي التمرين. | يبقى المشقة هي الميكانيزم. | صعوبة مرغوبة، أيوه. اللي بيدخل سهل بيطلع سهل.
q> What does photographing the board skip? | The compression of the idea, where learning happens | Nothing | The lecture | 0
q> When do the best students test themselves? | A week later, when forgetting has begun | The same minute | Never | 0
q> What is the punchline? | Desirable difficulty: easy in, easy out | Photos are best | Never take notes | 0
## القيادة
en> The best manager I ever had spoke the least in meetings. Why does that work? | Because the person who speaks first prices every idea that follows. A boss who opens with an opinion has ended the meeting; the rest is theatre. | But someone must decide. | Decide last, not first. Her method: ask the quietest person first, collect disagreements on purpose, then decide and explain the why in one sentence. People execute decisions they were heard inside, even decisions they lost. | And when she was wrong? | She said so in the same room where she decided. That single habit bought her a decade of trust.
ar> أحسن مديرة اشتغلت معاها كانت أقل واحدة بتتكلم في الاجتماعات. ليه ده بينجح؟ | عشان اللي بيتكلم الأول بيسعر كل فكرة جاية بعده. المدير اللي بيفتح برأي يبقى قفل الاجتماع؛ اللي بعده تمثيلية. | بس لازم حد يقرر. | يقرر آخر حاجة مش أول حاجة. طريقتها: اسأل أهدى شخص الأول، اجمع الخلافات بقصد، وبعدين قرر واشرح السبب في جملة واحدة. الناس بينفذوا القرارات اللي اتسمعوا جواها، حتى القرارات اللي خسروها. | ولما كانت بتغلط؟ | كانت بتقول كده في نفس الأوضة اللي قررت فيها. العادة الواحدة دي شرتلها عشر سنين ثقة.
q> Why does the quiet-first method work? | The first speaker prices every idea that follows | Quiet people know everything | Meetings are useless | 0
q> What is her method? | Ask the quietest first, collect disagreements, decide last and explain why in one sentence | Decide immediately | Never decide | 0
q> What bought her a decade of trust? | Admitting she was wrong in the same room where she decided | Never being wrong | Long speeches | 0
## التكنولوجيا والوحدة
en> We have never been more connected, and loneliness has never been higher. Coincidence? | The connection is real but thin. A hundred people can see your dinner, and none of them knows you are not sleeping. Metrics reward the performance of a life, not the sharing of one. | So the tools are bad? | The tools are neutral; the economics are not. Platforms are paid for attention, and attention follows performance, so performance is what we produce. Depth needs unmeasured time: a walk, a long meal, a friend allowed to be boring. | Allowed to be boring? | Intimacy is built in the boring minutes that no platform would ever broadcast.
ar> عمرنا ما كنا أكتر اتصال، والوحدة عمرها ما كانت أعلى. مصادفة؟ | الاتصال حقيقي بس رفيع. مية شخص يقدروا يشوفوا عشاك، ومحدش فيهم عارف إنك مش بتنام. المقاييس بتكافئ أداء الحياة مش مشاركتها. | يعني الأدوات وحشة؟ | الأدوات محايدة؛ الاقتصاد لأ. المنصات بتتدفعلها فلوس على الانتباه، والانتباه بيتبع الأداء، فإحنا بننتج أداء. العمق محتاج وقت مش متقاس: مشوار، عشا طويل، صاحب مسموح له يكون ممل. | مسموح له يكون ممل؟ | الألفة بتتبني في الدقايق المملة اللي مفيش منصة هتذيعها أبدًا.
q> What is thin about modern connection? | Many see your dinner but none knows you are not sleeping | The internet is slow | Phones are expensive | 0
q> What do platforms reward? | The performance of a life, not the sharing of one | Deep friendship | Boredom | 0
q> Where is intimacy built? | In the boring minutes no platform would broadcast | In viral posts | In metrics | 0
"""
