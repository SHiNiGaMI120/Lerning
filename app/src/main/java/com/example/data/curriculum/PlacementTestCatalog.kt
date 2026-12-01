package com.example.data.curriculum

import com.example.data.model.CefrLevel
import com.example.data.model.PlacementQuestion

/** 25 questions, five per level, used by the placement test to pick a starting level. */
object PlacementTestCatalog {

    val questions: List<PlacementQuestion> = listOf(
        PlacementQuestion(CefrLevel.A1, "اختار المعنى الصح", "She is my sister.", listOf("هي أختي", "هي مديرتي", "هي جارتي"), 0, "sister = أخت"),
        PlacementQuestion(CefrLevel.A1, "كمّل الجملة", "I ___ a teacher.", listOf("am", "is", "are"), 0, "مع I بنستخدم am"),
        PlacementQuestion(CefrLevel.A1, "كمّل الجملة", "Where ___ you from?", listOf("are", "is", "do"), 0, "مع you بنستخدم are"),
        PlacementQuestion(CefrLevel.A1, "كمّل الجملة", "He ___ coffee every morning.", listOf("drink", "drinks", "drinking"), 1, "مع he الفعل بياخد s"),
        PlacementQuestion(CefrLevel.A1, "كمّل الجملة", "___ you like tea?", listOf("Do", "Are", "Is"), 0, "السؤال في المضارع البسيط بيبدأ بـ Do"),

        PlacementQuestion(CefrLevel.A2, "كمّل الجملة", "I have lived here ___ 2019.", listOf("since", "for", "from"), 0, "since مع نقطة زمن محددة زي 2019"),
        PlacementQuestion(CefrLevel.A2, "كمّل الجملة", "She has been working here ___ three years.", listOf("since", "for", "during"), 1, "for مع مدة زمنية زي three years"),
        PlacementQuestion(CefrLevel.A2, "كمّل الجملة", "If it rains, we ___ at home.", listOf("stay", "will stay", "stayed"), 1, "الشرط الأول: if + present, will + verb"),
        PlacementQuestion(CefrLevel.A2, "كمّل الجملة", "This book is ___ than that one.", listOf("interesting", "more interesting", "most interesting"), 1, "المقارنة بين حاجتين: more + adjective + than"),
        PlacementQuestion(CefrLevel.A2, "كمّل الجملة", "I ___ to Alexandria last summer.", listOf("go", "went", "gone"), 1, "last summer = ماضي، فبنستخدم went"),

        PlacementQuestion(CefrLevel.B1, "كمّل الجملة", "I am looking forward to ___ you.", listOf("see", "seeing", "saw"), 1, "بعد to هنا (حرف جر) بنستخدم verb + ing"),
        PlacementQuestion(CefrLevel.B1, "كمّل الجملة", "By the time we arrived, the film ___.", listOf("started", "had started", "has started"), 1, "حدث قبل حدث ماضي تاني: had + p.p"),
        PlacementQuestion(CefrLevel.B1, "اختار المعنى الصح", "She said she was busy.", listOf("قالت إنها مشغولة", "بتقول إنها مشغولة", "هتقول إنها مشغولة"), 0, "said + was = كلام منقول عن الماضي"),
        PlacementQuestion(CefrLevel.B1, "كمّل الجملة", "You ___ smoke here, it is forbidden.", listOf("must not", "do not have to", "need not"), 0, "must not = ممنوع، مش بس مش لازم"),
        PlacementQuestion(CefrLevel.B1, "كمّل الجملة", "The report ___ by the manager yesterday.", listOf("wrote", "was written", "has written"), 1, "المبني للمجهول في الماضي: was + p.p"),

        PlacementQuestion(CefrLevel.B2, "كمّل الجملة", "Had I known, I ___ differently.", listOf("would act", "would have acted", "had acted"), 1, "الشرط الثالث: had + p.p ... would have + p.p"),
        PlacementQuestion(CefrLevel.B2, "كمّل الجملة", "The proposal, ___ was submitted late, was rejected.", listOf("that", "which", "what"), 1, "بعد الفاصلة بنستخدم which مش that"),
        PlacementQuestion(CefrLevel.B2, "كمّل الجملة", "He is used to ___ under pressure.", listOf("work", "working", "worked"), 1, "be used to + verb + ing = متعود على"),
        PlacementQuestion(CefrLevel.B2, "كمّل الجملة", "Not only ___ late, but he also forgot the file.", listOf("he was", "was he", "did he"), 1, "بعد Not only في البداية بنقلب ترتيب الفعل والفاعل"),
        PlacementQuestion(CefrLevel.B2, "كمّل الجملة", "She denied ___ the email.", listOf("to send", "sending", "send"), 1, "deny + verb + ing"),

        PlacementQuestion(CefrLevel.C1, "كمّل الجملة", "The findings ___ doubt on the earlier theory.", listOf("cast", "placed", "set"), 0, "التعبير الثابت: cast doubt on"),
        PlacementQuestion(CefrLevel.C1, "كمّل الجملة", "___ the criticism, the policy remained unchanged.", listOf("Despite", "Although", "However"), 0, "Despite + اسم، لكن Although + جملة كاملة"),
        PlacementQuestion(CefrLevel.C1, "كمّل الجملة", "It is high time we ___ this issue.", listOf("address", "addressed", "will address"), 1, "بعد It is high time بنستخدم الماضي"),
        PlacementQuestion(CefrLevel.C1, "كمّل الجملة", "He spoke ___ he knew the subject intimately.", listOf("as if", "like as", "even if"), 0, "as if = كأنه"),
        PlacementQuestion(CefrLevel.C1, "كمّل الجملة", "Rarely ___ such a convincing argument.", listOf("I have heard", "have I heard", "did I heard"), 1, "بعد Rarely بنقلب ترتيب الفعل والفاعل")
    )

    fun questionsFor(level: CefrLevel): List<PlacementQuestion> = questions.filter { it.level == level }

    /**
     * Highest level the learner can start at: every level up to it needs at least 3 of 5 correct.
     * Anything below A1 stays at A1, because A1 is where everyone starts.
     */
    fun levelForAnswers(correctByLevel: Map<CefrLevel, Int>): CefrLevel {
        var result = CefrLevel.A1
        for (level in listOf(CefrLevel.A1, CefrLevel.A2, CefrLevel.B1, CefrLevel.B2, CefrLevel.C1)) {
            if ((correctByLevel[level] ?: 0) >= 3) result = level else break
        }
        return result
    }
}
