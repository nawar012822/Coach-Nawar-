package com.example.ui.components

import com.example.R

data class ExerciseHotspotPin(
    val number: Int,
    val titleAr: String,
    val detailAr: String,
    val xFraction: Float,
    val yFraction: Float,
    val colorHex: Long
)

data class ExercisePathGuide(
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float
)

data class ExerciseSetupGuide(
    val gripAr: String,
    val seatSetupAr: String,
    val stopTargetAr: String,
    val tempoAr: String,
    val voiceScriptAr: String,
    val actionAr: String,
    val pathGuide: ExercisePathGuide,
    val pins: List<ExerciseHotspotPin>
)

/** Returns the real START-position studio illustration matching the exact machine when available. */
fun startStudioPhotoForExercise(exerciseId: String): Int? = when (exerciseId) {
    "seated_cable_row" -> R.drawable.img_start_seated_cable_row_1797771191749
    "lat_pulldown" -> R.drawable.img_start_lat_pulldown_1797771192007
    "chest_press_machine" -> R.drawable.img_start_chest_press_v2_1797771212848
    "incline_chest_press" -> R.drawable.img_start_incline_press_1797771193240
    "leg_press" -> R.drawable.img_start_leg_press_v2_1797771212738
    "tricep_pushdown" -> R.drawable.img_start_tricep_pushdown_1797771213794
    "shoulder_press_machine" -> R.drawable.img_start_shoulder_press_1797771211660
    "leg_extension" -> R.drawable.img_start_leg_extension_1797771214460
    "seated_leg_curl" -> R.drawable.img_start_seated_leg_curl_1797771214444
    "dumbbell_bicep_curl" -> R.drawable.img_start_dumbbell_curl_1797771236716
    "face_pull" -> R.drawable.img_start_face_pull_1797771237046
    "pec_deck_fly" -> R.drawable.img_start_pec_deck_1797771236042
    "lateral_raise_dumbbell" -> R.drawable.img_start_lateral_raise_1797771235663
    else -> null
}

/**
 * Rich visual coaching specs explaining EXACTLY how to grip, set up the machine,
 * which direction to move, and precisely WHERE the bar/handle reaches on the chest or body.
 */
fun setupGuideForExercise(exerciseId: String, muscleGroupAr: String): ExerciseSetupGuide = when (exerciseId) {
    "seated_cable_row" -> ExerciseSetupGuide(
        gripAr = "مقبض ضيق V مع قبضة متوازنة والرسغ مستقيم",
        seatSetupAr = "ثبّت رجليك على المسند مع ثني بسيط للركبة، وظهرك مفرود",
        stopTargetAr = "اسحب المقبض لأسفل الصدر / أعلى البطن — مش للرقبة",
        tempoAr = "2ث سحب • 1ث عصر • 2ث فرد ببطء",
        voiceScriptAr = "في جهاز السحب الأرضي، اقعد وضهرك مفرود مع ثني خفيف في الركبة. ابدأ ودراعك مفرود قدامك، وبعدين اسحب المقبض لأسفل صدرك وأعلى بطنك واضغط لوحي الكتف على بعض. اثبت ثانية وارجع ببطء.",
        actionAr = "اسحب للبطن",
        pathGuide = ExercisePathGuide(startX = 0.44f, startY = 0.49f, endX = 0.65f, endY = 0.50f),
        pins = listOf(
            ExerciseHotspotPin(1, "مسكة المقبض", "امسك مقبض V بثبات وايدك قدامك مع استقامة الرسغ", 0.47f, 0.49f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "نقطة الوصول", "اسحب لحد أسفل الصدر / أعلى البطن واضم لوحي الكتف للخلف", 0.64f, 0.48f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "ثبات الظهر", "خلي ضهرك مفرود وصدك مفتوح، متتأرجحش لورا بالوزن", 0.72f, 0.34f, 0xFF34D399)
        )
    )

    "lat_pulldown" -> ExerciseSetupGuide(
        gripAr = "أوسع من عرض الكتف بشوية — الإبهام حول البار",
        seatSetupAr = "ظبّت مسند الفخذ يثبّت رجلك كويس عشان جسمك ميترفعش",
        stopTargetAr = "نزّل البار لحد أعلى الصدر وتحت الدقن — مش ورا الرقبة",
        tempoAr = "2ث سحب • 1ث ثبات • 3ث طلوع ببطء",
        voiceScriptAr = "في جهاز السحب العالي، ثبّت رجلك تحت المسند وامسك البار أوسع من كتفك بشوية. ابدأ ودراعك مفرود لفوق، اسحب بكوعك لتحت لحد ما البار يوصل لأعلى صدرك، إوعى تنزله ورا رقبتك. اثبت ثانية واطلع ببطء.",
        actionAr = "اسحب للصدر",
        pathGuide = ExercisePathGuide(startX = 0.52f, startY = 0.22f, endX = 0.52f, endY = 0.39f),
        pins = listOf(
            ExerciseHotspotPin(1, "عرض المسكة", "أوسع من الكتف بشوية وبكوعك متجه للأسفل والأمام خفيف", 0.36f, 0.26f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "مكان وصول البار", "البار يوصل لأعلى الصدر عند الترقوة — إياك تسحبه ورا الرقبة", 0.52f, 0.34f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "شد عضلات الضهر", "اسحب بكوعك لتحت كإنك بتحطه في جيبك عشان الضهر يشتغل مش الدراع", 0.54f, 0.48f, 0xFF34D399)
        )
    )

    "chest_press_machine" -> ExerciseSetupGuide(
        gripAr = "قبضة كاملة في مستوى منتصف الصدر — الرسغ مستقيم",
        seatSetupAr = "ارفع أو نزّل الكرسي بحيث المقابض تكون في خط منتصف الصدر",
        stopTargetAr = "ادفع لقدام من غير ما تقفل الكوع 100% — وارجع لحد تمدد الصدر",
        tempoAr = "2ث دفع • 1ث عصر • 2ث رجوع ببطء",
        voiceScriptAr = "في جهاز دفع الصدر، ظبّت الكرسي بحيث المقابض تبقى قصاد نص صدرك بالظبط. لزّق ضهرك وكتفك لورا في المسند، ادفع لقدام من غير ما تقفل كوعك للآخر، وارجع ببطء لحد ما تحس بتمدد الصدر.",
        actionAr = "ادفع لقدام",
        pathGuide = ExercisePathGuide(startX = 0.41f, startY = 0.44f, endX = 0.67f, endY = 0.44f),
        pins = listOf(
            ExerciseHotspotPin(1, "ارتفاع المقابض", "المقبض لازم يبقى في مستوى نص الصدر (مش عند الكتف أو الرقبة)", 0.40f, 0.44f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "نهاية الدفع", "ادفع لحد شبه استقامة الدراع واعصر الصدر من غير قفل الكوع", 0.64f, 0.43f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "ثبات الكتف", "لزّق لوحي الكتف في الكرسي ومترفعش كتفك لفوق أثناء الدفع", 0.49f, 0.36f, 0xFF34D399)
        )
    )

    "incline_chest_press" -> ExerciseSetupGuide(
        gripAr = "قبضة أوسع من الكتف قليلاً بزاوية كوع 45 درجة للخارج",
        seatSetupAr = "البنش مائل بزاوية 30 إلى 45 درجة للصدر العلوي",
        stopTargetAr = "انزل بالوزن لأعلى الصدر تحت الترقوة بـ 2 سم وادفع لفوق",
        tempoAr = "2ث دفع • 1ث ثبات • 3ث نزول متحكم",
        voiceScriptAr = "في الصدر العلوي، خلي ضهرك ثابت على البنش المائل. نزّل الوزن بالراحة لحد أعلى صدرك تحت الترقوة بشوية وكوعك بزاوية خمسة وأربعين درجة، وبعدين ادفع لفوق بقوة واعصر الصدر العلوي.",
        actionAr = "ادفع لأعلى",
        pathGuide = ExercisePathGuide(startX = 0.49f, startY = 0.41f, endX = 0.49f, endY = 0.21f),
        pins = listOf(
            ExerciseHotspotPin(1, "نقطة النزول", "ينزل الوزن قصاد أعلى الصدر تحت الترقوة مباشرة", 0.50f, 0.40f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "أعلى الحركة", "ادفع لفوق واعصر عضلة الصدر العلوي بدون تخبيط الأوزان", 0.50f, 0.22f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "زاوية الكوع", "خلّي الكوع داخل لجوه شوية (45°) عشان تحمي مفصل الكتف", 0.41f, 0.36f, 0xFF34D399)
        )
    )

    "pec_deck_fly" -> ExerciseSetupGuide(
        gripAr = "قبضة خفيفة مع ثني بسيط وثابت في الكوع طول الحركة",
        seatSetupAr = "اضبط ارتفاع الكرسي بحيث الذراعين يكونا بمستوى منتصف الصدر",
        stopTargetAr = "ضم إيديك قدام نص صدرك كإنك بتحضن شجرة كبيرة",
        tempoAr = "2ث ضم • 1ث عصر • 3ث فتح ببطء",
        voiceScriptAr = "في جهاز التجميع، اقعد وخلي المقابض في مستوى نص صدرك. كوعك متني ثني خفيف وثابت طول الحركة. ضم إيديك قدام صدرك واعصر ثانية كاملة، وافتح ببطء من غير ما تخلي الوزن يشد كتفك لورا أوي.",
        actionAr = "ضم قدام الصدر",
        pathGuide = ExercisePathGuide(startX = 0.28f, startY = 0.42f, endX = 0.50f, endY = 0.42f),
        pins = listOf(
            ExerciseHotspotPin(1, "نقطة الفتح", "افتح لحد ما تحس بتمدد مريح في الصدر من غير إجهاد الكتف", 0.27f, 0.41f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "نقطة التلاقي", "ضم المقبضين قدام منتصف الصدر واعصر العضلة ثانية كاملة", 0.50f, 0.41f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "ثني الكوع", "ثبّت كوعك متني شوية — مش مفرود 100% ومش يتني زيادة", 0.37f, 0.44f, 0xFF34D399)
        )
    )

    "shoulder_press_machine" -> ExerciseSetupGuide(
        gripAr = "قبضة محايدة أو أمامية في مستوى الأذن والذقن بالبداية",
        seatSetupAr = "اضبط الكرسي بحيث المقبض يبدأ عند ارتفاع ودنك/كتفك",
        stopTargetAr = "ادفع لفوق راسك باستقامة من غير تقويس أسفل الضهر",
        tempoAr = "2ث دفع • 1ث ثبات • 2ث نزول ببطء",
        voiceScriptAr = "في جهاز الكتف، ابدأ والمقابض عند مستوى ودنك. لزّق ضهرك كويس في المسند وشد بطنك. ادفع لفوق باستقامة من غير ما تقفل كوعك للآخر، وانزل بالراحة لمستوى دقنك.",
        actionAr = "ادفع لأعلى",
        pathGuide = ExercisePathGuide(startX = 0.35f, startY = 0.36f, endX = 0.35f, endY = 0.16f),
        pins = listOf(
            ExerciseHotspotPin(1, "نقطة البداية", "انزل بالوزن لحد مستوى الأذن / أعلى الكتف بس", 0.36f, 0.34f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "أعلى الدفع", "ادفع لفوق لحد شبه استقامة الدراع فوق الكتفين", 0.36f, 0.17f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "ثبات أسفل الضهر", "ضهرك لازم يفضل ملزوق في المسند من غير تقويس", 0.50f, 0.44f, 0xFF34D399)
        )
    )

    "lateral_raise_dumbbell" -> ExerciseSetupGuide(
        gripAr = "قبضة محايدة والدمبلز بجانب الفخذ مع ثني خفيف في الكوع",
        seatSetupAr = "اقف بثبات مع انحناء بسيط جدًا للأمام بـ 10 درجات",
        stopTargetAr = "ارفع لحد مستوى كتفك فقط (حرف T) — متطلعش فوق الكتف",
        tempoAr = "2ث رفع • 1ث ثبات • 3ث نزول ببطء",
        voiceScriptAr = "في الرفرفة الجانبي، اقف بثبات وامسك الدمبلز جنبك. ارفع دراعك للجنب بسلاسة لحد ما يوصل لمستوى كتفك بس، كإنك بتصب ماية خفيفة، وبعدين نزّله ببطء من غير ما تمرجح جسمك.",
        actionAr = "ارفع للجنب",
        pathGuide = ExercisePathGuide(startX = 0.36f, startY = 0.56f, endX = 0.25f, endY = 0.32f),
        pins = listOf(
            ExerciseHotspotPin(1, "البداية جنبك", "ابدأ من جنب الفخذ من غير تمرجح أو دَفْع بالوسط", 0.39f, 0.57f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "الارتفاع المطلوب", "قف عند مستوى الكتف بالضبط — الزيادة تشغل الترابيس", 0.27f, 0.32f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "الكتف الجانبي", "حسّ بالحرقان في جنب الكتف ونزّل في 3 ثواني ببطء", 0.42f, 0.31f, 0xFF34D399)
        )
    )

    "tricep_pushdown" -> ExerciseSetupGuide(
        gripAr = "امسك الحبل من عند الكُرتين بالأسفل مع رسغ ثابت",
        seatSetupAr = "اقف قريب من الكابل وميل بجذعك شوية للأمام",
        stopTargetAr = "افرد دراعك لتحت وافتح طرفي الحبل برة الفخذ بالآخر",
        tempoAr = "1ث فرد • 1ث عصر • 2ث طلوع متحكم",
        voiceScriptAr = "في جهاز الترايسبس بالحبل، ثبّت كوعك ملزوق في جنبك ومتحركوش خالص. ابدأ وساعدك طالع لفوق، وادفع لتحت لحد ما تفرد دراعك وتفتح الحبل على جانبي فخذك. اعصر ثانية واطلع ببطء.",
        actionAr = "افرد للأسفل",
        pathGuide = ExercisePathGuide(startX = 0.49f, startY = 0.39f, endX = 0.49f, endY = 0.62f),
        pins = listOf(
            ExerciseHotspotPin(1, "مكان البداية", "ارفع الساعد لحد فوق الصدر شوية بس من غير ما كوعك يتحرك", 0.51f, 0.37f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "نهاية الفرد", "افرد الذراع لتحت بالكامل وافتح طرفي الحبل بره جسمك", 0.50f, 0.60f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "تثبيت الكوع", "أهم سر: كوعك مسمار ثابت جنب ضلوعك طول التمرين", 0.42f, 0.45f, 0xFF34D399)
        )
    )

    "face_pull" -> ExerciseSetupGuide(
        gripAr = "امسك الحبل بقبضة مقلوبة والإبهام متجه للخلف ناحية وشك",
        seatSetupAr = "ارفع البكرة لمستوى أعلى صدرك أو وجهك وارجع خطوة لورا",
        stopTargetAr = "اسحب الحبل ناحية جبهتك/ودنك وافتح كوعك للخلف",
        tempoAr = "2ث سحب • 1ث ثبات • 2ث فرد ببطء",
        voiceScriptAr = "في الفيس بول، خلي البكرة عند مستوى وشك. اسحب الحبل ناحية جبهتك وافتح إيديك وكوعك لبرا بحيث الكتف الخلفي هو اللي يعصر، اثبت ثانية وارجع ببطء.",
        actionAr = "اسحب للوجه",
        pathGuide = ExercisePathGuide(startX = 0.54f, startY = 0.34f, endX = 0.34f, endY = 0.30f),
        pins = listOf(
            ExerciseHotspotPin(1, "ارتفاع الكابل", "خلي البكرة عند مستوى وجهك أو أعلى صدرك", 0.66f, 0.22f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "نقطة الوصول", "اسحب طرفي الحبل لجانب ودنك وجبهتك مش لصدرك", 0.35f, 0.28f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "فتح الكوعين", "خلي الكوع مرفوع بمستوى الكتف لتشغيل الكتف الخلفي", 0.31f, 0.36f, 0xFF34D399)
        )
    )

    "dumbbell_bicep_curl" -> ExerciseSetupGuide(
        gripAr = "قبضة كاملة وراحة الإيد للأمام بالكامل (مُستلقية)",
        seatSetupAr = "اقف منتصب وكتفك للخلف بدون تمرجح في الضهر",
        stopTargetAr = "ارفع لحد أعلى الصدر/الكتف من غير ما كوعك يقدم لقدام",
        tempoAr = "2ث رفع • 1ث عصر • 3ث نزول ببطء",
        voiceScriptAr = "في مرجحة البايسبس بالدمبل، اقف ثابت وكوعك جنب جسمك. ارفع الدمبل لفوق ناحية كتفك واعصر البايسبس ثانية كاملة، وبعدين نزّل في تلات ثواني ببطء من غير ما ترجح بضهرك.",
        actionAr = "ارفع واعصر",
        pathGuide = ExercisePathGuide(startX = 0.39f, startY = 0.56f, endX = 0.39f, endY = 0.31f),
        pins = listOf(
            ExerciseHotspotPin(1, "فرد كامل بالبداية", "ابدأ ودراعك مفرود جنب فخذك لشد العضلة صح", 0.40f, 0.56f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "نقطة العصر", "الدمبل يوصل قدام الكتف مع لف الرسغ للخارج خفيف", 0.40f, 0.31f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "ثبات الكوع", "ثبّت كوعك جنب وسطك عشان الحمل كله يروح للبايسبس", 0.41f, 0.42f, 0xFF34D399)
        )
    )

    "leg_press" -> ExerciseSetupGuide(
        gripAr = "امسك المقابض الجانبية عشان تثبّت حوضك في الكرسي",
        seatSetupAr = "رجليك بعرض الكتف في منتصف البلاتفورم ومشط الرجل لبرا شوية",
        stopTargetAr = "انزل لحد ما ركبتك تبقى 90 درجة وادفع بالكعب من غير قفل الركبة",
        tempoAr = "2ث دفع • 1ث ثبات • 3ث نزول متحكم",
        voiceScriptAr = "في جهاز دفع الأرجل، حط رجليك بعرض كتفك في نص البلاتفورم. انزل ببطء لحد ما ركبتك تتني تسعين درجة من غير ما حوضك يرفع عن الكرسي، وادفع بكعبك لفوق بس إوعى تقفل ركبتك للآخر.",
        actionAr = "ادفع بالكعب",
        pathGuide = ExercisePathGuide(startX = 0.35f, startY = 0.42f, endX = 0.56f, endY = 0.29f),
        pins = listOf(
            ExerciseHotspotPin(1, "وضع القدمين", "بعرض الكتف في منتصف اللوحة وادفع بوزن كعبك", 0.34f, 0.36f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "ممنوع قفل الركبة!", "سيب ثني بسيط جدًا في الركبة في أعلى الحركة لحماية المفصل", 0.54f, 0.34f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "ثبات الحوض", "لزّق ضهرك وحوضك في الكرسي طول النزول والطلوع", 0.56f, 0.62f, 0xFF34D399)
        )
    )

    "leg_extension" -> ExerciseSetupGuide(
        gripAr = "امسك المقابض الجانبية بشدّة عشان تثبّت فخذك في المقعد",
        seatSetupAr = "ظبّت الوسادة السفلية فوق مفصل الكاحل مباشرًة والركبة بمحاذاة محور الجهاز",
        stopTargetAr = "افرد رجلك لحد استقامة الساق أفقيًا واعصر الفخذ الأمامي",
        tempoAr = "2ث فرد • 1ث عصر • 3ث نزول ببطء",
        voiceScriptAr = "في جهاز الرفرفة الأمامي، ظبّت الوسادة فوق الكاحل والركبة قصاد مفصل الجهاز. افرد رجليك لحد الاستقامة واعصر الفخذ الأمامي ثانية كاملة، وبعدين نزّل في تلات ثواني ببطء.",
        actionAr = "افرد الرجل",
        pathGuide = ExercisePathGuide(startX = 0.38f, startY = 0.62f, endX = 0.26f, endY = 0.44f),
        pins = listOf(
            ExerciseHotspotPin(1, "مكان الوسادة", "الوسادة تبقى فوق الكاحل مباشرة — مش على مشط الرجل", 0.38f, 0.60f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "نقطة العصر", "افرد رجلك لأفقي واعصر عضلة الفخذ الأمامية ثانية", 0.28f, 0.46f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "ثبات الفخذ", "اضغط ضهرك وحوضك للكرسي ومترفعش جسمك بالوزن", 0.53f, 0.42f, 0xFF34D399)
        )
    )

    "seated_leg_curl" -> ExerciseSetupGuide(
        gripAr = "ثبّت يديك على مقابض وسادة الفخذ للضغط عليها للأسفل",
        seatSetupAr = "اقفل وسادة الفخذ كويس فوق ركبتك وضع كعبك فوق الأسطوانة",
        stopTargetAr = "اسحب رجلك لتحت وخلف المقعد لأقصى ثني مريح للركبة",
        tempoAr = "2ث سحب • 1ث عصر • 3ث فرد ببطء",
        voiceScriptAr = "في جهاز الخلفية جالس، اقفل وسادة الفخذ كويس فوق رجلك. ابدأ ورجلك مفرودة لقدام، اسحب بكعبك لتحت لحد تحت الكرسي واعصر الخلفية ثانية، وارجع ببطء شديد.",
        actionAr = "اسحب للأسفل",
        pathGuide = ExercisePathGuide(startX = 0.28f, startY = 0.45f, endX = 0.46f, endY = 0.66f),
        pins = listOf(
            ExerciseHotspotPin(1, "بداية الفرد", "ابدأ ورجلك مفرودة والوسادة تحت وتر العرقوب / الكاحل", 0.28f, 0.44f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "نقطة السحب", "اسحب كعبك لتحت الكرسي واعصر عضلة الفخذ الخلفية", 0.46f, 0.64f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "قفل الفخذ", "الوسادة لازم تبقى ضاغطة كويس عشان الفخذ ميترفعش", 0.50f, 0.41f, 0xFF34D399)
        )
    )

    "stretch_chest_shoulder" -> ExerciseSetupGuide(
        gripAr = "ضع ساعدك على حافة باب أو عمود بزاوية 90 درجة",
        seatSetupAr = "قف باستقامة وكتفك منخفض بعيدًا عن الأذن",
        stopTargetAr = "لف جذعك ببطء للاتجاه المعاكس لشد مريح في الصدر",
        tempoAr = "ثبات هادئ 25–30 ثانية لكل جانب",
        voiceScriptAr = "في استرتش الصدر والكتف، حط ساعدك على العمود أو الباب ولف جسمك بالراحة للعكس لحد ما تحس بشد لطيف في صدرك. اثبت تلاتين ثانية وتنفس بهدوء.",
        actionAr = "لف برفق",
        pathGuide = ExercisePathGuide(0.46f, 0.40f, 0.62f, 0.40f),
        pins = listOf(
            ExerciseHotspotPin(1, "ثبات الساعد", "ساعدك على العمود في مستوى الكتف", 0.34f, 0.36f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "تمدد الصدر", "افتح صدرك بالراحة دون ألم حاد", 0.56f, 0.42f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "تنفس عميق", "خُد شهيق وزفير هادئ طول الثبات", 0.52f, 0.28f, 0xFF34D399)
        )
    )

    "stretch_lats_back" -> ExerciseSetupGuide(
        gripAr = "مدّ ذراعيك للأمام بالكامل فوق المات",
        seatSetupAr = "اجثُ على ركبتيك وارجع بمقعدتك ناحية الكعبين",
        stopTargetAr = "نزّل صدرك برفق تجاه الأرض لشد الظهر والمجنص",
        tempoAr = "ثبات هادئ 30–40 ثانية",
        voiceScriptAr = "في استرتش الضهر والمجنص، اقعد على ركبك وارجع لورا، ومُد إيديك لقدام على الأرض ونزّل صدرك بالراحة. تنفس بعمق واثبت تلاتين ثانية.",
        actionAr = "تمدّد للأمام",
        pathGuide = ExercisePathGuide(0.48f, 0.58f, 0.72f, 0.72f),
        pins = listOf(
            ExerciseHotspotPin(1, "رجوع الحوض", "ارجع بمقعدتك ناحية الكعبين", 0.34f, 0.68f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "فرد الذراعين", "مد إيديك للأمام لشد المجنص", 0.72f, 0.72f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "راحة الرقبة", "سيب رقبتك مسترخية باتجاه المات", 0.55f, 0.62f, 0xFF34D399)
        )
    )

    "stretch_lower_back" -> ExerciseSetupGuide(
        gripAr = "الكفّان تحت الكتفين والركبتان تحت الحوض",
        seatSetupAr = "وضع الأربع على مات التمرين بثبات",
        stopTargetAr = "قوّس الظهر لأعلى مع الزفير، ثم ارخِه للأسفل مع الشهيق",
        tempoAr = "10–12 حركة بطيئة مع التنفس",
        voiceScriptAr = "في استرتش القطنية، انزل على إيديك وركبك. مع الزفير ارفع ضهرك لفوق زي القوس، ومع الشهيق نزّل بطنك وارفع صدرك بالراحة. كررها ببطء عشر مرات.",
        actionAr = "قوّس وافرد",
        pathGuide = ExercisePathGuide(0.50f, 0.60f, 0.50f, 0.38f),
        pins = listOf(
            ExerciseHotspotPin(1, "الزفير والقوس", "اسحب بطنك لجوه وارفع منتصف ضهرك", 0.50f, 0.42f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "الشهيق والفرد", "أنزل بطنك وارفع صدرك للأمام برفق", 0.50f, 0.58f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "كوع مفرود", "خلي دراعك ثابت تحت كتفك", 0.66f, 0.68f, 0xFF34D399)
        )
    )

    "stretch_hamstring_hip" -> ExerciseSetupGuide(
        gripAr = "مُد يديك باتجاه أصابع القدمين أو الساق",
        seatSetupAr = "اجلس على المات ومد ساقيك للأمام باستقامة",
        stopTargetAr = "انحنِ من الحوض بظهر مفرود لحد شد لطيف في الخلفيات",
        tempoAr = "ثبات 30 ثانية مع تنفس عميق",
        voiceScriptAr = "في استرتش الخلفيات، اقعد وافرد رجلك قدامك، وميل بجسمك من عند الحوض وضهرك مفرود ناحية مشط رجلك. اثبت تلاتين ثانية من غير ما تقوس ضهرك.",
        actionAr = "انحنِ من الحوض",
        pathGuide = ExercisePathGuide(0.45f, 0.46f, 0.68f, 0.68f),
        pins = listOf(
            ExerciseHotspotPin(1, "استقامة الظهر", "ميّل من الحوض مش بتقويس الضهر", 0.38f, 0.52f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "شد الخلفيات", "حس بتمدد مريح خلف الفخذ", 0.54f, 0.72f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "تنفس هادئ", "استرخي مع كل زفير عشان المرونة تزيد", 0.68f, 0.66f, 0xFF34D399)
        )
    )

    "stretch_quad_calf" -> ExerciseSetupGuide(
        gripAr = "اسند يدًا على جدار وبالأخرى اسحب مشط القدم",
        seatSetupAr = "قف مستقيمًا مع تقريب الركبتين بجانب بعض",
        stopTargetAr = "اسحب الكعب برفق نحو الجلوتس لشد الفخذ الأمامي",
        tempoAr = "ثبات 30 ثانية لكل رجل",
        voiceScriptAr = "في استرتش الفخذ الأمامي، اقف واسند بإيد على الحيطة، واسحب مشط رجلك التانية لورا ناحية الجلوتس. خلي ركبتيك قريبين من بعض واثبت تلاتين ثانية.",
        actionAr = "اسحب الكعب",
        pathGuide = ExercisePathGuide(0.35f, 0.62f, 0.38f, 0.44f),
        pins = listOf(
            ExerciseHotspotPin(1, "توازن الجدار", "ثبّت جسمك ومترفعش الحوض", 0.50f, 0.40f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "شد الأمامية", "اسحب القدم برفق نحو الجلوتس", 0.37f, 0.50f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "تقريب الركبتين", "خلّي الركبتين بمحاذاة واحدة", 0.48f, 0.68f, 0xFF34D399)
        )
    )

    "stretch_neck_traps" -> ExerciseSetupGuide(
        gripAr = "ضع يدك بخفة فوق الرأس دون شد قوي",
        seatSetupAr = "اقف أو اجلس باستقامة وانزل الكتف المعاكس للأسفل",
        stopTargetAr = "أمِل رأسك برفق نحو الكتف لتفكيك شد الرقبة",
        tempoAr = "ثبات 25 ثانية لكل جهة",
        voiceScriptAr = "في استرتش الرقبة والترابيس، نزّل كتافك لتحت وميّل راسك بالراحة ناحية كتفك مع لمسة خفيفة بإيدك. اثبت خمسة وعشرين ثانية لكل جنب.",
        actionAr = "أمِل برفق",
        pathGuide = ExercisePathGuide(0.49f, 0.25f, 0.57f, 0.30f),
        pins = listOf(
            ExerciseHotspotPin(1, "لمسة خفيفة", "ممنوع تشد الرقبة بقوة", 0.54f, 0.24f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "خفض الكتف", "نزّل الكتف التاني لتحت لتمدد أحلى", 0.42f, 0.44f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "تنفس بطيء", "ارتاح وخُد نفس هادئ", 0.50f, 0.36f, 0xFF34D399)
        )
    )

    "stretch_triceps_overhead" -> ExerciseSetupGuide(
        gripAr = "امسك الكوع المرفوع بلطف باليد الأخرى",
        seatSetupAr = "اقف أو اجلس بظهر مستقيم ورأس معتدل",
        stopTargetAr = "اسحب الكوع للداخل برفق لشد خلف الذراع والكتف",
        tempoAr = "ثبات 25–30 ثانية لكل ذراع",
        voiceScriptAr = "في استرتش الترايسبس، ارفع دراعك فوق راسك واتني كوعك لورا، وامسكه بإيدك التانية واسحبه بالراحة ناحية راسك. اثبت تلاتين ثانية لكل دراع.",
        actionAr = "اسحب الكوع",
        pathGuide = ExercisePathGuide(0.42f, 0.16f, 0.52f, 0.16f),
        pins = listOf(
            ExerciseHotspotPin(1, "ثني الكوع", "خلّي الكف نازل أعلى منتصف الظهر", 0.49f, 0.34f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "سحب لطيف", "اسحب الكوع برفق بدون ألم في الكتف", 0.44f, 0.16f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "استقامة الرقبة", "متدفعش راسك لقدام", 0.50f, 0.28f, 0xFF34D399)
        )
    )

    "stretch_glute_figure4" -> ExerciseSetupGuide(
        gripAr = "امسك خلف الفخذ بكلتا يديك واسحب برفق",
        seatSetupAr = "استلقِ على ظهرك وضع كاحل رجل فوق ركبة الأخرى",
        stopTargetAr = "اسحب ساقيك نحو صدرك لشد الجلوتس وأسفل الورك",
        tempoAr = "ثبات 30 ثانية لكل جانب",
        voiceScriptAr = "في استرتش الجلوتس شكل أربعة، نام على ضهرك وحط كاحل رجل فوق ركبة التانية، وامسك ورا الفخذ واسحب بالراحة ناحية صدرك. اثبت تلاتين ثانية لكل رجل.",
        actionAr = "اسحب للصدر",
        pathGuide = ExercisePathGuide(0.62f, 0.52f, 0.46f, 0.52f),
        pins = listOf(
            ExerciseHotspotPin(1, "شكل رقم 4", "الكاحل ثابت فوق الركبة الأخرى", 0.54f, 0.58f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "سحب لطيف", "اسحب الفخذ ناحية الصدر بدون شد الرقبة", 0.48f, 0.52f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "راحة الأكتاف", "كتافك وراسك مريحين على المات", 0.28f, 0.72f, 0xFF34D399)
        )
    )

    "stretch_cobra_abs" -> ExerciseSetupGuide(
        gripAr = "كفّاك تحت كتفيك مع ضغط خفيف لرفع الصدر",
        seatSetupAr = "استلقِ على بطنك فوق المات وثبّت حوضك بالأرض",
        stopTargetAr = "افرد ذراعيك برفق حتى تشعر بتمدد البطن دون ألم في القطنية",
        tempoAr = "ثبات 25–30 ثانية مع تنفس بطني هادئ",
        voiceScriptAr = "في استرتش الكوبرا للبطن، نام على بطنك وحط إيديك تحت كتفك وارفع صدرك بالراحة لفوق وحوضك ثابت على المات. خُد نفس عميق واثبت تلاتين ثانية.",
        actionAr = "ارفع الصدر",
        pathGuide = ExercisePathGuide(0.65f, 0.72f, 0.65f, 0.48f),
        pins = listOf(
            ExerciseHotspotPin(1, "ثبات الحوض", "خلي حوضك ملامس للمات لحماية القطنية", 0.46f, 0.78f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "تمدد البطن", "افتح صدرك لفوق لشد عضلات البطن", 0.58f, 0.62f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "كتف منخفض", "نزّل كتافك بعيد عن ودنك", 0.65f, 0.48f, 0xFF34D399)
        )
    )

    "stretch_cross_body_shoulder" -> ExerciseSetupGuide(
        gripAr = "مرّر ذراعك أمام صدرك واسحب الساعد برفق باليد الأخرى",
        seatSetupAr = "اقف باستقامة وكتفاك منخفضان ومتوازنان",
        stopTargetAr = "اسحب الذراع ناحية الصدر حتى شد لطيف في الكتف الجانبي والخلفي",
        tempoAr = "ثبات 25–30 ثانية لكل كتف",
        voiceScriptAr = "في استرتش الكتف بالعرض، مُد دراعك قدام صدرك واسحبه بالراحة بإيدك التانية. المهم متضغطش على الكوع وسيب كتفك نازل لتحت.",
        actionAr = "اسحب للصدر",
        pathGuide = ExercisePathGuide(0.54f, 0.42f, 0.36f, 0.42f),
        pins = listOf(
            ExerciseHotspotPin(1, "شد الكتف", "حس بتمدد الكتف الجانبي والخلفي", 0.58f, 0.38f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "مسك الساعد", "اسحب من الساعد مش من مفصل الكوع", 0.44f, 0.44f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "جسم ثابت", "متلفّش وسطك وأنت بتسحب", 0.50f, 0.58f, 0xFF34D399)
        )
    )

    "stretch_wrist_forearm" -> ExerciseSetupGuide(
        gripAr = "مُد ذراعك للأمام واسحب أصابعك برفق نحو جسمك",
        seatSetupAr = "اقف أو اجلس باستقامة مع كوع مفرود",
        stopTargetAr = "اشعر بتمدد مريح في الساعد والمعصم بعد تمارين الدفع",
        tempoAr = "ثبات 20–25 ثانية لكل يد",
        voiceScriptAr = "بعد تمرين الدفع ريّح معصمك: افرد دراعك قدامك واسحب أصابعك بالراحة ناحية جسمك لحد ما تحس بشد خفيف في الساعد.",
        actionAr = "اسحب الأصابع",
        pathGuide = ExercisePathGuide(0.72f, 0.52f, 0.60f, 0.52f),
        pins = listOf(
            ExerciseHotspotPin(1, "كوع مفرود", "خلي دراعك مستقيم قدامك", 0.55f, 0.42f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "شد الساعد", "اسحب بهدوء بدون ضغط مفاجئ", 0.66f, 0.46f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "راحة الكتف", "سيب كتفك مرتاح", 0.45f, 0.38f, 0xFF34D399)
        )
    )

    "stretch_biceps_wall" -> ExerciseSetupGuide(
        gripAr = "ضع كف يدك مسطحًا على الجدار خلفك بذراع مفرودة",
        seatSetupAr = "قف بجانب الجدار وأدر صدرك بعيدًا عنه تدريجيًا",
        stopTargetAr = "لف جذعك ببطء حتى شد لطيف في البايسبس ومقدمة الكتف",
        tempoAr = "ثبات 25–30 ثانية لكل ذراع",
        voiceScriptAr = "في استرتش البايسبس على الحيطة، حط كفك ورا ضهرك على الحيطة بدراع مفرود، ولف صدرك بالراحة بعيد عن الحيطة واثبت تلاتين ثانية.",
        actionAr = "لف بعيدًا",
        pathGuide = ExercisePathGuide(0.48f, 0.48f, 0.36f, 0.48f),
        pins = listOf(
            ExerciseHotspotPin(1, "كف ثابت", "كف إيدك في مستوى الكتف على الجدار", 0.70f, 0.38f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "تمدد البايسبس", "افرد دراعك ولف جسمك بهدوء", 0.56f, 0.38f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "تنفس مريح", "متحبسش نفسك أثناء الثبات", 0.42f, 0.44f, 0xFF34D399)
        )
    )

    "stretch_mid_back_hug" -> ExerciseSetupGuide(
        gripAr = "اشبك أصابعك أمام صدرك وادفعها للأمام مع تقويس خفيف لأعلى الظهر",
        seatSetupAr = "اقف بثبات مع حوض محايد وركبتين مريحتين",
        stopTargetAr = "افتح المسافة بين لوحي الكتف لتفكيك شد تمارين السحب",
        tempoAr = "ثبات 30 ثانية مع تنفس عميق",
        voiceScriptAr = "في استرتش وسط الضهر، اشبك إيديك قدامك وزق لقدام وقوّس أعلى ضهرك بالراحة عشان تفك الشد بين لوحي الكتف.",
        actionAr = "افتح لوحي الكتف",
        pathGuide = ExercisePathGuide(0.45f, 0.44f, 0.32f, 0.44f),
        pins = listOf(
            ExerciseHotspotPin(1, "تقويس أعلى الظهر", "افتح بين لوحي الكتف بلطف", 0.44f, 0.42f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "دفع اليدين", "زق إيديك للأمام بكتف مرتاح", 0.62f, 0.40f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "ثبات الحوض", "متقوسش أسفل الضهر", 0.46f, 0.58f, 0xFF34D399)
        )
    )

    "stretch_spine_twist" -> ExerciseSetupGuide(
        gripAr = "افرد ذراعيك على الجانبين مثل حرف T وثبّت كتفيك",
        seatSetupAr = "استلقِ على ظهرك واسقط ركبتيك المثنيتين برفق للجانب",
        stopTargetAr = "اشعر براحة وتفكيك ضغط أسفل الظهر والعمود الفقري",
        tempoAr = "ثبات 30 ثانية لكل جانب",
        voiceScriptAr = "في استرتش التفاف الضهر، نام على ضهرك وافرد دراعك، ونزّل ركبتيك الاتنين بالراحة على جنب واحد وخلي كتافك ثابتة على المات.",
        actionAr = "لف الركبتين",
        pathGuide = ExercisePathGuide(0.62f, 0.58f, 0.62f, 0.78f),
        pins = listOf(
            ExerciseHotspotPin(1, "ثبات الكتفين", "كتافك لازم تفضل مريحة على المات", 0.32f, 0.74f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "نزول الركبتين", "نزّل ركبك بالراحة لجانب واحد", 0.63f, 0.68f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "تنفس عميق", "خُد زفير طويل لفك القطنية", 0.46f, 0.72f, 0xFF34D399)
        )
    )

    "stretch_hip_flexor_lunge" -> ExerciseSetupGuide(
        gripAr = "انزل بوضع طعن على ركبة واحدة وضع يديك على الركبة الأمامية",
        seatSetupAr = "شد عضلة الجلوتس الخلفية وحافظ على استقامة ظهرك",
        stopTargetAr = "ادفع الحوض للأمام برفق لشد مقدمة الورك بعد الرجل والبلانك",
        tempoAr = "ثبات 30 ثانية لكل جانب",
        voiceScriptAr = "في استرتش مثنيات الورك، انزل على ركبة واحدة وقدم رجلك التانية لقدام، وشد الجلوتس وزق حوضك بالراحة لقدام من غير ما تقوس ضهرك.",
        actionAr = "ادفع الحوض",
        pathGuide = ExercisePathGuide(0.42f, 0.58f, 0.56f, 0.58f),
        pins = listOf(
            ExerciseHotspotPin(1, "شد الورك الأمامي", "هتحس بالتمدد قدام فخذ الرجل الخلفية", 0.44f, 0.64f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "دفع الحوض", "زق الحوض لقدام بظهر مستقيم", 0.50f, 0.56f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "بطن مشدود", "امنع تقويس أسفل الضهر", 0.48f, 0.42f, 0xFF34D399)
        )
    )

    "stretch_calf_wall" -> ExerciseSetupGuide(
        gripAr = "ضع يديك على الجدار وارجع بإحدى ساقيك للخلف مستقيمة",
        seatSetupAr = "اضغط كعب القدم الخلفية جيدًا على الأرض",
        stopTargetAr = "قرّب جسمك للجدار ببطء لشد عضلة السمانة بوضوح",
        tempoAr = "ثبات 30 ثانية لكل رجل",
        voiceScriptAr = "في استرتش السمانة على الحيطة، اسند بإيديك وارجع رجل لورا مفرودة وثبّت كعبها على الأرض. ميّل لقدام بالراحة واثبت تلاتين ثانية.",
        actionAr = "اضغط الكعب",
        pathGuide = ExercisePathGuide(0.28f, 0.72f, 0.28f, 0.84f),
        pins = listOf(
            ExerciseHotspotPin(1, "كعب ثابت", "كعب الرجل الخلفية ميرفعش عن الأرض", 0.28f, 0.82f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "تمدد السمانة", "حافظ على استقامة الركبة الخلفية", 0.36f, 0.70f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "ارتكاز الجدار", "إيديك مريحة على الجدار للتوازن", 0.70f, 0.34f, 0xFF34D399)
        )
    )

    "stretch_adductor_butterfly" -> ExerciseSetupGuide(
        gripAr = "اجلس واجمع باطني قدميك وامسك كاحليك برفق",
        seatSetupAr = "ظهر مستقيم وصدر مفتوح فوق المات",
        stopTargetAr = "اسمح لركبتيك بالهبوط تدريجيًا للجانبين لتمديد داخل الأفخاذ",
        tempoAr = "ثبات 30–35 ثانية بدون ارتداد",
        voiceScriptAr = "في استرتش الفراشة، اقعد على المات والزق بطن رجليك في بعض، واسند كاحلك وخلي ركبك تنزل بالراحة للجنبين من غير هز أو نط.",
        actionAr = "أنزل الركبتين",
        pathGuide = ExercisePathGuide(0.28f, 0.58f, 0.28f, 0.76f),
        pins = listOf(
            ExerciseHotspotPin(1, "باطن القدمين", "اجمع القدمين وقربهما برفق من الحوض", 0.50f, 0.78f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "داخل الأفخاذ", "انزل بالركبتين بهدوء بدون ارتداد", 0.30f, 0.66f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "ظهر مستقيم", "افتح صدرك لفوق وتنفس بهدوء", 0.50f, 0.44f, 0xFF34D399)
        )
    )

    "plank_hold", "side_plank" -> ExerciseSetupGuide(
        gripAr = "الارتكاز على الساعدين مع الكوع أسفل الكتف مباشرة",
        seatSetupAr = "جسمك خط مستقيم من الرأس للكعبين فوق المات",
        stopTargetAr = "اشدّ البطن والجلوتس وحافظ على تنفس هادئ دون هبوط الحوض",
        tempoAr = "ثبات 30–60 ثانية لكل مجموعة",
        voiceScriptAr = "في البلانك، خلي كوعك تحت كتفك بالظبط، وجسمك خط واحد مستقيم. شد بطنك ومقعدتك وإوعى ضهرك يقع لتحت، وتنفس بهدوء طول الوقت.",
        actionAr = "اثبت وشد البطن",
        pathGuide = ExercisePathGuide(0.42f, 0.55f, 0.64f, 0.55f),
        pins = listOf(
            ExerciseHotspotPin(1, "الكوع تحت الكتف", "زاوية عمودية مريحة لحماية الكتف", 0.70f, 0.66f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "شد البطن والجلوتس", "امنع تقويس أسفل الضهر لتحت", 0.52f, 0.58f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "رقبة محايدة", "بُص للأرض بين إيديك ومتحبسش نفسك", 0.76f, 0.52f, 0xFF34D399)
        )
    )

    else -> ExerciseSetupGuide(
        gripAr = "قبضة مريحة ومتوازنة والرسغ مستقيم طول التمرين",
        seatSetupAr = "ثبّت ظهرك ووسطك وضبّط ارتفاع الجهاز قبل أول عدة",
        stopTargetAr = "اوصل لأقصى انقباض مريح في $muscleGroupAr دون مرجحة",
        tempoAr = "2ث أداء • 1ث عصر • 2ث رجوع ببطء",
        voiceScriptAr = "ركز في التحكم بالوزن وأنت بتمرن $muscleGroupAr. ثبّت جسمك، اعمل الحركة بمدى كامل، اعصر العضلة ثانية في القمة، وارجع ببطء.",
        actionAr = "ادفع / اسحب",
        pathGuide = ExercisePathGuide(startX = 0.42f, startY = 0.52f, endX = 0.58f, endY = 0.36f),
        pins = listOf(
            ExerciseHotspotPin(1, "البداية والثبات", "اضبط جسمك وابدأ بمدى حركي مريح ومتحكم", 0.40f, 0.50f, 0xFF38BDF8),
            ExerciseHotspotPin(2, "نقطة العصر", "اعصر عضلة $muscleGroupAr ثانية واحدة في القمة", 0.55f, 0.38f, 0xFF5B9BFF),
            ExerciseHotspotPin(3, "التحكم في الرجوع", "ارجع بالوزن ببطء لمدة ثانيتين لتعظيم الفائدة", 0.60f, 0.56f, 0xFF34D399)
        )
    )
}
