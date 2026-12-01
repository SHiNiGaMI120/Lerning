package com.example.data.curriculum

import com.example.data.model.CefrLevel
import com.example.data.model.ReadingStory
import com.example.data.model.StoryLine
import com.example.data.model.TargetLanguage

/**
 * Reading library: short stories per level, written for learners.
 * Every story is a few sentences plus a glossary, so a tap on any word shows its meaning
 * and can save it to My Words. Content is bundled offline, no network needed.
 */
object ReadingStoriesCatalog {

    /** Normalizes a word for dictionary lookup: lowercase letters and apostrophes only. */
    fun normalize(word: String): String =
        word.lowercase().filter { it.isLetter() || it == '\'' || it == '’' }

    private fun st(
        id: String,
        level: CefrLevel,
        genreAr: String,
        titleAr: String,
        titleTarget: String,
        body: String,
        words: String,
        questionAr: String,
        optionsAr: String,
        correct: Int
    ): ReadingStory {
        val lines = body.split("\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { row ->
                val parts = row.split("|")
                StoryLine(target = parts[0].trim(), arabic = parts.getOrElse(1) { "" }.trim())
            }
        val glossary = words.split(";")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapNotNull { entry ->
                val parts = entry.split("=")
                if (parts.size < 2) null else normalize(parts[0]) to parts[1].trim()
            }
            .toMap()
        return ReadingStory(
            id = id,
            language = TargetLanguage.EN,
            cefrLevel = level,
            genreAr = genreAr,
            titleAr = titleAr,
            titleTarget = titleTarget,
            lines = lines,
            glossary = glossary,
            questionAr = questionAr,
            optionsAr = optionsAr.split("|").map { it.trim() },
            correctOptionIndex = correct
        )
    }

    val stories: List<ReadingStory> = listOf(
        st(
            "en_a1_01", CefrLevel.A1, "حياة يومية", "يوم في حياة سارة", "A Day in Sara's Life",
            "Sara wakes up at seven every morning.|سارة بتصحى الساعة سبعة كل صباح.\nShe drinks tea and eats bread with cheese.|بتشرب شاي وبتاكل عيش بالجبنة.\nShe goes to work by bus, and the ride takes thirty minutes.|بتروح الشغل بالأتوبيس، والمشوار بياخد تلاتين دقيقة.\nShe loves her job because the people there are kind.|بتحب شغلها لأن الناس هناك طيبين.",
            "wakes=يصحى;bread=عيش;cheese=جبنة;bus=أتوبيس;ride=المشوار;kind=طيب;loves=بيحب",
            "سارة بتروح الشغل إزاي؟", "بالأتوبيس|بالمترو|ماشي على رجليها", 0
        ),
        st(
            "en_a1_02", CefrLevel.A1, "تسوق", "في السوق الصبح", "At the Market",
            "Omar goes to the market early on Saturday.|عمر بيروح السوق بدري يوم السبت.\nHe buys tomatoes, onions, and a big bag of oranges.|بيشتري طماطم وبصل وكيس كبير برتقان.\nThe seller gives him a good price because he is a regular customer.|البياع بيديله سعر كويس لأنه زبون دائم.\nOmar carries everything home and makes a fresh salad.|عمر بيشيل كل حاجة ويروح البيت ويعمل سلطة طازة.",
            "market=سوق;early=بدري;buys=بيشتري;tomatoes=طماطم;oranges=برتقان;seller=البياع;price=سعر;carries=بيشيل",
            "عمر بيشتري إيه؟", "هدوم|خضار وفاكهة|كتب", 1
        ),
        st(
            "en_a1_03", CefrLevel.A1, "مواصلات", "الأتوبيس اللي اتأخر", "The Late Bus",
            "Nour waits at the bus stop for twenty minutes.|نور بتستنى في محطة الأتوبيس عشرين دقيقة.\nThe bus is late, so she calls her manager and says she will be a little late.|الأتوبيس اتأخر، فبتكلم مديرها وتقوله إنها هتتأخر شوية.\nHer manager says, no problem, take your time.|مديرها بيقول مفيش مشكلة، خدي وقتك.\nNour arrives at nine, and the day goes well.|نور بتوصل الساعة تسعة، واليوم بيمشي كويس.",
            "waits=بيستنى;stop=محطة;late=متأخر;manager=مدير;arrives=بيوصل;little=شوية",
            "نور عملت إيه لما الأتوبيس اتأخر؟", "رجعت البيت|كلمت مديرها|راحت مشي", 1
        ),
        st(
            "en_a1_04", CefrLevel.A1, "شغل", "أول يوم في الشغل الجديد", "My First Day at Work",
            "Today is my first day at a new office.|النهاردة أول يوم ليا في مكتب جديد.\nI wear a white shirt and arrive ten minutes early.|لبست قميص أبيض ووصلت قبل الميعاد بعشر دقايق.\nA woman named Hana shows me my desk and the coffee machine.|ست اسمها هنا ورتني مكتبي وماكينة القهوة.\nAt lunch, three people invite me to eat with them.|وقت الغدا، تلاتة عزوموني آكل معاهم.\nI am tired but happy.|أنا تعبان بس مبسوط.",
            "office=مكتب;shirt=قميص;early=بدري;desk=مكتب (ترابيزة);machine=ماكينة;invite=بيعزم;tired=تعبان",
            "مين اللي ورّى الكاتب مكتبه؟", "مديره|هنا|زميل جديد", 1
        ),
        st(
            "en_a1_05", CefrLevel.A1, "مقهى", "قهوة لو سمحت", "One Coffee, Please",
            "I walk into a small cafe near my house.|بدخل مقهى صغير قريب من بيتي.\nI ask for a coffee with milk and a piece of cake.|بطلب قهوة باللبن وقطعة كيك.\nThe man behind the counter asks if I want sugar.|الراجل اللي ورا الكاشير بيسألني لو عايز سكر.\nI say yes, one spoon, and I sit near the window.|بقوله أيوة، معلقة واحدة، وبقعد جنب الشباك.",
            "cafe=مقهى;ask=بيطلب;piece=قطعة;cake=كيك;counter=الكاشير;sugar=سكر;spoon=معلقة;window=شباك",
            "الكاتب قعد فين؟", "جنب الشباك|برة المقهى|عند الكاشير", 0
        ),
        st(
            "en_a1_06", CefrLevel.A1, "عيلة", "عيلة محمد", "Mohamed's Family",
            "Mohamed lives with his mother, his father, and his two sisters.|محمد عايش مع أمه وأبوه وأخته الاتنين.\nHis father works in a bank, and his mother is a teacher.|أبوه بيشتغل في بنك، وأمه مدرسة.\nEvery Friday they eat lunch together at home.|كل جمعة بيتغدوا مع بعض في البيت.\nHis little sister always makes everyone laugh.|أخته الصغيرة دايمًا بتضحّك الكل.",
            "lives=بيعيش;mother=أم;father=أب;sisters=أخوات;bank=بنك;teacher=مدرسة;laugh=يضحك",
            "أبو محمد بيشتغل فين؟", "في مدرسة|في بنك|في مستشفى", 1
        ),
        st(
            "en_a1_07", CefrLevel.A1, "مشكلة صغيرة", "المفتاح الضايع", "The Lost Key",
            "Layla cannot find her house key.|ليلى مش لاقية مفتاح البيت.\nShe looks in her bag, her coat, and under the table.|بتدور في شنطتها وجاكيتها وتحت الترابيزة.\nThen she remembers: the key is in the door!|وبعدين بتفتكر: المفتاح في الباب!\nShe laughs and goes inside.|بتضحك وبتدخل.",
            "key=مفتاح;house=بيت;bag=شنطة;coat=جاكت;under=تحت;remembers=بيفتكر;door=باب;inside=جوه",
            "المفتاح كان فين؟", "في الشنطة|في الباب|تحت الترابيزة", 1
        ),
        st(
            "en_a1_08", CefrLevel.A1, "حياة يومية", "جمعة هادية", "A Quiet Friday",
            "On Friday, I wake up late and make a big breakfast.|يوم الجمعة بصحى متأخر وبعمل فطار كبير.\nMy friend calls and asks me to play football in the afternoon.|صاحبي بيكلمني ويطلب مني نلعب كورة بعد الضهر.\nWe play for an hour, then drink tea in a small shop.|بنلعب ساعة، وبعدين بنشرب شاي في محل صغير.\nIn the evening, I read a book and sleep early.|بالليل بقرا كتاب وأنام بدري.",
            "late=متأخر;breakfast=فطار;friend=صاحب;football=كورة;afternoon=بعد الضهر;evening=بالليل;book=كتاب",
            "الكاتب بيعمل إيه بعد الكورة؟", "بيشرب شاي|بيروح الشغل|بينام على طول", 0
        ),
        st(
            "en_a1_09", CefrLevel.A1, "صحة", "في الصيدلية", "At the Pharmacy",
            "I have a headache and a sore throat.|عندي صداع والتهاب في الزور.\nAt the pharmacy, I tell the man I need something for pain.|في الصيدلية بقول للراجل إني محتاج حاجة للألم.\nHe gives me a small box and says: take one tablet after food.|بيديني علبة صغيرة ويقول: خد قرص بعد الأكل.\nI thank him and go home to rest.|بشكره وبروح البيت أرتاح.",
            "headache=صداع;sore=ملتهب;throat=زور;pharmacy=صيدلية;pain=ألم;tablet=قرص;rest=يرتاح",
            "الراجل قال للكاتب ياخد القرص امتى؟", "قبل الأكل|بعد الأكل|بالليل بس", 1
        ),
        st(
            "en_a1_10", CefrLevel.A1, "جيران", "الجار الجديد", "The New Neighbour",
            "A new family moves into the flat next to mine.|عيلة جديدة سكنت في الشقة اللي جنبي.\nThey have a boy called Adam and a small dog.|عندهم ولد اسمه آدم وكلب صغير.\nI make a cake and knock on their door to say welcome.|عملت كيك وخبطت على بابهم أقول لهم أهلاً.\nAdam smiles and says the dog's name is Simba.|آدم بيبتسم ويقول اسم الكلب سيمبا.",
            "family=عيلة;moves=بينتقل;flat=شقة;dog=كلب;cake=كيك;knock=بيخبط;welcome=أهلاً وسهلاً",
            "الكاتب عمل إيه للجيران الجداد؟", "عمل كيك ووديهم|سلم عليهم من بعيد|مكلمهمش", 0
        ),
        st(
            "en_a1_11", CefrLevel.A1, "تكنولوجيا", "الموبايل القديم", "My Old Phone",
            "My phone is very old and the battery dies fast.|موبايلي قديم جدًا والبطارية بتخلص بسرعة.\nI want a new one, but it is expensive.|عايز واحد جديد، بس غالي.\nMy brother gives me his old phone and I clean it well.|أخويا بيديني موبايله القديم وأنا بنضفه كويس.\nNow I can take photos again.|دلوقتي أقدر أصور تاني.",
            "phone=موبايل;battery=بطارية;dies=بيخلص (بيقف);expensive=غالي;brother=أخ;clean=ينضف;photos=صور",
            "الكاتب جاب موبايل منين؟", "اشترى واحد جديد|أخوه أداله موبايله القديم|لاقى واحد في الشارع", 1
        ),
        st(
            "en_a1_12", CefrLevel.A1, "أكل", "عشاء بسيط", "A Simple Dinner",
            "Tonight I cook rice with chicken and salad.|الليلة بعمل رز بالفراخ وسلطة.\nI cut the onion and put it in the pan with oil.|بقطع البصل وحطه في الطاسة مع الزيت.\nThe kitchen smells very good.|المطبخ ريحته حلوة جدًا.\nMy sister sets the table and we eat together.|أختي بتجهز السفرة وبنأكل مع بعض.",
            "cook=يطبخ;rice=رز;chicken=فراخ;salad=سلطة;onion=بصل;pan=طاسة;oil=زيت;kitchen=مطبخ",
            "مين جهّز السفرة؟", "الكاتب|أخته|ماما", 1
        ),
        st(
            "en_a1_13", CefrLevel.A1, "حيوانات", "قطة الشارع", "The Street Cat",
            "Every evening, a small cat sits outside my building.|كل مسا، قطة صغيرة بتقعد برة العمارة بتاعتي.\nYesterday I gave her some milk and fish.|امبارح إديتها شوية لبن وسمك.\nToday she waits for me at the door.|النهاردة بتستناني على الباب.\nI think she is my cat now.|أظنها بقت قطة بتاعتي.",
            "cat=قطة;building=عمارة;milk=لبن;fish=سمك;waits=بتستنى;door=باب",
            "القطة بتستنى الكاتب فين؟", "على الباب|في الشارع|عند الجيران", 0
        ),
        st(
            "en_a1_14", CefrLevel.A1, "عيلة", "مكالمة من ماما", "A Call from Mum",
            "My mother calls me every Sunday morning.|أمي بتكلمني كل يوم حد الصبح.\nShe asks about my work and my health.|بتسأل عن شغلي وصحتي.\nShe tells me to eat well and sleep early.|بتقولي آكل كويس وأنام بدري.\nI laugh because she says the same words every time.|بضحك لأنها بتقول نفس الكلام كل مرة.",
            "mother=أم;calls=بتكلم;Sunday=حد;health=صحة;early=بدري;same=نفس;words=كلام",
            "أم الكاتب بتكلمه امتى؟", "كل يوم حد الصبح|كل جمعة بالليل|كل شهر", 0
        ),
        st(
            "en_a1_15", CefrLevel.A1, "مواصلات", "في المترو", "On the Metro",
            "The metro is full in the morning.|المترو بيكون زحمة الصبح.\nI stand near the door and listen to music.|بقف جنب الباب وبسمع موسيقى.\nAn old man gets on, and a young girl gives him her seat.|راجل كبير بيركب، وبنت صغيرة بتقومله من مكانها.\nEveryone smiles.|كل الناس بتتبسم.",
            "metro=مترو;full=مليان;stand=بيقف;door=باب;music=موسيقى;seat=مكان القعدة;smiles=بيتبسم",
            "مين اللي إدا مكانه للراجل الكبير؟", "الكاتب|بنت صغيرة|السواق", 1
        ),
        st(
            "en_a1_16", CefrLevel.A1, "فلوس", "آخر فلوس الشهر", "The Last Money of the Month",
            "It is the end of the month, and I have little money left.|آخر الشهر، ومعايا فلوس قليلة.\nI make a list of what I need: bread, milk, eggs, and rice.|بعمل لستة باللي محتاجه: عيش ولبن وبيض ورز.\nI do not buy coffee outside this week.|مش هشتري قهوة من برة الأسبوع ده.\nNext month I will save money first.|الشهر الجاي هحوش فلوس الأول.",
            "money=فلوس;list=لستة;eggs=بيض;buy=يشتري;outside=برة;save=يحوش;month=شهر",
            "الكاتب قرر يعمل إيه الشهر الجاي؟", "يصرف أكتر|يحوش فلوس الأول|يسافر", 1
        ),
        st(
            "en_a1_17", CefrLevel.A1, "شغل", "شغل من البيت", "Working from Home",
            "Today I work from home because the weather is bad.|النهاردة بشتغل من البيت لأن الجو وحش.\nI sit at my desk with a cup of tea.|بقعد على مكتبي مع كوباية شاي.\nAt two, I take a short break and cook lunch.|الساعة اتنين بأخد بريك قصير وأطبخ غدا.\nI finish all my work before six.|بخلص كل شغلي قبل ستة.",
            "weather=جو;desk=مكتب;cup=كوباية;break=بريك;lunch=غدا;finish=يخلص;before=قبل",
            "الكاتب بيشتغل من البيت ليه؟", "لأن الجو وحش|لأنه عيان|لأن المكتب مقفول", 0
        ),
        st(
            "en_a1_18", CefrLevel.A1, "مطعم", "حجز طاولة", "Booking a Table",
            "I call a restaurant to book a table for four people.|بكلم مطعم أحجز ترابيزة لأربع أشخاص.\nThe woman asks: tonight at eight, or tomorrow?|الست بتسأل: الليلة الساعة تمانية، ولا بكرة؟\nI say tonight at eight, near the window if possible.|بقول الليلة تمانية، وجنب الشباك لو ممكن.\nShe says: perfect, see you then.|بتقول: تمام، نشوفك ساعتها.",
            "restaurant=مطعم;book=يحجز;table=ترابيزة;people=أشخاص;tonight=الليلة;tomorrow=بكرة;possible=ممكن",
            "الكاتب حجز لكام شخص؟", "اتنين|أربعة|ستة", 1
        ),
        st(
            "en_a1_19", CefrLevel.A1, "رياضة", "مشي في الحديقة", "A Walk in the Park",
            "Every morning, my grandfather walks in the park.|كل صبح، جدي بيمشي في الحديقة.\nHe walks for forty minutes and says hello to everyone.|بيمشي أربعين دقيقة وبيسلم على كل الناس.\nHe knows the names of all the birds there.|بيعرف أسماء كل العصافير هناك.\nHe says walking keeps him young.|بيقول إن المشي بيخليه شباب.",
            "grandfather=جد;walks=بيمشي;park=حديقة;minutes=دقايق;birds=عصافير;young=شباب",
            "جده بيمشي قد إيه؟", "عشر دقايق|أربعين دقيقة|ساعتين", 1
        ),
        st(
            "en_a1_20", CefrLevel.A1, "مناسبات", "هدية عيد ميلاد", "A Birthday Gift",
            "My best friend's birthday is tomorrow.|عيد ميلاد أعز أصحابي بكرة.\nI do not have much money, so I make a card by hand.|معايا فلوس قليلة، فعملت كارت بإيدي.\nI write a long message inside and draw a small sun.|كتبت رسالة طويلة جواه ورسِمت شمس صغيرة.\nWhen he opens it, his eyes get big and he hugs me.|لما فتحه، عينيه كبرت وحضنني.",
            "birthday=عيد ميلاد;gift=هدية;card=كارت;hand=إيد;message=رسالة;draw=يرسم;hugs=يحضن",
            "الكاتب عمل هدية إيه؟", "اشترى ساعة|عمل كارت بإيده|اشترى كتاب", 1
        ),
        st(
            "en_a2_01", CefrLevel.A2, "سفر", "ويك إند في إسكندرية", "A Weekend in Alexandria",
            "Last weekend, my cousins and I took a train to Alexandria.|الويك إند اللي فات، أنا وولاد خالتي أخدنا قطار لإسكندرية.\nWe arrived at noon and walked along the sea for an hour.|وصلنا الضهر ومشينا جنب البحر لمدة ساعة.\nThe fish restaurant was crowded, so we waited outside for a table.|مطعم السمك كان زحمة، فاستنينا برة على ترابيزة.\nWe ate grilled fish and watched the sunset.|أكلنا سمك مشوي واتفرجنا على الغروب.\nNext time, I want to stay two nights instead of one.|المرة الجاية عايز أقعد ليلتين بدل ليلة.",
            "cousins=ولاد الخالة/العم;train=قطار;arrived=وصلنا;noon=الضهر;crowded=زحمة;waited=استنينا;grilled=مشوي;sunset=الغروب",
            "ليش استنوا برة المطعم؟", "لأن المطعم كان زحمة|لأن الأكل خلص|لأن الجو حر", 0
        ),
        st(
            "en_a2_02", CefrLevel.A2, "شغل", "مقابلة الشغل الأولى", "My First Job Interview",
            "I arrived at the company thirty minutes before the interview.|وصلت الشركة قبل المقابلة بتلاتين دقيقة.\nThe receptionist gave me a form to fill in, and my hands were shaking.|الاستقبال أداني فورم أملاه، وإيديا كانت بترتعش.\nThe manager asked about my studies and a problem I solved last year.|المدير سأل عن دراستي ومشكلة حليتها السنة اللي فاتت.\nI answered slowly and gave one clear example.|جاوبت بالراحة وإديت مثال واحد واضح.\nTwo days later, they called to offer me the job.|بعد يومين كلموني يعرضوا عليّا الشغل.",
            "interview=مقابلة;company=شركة;receptionist=موظف الاستقبال;form=استمارة;shaking=بترتعش;solved=حليت;offer=يعرض",
            "المدير سأل عن إيه؟", "عن رحلاته|عن دراسته ومشكلة حلها|عن مرتبه", 1
        ),
        st(
            "en_a2_03", CefrLevel.A2, "سفر", "الفندق الغلط", "The Wrong Hotel",
            "When we arrived in Aswan, the taxi stopped in front of a small hotel.|لما وصلنا أسوان، التاكسي وقف قدام فندق صغير.\nI showed the driver my booking, and he laughed.|ورّيت السواق الحجز بتاعي، فضحك.\nThere were two hotels with the same name on the same street.|كان في فندقين بنفس الاسم في نفس الشارع.\nWe walked five minutes to the right one, and the manager upgraded our room.|مشينا خمس دقايق للفندق الصح، والمدير رقّى أوضتنا.\nSometimes a mistake makes the trip better.|أوقات الغلطة بتخلي الرحلة أحلى.",
            "taxi=تاكسي;hotel=فندق;booking=حجز;driver=سواق;same=نفس;street=شارع;upgraded=رقّى;mistake=غلطة",
            "ليه السواق ضحك؟", "لأن الحجز غلط في التاريخ|لأن في فندقين بنفس الاسم|لأن الفندق مقفول", 1
        ),
        st(
            "en_a2_04", CefrLevel.A2, "عيلة", "هدية لأمي", "A Gift for My Mother",
            "My mother's birthday is in March, and she never asks for anything.|عيد ميلاد أمي في مارس، وعمرها ما بتطلب حاجة.\nThis year, my sister and I saved money for three months.|السنة دي، أنا وأختي حوشنا فلوس تلات شهور.\nWe bought her a small sewing machine because she loves making clothes.|اشترينا لها ماكينة خياطة صغيرة لأنها بتحب تعمل هدوم.\nWhen she opened the box, she cried and laughed at the same time.|لما فتحت العلبة، عيّطت وضحكت في نفس الوقت.",
            "never=عمره ما;asks=بتطلب;months=شهور;sewing=خياطة;clothes=هدوم;cried=عيّطت",
            "همّا اشتروا إيه لأمهم؟", "شنطة|ماكينة خياطة|موبايل", 1
        ),
        st(
            "en_a2_05", CefrLevel.A2, "سفر", "رحلة الطيارة اللي اتأخرت", "The Delayed Flight",
            "Our flight was delayed for four hours because of heavy rain.|طيارتنا اتأخرت أربع ساعات بسبب مطر شديد.\nAt first, people were angry and asked the staff many questions.|في الأول الناس زعلت وسألت الموظفين أسئلة كتير.\nThen the airline gave everyone a meal voucher and a coffee.|بعدين الشركة إدت كل واحد كوبون أكل وقهوة.\nI sat near the window, called my family, and read two chapters of a book.|قعدت جنب الشباك، كلمت أهلي، وقرأت فصلين من كتاب.\nWe landed at midnight, tired but calm.|وصلنا نص الليل، تعبانين بس هاديين.",
            "delayed=اتأخر;heavy rain=مطر شديد;angry=زعلان;staff=الموظفين;voucher=كوبون;landed=وصلنا بالطيارة;calm=هادي",
            "ليه الطيارة اتأخرت؟", "بسبب مطر شديد|بسبب عطل|بسبب زحمة مطار", 0
        ),
        st(
            "en_a2_06", CefrLevel.A2, "أكل", "أول مرة أطبخ لوحدي", "My First Time Cooking Alone",
            "My first attempt at cooking was a disaster.|أول محاولة ليا في الطبخ كانت كارثة.\nI put too much salt in the rice and burned the chicken.|حطيت ملح كتير في الرز وحرقت الفراخ.\nMy roommate tried to hide his face, but I saw him smiling.|زميلي في الشقة حاول يخبي وشه، بس شفته بيبتسم.\nWe ordered pizza and laughed about it for a week.|طلبنا بيتزا وضحكنا على الموضوع أسبوع.\nNow I follow a recipe and measure everything.|دلوقتي بتبع وصفة وبقيس كل حاجة.",
            "attempt=محاولة;disaster=كارثة;salt=ملح;burned=حرقت;roommate=زميل الشقة;recipe=وصفة;measure=بيقيس",
            "عمل إيه بعد الكارثة؟", "طلب بيتزا|راح مطعم|طبخ تاني", 0
        ),
        st(
            "en_a2_07", CefrLevel.A2, "صداقة", "صاحبي من المدرسة", "An Old Friend from School",
            "Yesterday, I met an old friend from school at a bookshop.|امبارح قابلت صاحب قديم من المدرسة في مكتبة.\nAt first, I did not recognise him because he had a beard.|في الأول معرفتوش لأنه كان مركّب دقن.\nWe sat in a cafe for two hours and talked about our teachers.|قعدنا في مقهى ساعتين واتكلمنا عن مدرسينا.\nHe now works as an engineer in Saudi Arabia and visits twice a year.|هو دلوقتي مهندس في السعودية وبيزور مرتين في السنة.",
            "recognise=يعرف;beard=دقن;teachers=مدرسين;engineer=مهندس;visits=بيزور;twice=مرتين",
            "ليه الكاتب معرفش صاحبه في الأول؟", "لأنه كان مركّب دقن|لأنه كان لابس نضارة|لأنه كان تعبان", 0
        ),
        st(
            "en_a2_08", CefrLevel.A2, "تكنولوجيا", "شراء لابتوب", "Buying a Laptop",
            "I spent two weeks comparing laptops before I bought one.|قضيت أسبوعين أقارن لابتوبات قبل ما أشتري واحد.\nI read reviews, watched videos, and visited three shops.|قرأت تقييمات، اتفرجت على فيديوهات، وزرت تلات محلات.\nThe cheapest one was slow, and the most expensive one was too heavy.|الأرخص كان بطيء، والأغلى كان تقيل أوي.\nFinally, I chose a middle model with a good battery.|في الآخر اخترت موديل متوسط ببطارية كويسة.\nIt was worth the research.|كان يستاهل البحث.",
            "comparing=يقارن;reviews=تقييمات;visited=زرت;cheapest=الأرخص;expensive=غالي;heavy=تقيل;battery=بطارية;worth=يستاهل",
            "ليه ما جابش الأرخص؟", "لأنه كان بطيء|لأنه كان تقيل|لأنه غالي", 0
        ),
        st(
            "en_a2_09", CefrLevel.A2, "حياة يومية", "يوم مطير", "A Rainy Day",
            "It rained heavily all night, and the streets were full of water.|المطر نزل بغزارة طول الليل، والشوارع كانت مليانة مية.\nMy car stopped in the middle of the road, so I called a mechanic.|عربيتي وقفت في نص الطريق، فكلمت ميكانيكي.\nWhile I waited, a stranger shared his umbrella and we talked for twenty minutes.|وأنا بستنى، حد غريب شاركني الشمسية واتكلمنا عشرين دقيقة.\nThe mechanic came and fixed the car in an hour.|الميكانيكي جه وصلّح العربية في ساعة.\nI went home wet, cold, and happy.|رجعت البيت مبلول وبردان ومبسوط.",
            "rained=نزل مطر;heavily=بغزارة;streets=شوارع;mechanic=ميكانيكي;stranger=شخص غريب;umbrella=شمسية;fixed=صلّح;wet=مبلول",
            "مين ساعد الكاتب وهو مستني؟", "الميكانيكي|شخص غريب شاركه الشمسية|جاره", 1
        ),
        st(
            "en_a2_10", CefrLevel.A2, "مناسبات", "حفلة مفاجأة", "A Surprise Party",
            "My friends planned a surprise party for my birthday.|أصحابي خططوا حفلة مفاجأة لعيد ميلادي.\nThey told me we were going to a normal dinner.|قالوا لي إحنا رايحين عشا عادي.\nWhen I opened the door, twenty people shouted my name.|لما فتحت الباب، عشرين واحد صرخوا باسمي.\nI was so surprised that I forgot to say thank you.|اتفاجأت لدرجة إني نسيت أقول شكرًا.\nIt was the best birthday I have ever had.|كان أحلى عيد ميلاد في حياتي.",
            "planned=خططوا;surprise=مفاجأة;normal=عادي;shouted=صرخوا;forgot=نسيت;best=أحلى",
            "أصحابه قالوله إحنا رايحين فين؟", "حفلة|عشا عادي|سينما", 1
        ),
        st(
            "en_a2_11", CefrLevel.A2, "رياضة", "أول شهر في الجيم", "My First Month at the Gym",
            "I joined a gym near my office last month.|اشتركت في جيم قريب من مكتبي الشهر اللي فات.\nThe first week, my legs hurt so much that I could not use the stairs.|الأسبوع الأول، رجليّا وجعتني لدرجة إني مكنتش أقدر أطلع السلالم.\nThe trainer told me to start slowly and drink more water.|المدرب قاللي أبدأ بالراحة وأشرب مية أكتر.\nAfter four weeks, I can run for fifteen minutes without stopping.|بعد أربع أسابيع، بقدر أجري ربع ساعة من غير ما أقف.",
            "joined=اشتركت;gym=جيم;hurt=وجع;stairs=سلالم;trainer=مدرب;slowly=بالراحة;without=من غير",
            "المدرب نصحه بإيه؟", "يبدأ بالراحة|يجري ساعة|يسيب الجيم", 0
        ),
        st(
            "en_a2_12", CefrLevel.A2, "تكنولوجيا", "الإنترنت قطع", "The Internet Went Down",
            "The internet went down in our building for two days.|الإنترنت قطع في عمارتنا لمدة يومين.\nI could not work, so I went to my sister's flat with my laptop.|مقدرتش أشتغل، فرحت شقة أختي باللابتوب.\nHer children were watching cartoons and making a lot of noise.|عيالها كانوا بيتفرجوا على كرتون وبعملوا دوشة كتير.\nI finished my report at midnight, but at least I was not late.|خلصت التقرير نص الليل، بس على الأقل مكنتش متأخر.",
            "went down=قطع;building=عمارة;flat=شقة;noise=دوشة;report=تقرير;midnight=نص الليل;at least=على الأقل",
            "الكاتب راح فين لما الإنترنت قطع؟", "شقة أخته|مقهى|الشغل", 0
        ),
        st(
            "en_a2_13", CefrLevel.A2, "تسوق", "فاصل في السوق", "Bargaining at the Market",
            "In the old market, the first price is never the real price.|في السوق القديم، أول سعر عمره ما بيكون السعر الحقيقي.\nI asked how much the leather bag cost, and the seller said four hundred.|سألت الشنطة الجلد بكام، والبياع قال أربعمية.\nI smiled, said thank you, and started to walk away.|ابتسمت، قلت شكرًا، وبدأت أمشي.\nHe called me back and offered two hundred and fifty.|نده عليّا وقال مية وخمسين... قصدي ميتين وخمسين.\nWe both laughed, and I paid two hundred and seventy.|ضحكنا الاتنين، ودفعت ميتين وسبعين.",
            "price=سعر;leather=جلد;cost=تكلفة;walk away=يمشي;offered=عرض;paid=دفعت",
            "الكاتب دفع كام في الآخر؟", "أربعمية|ميتين وسبعين|مية وخمسين", 1
        ),
        st(
            "en_a2_14", CefrLevel.A2, "سفر", "ضيعت في المدينة", "Lost in the City",
            "I got lost in a city I did not know, and my phone battery was dead.|ضيعت في مدينة معرفهاش، وبطارية موبايلي كانت خلصت.\nI asked an old woman for directions, but she spoke a different dialect.|سألت ست كبيرة عن الطريق، بس كانت بتتكلم لهجة مختلفة.\nShe pointed to a bus and wrote the number on a piece of paper.|أشارت على أتوبيس وكتبت الرقم على ورقة.\nThe driver dropped me two streets from my hotel.|السواق نزّلني على شارعين من فندقي.\nA small piece of paper saved my evening.|ورقة صغيرة أنقذت مسائي.",
            "lost=ضيعت;battery=بطارية;dead=فارغة;directions=الطريق;dialect=لهجة;pointed=أشار;dropped=نزّل;paper=ورقة",
            "الست ساعدته إزاي؟", "مشيت معاه|كتبت رقم أتوبيس|كلمت الفندق", 1
        ),
        st(
            "en_a2_15", CefrLevel.A2, "دراسة", "امتحان صعب", "The Hard Exam",
            "The exam was harder than I expected.|الامتحان كان أصعب من اللي توقعته.\nThe first question was about a topic we studied for one day only.|أول سؤال كان عن موضوع درسنا يوم واحد بس.\nI took a deep breath, started with the questions I knew, and came back later.|أخدت نفس عميق، بدأت بالأسئلة اللي عرفاها، ورجعت للأصعب بعدين.\nI passed with a grade I did not expect.|نجحت بدرجة مكنتش متوقعها.",
            "harder=أصعب;expected=توقع;topic=موضوع;deep breath=نفس عميق;grade=درجة;passed=نجح",
            "عمل إيه في أول الامتحان؟", "بدأ بالأسئلة اللي يعرفها|ساب الامتحان|خمّن كل حاجة", 0
        ),
        st(
            "en_a2_16", CefrLevel.A2, "بيت", "نقل الشقة", "Moving Flat",
            "Moving to a new flat took us three days.|النقل لشقة جديدة أخد مننا تلات أيام.\nWe packed twenty boxes, and I found things I forgot I had.|زمّينا عشرين كرتونة، ولقيت حاجات نسيت إنها عندي.\nThe new flat is smaller but much brighter.|الشقة الجديدة أصغر بس أضوي بكتير.\nOn the first night, we ate dinner on the floor because the table had not arrived.|أول ليلة، أكلنا على الأرض لأن الترابيزة مكنتش وصلت.",
            "moving=ينتقل;packed=زمّينا;boxes=كراتين;forgot=نسيت;smaller=أصغر;brighter=أضوي;floor=أرض;arrived=وصل",
            "ليه أكلوا على الأرض أول ليلة؟", "لأن الترابيزة مكنتش وصلت|لأنهم مش جعانين|لأن الكراسي مكسورة", 0
        ),
        st(
            "en_a2_17", CefrLevel.A2, "شغل", "مكالمة مهمة", "An Important Call",
            "I had an important call with a client in London at nine in the morning.|كان عندي مكالمة مهمة مع عميل في لندن الساعة تسعة الصبح.\nThe night before, I prepared three pages of notes and tested my microphone.|الليلة اللي قبلها، حضّرت تلات صفحات ملاحظات وجربت المايك.\nFive minutes before the call, my internet stopped working.|خمس دقايق قبل المكالمة، الإنترنت فصل.\nI used my phone as a hotspot and joined from the car.|استخدمت موبايلي كشبكة ودخلت المكالمة من العربية.\nThe client never noticed, and we signed the contract.|العميل ملاحظش حاجة، ووقّعنا العقد.",
            "client=عميل;prepared=حضّر;notes=ملاحظات;microphone=مايك;hotspot=شبكة من الموبايل;noticed=لاحظ;contract=عقد",
            "عمل إيه لما الإنترنت فصل؟", "أجّل المكالمة|دخل من العربية بشبكة الموبايل|كلم العميل ياعتذر", 1
        ),
        st(
            "en_a2_18", CefrLevel.A2, "أكل", "وصفة جدتي", "My Grandmother's Recipe",
            "My grandmother never writes her recipes down.|جدتي عمرها ما بتكتب وصفاتها.\nShe says the amounts are in her hands and her eyes.|بتقول المقادير في إيديها وعينيها.\nLast winter, I sat with her for three hours and wrote everything myself.|الشتا اللي فات، قعدت معاها تلات ساعات وكتبت كل حاجة بنفسي.\nMy first try was not perfect, but it tasted like her kitchen.|أول محاولة مكانتش مثالية، بس طعمها كان زي مطبخها.",
            "recipes=وصفات;amounts=مقادير;winter=شتا;perfect=مثالي;tasted=طعمها كان;kitchen=مطبخ",
            "الكاتب عمل إيه مع جدته؟", "كتب الوصفة بنفسه|صورها بالفيديو|طلب منها تطبخ", 0
        ),
        st(
            "en_a2_19", CefrLevel.A2, "سفر", "رحلة القطر الطويلة", "The Long Train Journey",
            "The train from Cairo to Aswan takes about twelve hours.|القطر من القاهرة لأسوان بياخد حوالي اتناشر ساعة.\nI booked a seat by the window and brought a sandwich, water, and a book.|حجزت كرسي جنب الشباك وجبت ساندوتش ومية وكتاب.\nA family with two children sat opposite me and shared their fruit.|عيلة معاها طفلين قعدت قصادي وشاركوني الفاكهة.\nWe talked about football and schools until the sun went down.|اتكلمنا عن الكورة والمدارس لحد ما الشمس غربت.\nLong journeys are easier with good company.|المشاوير الطويلة بتسهل مع صحبة حلوة.",
            "journey=رحلة;booked=حجزت;sandwich=ساندوتش;opposite=قصاد;shared=شاركوا;fruit=فاكهة;company=صحبة",
            "الرحلة القطر بتاخد قد إيه؟", "ست ساعات|اتناشر ساعة|يومين", 1
        ),
        st(
            "en_a2_20", CefrLevel.A2, "تطوع", "مشي الكلاب", "Walking Dogs",
            "Every Saturday, I walk dogs for a small shelter near my house.|كل سبت بمشي كلاب لملجأ صغير قريب من بيتي.\nMost of the dogs are friendly, but one is very shy.|معظم الكلاب ودودة، بس في واحد خجول جدًا.\nI sit next to him quietly for ten minutes before we walk.|بقعد جنبه بهدوء عشر دقايق قبل ما نمشي.\nLast week, he finally took food from my hand.|الأسبوع اللي فات، أخيرًا خد أكل من إيدي.\nSmall progress feels big.|التقدم الصغير بيحسّسك بحاجة كبيرة.",
            "shelter=ملجأ;friendly=ودود;shy=خجول;quietly=بهدوء;finally=أخيرًا;progress=تقدم",
            "الكاتب بيعمل إيه كل سبت؟", "بيمشي كلاب|بيطبخ|بيشتغل", 0
        ),
        st(
            "en_b1_01", CefrLevel.B1, "قرارات", "القرار الصعب", "The Hard Decision",
            "For three years, I worked in a job that paid well but taught me nothing new.|لمدة تلات سنين، اشتغلت في شغل مرتبه كويس بس مكنش بيعلمني حاجة جديدة.\nI kept telling myself that stability was more important than growth.|فضلت أقول لنفسي إن الاستقرار أهم من التطور.\nThen a small startup offered me less money and much more responsibility.|بعدين شركة ناشئة صغيرة عرضت عليّا فلوس أقل ومسؤولية أكبر بكتير.\nI talked to my father, who said: choose the job that scares you a little.|اتكلمت مع أبويا، اللي قال: اختار الشغل اللي بيخوّفك شوية.\nI accepted the offer, and six months later I was leading my first project.|قبلت العرض، وبعد ست شهور كنت بقود أول مشروع ليا.",
            "paid=بيدفع;stability=استقرار;growth=تطور;startup=شركة ناشئة;responsibility=مسؤولية;scares=بيخوّف;accepted=قبلت",
            "أبوه نصحه بإيه؟", "يفضل في شغله القديم|يختار الشغل اللي بيخوّفه شوية|يشتغل شغلين", 1
        ),
        st(
            "en_b1_02", CefrLevel.B1, "شغل", "الاجتماع مع المدير", "The Meeting with My Manager",
            "I asked my manager for a meeting because I was unhappy with my workload.|طلبت اجتماع مع مديري لأني مكنتش مبسوط من حجم شغلي.\nI wrote down three examples instead of complaining in general.|كتبت تلات أمثلة بدل ما أشتكي بشكل عام.\nHe listened, and for the first time he did not interrupt me.|سمعني، وأول مرة ما قاطعنيش.\nWe agreed to move one task to another team and to review my priorities monthly.|اتفقنا ننقل مهمة لفريق تاني ونراجع أولوياتي كل شهر.\nThe lesson was simple: come with evidence, not emotion.|الدرس كان بسيط: تعال بالدليل مش بالزعل.",
            "workload=حجم الشغل;examples=أمثلة;complaining=بيشتكي;interrupt=يقاطع;agreed=اتفقنا;priorities=أولويات;evidence=دليل",
            "المدير عمل إيه في الاجتماع؟", "قاطعه كتير|سمعه ونقل مهمة لفريق تاني|رفض كل حاجة", 1
        ),
        st(
            "en_b1_03", CefrLevel.B1, "شغل", "المشروع المتأخر", "The Late Project",
            "Our project was two weeks late, and the client was losing patience.|مشروعنا كان متأخر أسبوعين، والعميل كان بيخسر صبره.\nInstead of hiding the delay, I called him and explained exactly where we were stuck.|بدل ما أخبي التأخير، كلمته وشرحتله بالظبط إحنا متوقفين فين.\nHe was angry for five minutes, then he asked a practical question.|زعل خمس دقايق، وبعدها سأل سؤال عملي.\nWe changed two requirements and finished the work in ten days.|غيرنا مطلبين وخلصنا الشغل في عشر أيام.\nHonesty cost me one difficult call, and saved the contract.|الصراحة كلفتني مكالمة صعبة، وأنقذت العقد.",
            "patience=صبر;delay=تأخير;explained=شرح;stuck=متوقف;requirements=مطالب;honesty=صراحة;contract=عقد",
            "إيه اللي أنقذ العقد؟", "إنه خبّى التأخير|إنه اتكلم بصراحة وشرح الموقف|إنه ساب المشروع", 1
        ),
        st(
            "en_b1_04", CefrLevel.B1, "صداقة", "اختلاف مع صاحبي", "Disagreeing with a Friend",
            "My friend decided to leave his job without another offer, and I told him it was a mistake.|صاحبي قرر يسيب شغله من غير عرض تاني، وأنا قلتله إن ده غلط.\nHe got quiet and did not answer my messages for two days.|سكت ومردش على رسايلي ليومين.\nI realised I had given advice when he needed support.|أدركت إني إديت نصيحة وهو كان محتاج دعم.\nI called him and said: I still think it is risky, but I am with you.|كلمته وقلتله: لسه شايف إنه مخاطرة، بس أنا معاك.\nSometimes the relationship matters more than being right.|أوقات العلاقة أهم من إنك تكون صح.",
            "decided=قرر;mistake=غلط;quiet=ساكت;realised=أدركت;advice=نصيحة;support=دعم;risky=فيه مخاطرة",
            "الكاتب أدرك إيه؟", "إن صاحبه غلط|إنه إدى نصيحة وقت ما صاحبه كان محتاج دعم|إنه لازم يسيب صاحبه", 1
        ),
        st(
            "en_b1_05", CefrLevel.B1, "سفر", "سفر لوحدي", "Travelling Alone",
            "Last summer, I travelled alone for the first time in my life.|الصيف اللي فات، سافرت لوحدي لأول مرة في حياتي.\nThe first evening was strange: no one to talk to, no one to decide with.|أول مسا كان غريب: مفيش حد أكلمه، ومفيش حد أقرر معاه.\nBy the third day, I had a small routine and three new friends from the hostel.|بحلول اليوم التالت، كان عندي روتين صغير وتلات أصحاب جداد من الهوستل.\nI learned that loneliness is often just the first day of something good.|اتعلمت إن الوحدة غالبًا مجرد أول يوم في حاجة حلوة.",
            "travelled=سافرت;alone=لوحده;strange=غريب;routine=روتين;hostel=هوستل;loneliness=وحدة;often=غالبًا",
            "إحساس الوحدة بيروح امتى غالبًا؟", "بعد أول يوم|بعد أسبوع|عمره ما بيروح", 0
        ),
        st(
            "en_b1_06", CefrLevel.B1, "تعلم", "تعلم مهارة جديدة", "Learning a New Skill",
            "I decided to learn video editing because my company needed short clips.|قررت أتعلم مونتاج لأن شركتي كانت محتاجة فيديوهات قصيرة.\nFor the first month, everything I made looked amateur.|أول شهر، كل حاجة عملتها كانت طالعة مبتدئة.\nI posted my work in a small group and asked for honest criticism.|نشرت شغلي في جروب صغير وطلبت نقد صريح.\nOne editor told me my cuts were too slow, and that one sentence changed my style.|مونتير قاللي إن القطعات بطيئة، والجملة دي غيرت أسلوبي.\nAfter three months, my clips were used in a real campaign.|بعد تلات شهور، الفيديوهات بتاعتي استُخدمت في حملة حقيقية.",
            "editing=مونتاج;clips=فيديوهات قصيرة;amateur=مبتدئ;criticism=نقد;cuts=قطعات;style=أسلوب;campaign=حملة",
            "إيه اللي غيّر أسلوبه؟", "نقد صريح من مونتير|فيديو شافه|كورس دفع فيه", 0
        ),
        st(
            "en_b1_07", CefrLevel.B1, "شغل", "العرض التقديمي", "The Presentation",
            "I had to present our results to thirty people, and I hate speaking in public.|كان لازم أقدم نتايجنا لتلاتين شخص، وأنا بكره الكلام قدام الناس.\nI practised the first two minutes ten times, because beginnings are the hardest.|اتمرنت على أول دقيقتين عشر مرات، لأن البدايات أصعب حاجة.\nOn the day, my voice shook for one sentence and then became steady.|يوم العرض، صوتي رعش في جملة واحدة وبعدها بقى ثابت.\nA colleague told me afterwards that I looked calm.|زميل قاللي بعدها إني كنت هادي.",
            "present=يقدم;results=نتايج;in public=قدام الناس;practised=اتمرنت;beginnings=بدايات;shook=رعش;steady=ثابت;afterwards=بعدها",
            "ليه اتمرن على أول دقيقتين؟", "لأن البدايات أصعب حاجة|لأنه نساهم|لأن الوقت قصير", 0
        ),
        st(
            "en_b1_08", CefrLevel.B1, "جيران", "الجار المزعج", "The Noisy Neighbour",
            "My neighbour plays loud music every night after midnight.|جاري بيشغل موسيقى عالية كل ليلة بعد نص الليل.\nThe first week, I knocked on his door and asked politely.|الأسبوع الأول، خبطت على بابه وطلبت بلطف.\nThe second week, I wrote a short note and put it under his door.|الأسبوع التاني، كتبت ورقة قصيرة وحطيتها تحت بابه.\nThe third week, I called the building manager.|الأسبوع التالت، كلمت مدير العمارة.\nIt turned out he worked night shifts and did not know how far the sound travelled.|طلع بيشتغل شفتات ليل ومكانش عارف الصوت بيوصل لحد فين.\nHe bought headphones the next day.|اشترى هيدفونات اليوم اللي بعده.",
            "neighbour=جار;loud=عالي;politely=بلطف;note=ورقة;manager=مدير;turned out=طلع;shifts=شفتات;headphones=هيدفونات",
            "ليه الجار كان بيشغل موسيقى بالليل؟", "عشان يزعج جاره|لأنه بيشتغل شفتات ليل ومكانش عارف إن الصوت بيوصل|لأنه مش سامع", 1
        ),
        st(
            "en_b1_09", CefrLevel.B1, "دراسة", "اختيار التخصص", "Choosing a Major",
            "At eighteen, I chose engineering because my father did.|في التمنتاشر، اخترت هندسة لأن أبويا كان مهندس.\nIn my second year, I understood that I loved design more than numbers.|في السنة التانية، فهمت إني بحب التصميم أكتر من الأرقام.\nChanging majors meant losing a year and hearing many opinions.|تغيير التخصص كان معناه أخسر سنة وأسمع رأي كل واحد.\nI changed it anyway, and the year I lost taught me more than the first two.|غيرته برضه، والسنة اللي خسرتها علمتني أكتر من أول سنتين.",
            "major=تخصص;engineering=هندسة;understood=فهمت;design=تصميم;meant=كان معناه;opinions=آراء;anyway=برضه",
            "إيه اللي كلفه تغيير التخصص؟", "سنة من دراسته|فلوس كتير|شغله", 0
        ),
        st(
            "en_b1_10", CefrLevel.B1, "عادات", "عادة صغيرة كبيرة", "A Small Habit",
            "I started reading ten pages every night before sleeping.|بدأت أقرا عشر صفحات كل ليلة قبل النوم.\nAt first, I was too tired and often skipped two or three days.|في الأول، كنت تعبان أوي وكثيرًا ما أفوّت يومين تلاتة.\nI moved the book next to my pillow and turned off my phone.|حطيت الكتاب جنب المخدة وقفلت موبايلي.\nAfter four months, I finished six books without planning to.|بعد أربع شهور، خلصت ست كتب من غير ما أخطط.",
            "habit=عادة;pages=صفحات;tired=تعبان;skipped=فوّت;pillow=مخدة;finished=خلصت;planning=يخطط",
            "إيه اللي ساعده يلتزم؟", "إنه قرب الكتاب وقفل الموبايل|إنه اشترى كتب كتير|إنه قرا في القطر", 0
        ),
        st(
            "en_b1_11", CefrLevel.B1, "سفر", "رحلة عمل", "A Business Trip",
            "My first business trip was to Dubai for three days.|أول رحلة عمل ليا كانت دبي لتلات أيام.\nI packed a suit, two shirts, and far too many papers.|زمّيت بدلة وقميصين وأوراق كتير أوي.\nThe meetings went well, but I forgot to leave time for the airport.|الاجتماعات مشيت كويس، بس نسيت أسيب وقت للمطار.\nI ran through the terminal and reached the gate as it was closing.|جريت في المطار ووصلت البوابة وهي بتقفل.\nNow I always book one hour extra.|دلوقتي بحجز ساعة زيادة دايمًا.",
            "business trip=رحلة عمل;packed=زمّيت;suit=بدلة;meetings=اجتماعات;terminal=صالة المطار;gate=بوابة;extra=زيادة",
            "إيه الدرس اللي اتعلمه؟", "يسيب وقت زيادة للمطار|يسافر بسرعة|مياخدش أوراق", 0
        ),
        st(
            "en_b1_12", CefrLevel.B1, "فلوس", "أول عربية", "My First Car",
            "I bought my first car when I was twenty-four.|اشتريت أول عربية ليا وأنا عندي أربعة وعشرين.\nIt was ten years old and the air conditioning did not work.|كانت ماشية عشر سنين والتكييف مش شغال.\nIn summer, I drove with the windows open and music loud.|في الصيف، كنت بسوق والشبابيك مفتوحة والموسيقى عالية.\nI learned basic maintenance from videos and saved a lot of money.|اتعلمت صيانة أساسية من الفيديوهات ووفّرت فلوس كتير.\nI sold it three years later, and I still miss it.|بعتها بعد تلات سنين، ولسه بفتقدها.",
            "air conditioning=تكييف;drove=سقت;maintenance=صيانة;sold=بعت;miss=بيفتقد;basic=أساسي",
            "إيه اللي كان بايظ في العربية؟", "التكييف|الموتور|العجل", 0
        ),
        st(
            "en_b1_13", CefrLevel.B1, "مطاعم", "شكوى في المطعم", "A Complaint at the Restaurant",
            "Our food arrived forty minutes late and cold.|أكلنا وصل متأخر أربعين دقيقة وبارد.\nI called the waiter and explained the problem calmly.|ناديت الويتر وشرحت المشكلة بهدوء.\nHe apologised, took the plates back, and returned with fresh food.|اعتذر، خد الأطباق، ورجع بأكل سخن.\nThe manager removed the service charge without being asked.|المدير شال خدمة الخدمة من غير ما نطلب.\nBeing calm got better results than being angry.|الهدوء جاب نتايج أحسن من العصبية.",
            "arrived=وصل;waiter=الويتر;calmly=بهدوء;apologised=اعتذر;plates=أطباق;fresh=سخن/طازة;charge=رسم;results=نتايج",
            "إيه اللي جاب نتيجة أحسن؟", "إنه كان هادي|إنه زعق|إنه مشي من المطعم", 0
        ),
        st(
            "en_b1_14", CefrLevel.B1, "عمل", "مقابلة صحفية", "A Newspaper Interview",
            "A local newspaper asked to interview me about our small business.|جريدة محلية طلبت تعمل معايا مقابلة عن مشروعنا الصغير.\nI was excited until the journalist asked about our failures.|كنت متحمس لحد ما الصحفي سأل عن إخفاقاتنا.\nI decided to answer honestly and talk about the first year, when we lost money.|قررت أجاوب بصدق وأتكلم عن أول سنة، لما خسرنا فلوس.\nThe article focused on that part, and new customers trusted us more.|المقال ركّز على الجزء ده، وعملاء جداد بقوا يثقوا فينا أكتر.",
            "interview=مقابلة;journalist=صحفي;failures=إخفاقات;honestly=بصدق;lost=خسرنا;article=مقال;trusted=وثقوا",
            "المقال ركّز على إيه؟", "نجاحهم|الجزء الصادق عن السنة الأولى|أسعارهم", 1
        ),
        st(
            "en_b1_15", CefrLevel.B1, "تطوع", "يوم تطوع", "A Day of Volunteering",
            "I spent one Saturday cleaning a school in my neighbourhood.|قضيت سبت واحد في تنظيف مدرسة في منطقتي.\nWe painted two classrooms and fixed fifteen broken desks.|دهنّا فصلين وصلّحنا خمستاشر ديسك مكسور.\nA boy asked me why I was there if I did not study at that school.|ولد سألني ليه أنا هنا وأنا مش بدرس في المدرسة دي.\nI said: because I want it to be ready for you.|قلت: عشان عايزها تكون جاهزة ليك.\nHe smiled and picked up a brush.|ابتسم وشال فرشاة.",
            "volunteering=تطوع;neighbourhood=منطقة;painted=دهنّا;classrooms=فصول;fixed=صلّحنا;broken=مكسور;brush=فرشاة",
            "الولد سأله إيه؟", "ليه هو هنا|هو اسمه إيه|هو ساكن فين", 0
        ),
        st(
            "en_b1_16", CefrLevel.B1, "بيت", "خلاف على الإيجار", "The Rent Argument",
            "My landlord wanted to raise the rent by twenty percent in the middle of the year.|صاحب البيت عايز يزوّد الإيجار عشرين في المية في نص السنة.\nI read the contract again and found that the increase needed two months notice.|قرأت العقد تاني ولقيت إن الزيادة محتاجة إشعار قبلها شهرين.\nI sent him a polite message with a photo of that page.|بعتله رسالة مؤدبة مع صورة الصفحة دي.\nHe called, apologised, and agreed to wait until the contract ended.|كلمني واعتذر واتفقنا نستنى لحد ما العقد يخلص.",
            "landlord=صاحب البيت;raise=يزوّد;percent=في المية;contract=عقد;increase=زيادة;notice=إشعار;polite=مؤدب",
            "إيه اللي ساعده في الخلاف؟", "إنه قرأ العقد|إنه دفع الزيادة|إنه ساب البيت", 0
        ),
        st(
            "en_b1_17", CefrLevel.B1, "صحة", "ليلة في المستشفى", "A Night at the Hospital",
            "My father felt chest pain at midnight, and we drove to the hospital immediately.|أبويا حس بألم في صدره نص الليل، ورحنا المستشفى على طول.\nThe emergency room was crowded and noisy.|الطوارئ كانت زحمة ودوشة.\nA nurse noticed that my father was breathing fast and took him first.|ممرضة لاحظت إن أبويا بيتنفس بسرعة ودخلته الأول.\nHe stayed one night, and by morning he was joking with the doctor.|قعد ليلة، وبالصبح كان بيهزر مع الدكتور.\nI stayed awake all night and understood how fragile health is.|سهرت الليل كله وفهمت قد إيه الصحة حاجة هشة.",
            "chest=صدر;pain=ألم;immediately=على طول;emergency=طوارئ;breathing=بيتنفس;nurse=ممرضة;fragile=هشة",
            "مين اللي دخل أبوه الأول؟", "دكتور|ممرضة لاحظت تعبه|مدير المستشفى", 1
        ),
        st(
            "en_b1_18", CefrLevel.B1, "شغل", "تغيير المهنة", "Changing Careers",
            "After eight years in accounting, I decided to study nutrition.|بعد تمان سنين في المحاسبة، قررت أدرس تغذية.\nMy colleagues thought it was a temporary idea.|زمايلي فكروا إنها فكرة مؤقتة.\nI studied at night and kept my job for two years.|درست بالليل وفضلت في شغلي سنتين.\nMy first clients were friends who wanted help with food.|أول عملائي كانوا أصحاب عايزين مساعدة في الأكل.\nToday, I have a small clinic and no regrets.|النهاردة عندي عيادة صغيرة ومفيش ندم.",
            "accounting=محاسبة;nutrition=تغذية;colleagues=زمايل;temporary=مؤقتة;kept=فضلت;clients=عملاء;regrets=ندم",
            "إزاي جمع بين الدراسة والشغل؟", "درس بالليل وفضل في شغله|ساب الشغل|درس بدوام كامل", 0
        ),
        st(
            "en_b1_19", CefrLevel.B1, "تعلم", "تعلم لغة", "Learning a Language",
            "I tried to learn English for years and always stopped after a few weeks.|حاولت أتعلم إنجليزي لسنين وكل مرة بوقف بعد كام أسبوع.\nThe problem was that I studied grammar without ever speaking.|المشكلة إني كنت بدرس قواعد من غير ما أتكلم أبدًا.\nI changed my plan: fifteen minutes of speaking every day, even alone.|غيرت خطتي: ربع ساعة كلام كل يوم، حتى لو لوحدي.\nMistakes felt embarrassing at first, then normal.|الغلط حسسني بالإحراج في الأول، وبعدها بقى عادي.\nSix months later, I had my first full conversation in a shop.|بعد ست شهور، عملت أول محادثة كاملة في محل.",
            "tried=حاولت;grammar=قواعد;plan=خطة;embarrassing=محرج;normal=عادي;conversation=محادثة",
            "إيه اللي كان غلط في طريقته القديمة؟", "كان بيذاكر قواعد من غير كلام|كان بيقرا كتير|كان بيسافر", 0
        ),
        st(
            "en_b1_20", CefrLevel.B1, "رياضة", "المباراة النهائية", "The Final Match",
            "Our neighbourhood team reached the final of a small tournament.|فريق منطقتنا وصل لنهائي بطولة صغيرة.\nWe were losing one nil until the last ten minutes.|كنا خسرانين واحد صفر لحد آخر عشر دقايق.\nOur captain told us to stop shouting at each other and play simple passes.|الكابتن قالنا نبطّل نتكلم على بعض ونلعب باس بسيط.\nI scored the equaliser in the eighty-eighth minute.|أنا سجلت هدف التعادل في الدقيقة 88.\nWe lost on penalties, but the team ate together and laughed.|خسرنا بالركلات، بس الفريق أكل مع بعض وضحك.",
            "tournament=بطولة;losing=خسرانين;captain=كابتن;passes=باسات;scored=سجلت;equaliser=هدف التعادل;penalties=ركلات الترجيح",
            "إيه اللي غيّر أداء الفريق؟", "إنهم بطّلوا يتكلموا على بعض|إنهم غيّروا اللاعبين|إنهم لعبوا بسرعة", 0
        ),
        st(
            "en_b2_01", CefrLevel.B2, "شغل", "التفاوض على المرتب", "Negotiating the Salary",
            "When the offer arrived, the number was lower than I expected.|لما العرض وصل، الرقم كان أقل من اللي توقعته.\nInstead of accepting immediately, I asked for a short call to discuss the package.|بدل ما أوافق على طول، طلبت مكالمة قصيرة نناقش فيها الباكدج.\nI prepared three arguments: my experience, the market rate, and the extra responsibility in the role.|حضّرت تلات حجج: خبرتي، سعر السوق، والمسؤولية الزيادة في الوظيفة.\nThe manager said the budget was fixed, so I asked for a review after six months instead.|المدير قال إن الميزانية ثابتة، فطلبت مراجعة بعد ست شهور بدل كده.\nHe agreed in writing, and that sentence was worth more than a small increase.|وافق كتابةً، والجملة دي كانت أغلى من زيادة صغيرة.",
            "offer=عرض;expected=توقعت;package=الباكدج الكامل;arguments=حجج;market rate=سعر السوق;budget=ميزانية;review=مراجعة;worth=تساوي",
            "إيه اللي المدير وافق عليه في الآخر؟", "زيادة فورية|مراجعة بعد ست شهور|مكافأة", 1
        ),
        st(
            "en_b2_02", CefrLevel.B2, "أعمال", "المشروع اللي فشل", "The Project That Failed",
            "Our first startup closed after fourteen months.|أول شركة ناشئة لينا قفلت بعد أربعتاشر شهر.\nWe built a product nobody needed and spent too long polishing it.|عملنا منتج محدش محتاجه وضيّعنا وقت طويل في تحسينه.\nThe painful part was not the money; it was telling the team.|الجزء الصعب مكانش الفلوس، كان إننا نقول للفريق.\nWe wrote an honest post about what went wrong, and it reached more people than our launch.|كتبنا بوست صادق عن اللي غلط، ووصل لناس أكتر من اللانش بتاعنا.\nTwo investors contacted us because of that post.|مستثمرين اتنين كلمونا بسبب البوست ده.",
            "startup=شركة ناشئة;closed=قفلت;polishing=بيحسّن;painful=مؤلم;honest=صادق;launch=إطلاق;investors=مستثمرين",
            "إيه اللي جاب اهتمام المستثمرين؟", "المنتج|البوست الصادق عن الفشل|الإعلانات", 1
        ),
        st(
            "en_b2_03", CefrLevel.B2, "صداقة", "صاحبي في أزمة", "A Friend in Crisis",
            "My closest friend lost his father last month, and he stopped answering everyone.|أعز أصحابي فقد أبوه الشهر اللي فات، وبطّل يرد على حد.\nI did not send long messages full of advice.|مبعتش رسايل طويلة مليانة نصائح.\nI went to his house, cooked dinner, and sat with him without asking questions.|رحت بيته، طبخت عشا، وقعدت معاه من غير ما أسأل أسئلة.\nAfter two hours, he started talking about small memories.|بعد ساعتين، بدأ يتكلم عن ذكريات صغيرة.\nSometimes presence does the work that words cannot.|أوقات الحضور بيعمل شغل الكلام مش قادر يعمله.",
            "closest=أقرب;lost=فقد;advice=نصائح;presence=حضور;memories=ذكريات;cannot=مش قادر",
            "الكاتب عمل إيه لصاحبه؟", "بعتله رسايل طويلة|راح بيته وقعد معاه|اتصل بيه كل يوم", 1
        ),
        st(
            "en_b2_04", CefrLevel.B2, "سفر", "الهجرة للعمل", "Moving Abroad for Work",
            "Moving abroad for work sounded like an adventure until the paperwork started.|السفر للخارج للشغل كان شكله مغامرة لحد ما بدأت الأوراق.\nThe visa took five months, and I had to prove things I had never documented.|الفيزا أخدت خمس شهور، وكان لازم أثبت حاجات عمري ما وثقتها.\nThe first month in the new city was harder than I admitted to my family.|أول شهر في المدينة الجديدة كان أصعب من اللي اعترفت بيه لأهلي.\nWhat helped was a routine: the same bakery, the same bus, one Arabic-speaking friend.|اللي ساعدني كان روتين: نفس المخبز، نفس الأتوبيس، وصاحب واحد بيتكلم عربي.\nBelonging is built slowly, in small repetitions.|الانتماء بيتبني بالراحة، في تكرارات صغيرة.",
            "abroad=بالخارج;adventure=مغامرة;paperwork=أوراق رسمية;visa=فيزا;documented=وثقت;admitted=اعترفت;belonging=انتماء;repetitions=تكرارات",
            "إيه اللي ساعده في المدينة الجديدة؟", "الروتين وناس بسيطة|فلوس أكتر|شغل أسهل", 0
        ),
        st(
            "en_b2_05", CefrLevel.B2, "فلوس", "قرار شراء بيت", "Deciding to Buy a Home",
            "For two years, we compared buying a flat with renting one.|لمدة سنتين، قارنّا بين شراء شقة وإيجارها.\nBuying meant a long loan, less freedom, and a fixed address.|الشراء كان معناه قرض طويل، حرية أقل، وعنوان ثابت.\nRenting meant flexibility but no security at the end.|الإيجار كان معناه مرونة بس مفيش أمان في الآخر.\nWe chose to buy, but only after calculating what we would lose if we moved in three years.|اخترنا نشتري، بس بعد ما حسبنا هنخسر إيه لو اتنقلنا بعد تلات سنين.\nThe decision was less about money and more about the life we wanted.|القرار كان أقل عن الفلوس وأكتر عن الحياة اللي كنا عايزينها.",
            "renting=إيجار;loan=قرض;freedom=حرية;fixed=ثابت;flexibility=مرونة;security=أمان;calculating=بيحسب;decision=قرار",
            "إيه اللي كان أهم من الفلوس في القرار؟", "الحياة اللي عايزينها|سعر الشقة|الجيران", 0
        ),
        st(
            "en_b2_06", CefrLevel.B2, "شغل", "قيادة فريق", "Leading a Team",
            "When I became a team lead, I tried to be the person with all the answers.|لما بقيت قائد فريق، حاولت أكون الشخص اللي عنده كل الإجابات.\nThe team stopped suggesting ideas, and deadlines slipped.|الفريق بطّل يقترح أفكار، والمواعيد اتأخرت.\nI changed my questions from what should we do to what do you think we should do.|غيرت أسئلتي من إحنا نعمل إيه إلى إنت شايف نعمل إيه.\nTwo months later, the quietest engineer proposed the solution we used.|بعد شهرين، أهدى مهندس اقترح الحل اللي استخدمناه.\nA lead is not the loudest voice in the room.|القائد مش أعلى صوت في الأوضة.",
            "lead=قائد;answers=إجابات;suggesting=بيقترح;deadlines=مواعيد نهائية;slipped=اتأخرت;proposed=اقترح;solution=حل;quietest=أهدى",
            "إيه اللي غيّر أداء الفريق؟", "إنه بقى يسألهم رأيهم|إنه زوّد الاجتماعات|إنه غيّر الفريق", 0
        ),
        st(
            "en_b2_07", CefrLevel.B2, "إعلام", "خبر مضلل", "A Misleading Story",
            "A story about our company spread quickly, and the headline was completely wrong.|خبر عن شركتنا انتشر بسرعة، والعنوان كان غلط تمامًا.\nThe article mixed an old interview with a recent decision.|المقال خلط مقابلة قديمة بقرار حديث.\nOur first reaction was anger, and someone wanted to reply with a harsh statement.|أول رد فعل كان الغضب، وحد كان عايز نرد ببيان قاسي.\nInstead, we published the timeline with dates and documents.|بدل كده، نشرنا التايم لاين بالتواريخ والمستندات.\nReaders corrected the story themselves, and the newspaper issued an apology.|القراء صححوا الخبر بنفسهم، والجريدة طلعت اعتذار.",
            "misleading=مضلل;spread=انتشر;headline=عنوان الخبر;mixed=خلط;harsh=قاسي;timeline=تايم لاين;documents=مستندات;apology=اعتذار",
            "إيه اللي صحّح الخبر؟", "بيان قاسي|نشر التواريخ والمستندات|محامي", 1
        ),
        st(
            "en_b2_08", CefrLevel.B2, "توازن", "التوازن بين الشغل والحياة", "Work-Life Balance",
            "I used to answer messages at midnight and call it dedication.|كنت برد على الرسايل نص الليل وأسميه تفاني.\nThen I noticed that I was tired in the mornings and slow in the afternoons.|بعدها لاحظت إني تعبان الصبح وبطيء بعد الضهر.\nI set two rules: no work messages after nine, and one full day offline every week.|حطيت قاعدتين: مفيش رسايل شغل بعد تسعة، ويوم كامل أوفلاين كل أسبوع.\nMy manager complained once, then saw that my output had improved.|مديري اشتكى مرة، وبعدها شاف إن إنتاجيتي بقت أحسن.\nRest is not the opposite of ambition.|الراحة مش عكس الطموح.",
            "dedication=تفاني;noticed=لاحظت;rules=قواعد;offline=أوفلاين;complained=اشتكى;output=إنتاجية;ambition=طموح",
            "إيه اللي حصل بعد القاعدتين؟", "إنتاجيته بقت أحسن|مديره زعل|ساب الشغل", 0
        ),
        st(
            "en_b2_09", CefrLevel.B2, "تعلم", "النقد اللي علّمني", "The Criticism That Taught Me",
            "A client once told me my writing was clear but empty.|عميل قاللي مرة إن كتابتي واضحة بس فاضية.\nIt took me a week to stop being offended and start reading my old work again.|أخدت مني أسبوع أبطّل أزعل وأبدأ أقرا شغلي القديم تاني.\nHe was right: I explained everything and argued nothing.|كان معاه حق: كنت بشرح كل حاجة وبجادل في ولا حاجة.\nI added evidence, examples, and one clear opinion to every page.|أضفت دليل وأمثلة ورأي واحد واضح في كل صفحة.\nThe same client hired me again two months later.|نفس العميل وظّفني تاني بعد شهرين.",
            "client=عميل;empty=فاضية;offended=زعلان;argued=جادلت;evidence=دليل;opinion=رأي;hired=وظّف",
            "إيه اللي كان ناقص في كتابته؟", "الوضوح|الدليل والرأي|اللغة", 1
        ),
        st(
            "en_b2_10", CefrLevel.B2, "شغل", "المقابلة مع لجنة", "The Panel Interview",
            "The interview had four interviewers, and each one asked a different kind of question.|المقابلة كان فيها أربع مقابلين، وكل واحد سأل نوع مختلف من الأسئلة.\nThe technical one wanted details; the manager wanted results; the HR one wanted motivation.|التقني عايز تفاصيل؛ المدير عايز نتايج؛ الـHR عايز دافع.\nI answered the technical question with one example and kept it short.|جاوبت السؤال التقني بمثال واحد وخليته قصير.\nWhen they asked about failure, I described a project I had rescued instead of pretending I had none.|لما سألوا عن الفشل، وصفت مشروع أنقذته بدل ما أدّعي إني معنديش فشل.\nThey called the next morning.|كلموني الصبح اللي بعده.",
            "panel=لجنة;interviewers=مقابلين;details=تفاصيل;results=نتايج;motivation=دافع;rescued=أنقذت;pretending=بيدّعي",
            "إزاي جاوب على سؤال الفشل؟", "قال معنديش فشل|وصف مشروع أنقذه|غيّر الموضوع", 1
        ),
        st(
            "en_b2_11", CefrLevel.B2, "صحة", "الاحتراق الوظيفي", "Burnout",
            "Burnout does not arrive suddenly; it accumulates in small habits.|الاحتراق الوظيفي مش بييجي مرة واحدة؛ بيتراكم في عادات صغيرة.\nFor me, it started with skipping lunch and ended with forgetting simple tasks.|بالنسبة ليّا، بدأ إني أفوّت الغدا وانتهى إني أنسى مهام بسيطة.\nMy doctor asked one question that changed everything: when did you last rest without feeling guilty?|الدكتور سألني سؤال غيّر كل حاجة: آخر مرة ارتحت امتى من غير إحساس بالذنب؟\nI took two weeks off and did nothing productive on purpose.|أخدت أسبوعين أجازة ومعملتش أي حاجة مفيدة بشكل متعمد.\nRecovery is not laziness; it is maintenance.|التعافي مش كسل؛ ده صيانة.",
            "burnout=احتراق وظيفي;suddenly=فجأة;accumulates=بيتراكم;skipping=بيفوّت;guilty=حاسس بالذنب;productive=مفيد;laziness=كسل;maintenance=صيانة",
            "إيه اللي ساعد الكاتب؟", "إنه أخد أجازة من غير إنتاج|إنه غيّر شغله|إنه زوّد ساعات العمل", 0
        ),
        st(
            "en_b2_12", CefrLevel.B2, "فلوس", "أول استثمار", "My First Investment",
            "My first investment was a mistake, and it taught me more than any course.|أول استثمار ليا كان غلطة، وعلمني أكتر من أي كورس.\nI put money into something I did not understand because a friend was excited.|حطيت فلوس في حاجة مش فاهمها لأن صاحب كان متحمس.\nSix months later, the value dropped by half, and the friend stopped talking about it.|بعد ست شهور، القيمة نزلت للنص، والصاحب بطّل يتكلم عن الموضوع.\nI sold what was left and wrote three rules for myself: understand it, diversify, and never borrow to invest.|بعت اللي فضل وكتبت تلات قواعد لنفسي: افهمها، نوّع، ومتقترضش عشان تستثمر.\nSince then, my returns have been boring and positive.|من ساعتها، عوايدي بقت مملة وإيجابية.",
            "investment=استثمار;understand=يفهم;excited=متحمس;value=قيمة;dropped=نزلت;diversify=نوّع;borrow=يقترض;returns=عوايد",
            "إيه أول قاعدة كتبها لنفسه؟", "افهمها الأول|استثمر كل حاجة|اقترض", 0
        ),
        st(
            "en_b2_13", CefrLevel.B2, "صداقة", "صداقة عن بعد", "Friendship at a Distance",
            "My best friend moved to another continent, and our daily calls slowly became monthly ones.|أعز أصحابي انتقل لقارة تانية، ومكالماتنا اليومية بقت شهرية بالراحة.\nWe did not argue; we simply drifted into different schedules.|ماتخانقناش؛ إحنا بس اتزحلقنا لجداول مختلفة.\nI decided to send one voice note every Sunday, whatever happened.|قررت أبعت فويس نوت كل يوم حد، مهما حصل.\nSome weeks it was three sentences about nothing.|بعض الأسابيع كان تلات جمل عن ولا حاجة.\nThree years later, that habit is the reason we still know each other.|بعد تلات سنين، العادة دي هي السبب إننا لسه عارفين بعض.",
            "continent=قارة;daily=يومي;monthly=شهري;drifted=اتزحلقنا;schedules=جداول;habit=عادة",
            "إيه اللي حافظ على الصداقة؟", "مكالمات يومية|فويس نوت كل أحد|زيارات", 1
        ),
        st(
            "en_b2_14", CefrLevel.B2, "أخلاقيات", "الحقيقة في الشغل", "The Truth at Work",
            "A colleague was reporting numbers that did not match our records.|زميل كان بيقدم أرقام مش مطابقة لسجلاتنا.\nReporting him could cost me a promotion, and staying silent made me part of the problem.|الإبلاغ عنه كان ممكن يكلفني ترقية، والسكوت كان بيخليني جزء من المشكلة.\nI collected the evidence and asked him first, in private, to explain.|جمعت الأدلة وسألته الأول، على انفراد، يشرح.\nHe said it was a mistake, and it probably was.|قال إنه غلط، وغالبًا كان كده فعلاً.\nWe corrected the reports together, and I kept a copy of the emails.|صححنا التقارير مع بعض، وحفظت نسخة من الإيميلات.",
            "colleague=زميل;reporting=بيقدم;match=مطابق;promotion=ترقية;silent=ساكت;evidence=أدلة;private=على انفراد;corrected=صححنا",
            "عمل إيه الأول قبل ما يبلّغ؟", "كلم زميله على انفراد|بلغ فورًا|سكت", 0
        ),
        st(
            "en_b2_15", CefrLevel.B2, "شغل", "تدريب شخص جديد", "Mentoring Someone New",
            "A new colleague joined our team with strong skills and no confidence.|زميل جديد انضم لفريقنا بمهارات قوية وثقة ضعيفة.\nI gave him small tasks with clear endings instead of long instructions.|إديته مهام صغيرة بنهايات واضحة بدل تعليمات طويلة.\nEvery Friday, we spent twenty minutes reviewing what he had learned, not what he had done wrong.|كل جمعة، كنا بنقعد عشرين دقيقة نراجع اللي اتعلمه، مش اللي عمله غلط.\nIn three months, he was explaining the system to others.|في تلات شهور، كان بيشرح النظام لغيره.\nConfidence is built by finishing things.|الثقة بتتبني بإنك تخلص حاجات.",
            "colleague=زميل;skills=مهارات;confidence=ثقة;tasks=مهام;instructions=تعليمات;reviewing=بنراجع;system=نظام",
            "إيه اللي بنى ثقة الزميل؟", "إنه يخلص مهام صغيرة|كورس تدريبي|مدير جديد", 0
        ),
        st(
            "en_b2_16", CefrLevel.B2, "سفر", "مكان نائي", "A Remote Place",
            "We drove six hours to a village with no phone signal.|سوقنا ست ساعات لقرية مفيش فيها شبكة موبايل.\nThe silence was uncomfortable for the first hour, then it became a kind of luxury.|السكوت كان مزعج أول ساعة، وبعدها بقى نوع من الرفاهية.\nWe ate what the family cooked and helped them with the water pump.|أكلنا اللي العيلة طبخته وساعدناهم في طلمبة المية.\nAt night, the sky had more stars than I had ever seen.|بالليل، السما كان فيها نجوم أكتر من أي وقت شفته.\nI came back with no photos of myself, and I did not miss them.|رجعت من غير صور ليا، ومفتقدتهاش.",
            "village=قرية;signal=شبكة;silence=سكوت;uncomfortable=مزعج;luxury=رفاهية;pump=طلمبة;stars=نجوم;miss=بيفتقد",
            "إيه اللي كان غريب في القرية؟", "السكوت ومفيش شبكة|الأكل|الناس", 0
        ),
        st(
            "en_b2_17", CefrLevel.B2, "تواصل", "لغة الجسد", "Body Language",
            "In a meeting, the words were polite but the body language said something else.|في اجتماع، الكلام كان مؤدب بس لغة الجسد كانت بتقول حاجة تانية.\nThe client kept checking his watch and moving his folder closer.|العميل فضل يبص على ساعته ويقرّب الفولدر منه.\nI stopped the presentation and asked: shall we focus on the budget first?|وقفت العرض وسألت: نبدأ بالميزانية الأول؟\nHe relaxed and the conversation became useful.|ارتاح والمحادثة بقت مفيدة.\nReading the room saved forty minutes.|قراءة الأوضة وفّرت أربعين دقيقة.",
            "body language=لغة الجسد;polite=مؤدب;checking=بيبص;folder=فولدر;presentation=عرض;budget=ميزانية;relaxed=ارتاح",
            "إيه اللي خلّى الكاتب يغيّر العرض؟", "لغة جسد العميل|طلبه المدير|الوقت خلص", 0
        ),
        st(
            "en_b2_18", CefrLevel.B2, "قرارات", "قرار جماعي", "A Group Decision",
            "Our committee had to choose between two suppliers with similar prices.|لجنتنا كان لازم تختار بين موردين بأسعار متقاربة.\nThe loudest member wanted the famous brand, and the room started to agree.|أعلى واحد صوتًا كان عايز البراند المشهور، والأوضة بدأت توافق.\nI asked everyone to write their choice on a paper before speaking.|طلبت من الكل يكتب اختياره على ورقة قبل ما يتكلم.\nThe anonymous votes showed a majority for the smaller supplier.|الأصوات المجهولة وضّحت أغلبية للمورد الأصغر.\nSpeaking last is sometimes the most useful contribution.|إنك تتكلم الآخر أحيانًا بيكون أنفع مشاركة.",
            "committee=لجنة;suppliers=موردين;similar=متقارب;brand=براند;anonymous=مجهول;majority=أغلبية;contribution=مشاركة",
            "إيه اللي غيّر القرار؟", "التصويت المكتوب المجهول|كلام المدير|السعر", 0
        ),
        st(
            "en_b2_19", CefrLevel.B2, "تكنولوجيا", "الذكاء الاصطناعي والشغل", "AI and Jobs",
            "Our company introduced an AI tool that writes first drafts of reports.|شركتنا أدخلت أداة ذكاء اصطناعي بتكتب مسودات أولى للتقارير.\nSome colleagues feared for their jobs, and others ignored the tool completely.|بعض الزمايل خافوا على شغلهم، وناس تانية تجاهلت الأداة تمامًا.\nI spent two weeks learning where it was useful and where it was wrong.|قضيت أسبوعين أتعلم هي مفيدة فين وبتغلط فين.\nThen I taught the team a simple workflow: draft with AI, edit with a human.|بعدها علمت الفريق وورك فلو بسيط: مسودة بالذكاء الاصطناعي، تحرير بإنسان.\nThe people who learned the tool kept their influence.|الناس اللي اتعلموا الأداة حافظوا على تأثيرهم.",
            "introduced=أدخلت;drafts=مسودات;feared=خافوا;ignored=تجاهلوا;workflow=وورك فلو;influence=تأثير",
            "إيه اللي حافظ على مكانة الفريق؟", "إنهم اتعلموا الأداة|إنهم رفضوها|إنهم سابوا الشركة", 0
        ),
        st(
            "en_b2_20", CefrLevel.B2, "دراسة", "الرسوب في امتحان مهم", "Failing an Important Exam",
            "I failed the exam that decided my university place by three marks.|رسبت في الامتحان اللي بيحدد مكاني في الجامعة بتلات درجات.\nFor a week, I told everyone it was unfair and did not open a book.|لأسبوع، قلت لكل الناس إنه ظلم ومفتحتش كتاب.\nThen I looked at my answers and saw the same mistake four times.|بعدها بصيت على إجاباتي وشفت نفس الغلطة أربع مرات.\nI retook the exam the next year with a plan and a study partner.|أعدت الامتحان السنة اللي بعدها بخطة وشريك مذاكرة.\nThe extra year was expensive and useful at the same time.|السنة الزيادة كانت غالية ومفيدة في نفس الوقت.",
            "failed=رسبت;unfair=ظلم;answers=إجابات;mistake=غلطة;retook=أعدت;plan=خطة;expensive=غالية",
            "إيه اللي لاحظه في إجاباته؟", "نفس الغلطة أربع مرات|إنه مذاكرش|إن الورقة ناقصة", 0
        ),
        st(
            "en_c1_01", CefrLevel.C1, "خطاب", "بلاغة الكلام", "The Rhetoric of a Speech",
            "The speech sounded inspiring until you noticed how often it repeated one word.|الخطاب كان ملهم لحد ما لاحظت قد إيه بيكرر كلمة واحدة.\nRepetition creates rhythm, and rhythm creates agreement before argument begins.|التكرار بيخلق إيقاع، والإيقاع بيخلق اتفاق قبل ما الجدل يبدأ.\nThe speaker offered no numbers, only stories about ordinary people.|المتحدث مقدمش أرقام، بس حكايات عن ناس عادية.\nIt worked, because stories are easier to remember than statistics.|نجح، لأن الحكايات أسهل في التذكر من الإحصاءات.\nGood rhetoric is not a lie; it is a choice about what to make visible.|البلاغة الحلوة مش كدبة؛ هي اختيار للحاجة اللي تبقى ظاهرة.",
            "inspiring=ملهم;repeated=بيكرر;rhythm=إيقاع;agreement=اتفاق;argument=جدل;ordinary=عادي;statistics=إحصاءات;visible=ظاهر",
            "إيه اللي خلى الخطاب مؤثر؟", "التكرار والحكايات|الأرقام|طول الخطاب", 0
        ),
        st(
            "en_c1_02", CefrLevel.C1, "لغة", "الترجمة والفروق الثقافية", "Translation and Culture",
            "Translation is rarely a matter of swapping words.|الترجمة نادرًا ما تكون مسألة تبديل كلمات.\nAn idiom that sounds warm in one language can sound intrusive in another.|تعبير اصطلاحي دافي في لغة ممكن يبان متطفل في لغة تانية.\nThe translator's job is to preserve the effect, not the surface.|شغل المترجم إنه يحافظ على التأثير، مش على الشكل.\nSometimes that means deleting a joke and adding a pause.|أحيانًا ده معناه تحذف نكتة وتضيف وقفة.\nReaders never notice good translation; they only notice bad faith.|القراء عمرهم ما يلاحظوا ترجمة حلوة؛ بس بيلاحظوا الخيانة.",
            "rarely=نادرًا;swapping=تبديل;idiom=تعبير اصطلاحي;intrusive=متطفل;preserve=يحافظ;surface=السطح;faith=أمانة",
            "شغل المترجم الحقيقي إيه؟", "يترجم كلمة بكلمة|يحافظ على التأثير|يشرح النص", 1
        ),
        st(
            "en_c1_03", CefrLevel.C1, "أعمال", "إدارة الأزمة", "Managing a Crisis",
            "The first hour of a crisis decides how the next month will be remembered.|أول ساعة في الأزمة بتحدد الشهر اللي بعدها هيتذكر إزاي.\nOur instinct was to protect the brand; our customers needed information.|غرزتنا كانت نحمي البراند؛ عملاؤنا كانوا محتاجين معلومات.\nWe published what we knew, what we did not know, and when we would update.|نشرنا اللي عرفناه، واللي معرفناهوش، وامتى هنحدّث.\nSilence, we learned, is read as guilt.|اتعلمنا إن السكوت بيتقرأ كذنب.\nTrust returned slowly, but it returned because we were specific.|الثقة رجعت بالراحة، بس رجعت لأننا كنا محددين.",
            "crisis=أزمة;instinct=غرزة;protect=يحمي;brand=براند;published=نشرنا;update=نحدّث;silence=سكوت;guilt=ذنب;specific=محدد",
            "إيه اللي رجّع الثقة؟", "السكوت|الشفافية والمعلومات المحددة|الإعلانات", 1
        ),
        st(
            "en_c1_04", CefrLevel.C1, "اقتصاد", "الاقتصاد السلوكي", "Behavioural Economics",
            "People do not choose the best option; they choose the easiest one to explain.|الناس مش بتختار أحسن خيار؛ بتختار أسهل خيار تشرحه.\nA subscription priced at ninety-nine feels meaningfully cheaper than one hundred.|اشتراك بـ99 بيحس إنه أرخص بكتير من 100.\nDefaults shape behaviour more than arguments do.|الافتراضات بتشكل السلوك أكتر من الجدل.\nThis is why the automatic option in a form is never neutral.|عشان كده الخيار التلقائي في أي فورم عمره ما بيكون محايد.\nUnderstanding this is a responsibility, not just a marketing trick.|فهم ده مسؤولية، مش مجرد تريكة تسويق.",
            "option=خيار;explain=يشرح;subscription=اشتراك;meaningfully=بشكل ملموس;defaults=افتراضات;behaviour=سلوك;neutral=محايد;responsibility=مسؤولية",
            "إيه اللي بيأثر على السلوك أكتر؟", "الجدل|الخيارات الافتراضية|السعر", 1
        ),
        st(
            "en_c1_05", CefrLevel.C1, "أدب", "الأدب والهوية", "Literature and Identity",
            "Every generation reads the same novel differently, and that is the point.|كل جيل بيقرا نفس الرواية بشكل مختلف، وده هو المقصود.\nA book written in exile reads as loss to one reader and as freedom to another.|كتاب اتكتب في المنفى بيتقرا كخسارة لقارئ وكحرية لآخر.\nCritics who insist on one meaning are usually defending their own.|النقاد اللي بيصروا على معنى واحد غالبًا بيدافعوا عن معناهم.\nThe text survives because it refuses to be finished.|النص بيفضل لأنه بيرفض إنه يخلص.",
            "generation=جيل;novel=رواية;exile=منفى;loss=خسارة;critics=نقاد;insist=بيصروا;defending=بيدافعوا;survives=بيفضل",
            "ليه النص بيفضل عايش؟", "لأنه بيرفض إنه يخلص|لأنه قصير|لأنه مشهور", 0
        ),
        st(
            "en_c1_06", CefrLevel.C1, "مدن", "المدينة الذكية", "The Smart City",
            "A smart city is not a city full of sensors; it is a city that answers questions quickly.|المدينة الذكية مش مدينة مليانة حساسات؛ هي مدينة بترد على الأسئلة بسرعة.\nWhen a bus is late, the useful technology tells you why and what to do.|لما أتوبيس يتأخر، التكنولوجيا المفيدة بتقولك ليه وإنت تعمل إيه.\nData without a decision is just noise with a budget.|البيانات من غير قرار مجرد دوشة بميزانية.\nThe hardest part is not installing systems but changing how departments talk to each other.|أصعب حاجة مش تركيب أنظمة، لكن تغيير طريقة كلام الإدارات مع بعض.\nTechnology amplifies governance; it does not replace it.|التكنولوجيا بتضخّم الحوكمة؛ مش بتستبدلها.",
            "sensors=حساسات;technology=تكنولوجيا;decision=قرار;budget=ميزانية;installing=تركيب;departments=إدارات;amplifies=بتضخّم;governance=حوكمة",
            "إيه أصعب جزء في المدينة الذكية؟", "تركيب الحساسات|تغيير طريقة تنسيق الإدارات|شراء أجهزة", 1
        ),
        st(
            "en_c1_07", CefrLevel.C1, "تفاوض", "التفاوض عبر الثقافات", "Negotiating Across Cultures",
            "In some markets, silence after an offer means reflection; in others, it means rejection.|في بعض الأسواق، السكوت بعد العرض معناه تفكير؛ وفي غيرها معناه رفض.\nReading that silence wrongly can cost a deal that was almost closed.|قراءة السكوت غلط ممكن تكلفك صفقة كانت خلصت خلاص.\nThe experienced negotiator asks a clarifying question instead of guessing.|المفاوض الخبير بيسأل سؤال توضيحي بدل ما يخمّن.\nThey also learn which decisions need a group and which need one signature.|وكمان بيتعلموا أي قرار محتاج جروب وأي قرار محتاج توقيع واحد.\nPatience is a strategy, not a personality trait.|الصبر استراتيجية، مش طبع شخصي.",
            "markets=أسواق;reflection=تفكير;rejection=رفض;deal=صفقة;clarifying=توضيحي;signature=توقيع;patience=صبر;strategy=استراتيجية",
            "المفاوض الخبير بيعمل إيه بدل التخمين؟", "بيسأل سؤال توضيحي|بيمشي|بيوافق فورًا", 0
        ),
        st(
            "en_c1_08", CefrLevel.C1, "صحة", "الصحة النفسية في العمل", "Mental Health at Work",
            "Companies measure productivity in hours and ignore the cost of anxiety.|الشركات بتقيس الإنتاجية بالساعات وتتجاهل تكلفة القلق.\nAn employee who cannot say I am not okay will eventually say I am leaving.|الموظف اللي مش قادر يقول أنا مش كويس هيقول في الآخر أنا ماشي.\nThe most effective intervention is rarely a wellness poster.|أنفع تدخل نادرًا ما بيكون بوستر رفاهية.\nIt is a manager who adjusts a deadline without being asked twice.|هو مدير بيعدّل ميعاد نهائي من غير ما يتطلب مرتين.\nCulture is what people expect to happen when they admit weakness.|الثقافة هي اللي الناس بتتوقع يحصل لما يعترفوا بضعفهم.",
            "measure=بتقيس;productivity=إنتاجية;anxiety=قلق;employee=موظف;eventually=في الآخر;intervention=تدخل;adjusts=بيعدّل;weakness=ضعف",
            "إيه أنفع تدخل في رأي الكاتب؟", "بوستر رفاهية|مدير بيعدّل المواعيد|دورة تدريبية", 1
        ),
        st(
            "en_c1_09", CefrLevel.C1, "مجتمع", "حرية التعبير والمسؤولية", "Free Speech and Responsibility",
            "Freedom of expression protects the right to be wrong, not the right to be cruel.|حرية التعبير بتحمي حقك تكون غلط، مش حقك تكون قاسي.\nThe distinction is difficult to legislate and easy to feel.|الفرق صعب يتسنّن وسهل تحسّه.\nInstitutions defend the principle until the criticism touches them personally.|المؤسسات بتدافع عن المبدأ لحد ما النقد يلمسها شخصيًا.\nA healthy public argument attacks claims and explains why, rather than attacking motives.|الجدل العام الصحي بيهاجم الادعاءات ويشرح ليه، بدل ما يهاجم النوايا.\nThat habit is learned, not inherited.|العادة دي بتتعلم، مش بتتورث.",
            "expression=تعبير;cruel=قاسي;distinction=فرق;legislate=يتسنّن;institutions=مؤسسات;criticism=نقد;motives=نوايا;inherited=بتتورث",
            "الجدل الصحي بيهاجم إيه؟", "النوايا|الادعاءات مع الشرح|الأشخاص", 1
        ),
        st(
            "en_c1_10", CefrLevel.C1, "تعليم", "التعليم عن بعد", "Remote Education",
            "Remote education did not fail; it exposed what schools were already doing badly.|التعليم عن بعد مش فشل؛ كشف اللي المدارس كانت بتعمله وحش أصلاً.\nStudents who needed a quiet room at home discovered that learning depends on conditions.|الطلبة اللي كانوا محتاجين أوضة هادية في البيت اكتشفوا إن التعلم بيعتمد على الظروف.\nThe best teachers used the change to make thinking visible.|أحسن المدرسين استغلوا التغيير إنهم يخلّوا التفكير ظاهر.\nThe worst copied the classroom onto a screen and called it innovation.|الأسوأ نقلوا الفصل على شاشة وسموه ابتكار.\nTechnology rarely fixes a design problem it did not create.|التكنولوجيا نادرًا ما بتحل مشكلة تصميم هي اللي عملتها.",
            "exposed=كشف;conditions=ظروف;visible=ظاهر;copied=نقلوا;innovation=ابتكار;design=تصميم;rarely=نادرًا",
            "المدرسين الأحسن عملوا إيه؟", "نقلوا الفصل للشاشة|خلّوا التفكير ظاهر|قللوا الحصص", 1
        ),
        st(
            "en_c1_11", CefrLevel.C1, "تكنولوجيا", "أخلاقيات الذكاء الاصطناعي", "The Ethics of AI",
            "An AI system that predicts hiring success is really predicting what its training data valued.|نظام ذكاء اصطناعي بيتوقع نجاح التوظيف هو فعليًا بيتوقع اللي بياناته اتعلمت إنه مهم.\nIf the past was biased, the forecast will be precise and unfair at the same time.|لو الماضي كان متحيز، التوقع هيبقى دقيق وغير عادل في نفس الوقت.\nAuditing such systems requires asking who benefits from each error.|مراجعة الأنظمة دي بتتطلب سؤال: مين المستفيد من كل غلطة.\nTransparency is not publishing code; it is explaining decisions to the people affected.|الشفافية مش نشر الكود؛ هي شرح القرارات للناس المتأثرة.\nAccountability means a human can be asked why.|المسؤولية معناها إن في إنسان ممكن يُسأل ليه.",
            "predicts=بيتوقع;training data=بيانات التدريب;biased=متحيز;precise=دقيق;unfair=غير عادل;auditing=مراجعة;transparency=شفافية;accountability=مسؤولية",
            "إيه معنى المسؤولية هنا؟", "إن في إنسان ممكن يتسأل ليه|إن الكود مفتوح|إن النظام سريع", 0
        ),
        st(
            "en_c1_12", CefrLevel.C1, "فن", "الفن والاحتجاج", "Art and Protest",
            "Protest art is judged twice: once as art and once as politics.|فن الاحتجاج بيتحاكم مرتين: مرة كفن ومرة كسياسة.\nA mural that moves a neighbourhood can still be weak painting.|جدارية بتحرك منطقة ممكن تبقى لوحة ضعيفة.\nThat tension is not a flaw; it is where the work gets its energy.|التوتر ده مش عيب؛ هو مكان طاقة العمل.\nMuseums that separate the two usually remove the risk and keep the frame.|المتاحف اللي بتفصل الاتنين غالبًا بتشيل المخاطرة وتسيب البرواز.\nThe strongest works make you ask a question you were avoiding.|أقوى الأعمال بتخليك تسأل سؤال كنت بتهرب منه.",
            "judged=بيتحاكم;politics=سياسة;mural=جدارية;weak=ضعيف;tension=توتر;flaw=عيب;remove=يشيل;avoiding=بتهرب منه",
            "إيه اللي قوي في فن الاحتجاج؟", "إنه يخليك تسأل سؤال كنت بتهرب منه|إنه جميل بس|إنه في متحف", 0
        ),
        st(
            "en_c1_13", CefrLevel.C1, "مجتمع", "الهجرة والانتماء", "Migration and Belonging",
            "Migrants are often asked to be grateful and invisible at the same time.|المهاجرين غالبًا بيتطلب منهم يكونوا شاكرين ومش ظاهرين في نفس الوقت.\nGratitude is expected for the opportunity, silence for the difficulty.|الشكر متوقع على الفرصة، والسكوت على الصعوبة.\nThe second generation answers in two languages and belongs to neither completely.|الجيل التاني بيرد بلغتين ومش بينتمي لأي واحدة بالكامل.\nThat discomfort produces culture, not just confusion.|عدم الراحة ده بينتج ثقافة، مش مجرد لخبطة.\nCities that admit this become richer than cities that deny it.|المدن اللي بتعترف بكده بتغنى أكتر من المدن اللي بتنكره.",
            "migrants=مهاجرين;grateful=شاكر;invisible=مش ظاهر;gratitude=شكر;generation=جيل;discomfort=عدم راحة;confusion=لخبطة;admit=يعترف",
            "إيه اللي بينتج عن عدم الانتماء الكامل؟", "ثقافة جديدة|لخبطة بس|هجرة تانية", 0
        ),
        st(
            "en_c1_14", CefrLevel.C1, "بيئة", "سياسات المناخ", "Climate Policy",
            "Climate policy fails when it asks people to sacrifice without showing what they gain.|سياسات المناخ بتفشل لما تطلب من الناس تضحيات من غير ما توضح هما بيكسبوا إيه.\nA congestion charge works when the buses improve in the same month.|رسم الزحمة بينجح لما الأتوبيسات تتحسن في نفس الشهر.\nFairness is not a moral extra; it is the mechanism that keeps policy alive.|العدالة مش إضافة أخلاقية؛ هي الميكانيزم اللي بيخلي السياسة عايشة.\nThe most ambitious plans are the most local.|أكثر الخطط طموحًا هي أكثرها محلية.\nPeople believe in what they can see from their window.|الناس بتصدق اللي بيشوفوه من شباكهم.",
            "sacrifice=تضحية;gain=يكسبوا;congestion=زحمة;fairness=عدالة;mechanism=ميكانيزم;ambitious=طموح;local=محلي",
            "إيه اللي بيخلي سياسة المناخ تنجح؟", "إن الناس تشوف المكسب|إنها تبقى صعبة|إنها تبقى عالمية", 0
        ),
        st(
            "en_c1_15", CefrLevel.C1, "إعلام", "الإعلام والانحياز", "Media Bias",
            "Bias in the media is rarely a lie; it is a pattern of emphasis.|الانحياز في الإعلام نادرًا ما بيكون كدبة؛ هو نمط في التركيز.\nTwo outlets can report the same facts and leave you with opposite feelings.|اتنين قنوات ممكن ينشروا نفس الحقائق ويسيبوك بإحساس معاكس.\nThe choice of which detail goes first does most of the work.|اختيار التفصيلة اللي تيجي الأول بيعمل معظم الشغل.\nReaders who check the source of a number are already ahead.|القراء اللي بيتأكدوا من مصدر الرقم سبقوا بخطوة.\nMedia literacy is less about detecting lies and more about noticing frames.|الوعي الإعلامي أقل عن كشف الكدب وأكتر عن ملاحظة البراويز.",
            "bias=انحياز;emphasis=تركيز;outlets=قنوات إعلامية;opposite=معاكس;detail=تفصيلة;source=مصدر;literacy=وعي;frames=براويز",
            "الانحياز غالبًا إيه؟", "كدبة صريحة|نمط في التركيز|غياب الأخبار", 1
        ),
        st(
            "en_c1_16", CefrLevel.C1, "حكومة", "الابتكار في القطاع العام", "Public Sector Innovation",
            "Governments are good at launching pilots and bad at ending them.|الحكومات شاطرة في إطلاق التجارب وضعيفة في إنهاءها.\nA pilot that no longer works survives because cancelling it looks like failure.|تجربة بقت مش شغالة بتفضل عايشة لأن إلغاءها بيبان فشل.\nThe fix is boring: publish what each pilot achieved against what it promised.|الحل ممل: انشر كل تجربة حققت إيه مقابل اللي وعدت بيه.\nSunset clauses turn honesty into routine.|بنود الانتهاء بتحوّل الصدق لروتين.\nInnovation without evaluation is just spending with better language.|الابتكار من غير تقييم مجرد صرف بلغة أحسن.",
            "governments=حكومات;pilots=تجارب;survives=بتفضل عايشة;cancelling=إلغاء;achieved=حققت;promised=وعدت;evaluation=تقييم;routine=روتين",
            "ليه التجارب الفاشلة بتكمل؟", "لأن إلغاءها بيبان فشل|لأنها رخيصة|لأن الناس بتحبها", 0
        ),
        st(
            "en_c1_17", CefrLevel.C1, "تسويق", "سيكولوجية الشراء", "Consumer Psychology",
            "Stores are designed to make the decision feel like yours.|المحلات مصممة تخلي القرار يبان قرارك.\nLighting, music, and the position of a shelf all shape what you reach for.|الإضاءة والموسيقى ومكان الرف كلهم بيشكلوا إيدك بتمد على إيه.\nScarcity works because loss feels stronger than gain.|الندرة بتنجح لأن الخسارة بتحس أقوى من المكسب.\nThe counter-move is not willpower; it is a list written before you enter.|الحركة المضادة مش قوة إرادة؛ هي لستة مكتوبة قبل ما تدخل.\nA prepared buyer is a boring customer.|المشتري الجاهز زبون ممل.",
            "designed=مصممة;lighting=إضاءة;shelf=رف;scarcity=ندرة;loss=خسارة;gain=مكسب;willpower=قوة إرادة;prepared=جاهز",
            "إيه الحركة المضادة للندرة؟", "قوة إرادة أكتر|لستة قبل الدخول|الشراء السريع", 1
        ),
        st(
            "en_c1_18", CefrLevel.C1, "مجتمع", "التطوع والسياسة", "Volunteering and Policy",
            "Volunteers fill gaps that policy created and then get blamed for the gaps.|المتطوعين بيسدوا فراغات السياسة عملتها وبعدها بيتلاموا على الفراغات.\nA food bank is generous and also a signal that something is wrong.|بنك الطعام كريم وكمان إشارة إن في حاجة غلط.\nGood volunteering asks why the need exists, not only how to meet it.|التطوع الحلو بيسأل ليه الحاجة موجودة، مش بس إزاي نلبيها.\nCharity without advocacy can become a permanent arrangement.|الإحسان من غير مناصرة ممكن يبقى ترتيب دائم.\nThe most useful volunteer is sometimes the one who writes to the council.|أنفع متطوع أحيانًا هو اللي بيكتب للمجلس.",
            "volunteers=متطوعين;blamed=بيتلاموا;generous=كريم;signal=إشارة;advocacy=مناصرة;permanent=دائم;council=المجلس المحلي",
            "إيه اللي بيميز التطوع المفيد؟", "إنه يسأل ليه الحاجة موجودة|إنه يوزع أكتر|إنه يبقى مشهور", 0
        ),
        st(
            "en_c1_19", CefrLevel.C1, "لغة", "اللغة والسلطة", "Language and Power",
            "Whoever defines the words controls the argument.|اللي بيحدد معاني الكلمات هو اللي بيتحكم في الجدل.\nCalling a policy reform instead of a cut changes what feels reasonable to discuss.|تسمية السياسة إصلاح بدل تقليص بتغير اللي بيبان معقول نناقشه.\nBureaucratic language hides responsibility in the passive voice.|اللغة البيروقراطية بتخبي المسؤولية في المبني للمجهول.\nWriting clearly is therefore a political act, not a stylistic preference.|الكتابة الواضحة بالتالي فعل سياسي، مش تفضيل أسلوبي.\nThe plain sentence is often the bravest one in the document.|الجملة البسيطة غالبًا أشجع جملة في المستند.",
            "defines=بيحدد;policy=سياسة;reform=إصلاح;cut=تقليص;bureaucratic=بيروقراطي;responsibility=مسؤولية;stylistic=أسلوبي;bravest=أشجع",
            "ليه الكتابة الواضحة فعل سياسي؟", "لأنها بتوضح المسؤولية|لأنها أسرع|لأنها أجمل", 0
        ),
        st(
            "en_c1_20", CefrLevel.C1, "مستقبل", "مستقبل الوظائف", "The Future of Work",
            "The question is not whether machines will take jobs but which tasks they will take first.|السؤال مش إذا كانت الآلات هتاخد الوظايف، لكن أي مهام هتاخدها الأول.\nTasks that are repetitive and measurable disappear before tasks that require judgement.|المهام المتكررة والقابلة للقياس بتختفي قبل المهام اللي محتاجة حكم.\nThe people who thrive are not the fastest typists but the ones who can define a problem.|الناس اللي بتنجح مش أسرع كاتبين، لكن اللي بيقدروا يعرّفوا المشكلة.\nEducation that trains memory competes with a machine; education that trains judgement does not.|تعليم بيدرب الذاكرة بيتنافس مع ماكينة؛ تعليم بيدرب الحكم لأ.\nThe future belongs to those who can ask a better question.|المستقبل للي بيعرفوا يسألوا سؤال أحسن.",
            "machines=آلات;repetitive=متكررة;measurable=قابل للقياس;judgement=حكم;thrive=بينجحوا;define=يعرّفوا;competes=بيتنافس;belongs=بيخص",
            "مين اللي هينجح في المستقبل؟", "أسرع كاتبين|اللي بيعرفوا يعرّفوا المشكلة|اللي بيحفظوا أكتر", 1
        ),
    )

    /** One shared dictionary for every story, so a word learned once is known everywhere. */
    val dictionary: Map<String, String> = buildMap {
        stories.forEach { story -> story.glossary.forEach { (word, meaning) -> putIfAbsent(word, meaning) } }
    }

    fun forLevel(level: CefrLevel, language: TargetLanguage = TargetLanguage.EN): List<ReadingStory> =
        stories.filter { it.cefrLevel == level && it.language == language }

    fun byId(id: String): ReadingStory? = stories.firstOrNull { it.id == id }

    fun countFor(level: CefrLevel, language: TargetLanguage = TargetLanguage.EN): Int =
        stories.count { it.cefrLevel == level && it.language == language }

    fun meaningOf(word: String): String? = dictionary[normalize(word)]
}
