package com.example.data.local

import com.example.data.model.MealType
import com.example.data.model.PresetFoodItem

object SeedData {

    val defaultPplDays = listOf(
        WorkoutDayEntity(0, "دفع (A)", "صدر • كتف أمامي • ترايسبس", false),
        WorkoutDayEntity(1, "سحب (A)", "ظهر • كتف خلفي • بايسبس", false),
        WorkoutDayEntity(2, "أرجل (A)", "أفخاذ • خلفيات • سمانة • بطن", false),
        WorkoutDayEntity(3, "دفع (B)", "صدر علوي • كتف جانبي • ترايسبس", false),
        WorkoutDayEntity(4, "سحب (B)", "ظهر عريض • ترابيس • بايسبس", false),
        WorkoutDayEntity(5, "أرجل (B)", "تركيز جلوتس • أفخاذ • كور", false),
        WorkoutDayEntity(6, "يوم راحة واستشفاء", "مشي خفيف وإطالات", true)
    )

    const val CYCLE_LENGTH = 6

    /** دورة متحركة 6 أيام (يومين لعب + راحة) × 2: دفع ← سحب ← راحة ← رجل ← علوي ← راحة */
    val twoOnOneOffDays = listOf(
        WorkoutDayEntity(0, "دفع وبطن", "صدر • كتف أمامي • ترايسبس • بطن • استرتشات دفع", false),
        WorkoutDayEntity(1, "سحب وقطنية", "ظهر • كتف خلفي • بايسبس • قطنية • استرتشات سحب", false),
        WorkoutDayEntity(2, "يوم راحة واستشفاء", "استشفاء نشط واسترتشات مرونة للجسم", true),
        WorkoutDayEntity(3, "رجل وبلانك", "أفخاذ • خلفيات • سمانة • بلانك • استرتشات رجل", false),
        WorkoutDayEntity(4, "علوي (دفع وسحب)", "ظهر وصدر • كتف جانبي • بايسبس وترايسبس • بطن • استرتشات", false),
        WorkoutDayEntity(5, "يوم راحة واستشفاء", "راحة وتفكيك الشد العضلي واسترتشات خفيفة", true)
    )

    val exerciseCatalog = listOf(
        // === CHEST (PUSH) ===
        ExerciseCatalogEntity(
            id = "chest_press_machine",
            nameAr = "دفع صدر على الجهاز (Chest Press)",
            muscleGroupAr = "الصدر",
            altGroup = "chest_mid",
            equipmentAr = "جهاز Chest Press",
            difficultyAr = "مبتدئ",
            illustrationKey = "push",
            stepsJoined = "اضبط ارتفاع الكرسي بحيث تكون المقابض بمحاذاة منتصف الصدر.||اسند ظهرك ورأسك جيدًا على المسند وثبّت قدميك على الأرض.||ادفع المقابض للأمام مع الزفير دون قفل مفصل الكوع تمامًا.||ارجع ببطء وتحكم حتى تشعر بتمدد مريح في عضلة الصدر مع الشهيق.",
            postureJoined = "لوحا الكتف مضمومان للخلف وللأسفل طوال الحركة.||حافظ على استقامة الرسغين دون ثنيهما للخلف.||الكوع بزاوية 45 درجة تقريبًا بعيدًا عن الجذع لحماية الكتف.",
            mistakesJoined = "رفع الأكتاف نحو الأذنين مما ينقل الحمل للكتف بدل الصدر.||ترك الوزن يرتد بسرعة في نهاية النزول.||تقويس أسفل الظهر بشكل مبالغ فيه ورفع المقعدة."
        ),
        ExerciseCatalogEntity(
            id = "dumbbell_bench_press",
            nameAr = "بنش برس بالدمبل مستوي",
            muscleGroupAr = "الصدر",
            altGroup = "chest_mid",
            equipmentAr = "دمبل + بنش مستوي",
            difficultyAr = "متوسط",
            illustrationKey = "push",
            stepsJoined = "اجلس مع وضع الدمبلز على فخذيك ثم استلقِ برفق وارفعهما للصدر.||وجّه راحتي اليدين للأمام وانزل بالدمبلز ببطء لمستوى الصدر.||ادفع للأعلى بقوة متحكم بها مع عصر الصدر في القمة.||تجنب اصطدام الدمبلز في الأعلى للحفاظ على التوتر العضلي.",
            postureJoined = "ثبّت القدمين بقوة على الأرض.||اسحب لوحي الكتف معًا ضد البنش.||اجعل الحركة عمودية مستقيمة فوق منتصف الصدر.",
            mistakesJoined = "فتح الكوعين بزاوية 90 درجة كاملة.||استخدام وزن ثقيل يسبب فقدان التوازن.||تقصير مدى الحركة وعدم النزول لمستوى الصدر."
        ),
        ExerciseCatalogEntity(
            id = "incline_chest_press",
            nameAr = "دفع صدر علوي (Incline Press)",
            muscleGroupAr = "الصدر العلوي",
            altGroup = "chest_upper",
            equipmentAr = "جهاز Incline أو دمبل مائل",
            difficultyAr = "متوسط",
            illustrationKey = "push",
            stepsJoined = "اضبط البنش على زاوية مائلة بين 30 و45 درجة.||أمسك المقابض أو الدمبلز فوق أعلى الصدر.||انزل ببطء حتى يكون المرفق أسفل مستوى الكتف قليلاً.||ادفع للأعلى مع الزفير وركّز على شد الجزء العلوي من الصدر.",
            postureJoined = "الصدر مرفوع للأعلى والرأس ملاصق للمسند.||زاوية البنش لا تتجاوز 45 درجة لتفادي تحويل الحمل للكتف.||شد عضلات البطن للحفاظ على ثبات الجذع.",
            mistakesJoined = "ضبط الكرسي عاليًا جدًا ليصبح تمرين كتف بدل صدر علوي.||انحناء الرسغين للخلف تحت الوزن.||رفع القدمين على البنش مما يضعف الثبات."
        ),
        ExerciseCatalogEntity(
            id = "pec_deck_fly",
            nameAr = "تجميع صدر على الجهاز (Pec Deck / الفراشة)",
            muscleGroupAr = "الصدر",
            altGroup = "chest_upper",
            equipmentAr = "جهاز Pec Deck",
            difficultyAr = "مبتدئ",
            illustrationKey = "push",
            stepsJoined = "اضبط المقعد حتى تصبح المقابض بمستوى صدرك.||حافظ على انحناء بسيط وثابت في الكوعين.||اضمم ذراعيك أمام الصدر في مسار قوسي واعصر الصدر ثانية واحدة.||عد للخلف ببطء حتى تشعر بتمدد خفيف دون تجاوز مستوى كتفك.",
            postureJoined = "ظهرك ملاصق بالكامل للمسند.||الأكتاف منخفضة وثابتة للخلف.||الحركة تتم من مفصل الكتف فقط دون ثني أو فرد الكوع.",
            mistakesJoined = "الرجوع بالذراعين للخلف أكثر من اللازم وإيذاء الكتف.||ضرب المقابض ببعضها بسرعة دون تحكم.||استخدام قوة الظهر أو الدفع بالرأس للأمام."
        ),
        ExerciseCatalogEntity(
            id = "cable_crossover",
            nameAr = "تفتيح كابل للصدر (Cable Fly)",
            muscleGroupAr = "الصدر",
            altGroup = "chest_mid",
            equipmentAr = "جهاز الكابل المزدوج",
            difficultyAr = "متوسط",
            illustrationKey = "push",
            stepsJoined = "اضبط البكرات على ارتفاع الصدر أو أعلى قليلاً.||تقدم خطوة للأمام بثبات لشد الكابلين.||اضمم يديك أمام صدرك في حركة تشبه المعانقة مع عصر العضلة.||افتح ذراعيك ببطء مع الحفاظ على ثنية خفيفة في الكوع.",
            postureJoined = "ميل خفيف للأمام من الخصر مع استقامة الظهر.||قدم أمام الأخرى للتوازن.||ركز على تقريب الكوعين لا اليدين فقط.",
            mistakesJoined = "تحويل التمرين إلى دفع (Press) بثني الكوعين بشدة.||التأرجح بالجسم للأمام والخلف.||استخدام وزن عالٍ يفقدك الإحساس بالصدر."
        ),
        // === SHOULDERS (PUSH) ===
        ExerciseCatalogEntity(
            id = "shoulder_press_machine",
            nameAr = "دفع كتف على الجهاز (Shoulder Press)",
            muscleGroupAr = "الأكتاف",
            altGroup = "shoulder_press",
            equipmentAr = "جهاز Shoulder Press",
            difficultyAr = "مبتدئ",
            illustrationKey = "push",
            stepsJoined = "اضبط الكرسي بحيث تبدأ المقابض عند مستوى الأذنين.||اسند ظهرك بإحكام على المسند وثبت قدميك بالأرض.||ادفع للأعلى بسلاسة دون اصطدام الوزن أو قفل الكوع.||انزل ببطء وتحكم إلى نقطة البداية.",
            postureJoined = "الرقبة في وضع محايد ونظرك للأمام.||الكوعان أمام الجسم قليلاً وليس للخلف بالكامل.||شد البطن لمنع تقوّس أسفل الظهر.",
            mistakesJoined = "النزول المفرط بالوزن أسفل مستوى الأذن مما يضغط الكتف.||دفع الوزن بقوة من الظهر والرقبة.||حبس النفس أثناء الدفع."
        ),
        ExerciseCatalogEntity(
            id = "dumbbell_shoulder_press",
            nameAr = "دفع كتف بالدمبل جالس",
            muscleGroupAr = "الأكتاف",
            altGroup = "shoulder_press",
            equipmentAr = "دمبل + كرسي بمسند عمودي",
            difficultyAr = "متوسط",
            illustrationKey = "push",
            stepsJoined = "ارفع الدمبلز لمستوى الكتف والكفّان للأمام.||ادفع للأعلى في قوس خفيف حتى يقترب الدمبلان أعلى الرأس.||انزل ببطء لمستوى الأذنين مع الشهيق.",
            postureJoined = "الظهر ملاصق للمسند.||الكوعان متجهان للأمام قليلاً بزاوية 30 درجة.||المعصم فوق الكوع مباشرة.",
            mistakesJoined = "تقويس الظهر بشدة عند التعب.||لمس الدمبلز ببعضهما بعنف في الأعلى.||إمالة الرأس للأمام."
        ),
        ExerciseCatalogEntity(
            id = "lateral_raise_dumbbell",
            nameAr = "رفرفة جانبي بالدمبل (Lateral Raise)",
            muscleGroupAr = "الكتف الجانبي",
            altGroup = "shoulder_side",
            equipmentAr = "دمبل خفيف أو متوسط",
            difficultyAr = "مبتدئ",
            illustrationKey = "push",
            stepsJoined = "قف باستقامة مع دمبل في كل يد بجانب الفخذين.||ارفع ذراعيك للجانبين مع انحناء طفيف في الكوع حتى مستوى الكتف.||توقف نصف ثانية في الأعلى ثم انزل ببطء شديد.",
            postureJoined = "ميل خفيف جدًا للأمام بالجذع.||ارفع بالكوع لا بالمعصم.||اترك الأكتاف منخفضة بعيدة عن الأذنين.",
            mistakesJoined = "المرجحة بالجسم لرفع وزن ثقيل.||رفع اليدين أعلى من مستوى الكتف بكثير.||شد عضلة الترابيس والرقبة بدلاً من الكتف الجانبي."
        ),
        ExerciseCatalogEntity(
            id = "lateral_raise_cable",
            nameAr = "رفرفة جانبي بالكابل",
            muscleGroupAr = "الكتف الجانبي",
            altGroup = "shoulder_side",
            equipmentAr = "جهاز كابل (بكرة منخفضة)",
            difficultyAr = "مبتدئ",
            illustrationKey = "push",
            stepsJoined = "قف بجانب الكابل وأمسك المقبض باليد البعيدة.||اسحب ذراعك للخارج وللأعلى حتى مستوى كتفك.||انزل بتحكم بطيء لتستفيد من التوتر المستمر للكابل.",
            postureJoined = "ثبّت جذعك ممسكًا بالعمود باليد الأخرى إن أحببت.||انحناء بسيط جدًا في الكوع طوال التمرين.",
            mistakesJoined = "إسراع الحركة وفقدان الشد السلبي.||لف الجذع أثناء الرفع."
        ),
        // === TRICEPS (PUSH) ===
        ExerciseCatalogEntity(
            id = "tricep_pushdown",
            nameAr = "دفع ترايسبس بالكابل (Rope Pushdown)",
            muscleGroupAr = "الترايسبس",
            altGroup = "triceps",
            equipmentAr = "كابل علوي + حبل أو مسطرة",
            difficultyAr = "مبتدئ",
            illustrationKey = "push",
            stepsJoined = "ثبت الحبل في البكرة العلوية وأمسكه براحة اليدين للداخل.||ألصق مرفقيك بجانبي جسمك تمامًا.||ادفع الحبل للأسفل وافتحه قليلاً للجانبين عند نهاية الحركة.||ارجع ببطء حتى يصنع الكوع زاوية 90 درجة تقريبًا.",
            postureJoined = "ميل طفيف للأمام مع ثبات الكتفين.||المرفق ثابت كالمفصلة لا يتحرك للأمام أو الخلف.",
            mistakesJoined = "الاتكاء بالوزن الكامل للجسم فوق الحبل.||تحريك الكوعين بعيدًا عن الجسم.||العودة باليدين حتى مستوى الرقبة وإفلات التوتر."
        ),
        ExerciseCatalogEntity(
            id = "overhead_tricep_cable",
            nameAr = "تمديد ترايسبس فوق الرأس بالكابل",
            muscleGroupAr = "الترايسبس",
            altGroup = "triceps",
            equipmentAr = "كابل + حبل",
            difficultyAr = "متوسط",
            illustrationKey = "push",
            stepsJoined = "أدر ظهرك للجهاز وأمسك الحبل خلف رأسك.||خذ خطوة للأمام مع شد الكابل وثبات البطن.||افرد ذراعيك للأمام وللأعلى حتى استقامة الكوع تقريبًا.||ارجع ببطء خلف الرأس لتشعر بتمدد عميق للترايسبس.",
            postureJoined = "ثبّت أسفل الظهر دون تقوس.||أبقِ الكوعين قريبين من الرأس قدر الإمكان.",
            mistakesJoined = "استخدام وزن ثقيل يؤلم الكوع.||فتح الكوعين للخارج كثيرًا."
        ),
        // === BACK (PULL) ===
        ExerciseCatalogEntity(
            id = "lat_pulldown",
            nameAr = "سحب عالي للظهر (Lat Pulldown)",
            muscleGroupAr = "الظهر",
            altGroup = "back_vertical",
            equipmentAr = "جهاز Lat Pulldown",
            difficultyAr = "مبتدئ",
            illustrationKey = "pull",
            stepsJoined = "اضبط وسادة الفخذ لتثبيت رجليك تمامًا تحتها.||أمسك البار بقبضة أوسع قليلاً من عرض الكتفين.||اسحب البار للأسفل باتجاه أعلى الصدر مع ضم لوحي الكتف للأسفل.||اصعد ببطء وتحكم حتى تفرد ذراعيك وتشعر بتمدد الظهر.",
            postureJoined = "صدرك مرتفع للأمام مع ميل طفيف للخلف (10-15 درجة).||ابدأ السحب بإنزال الكتفين والمرفقين للأسفل لا بالذراعين فقط.||انظر للأمام وللأعلى قليلاً.",
            mistakesJoined = "سحب البار خلف الرقبة مما يسبب إصابة خطيرة للكتف.||المرجحة المبالغ فيها بالجذع للخلف.||إنزال البار حتى البطن باستخدام الأكتاف الأمامية."
        ),
        ExerciseCatalogEntity(
            id = "assisted_pullup",
            nameAr = "عقلة مساعدة على الجهاز (Assisted Pull-up)",
            muscleGroupAr = "الظهر",
            altGroup = "back_vertical",
            equipmentAr = "جهاز العقلة المساعدة",
            difficultyAr = "متوسط",
            illustrationKey = "pull",
            stepsJoined = "اضبط الوزن المساعد (كلما زاد الوزن زادت المساعدة).||اصعد بركبتيك على الوسادة وأمسك المقابض.||اسحب جسمك للأعلى حتى يصل ذقنك أو أعلى صدرك للمستوى المطلوب.||انزل ببطء شديد للوضع السفلي.",
            postureJoined = "افرد صدرك وحافظ على استقامة الجذع.||شد البطن لمنع تأرجح الساقين.",
            mistakesJoined = "النصف عدة وعدم فرد الذراعين بالأسفل.||الدفع بالرقبة للوصول للبار."
        ),
        ExerciseCatalogEntity(
            id = "seated_cable_row",
            nameAr = "سحب أرضي جالس (Seated Cable Row)",
            muscleGroupAr = "منتصف الظهر",
            altGroup = "back_horizontal",
            equipmentAr = "جهاز الكابل الأرضي + مقبض V",
            difficultyAr = "مبتدئ",
            illustrationKey = "pull",
            stepsJoined = "اجلس وثبت قدميك على المسند مع انحناء بسيط في الركبتين.||أمسك المقبض وافرد ظهرك باستقامة.||اسحب المقبض نحو أسفل الصدر/البطن مع ضم لوحي الكتف معًا.||ارجع للأمام بتحكم دون انحناء خطر في أسفل الظهر.",
            postureJoined = "استقامة كاملة لأسفل الظهر طوال التمرين.||المرفقان قريبان من جانبي الجسم أثناء السحب.||اضغط لوحي الكتف معًا لثانية عند النهاية.",
            mistakesJoined = "تحويل الظهر إلى قوس أثناء النزول للأمام.||استخدام الدفع الخلفي للجذع مثل المجداف السريع."
        ),
        ExerciseCatalogEntity(
            id = "chest_supported_row",
            nameAr = "سحب ظهر بمسند صدر (Machine Row)",
            muscleGroupAr = "منتصف الظهر",
            altGroup = "back_horizontal",
            equipmentAr = "جهاز Chest-Supported Row",
            difficultyAr = "مبتدئ",
            illustrationKey = "pull",
            stepsJoined = "اضبط ارتفاع الكرسي ليلامس أعلى الصدر المسند الأمامي.||أمسك المقابض واسحب مرفقيك للخلف بمحاذاة جسمك.||اعصر منتصف الظهر ثانية ثم عد للأمام ببطء.",
            postureJoined = "الصدر ثابت ضد الوسادة لمنع أي ضغط على أسفل الظهر.||رأسك في استقامة العمود الفقري.",
            mistakesJoined = "فصل الصدر عن المسند لسرقة الوزن.||رفع الكتفين لأعلى الأذن."
        ),
        ExerciseCatalogEntity(
            id = "face_pull",
            nameAr = "سحب للوجه (Face Pull)",
            muscleGroupAr = "الكتف الخلفي",
            altGroup = "rear_delt",
            equipmentAr = "كابل + حبل",
            difficultyAr = "مبتدئ",
            illustrationKey = "pull",
            stepsJoined = "اضبط البكرة عند مستوى الوجه أو أعلى قليلاً.||أمسك الحبل بحيث يكون الإبهامان موجهين نحوك.||اسحب الحبل نحو الجبهة مع فتح اليدين للخارج وتدوير الكتف.||ارجع ببطء وتحكم للوضع الأول.",
            postureJoined = "قف ثابتًا مع قدم للخلف.||تأكد أن المرفقين يبقيان في مستوى الكتف أو أعلى قليلاً.",
            mistakesJoined = "سحب الوزن نحو الصدر أو الرقبة بدل الوجه.||استخدام وزن ثقيل يفقدك التحكم والدوران الخارجي."
        ),
        ExerciseCatalogEntity(
            id = "reverse_pec_deck",
            nameAr = "رفرفة خلفي على الجهاز (Reverse Pec Deck)",
            muscleGroupAr = "الكتف الخلفي",
            altGroup = "rear_delt",
            equipmentAr = "جهاز الفراشة العكسي",
            difficultyAr = "مبتدئ",
            illustrationKey = "pull",
            stepsJoined = "واجه المسند بصدك واضبط المقابض للأمام بمستوى الكتف.||حافظ على ثنية خفيفة في الكوع.||افتح ذراعيك للخلف وللخارج ببطء لعصر الكتف الخلفي.||ارجع للداخل دون أن يتصادم الوزن.",
            postureJoined = "الكتفان منخفضان بعيدان عن الرقبة.||الجذع ثابت ضد المسند.",
            mistakesJoined = "دفع الرأس للأمام أو تقويس الظهر عند السحب."
        ),
        // === BICEPS (PULL) ===
        ExerciseCatalogEntity(
            id = "dumbbell_bicep_curl",
            nameAr = "مرجحة بايسبس بالدمبل (Dumbbell Curl)",
            muscleGroupAr = "البايسبس",
            altGroup = "biceps",
            equipmentAr = "دمبل",
            difficultyAr = "مبتدئ",
            illustrationKey = "pull",
            stepsJoined = "قف مستقيمًا مع الدمبلز بجانبك والراحتين للأمام.||اثنِ الكوع لرفع الوزن نحو الكتف مع تثبيت العضد بجانبك.||اعصر البايسبس في الأعلى ثم انزل ببطء (2-3 ثوانٍ).",
            postureJoined = "المرفقان ملتصقان بجانبي الجسم ولا يتقدمان للأمام.||البطن مشدود والظهر مستقيم.",
            mistakesJoined = "تأرجح الظهر لرفع وزن أكبر من قدراتك.||إفلات الوزن ليسقط بسرعة في النزول."
        ),
        ExerciseCatalogEntity(
            id = "cable_bicep_curl",
            nameAr = "بايسبس بالكابل (Cable Curl)",
            muscleGroupAr = "البايسبس",
            altGroup = "biceps",
            equipmentAr = "كابل سفلي + بار مستقيم أو متعرج",
            difficultyAr = "مبتدئ",
            illustrationKey = "pull",
            stepsJoined = "قف أمام البكرة السفلية وأمسك البار بعرض الكتفين.||ارفع البار نحو صدرك مع ثبات تام للمرفقين بجانبك.||انزل بتحكم واستشعر الشد المستمر للكابل طوال العدّة.",
            postureJoined = "الكتفان للخلف ومسترخيان.||الرسغ مستقيم دون ثنيه للداخل أو الخارج.",
            mistakesJoined = "الوقوف قريبًا جدًا من البكرة مما يضعف المقاومة.||تحريك الكوع للأعلى أثناء الرفع."
        ),
        // === LEGS & CORE ===
        ExerciseCatalogEntity(
            id = "leg_press",
            nameAr = "دفع أرجل على الجهاز (Leg Press)",
            muscleGroupAr = "الأفخاذ الأمامية",
            altGroup = "quads",
            equipmentAr = "جهاز Leg Press المائل",
            difficultyAr = "مبتدئ",
            illustrationKey = "legs",
            stepsJoined = "اجلس بحيث يلتصق ظهرك ومقعدتك بالكامل بالمسند.||ضع قدميك بعرض الكتفين في منتصف اللوحة.||ارفع الأمان وانزل باللوحة ببطء حتى تقترب الركبة من زاوية 90 درجة.||ادفع بكعب القدم ومقدمتها للأعلى دون قفل مفصل الركبة تمامًا.",
            postureJoined = "أسفل الظهر والمقعدة لا يرتفعان أبدًا عن الكرسي.||الركبتان تتحركان بنفس اتجاه أصابع القدمين.||أمسك مقابض التثبيت الجانبية بقوة.",
            mistakesJoined = "قفل الركبتين بالكامل في القمة وهو خطأ خطر جدًا!||نزول الركبتين للداخل (Knock-knees).||رفع أسفل الظهر عن المسند بسبب وزن زائد."
        ),
        ExerciseCatalogEntity(
            id = "goblet_squat",
            nameAr = "سكوات بالدمبل (Goblet Squat)",
            muscleGroupAr = "الأفخاذ الأمامية",
            altGroup = "quads",
            equipmentAr = "دمبل واحد أو كيتل بيل",
            difficultyAr = "مبتدئ",
            illustrationKey = "legs",
            stepsJoined = "احمل الدمبل عموديًا ملاصقًا لصدرك بكلتا يديك.||افتح قدميك أوسع قليلاً من الكتفين مع تدوير طفيف للخارج.||انزل بالورك للأسفل وللخلف مع إبقاء الصدر مرفوعًا.||ادفع الأرض بكامل قدمك للوقوف باستقامة.",
            postureJoined = "الظهر مستقيم تمامًا طوال النزول والصعود.||وزنك موزع على منتصف وكعب القدم.",
            mistakesJoined = "رفع الكعبين عن الأرض أثناء النزول.||انهيار الركبتين للداخل."
        ),
        ExerciseCatalogEntity(
            id = "leg_extension",
            nameAr = "فرد أرجل أمامي (Leg Extension)",
            muscleGroupAr = "الأفخاذ الأمامية",
            altGroup = "quads",
            equipmentAr = "جهاز Leg Extension",
            difficultyAr = "مبتدئ",
            illustrationKey = "legs",
            stepsJoined = "اضبط مسند الظهر لتكون الركبة بمحور دوران الجهاز تمامًا.||ضع الوسادة السفلية فوق مفصل الكاحل بقليل.||افرد ساقيك للأعلى واعصر الفخذ الأمامي ثانية كاملة.||انزل ببطء وتحكم دون ارتداد الأوزان.",
            postureJoined = "المقعدة ثابتة للأسفل بالتمسك بالمقابض.||أصابع القدم مشدودة للأعلى.",
            mistakesJoined = "ركل الوزن بسرعة للأعلى بالزخم.||ضبط المقعد للخلف أكثر من اللازم مما يضغط على الركبة."
        ),
        ExerciseCatalogEntity(
            id = "seated_leg_curl",
            nameAr = "مرجحة خلفيات جالس (Leg Curl)",
            muscleGroupAr = "الأفخاذ الخلفية",
            altGroup = "hamstrings",
            equipmentAr = "جهاز Leg Curl",
            difficultyAr = "مبتدئ",
            illustrationKey = "legs",
            stepsJoined = "اضبط الوسادة العلوية لتثبيت الفخذ جيدًا والوسادة السفلية فوق الكعب.||اثنِ ركبتيك واسحب الكعبين للأسفل وللخلف ببطء.||توقف لثانية عند أقصى انقباض ثم عد للأمام ببطء.",
            postureJoined = "حافظ على الحوض والظهر ثابتين بالمسند.||أصابع القدمين مستقيمة وموجهة للأمام.",
            mistakesJoined = "رفع الحوض عن الكرسي لتعويض الوزن الثقيل.||السرعة في الرجوع مما يلغي فائدة التمدد."
        ),
        ExerciseCatalogEntity(
            id = "romanian_deadlift_db",
            nameAr = "رفعة رومانية بالدمبل (RDL)",
            muscleGroupAr = "الأفخاذ الخلفية والجلوتس",
            altGroup = "hamstrings",
            equipmentAr = "دمبل",
            difficultyAr = "متوسط",
            illustrationKey = "legs",
            stepsJoined = "قف والدمبلز أمام فخذيك مع ثنية طفيفة ثابتة في الركبتين.||ادفع الحوض للخلف ببطء وأنزل الدمبلز قريبًا من الساقين.||توقف فور شعورك بتمدد قوي في الخلفيات (عادة منتصف الساق).||اضغط الجلوتس وادفع الحوض للأمام للعودة للوقوف.",
            postureJoined = "عمود فقري محايد ومسطح تمامًا طوال الوقت.||الذقن متجه لأسفل مع استقامة الرقبة.",
            mistakesJoined = "تقويس أسفل الظهر (أكثر خطأ شيوعًا).||إبعاد الدمبلز عن الساقين للأمام."
        ),
        ExerciseCatalogEntity(
            id = "calf_raise_machine",
            nameAr = "سمانة واقف أو على جهاز الدفع (Calf Raise)",
            muscleGroupAr = "السمانة",
            altGroup = "calves",
            equipmentAr = "جهاز السمانة أو Leg Press",
            difficultyAr = "مبتدئ",
            illustrationKey = "legs",
            stepsJoined = "ضع مقدمة قدميك على الحافة واترك الكعبين معلقين.||انزل بالكعبين للأسفل ببطء لتمديد العضلة ثانيتين.||ارفع جسمك لأعلى نقطة على أمشاط القدمين واعصر السمانة.",
            postureJoined = "ثبات الركبتين دون ثنيهما أثناء الرفع.||التحكم في النزول أهم من الوزن الكبير.",
            mistakesJoined = "النط السريع بالقدمين واستخدام زخم الأوتار."
        ),
        ExerciseCatalogEntity(
            id = "cable_crunch",
            nameAr = "بطن بالكابل (Cable Crunch)",
            muscleGroupAr = "البطن والكور",
            altGroup = "core",
            equipmentAr = "كابل علوي + حبل",
            difficultyAr = "متوسط",
            illustrationKey = "legs",
            stepsJoined = "اجثُ على ركبتيك أمام الكابل وأمسك الحبل بجانب رأسك.||اثنِ عمودك الفقري للأسفل موجّهًا المرفقين نحو الركبتين مع الزفير.||عد للأعلى ببطء حتى تشعر بتمدد البطن دون الجلوس للخلف.",
            postureJoined = "الحوض ثابت فوق الركبتين طوال التمرين.||الحركة من البطن وليس من ثني الورك.",
            mistakesJoined = "الجلوس بالكامل نحو الكعبين بدل طي عضلات البطن.||سحب الحبل بقوة اليدين والرقبة."
        ),
        // === EXPANDED GYM MACHINES & EXERCISES (+19 -> 45 Total) ===
        ExerciseCatalogEntity(
            id = "barbell_bench_press",
            nameAr = "بنش برس بالبار مستوي (Barbell Bench Press)",
            muscleGroupAr = "الصدر",
            altGroup = "chest_mid",
            equipmentAr = "بار أوليمبي + بنش مستوي",
            difficultyAr = "متوسط",
            illustrationKey = "push",
            stepsJoined = "استلقِ على البنش بحيث تكون عيناك أسفل البار مباشرة.||أمسك البار بقبضة أوسع قليلاً من عرض الكتفين.||ارفع البار وانزل به ببطء حتى يلامس منتصف الصدر برفق.||ادفع البار للأعلى مع الزفير دون قفل الكوعين تمامًا.",
            postureJoined = "لوحا الكتف مضمومان ضد البنش مع تقوّس طبيعي بسيط بأسفل الظهر.||ثبّت القدمين بقوة على الأرض طوال العدة.||الرسغ مستقيم فوق المرفق مباشرة.",
            mistakesJoined = "ضرب البار بالصدر للاستفادة من الارتداد.||فتح الكوعين بزاوية 90 درجة كاملة.||رفع المقعدة عن البنش أثناء الدفع."
        ),
        ExerciseCatalogEntity(
            id = "smith_incline_press",
            nameAr = "صدر علوي على جهاز السميث (Smith Incline)",
            muscleGroupAr = "الصدر العلوي",
            altGroup = "chest_upper",
            equipmentAr = "جهاز Smith Machine + بنش مائل",
            difficultyAr = "متوسط",
            illustrationKey = "push",
            stepsJoined = "ضع البنش المائل بزاوية 30-45 درجة تحت مسار بار السميث.||فُك الأمان وانزل بالبار ببطء تجاه أعلى الصدر (تحت الترقوة).||ادفع للأعلى بسلاسة واعصر الصدر العلوي دون قفل الكوع.",
            postureJoined = "الرأس والكتفان ملاصقان للمسند.||زاوية الكوع 45 درجة بجانب الجذع.",
            mistakesJoined = "إنزال البار بعيدًا نحو الرقبة أو البطن.||الاعتماد على أقفال الأمان قبل إنهاء العدة."
        ),
        ExerciseCatalogEntity(
            id = "chest_dip_machine",
            nameAr = "متوازي صدر (Chest Dips / Machine)",
            muscleGroupAr = "الصدر",
            altGroup = "chest_mid",
            equipmentAr = "جهاز المتوازي / Dip Station",
            difficultyAr = "متوسط",
            illustrationKey = "push",
            stepsJoined = "أمسك المقبضين ومِل بجذعك للأمام قليلاً.||انزل ببطء حتى يصبح المرفق بزاوية 90 درجة وتشعر بتمدد أسفل الصدر.||ادفع للأعلى مع الحفاظ على الميل للأمام للتركيز على الصدر.",
            postureJoined = "الذقن للأسفل قليلاً والكتفان منخفضان بعيدًا عن الأذنين.||ثبات الرجلين دون مرجحة.",
            mistakesJoined = "البقاء عموديًا تمامًا مما يحول الحمل للترايسبس فقط.||النزول العميق جدًا المؤذي للكتف."
        ),
        ExerciseCatalogEntity(
            id = "lateral_raise_machine",
            nameAr = "رفرفة جانبي على الجهاز (Lateral Raise Machine)",
            muscleGroupAr = "الكتف الجانبي",
            altGroup = "shoulder_side",
            equipmentAr = "جهاز Lateral Raise",
            difficultyAr = "مبتدئ",
            illustrationKey = "push",
            stepsJoined = "اضبط ارتفاع الكرسي بحيث يكون الكتف بمحور دوران الجهاز.||ثبت المرفقين ضد الوسائد الجانبية وأمسك المقابض.||ارفع ذراعيك للخارج حتى مستوى الكتف ثم انزل بتحكم بطيء.",
            postureJoined = "الظهر مستند بإحكام للوسادة والبطن مشدود.||حافظ على استرخاء الرقبة والترابيس.",
            mistakesJoined = "هز الجسم أو رفع الأكتاف للأذنين أثناء الدفع.||الرجوع بالوزن بسرعة."
        ),
        ExerciseCatalogEntity(
            id = "cable_front_raise",
            nameAr = "رفرفة أمامي بالكابل (Cable Front Raise)",
            muscleGroupAr = "الأكتاف",
            altGroup = "shoulder_press",
            equipmentAr = "كابل سفلي + مقبض أو حبل",
            difficultyAr = "مبتدئ",
            illustrationKey = "push",
            stepsJoined = "قف أمام البكرة السفلية (أو مع ظهرك لها) وأمسك المقبض.||ارفع ذراعك للأمام مع ثنية بسيطة في الكوع حتى مستوى الكتف.||انزل ببطء تحت التوتر المستمر للكابل.",
            postureJoined = "جذع ثابت دون انحناء للخلف.||الكف موجه للأسفل أو للداخل.",
            mistakesJoined = "المرجحة بالورك لرفع الوزن.||رفع الذراع أعلى بكثير من مستوى الرأس."
        ),
        ExerciseCatalogEntity(
            id = "tricep_dip_machine",
            nameAr = "ترايسبس ديبس على الجهاز (Seated Dip Machine)",
            muscleGroupAr = "الترايسبس",
            altGroup = "triceps",
            equipmentAr = "جهاز Tricep Dip",
            difficultyAr = "مبتدئ",
            illustrationKey = "push",
            stepsJoined = "اجلس وثبّت ظهرك على المسند وأمسك المقابض الجانبية.||ادفع المقابض للأسفل حتى فرد الكوعين تقريبًا مع عصر الترايسبس.||ارجع للأعلى ببطء حتى زاوية 90 درجة في المرفق.",
            postureJoined = "الأكتاف منخفضة وثابتة طوال التمرين.||المرفقان قريبان من جانبي الجسم.",
            mistakesJoined = "رفع الأكتاف نحو الأذنين في أعلى الحركة.||استخدام وزن زائد يفقدك الثبات على الكرسي."
        ),
        ExerciseCatalogEntity(
            id = "ez_skull_crusher",
            nameAr = "ترايسبس نائم بالبار المتعرج (Skull Crusher)",
            muscleGroupAr = "الترايسبس",
            altGroup = "triceps",
            equipmentAr = "بار متعرج EZ + بنش مستوي",
            difficultyAr = "متوسط",
            illustrationKey = "push",
            stepsJoined = "استلقِ على البنش وارفع البار المتعرج فوق صدرك.||اثنِ الكوعين ببطء لتنزيل البار خلف الجبهة مباشرة.||ادفع البار للأعلى بفرد الكوعين فقط مع ثبات العضد.",
            postureJoined = "العضدان مائلان قليلاً للخلف للحفاظ على التوتر.||الرسغان مستقيمَان.",
            mistakesJoined = "فتح الكوعين للخارج بشكل مبالغ فيه.||تحريك الكتفين للأمام والخلف مع كل عدة."
        ),
        ExerciseCatalogEntity(
            id = "tbar_row_machine",
            nameAr = "سحب ظهر تي بار (Chest-Supported T-Bar Row)",
            muscleGroupAr = "منتصف الظهر",
            altGroup = "back_horizontal",
            equipmentAr = "جهاز T-Bar Row",
            difficultyAr = "متوسط",
            illustrationKey = "pull",
            stepsJoined = "اضبط المقعد ليرتكز صدرك بالكامل على الوسادة الأمامية.||أمسك المقابض واسحب الوزن نحو أسفل الصدر بعصر لوحي الكتف.||انزل ببطء حتى تشعر بتمدد واضح في منتصف الظهر.",
            postureJoined = "الرأس بمحاذاة العمود الفقري دون النظر للأعلى بشدة.||القدم ثابتة بإحكام على المسند.",
            mistakesJoined = "رفع الصدر عن الوسادة بمساعدة أسفل الظهر.||النصف عدة وعدم فرد الذراعين بالأسفل."
        ),
        ExerciseCatalogEntity(
            id = "single_arm_db_row",
            nameAr = "سحب منشار بالدمبل يد واحدة (One-Arm DB Row)",
            muscleGroupAr = "الظهر",
            altGroup = "back_horizontal",
            equipmentAr = "دمبل + بنش مستوي",
            difficultyAr = "متوسط",
            illustrationKey = "pull",
            stepsJoined = "ضع ركبة واحدة ويدك على البنش مع استقامة الظهر أفقيًا.||أمسك الدمبل باليد الأخرى واسحبه في قوس تجاه الورك/الخصر.||انزل بالدمبل ببطء وتحكم لتمديد عضلة الظهر (المجنص).",
            postureJoined = "الظهر مسطح تمامًا دون التواء في العمود الفقري.||المرفق يتحرك بمحاذاة الجسم لا للخارج.",
            mistakesJoined = "تدوير الجذع بشدة لرفع وزن ثقيل.||سحب الدمبل تجاه الكتف بدل الخصر."
        ),
        ExerciseCatalogEntity(
            id = "back_extension",
            nameAr = "قطنية على الجهاز (Back Extension / Hyperextension)",
            muscleGroupAr = "الظهر",
            altGroup = "back_horizontal",
            equipmentAr = "جهاز Back Extension 45°",
            difficultyAr = "مبتدئ",
            illustrationKey = "pull",
            stepsJoined = "اضبط الوسادة أسفل مفصل الحوض مباشرة وثبّت قدميك.||انحنِ ببطء للأسفل بظهر مستقيم حتى تشعر بشد خفيف بالخلفيات والقطنية.||اصعد حتى استقامة الجسم مع عصر الجلوتس وأسفل الظهر.",
            postureJoined = "الرقبة محايدة واليدان على الصدر أو خلف الأذنين دون شد الرقبة.||توقف عند خط مستقيم واحد للجسم.",
            mistakesJoined = "تقويس الظهر للخلف أكثر من اللازم في الأعلى (Hyperextending).||السقوط بسرعة للأسفل."
        ),
        ExerciseCatalogEntity(
            id = "preacher_curl_machine",
            nameAr = "بايسبس ارتكاز على الجهاز (Preacher Curl Machine)",
            muscleGroupAr = "البايسبس",
            altGroup = "biceps",
            equipmentAr = "جهاز Preacher Curl",
            difficultyAr = "مبتدئ",
            illustrationKey = "pull",
            stepsJoined = "اضبط ارتفاع الكرسي ليكون الإبط مستقرًا فوق حافة الوسادة.||ألصق ظهر الذراع العلوي بالوسادة المائلة وأمسك المقبض.||اثنِ الكوعين للأعلى واعصر البايسبس ثم انزل ببطء وتحكم.",
            postureJoined = "ثبات الكتفين على نفس المستوى وعدم رفعهما.||لا تفرد الكوع بقسوة في الأسفل.",
            mistakesJoined = "إفلات الوزن ليسقط بسرعة على المفصل.||رفع الكوعين عن الوسادة لسرقة الوزن."
        ),
        ExerciseCatalogEntity(
            id = "hammer_curl",
            nameAr = "هامر كيرل بالدمبل (Hammer Curl)",
            muscleGroupAr = "البايسبس",
            altGroup = "biceps",
            equipmentAr = "دمبل",
            difficultyAr = "مبتدئ",
            illustrationKey = "pull",
            stepsJoined = "قف باستقامة مع الدمبلز بجانبك والكفان مواجهان للجسم (قبضة محايدة).||ارفع الدمبل نحو كتفك مع إبقاء الإبهام للأعلى والمرفق ثابتًا.||انزل ببطء شديد للوضع الأول.",
            postureJoined = "المرفقان ملتصقان بجانبي الجذع.||البطن مشدود والظهر مستقيم.",
            mistakesJoined = "مرجحة الظهر والورك.||تقديم الكوع للأمام أكثر من اللازم."
        ),
        ExerciseCatalogEntity(
            id = "hack_squat_machine",
            nameAr = "هاك سكوات على الجهاز (Hack Squat)",
            muscleGroupAr = "الأفخاذ الأمامية",
            altGroup = "quads",
            equipmentAr = "جهاز Hack Squat المائل",
            difficultyAr = "متوسط",
            illustrationKey = "legs",
            stepsJoined = "ضع كتفيك تحت الوسادتين وظهرك ملاصقًا بالكامل للمسند.||ثبت قدميك على اللوحة بعرض الكتفين وفك أقفال الأمان.||انزل ببطء حتى تقترب الركبة من زاوية 90 درجة أو أكثر قليلاً.||ادفع بقدمك كاملة للأعلى دون قفل الركبتين.",
            postureJoined = "أسفل الظهر ثابت ضد الوسادة طوال الوقت.||الركبتان تتبعان نفس اتجاه أصابع القدمين.",
            mistakesJoined = "رفع الكعبين عن المنصة أثناء النزول.||قفل الركبتين تمامًا في أعلى الحركة."
        ),
        ExerciseCatalogEntity(
            id = "smith_squat",
            nameAr = "سكوات على جهاز السميث (Smith Squat)",
            muscleGroupAr = "الأفخاذ الأمامية",
            altGroup = "quads",
            equipmentAr = "جهاز Smith Machine",
            difficultyAr = "متوسط",
            illustrationKey = "legs",
            stepsJoined = "ضع البار على العضلة العلوية للظهر (وليس على عظمة الرقبة).||تقدم بقدميك قليلاً للأمام عن مسار البار لراحة أسفل الظهر.||انزل بالورك للأسفل ببطء ثم ادفع للأعلى بثبات.",
            postureJoined = "صدر مرفوع وبطن مشدود طوال العدة.||الركبتان لا تنهاران للداخل.",
            mistakesJoined = "وضع البار فوق فقرات الرقبة مباشرة.||النزول السريع دون تحكم."
        ),
        ExerciseCatalogEntity(
            id = "lying_leg_curl",
            nameAr = "مرجحة خلفيات نائم (Lying Leg Curl)",
            muscleGroupAr = "الأفخاذ الخلفية",
            altGroup = "hamstrings",
            equipmentAr = "جهاز Lying Leg Curl",
            difficultyAr = "مبتدئ",
            illustrationKey = "legs",
            stepsJoined = "استلقِ على بطنك بحيث تكون الركبة عند حافة البنش تمامًا.||ضع الوسادة فوق الكاحل مباشرة وأمسك المقابض.||اثنِ ركبتيك وسحب الكعبين تجاه الجلوتس واعصر الخلفيات.||ارجع للأسفل ببطء وتحكم.",
            postureJoined = "ثبّت الحوض ملاصقًا للبنش دون رفعه.||حافظ على رقبتك مريحة ونظرك للأسفل.",
            mistakesJoined = "رفع المقعدة عن البنش لتسريع الحركة.||الرجوع السريع وترك الأوزان تصطدم."
        ),
        ExerciseCatalogEntity(
            id = "hip_thrust_machine",
            nameAr = "دفع الحوض جلوتس (Hip Thrust Machine)",
            muscleGroupAr = "الجلوتس",
            altGroup = "hamstrings",
            equipmentAr = "جهاز Hip Thrust",
            difficultyAr = "متوسط",
            illustrationKey = "legs",
            stepsJoined = "اسند أعلى الظهر على الوسادة وثبت الحزام أو البار فوق الحوض.||ضع القدمين بحيث تكون الساق عمودية عند أعلى نقطة.||ادفع بالكعبين للأعلى واعصر الجلوتس ثانيتين في القمة.||انزل ببطء وتحكم.",
            postureJoined = "الذقن متجه للصدر قليلاً للحفاظ على استقامة العمود الفقري.||لا تقوّس أسفل الظهر في الأعلى.",
            mistakesJoined = "الدفع بأسفل الظهر بدل الجلوتس.||إبعاد القدمين كثيرًا أو تقريبهما أكثر من اللازم."
        ),
        ExerciseCatalogEntity(
            id = "hip_abductor_machine",
            nameAr = "مقعدة خارجي أرجل (Hip Abductor Machine)",
            muscleGroupAr = "الجلوتس",
            altGroup = "quads",
            equipmentAr = "جهاز Hip Abductor",
            difficultyAr = "مبتدئ",
            illustrationKey = "legs",
            stepsJoined = "اجلس على الجهاز واضبط الوسادتين على السطح الخارجي للركبتين.||افتح فخذيك للخارج بسلاسة واعصر عضلات الجلوتس الجانبية ثانية.||ارجع للداخل ببطء دون أن يرتطم الوزن.",
            postureJoined = "الظهر مسنود (أو مائل للأمام قليلاً لزيادة عزل الجلوتس).||القدم ثابتة ومريحة.",
            mistakesJoined = "الفتح والغلق السريع بالزخم.||تقويس أسفل الظهر."
        ),
        ExerciseCatalogEntity(
            id = "ab_crunch_machine",
            nameAr = "جهاز البطن الجالس (Ab Crunch Machine)",
            muscleGroupAr = "البطن والكور",
            altGroup = "core",
            equipmentAr = "جهاز Ab Crunch",
            difficultyAr = "مبتدئ",
            illustrationKey = "legs",
            stepsJoined = "اضبط المقعد بحيث يكون محور الدوران بمحور الخصر.||أمسك المقابض وأسند صدرك أو ذراعيك على الوسادة العلوية.||اطوِ جذعك للأسفل وللأمام مع الزفير وعصر البطن.||ارجع ببطء وتحكم لتمديد العضلة.",
            postureJoined = "حافظ على ثبات الحوض والقدمين طوال العدة.||ركز على حركة القفص الصدري نحو الحوض.",
            mistakesJoined = "سحب الوزن بقوة الذراعين والكتفين.||استخدام وزن ثقيل يمنع انثناء البطن الفعلي."
        ),
        ExerciseCatalogEntity(
            id = "hanging_leg_raise",
            nameAr = "رفع الأرجل على المتوازي (Captain's Chair Leg Raise)",
            muscleGroupAr = "البطن والكور",
            altGroup = "core",
            equipmentAr = "جهاز المتوازي / Captain's Chair",
            difficultyAr = "متوسط",
            illustrationKey = "legs",
            stepsJoined = "اسند ظهرك على الوسادة وساعديك على المساند الجانبية بإحكام.||ارفع ركبتيك (أو ساقيك مفرودتين) نحو صدرك مع رفع بسيط للحوض.||انزل ببطء وتحكم دون تأرجح.",
            postureJoined = "الأكتاف منخفضة وثابتة ضد المساند.||تنفس بزفير عند الرفع وشهيق عند النزول.",
            mistakesJoined = "المرجحة السريعة بالأرجل لاستغلال الزخم.||إنزال الأرجل فجأة مما يؤلم أسفل الظهر."
        ),
        // === PLANK & CORE STABILITY ===
        ExerciseCatalogEntity(
            id = "plank_hold",
            nameAr = "بلانك أمامي (Plank Hold)",
            muscleGroupAr = "البطن والكور",
            altGroup = "core",
            equipmentAr = "وزن الجسم / مات تمرين",
            difficultyAr = "مبتدئ",
            illustrationKey = "legs",
            stepsJoined = "ارتكز على الساعدين وأطراف أصابع القدمين فوق مات التمرين.||اجعل جسمك في خط مستقيم تمامًا من الرأس وحتى الكعبين.||اشدّ عضلات البطن والجلوتس بقوة وحافظ على تنفس هادئ.||اثبت لمدة 30–60 ثانية لكل مجموعة.",
            postureJoined = "الكوع تحت الكتف مباشرة.||الرقبة محايدة ونظرك للأرض بين يديك.||لا تدع أسفل الظهر يهبط أو المقعدة ترتفع.",
            mistakesJoined = "تقوّس أسفل الظهر نحو الأرض مما يسبب ألمًا.||حبس النفس طوال مدة الثبات.||رفع المقعدة لأعلى مثل الهرم."
        ),
        ExerciseCatalogEntity(
            id = "side_plank",
            nameAr = "بلانك جانبي (Side Plank)",
            muscleGroupAr = "البطن والكور",
            altGroup = "core",
            equipmentAr = "وزن الجسم / مات تمرين",
            difficultyAr = "متوسط",
            illustrationKey = "legs",
            stepsJoined = "استلقِ على جانبك وارتكز على ساعدك بحيث يكون الكوع أسفل الكتف.||ارفع الحوض عن الأرض ليصنع جسمك خطًا مستقيمًا مائلًا.||اثبت 25–45 ثانية ثم كرر على الجانب الآخر.",
            postureJoined = "الكتف بعيد عن الأذن والرقبة مستقيمة.||شد الجوانب (Obliques) والبطن لمنع هبوط الحوض.",
            mistakesJoined = "هبوط الحوض تدريجيًا نحو الأرض.||التفاف الصدر للأمام بدل البقاء مواجهًا للجانب."
        ),
        // === STRETCHES & MOBILITY ===
        ExerciseCatalogEntity(
            id = "stretch_chest_shoulder",
            nameAr = "استرتش صدر وأكتاف (Chest & Shoulder Stretch)",
            muscleGroupAr = "استرتشات ومرونة",
            altGroup = "stretch_upper",
            equipmentAr = "عمود أو جدار / بدون أدوات",
            difficultyAr = "مبتدئ",
            illustrationKey = "push",
            stepsJoined = "ضع ساعدك على حافة باب أو عمود بمستوى الكتف مع ثنية 90 درجة.||لف جذعك ببطء للاتجاه المعاكس حتى تشعر بتمدد مريح في الصدر والكتف الأمامي.||اثبت 25–30 ثانية لكل جهة مع تنفس عميق وهادئ.",
            postureJoined = "حافظ على الكتف منخفضًا واستقامة الظهر.||لا تضغط بقوة لدرجة الألم، فقط شد مريح.",
            mistakesJoined = "الارتداد أو الحركة السريعة أثناء الإطالة.||رفع الكتف نحو الأذن."
        ),
        ExerciseCatalogEntity(
            id = "stretch_lats_back",
            nameAr = "استرتش ظهر ومجنص (Child's Pose Lat Stretch)",
            muscleGroupAr = "استرتشات ومرونة",
            altGroup = "stretch_back",
            equipmentAr = "مات تمرين",
            difficultyAr = "مبتدئ",
            illustrationKey = "pull",
            stepsJoined = "اجثُ على ركبتيك وأعد مقعدتك للخلف تجاه الكعبين.||مد ذراعيك للأمام بعيدًا فوق الأرض وأنزل صدرك برفق.||اثبت 30–40 ثانية مع أخذ نفس عميق لتمديد عضلات الظهر والمجنص.",
            postureJoined = "الرقبة مسترخية والجبهة قريبة من المات.||يمكنك تحريك اليدين قليلاً لليمين أو اليسار لعزل كل جانب.",
            mistakesJoined = "حبس النفس أو شد عضلات الرقبة أثناء الثبات."
        ),
        ExerciseCatalogEntity(
            id = "stretch_lower_back",
            nameAr = "استرتش قطنية وعمود فقري (Cat-Cow Stretch)",
            muscleGroupAr = "استرتشات ومرونة",
            altGroup = "stretch_back",
            equipmentAr = "مات تمرين",
            difficultyAr = "مبتدئ",
            illustrationKey = "pull",
            stepsJoined = "اتخذ وضع الأربع (اليدان أسفل الكتفين والركبتان أسفل الحوض).||مع الزفير، قوّس ظهرك لأعلى كالقوس واسحب البطن للداخل.||مع الشهيق، أنزل البطن برفق وارفع صدرك ورأسك للأمام.||كرر ببطء لمدة 10–12 مرة لإراحة القطنية بعد السحب.",
            postureJoined = "تحرك من كامل العمود الفقري بسلاسة وبدون ألم.||اجعل الكوعين مفرودين دون قفل حاد.",
            mistakesJoined = "تنفيذ الحركة بسرعة أو ضغط عنيف على أسفل الظهر."
        ),
        ExerciseCatalogEntity(
            id = "stretch_hamstring_hip",
            nameAr = "استرتش خلفيات وأسفل الظهر (Seated Hamstring Stretch)",
            muscleGroupAr = "استرتشات ومرونة",
            altGroup = "stretch_legs",
            equipmentAr = "مات تمرين",
            difficultyAr = "مبتدئ",
            illustrationKey = "legs",
            stepsJoined = "اجلس على المات ومد ساقيك للأمام مع استقامة الظهر.||انحنِ للأمام من مفصل الحوض (وليس بتقويس الظهر) باتجاه أصابع القدمين.||اثبت 30 ثانية عند نقطة شد لطيف في الخلفيات.",
            postureJoined = "الركبة ممدودة أو بها ثنية خفيفة جدًا إن كانت العضلة مشدودة.||تنفس بعمق لزيادة المرونة.",
            mistakesJoined = "تقويس الظهر بشدة للوصول للقدمين بالقوة."
        ),
        ExerciseCatalogEntity(
            id = "stretch_quad_calf",
            nameAr = "استرتش أفخاذ أمامية وسمانة (Quad & Calf Stretch)",
            muscleGroupAr = "استرتشات ومرونة",
            altGroup = "stretch_legs",
            equipmentAr = "جدار للتوازن / بدون أدوات",
            difficultyAr = "مبتدئ",
            illustrationKey = "legs",
            stepsJoined = "قف باستقامة واستند بيدك على جدار للتوازن.||امسك مشط القدم الأخرى بيدك واسحب الكعب برفق نحو الجلوتس.||اثبت 30 ثانية لكل رجل ثم بدّل لاسترتش السمانة بدفع الكعب الخلفي للأرض.",
            postureJoined = "حافظ على الركبتين متجاورتين دون إبعاد الركبة المثنية للجانب.||الصدر مرفوع والبطن مشدود.",
            mistakesJoined = "تقويس أسفل الظهر أثناء سحب القدم."
        ),
        ExerciseCatalogEntity(
            id = "stretch_neck_traps",
            nameAr = "استرتش رقبة وترابيس (Neck & Trap Release)",
            muscleGroupAr = "استرتشات ومرونة",
            altGroup = "stretch_upper",
            equipmentAr = "بدون أدوات",
            difficultyAr = "مبتدئ",
            illustrationKey = "pull",
            stepsJoined = "قف أو اجلس باستقامة وأنزل الكتفين للأسفل.||أمِل رأسك برفق نحو الكتف الأيمن وضع يدك اليمنى بخفة للمساعدة.||اثبت 25 ثانية لكل جهة لتفكيك شد الرقبة والترابيس بعد تمرين الظهر.",
            postureJoined = "اليد الأخرى ممدودة للأسفل لزيادة التمدد اللطيف.||تنفس بهدوء وتجنب أي ضغط مفاجئ.",
            mistakesJoined = "سحب الرأس بقوة زائدة أو لف الرقبة بعنف."
        ),
        // === EXTRA GYM MACHINES, FREE WEIGHTS & STRETCHES (+18 -> 63 Total) ===
        ExerciseCatalogEntity(
            id = "decline_chest_press",
            nameAr = "دفع صدر سفلي على الجهاز (Decline Chest Press)",
            muscleGroupAr = "الصدر",
            altGroup = "chest_mid",
            equipmentAr = "جهاز Decline Chest Press",
            difficultyAr = "مبتدئ",
            illustrationKey = "push",
            stepsJoined = "اضبط المقعد بحيث تتجه المقابض نحو أسفل الصدر.||اسند ظهرك بالكامل وأمسك المقابض بقبضة متوازنة.||ادفع للأمام والأسفل قليلاً دون قفل الكوعين تمامًا.||ارجع ببطء وتحكم حتى تشعر بتمدد أسفل الصدر.",
            postureJoined = "لوحا الكتف مضمومان ضد المسند.||الرسغان مستقيمَان طوال الحركة.",
            mistakesJoined = "رفع الكتفين للأعلى نحو الأذنين.||ارتداد الأوزان بسرعة في نهاية الرجوع."
        ),
        ExerciseCatalogEntity(
            id = "incline_db_fly",
            nameAr = "تفتيح صدر علوي بالدمبل (Incline Dumbbell Fly)",
            muscleGroupAr = "الصدر العلوي",
            altGroup = "chest_upper",
            equipmentAr = "دمبل + بنش مائل",
            difficultyAr = "متوسط",
            illustrationKey = "push",
            stepsJoined = "اضبط البنش على زاوية 30 درجة واستلقِ مع دمبلين فوق الصدر العلوي.||حافظ على ثنية خفيفة وثابتة في الكوعين.||افتح ذراعيك للجانبين ببطء حتى تشعر بتمدد مريح للصدر.||اضمم ذراعيك في قوس واسع أعلى الصدر مع عصر العضلة.",
            postureJoined = "الكتفان ثابتان ضد البنش والقدمان على الأرض.||زاوية الكوع ثابتة لا تتغير طوال العدة.",
            mistakesJoined = "النزول بالدمبلين أقل من مستوى الكتف وإجهاد المفصل.||استخدام وزن ثقيل يحول الحركة إلى ضغط."
        ),
        ExerciseCatalogEntity(
            id = "arnold_press",
            nameAr = "دفع أرنولد للكتف بالدمبل (Arnold Press)",
            muscleGroupAr = "الأكتاف",
            altGroup = "shoulder_press",
            equipmentAr = "دمبل + كرسي بمسند عمودي",
            difficultyAr = "متوسط",
            illustrationKey = "push",
            stepsJoined = "ابدأ والدمبلز أمام وجهك وراحة اليدين متجهة نحوك.||ادفع للأعلى مع تدوير المعصمين تدريجيًا لتتجه راحتا اليدين للأمام في القمة.||انزل ببطء مع عكس الدوران للعودة لوضع البداية.",
            postureJoined = "الظهر ملتصق بالمسند والبطن مشدود.||حركة سلسة بدون مرجحة.",
            mistakesJoined = "تقويس أسفل الظهر عند القمة.||تدوير الرسغ بعنف وبسرعة."
        ),
        ExerciseCatalogEntity(
            id = "upright_row_cable",
            nameAr = "سحب كتف عمودي بالكابل (Cable Upright Row)",
            muscleGroupAr = "الكتف الجانبي",
            altGroup = "shoulder_side",
            equipmentAr = "كابل سفلي + بار مستقيم أو حبل",
            difficultyAr = "متوسط",
            illustrationKey = "push",
            stepsJoined = "قف أمام البكرة السفلية وأمسك البار بقبضة بعرض الكتفين تقريبًا.||ارفع الكوعين للخارج وللأعلى حتى مستوى أعلى الصدر فقط.||انزل ببطء وتحكم للوضع السفلي.",
            postureJoined = "الظهر مستقيم والكتفان للخلف.||الكوعان يقودان الحركة أعلى من اليدين.",
            mistakesJoined = "سحب البار أعلى من مستوى الكتف مما يضغط على المفصل.||قبضة ضيقة جدًا تؤلم الرسغين."
        ),
        ExerciseCatalogEntity(
            id = "close_grip_bench",
            nameAr = "بنش قبضة ضيقة للترايسبس (Close-Grip Press)",
            muscleGroupAr = "الترايسبس",
            altGroup = "triceps",
            equipmentAr = "بار أو جهاز سميث + بنش مستوي",
            difficultyAr = "متوسط",
            illustrationKey = "push",
            stepsJoined = "أمسك البار بعرض الكتفين أو أضيق قليلاً.||انزل بالبار ببطء تجاه أسفل الصدر مع إبقاء الكوعين قريبين من جسمك.||ادفع للأعلى مع عصر عضلة الترايسبس.",
            postureJoined = "المرفقان محاذيان للجذع وليسا مفتوحين للخارج.||القدمان ثابتتان على الأرض.",
            mistakesJoined = "قبضة ضيقة جدًا تسبب ألمًا في الرسغ.||فتح الكوعين للخارج مما يقلل عمل الترايسبس."
        ),
        ExerciseCatalogEntity(
            id = "tricep_kickback_db",
            nameAr = "ترايسبس كيك باك بالدمبل (Dumbbell Kickback)",
            muscleGroupAr = "الترايسبس",
            altGroup = "triceps",
            equipmentAr = "دمبل خفيف + بنش",
            difficultyAr = "مبتدئ",
            illustrationKey = "push",
            stepsJoined = "ارتكز بيدك وركبتك على البنش واجعل جذعك شبه أفقي.||ارفع كوع اليد الأخرى لمحاذاة ظهرك وثبّته تمامًا.||افرد ساعدك للخلف حتى يستقيم الذراع واعصر الترايسبس ثانية.||ارجع ببطء لزاوية 90 درجة.",
            postureJoined = "الكوع ثابت في مكانه لا يهبط أثناء العدة.||الرقبة محايدة.",
            mistakesJoined = "تأرجح الذراع بالزخم باستخدام وزن ثقيل."
        ),
        ExerciseCatalogEntity(
            id = "neutral_lat_pulldown",
            nameAr = "سحب عالي مقبض ضيق متوازي (Close-Grip Pulldown)",
            muscleGroupAr = "الظهر",
            altGroup = "back_vertical",
            equipmentAr = "جهاز Lat Pulldown + مقبض V",
            difficultyAr = "مبتدئ",
            illustrationKey = "pull",
            stepsJoined = "ثبّت فخذيك تحت الوسادة وأمسك المقبض المتوازي V.||اسحب المقبض للأسفل نحو أعلى الصدر مع دفع الكوعين للأمام وللأسفل.||اعصر عضلات المجنص السفلية ثم اصعد ببطء لتمديد الظهر.",
            postureJoined = "صدر مرفوع وميل بسيط جدًا للخلف.||لا ترفع الكتفين نحو الأذنين في الأعلى.",
            mistakesJoined = "المرجحة العنيفة بالجذع للخلف.||سحب الوزن بالذراعين فقط."
        ),
        ExerciseCatalogEntity(
            id = "straight_arm_pulldown",
            nameAr = "سحب مجنص ذراع مفرودة (Straight-Arm Pulldown)",
            muscleGroupAr = "الظهر",
            altGroup = "back_vertical",
            equipmentAr = "كابل علوي + مسطرة أو حبل",
            difficultyAr = "مبتدئ",
            illustrationKey = "pull",
            stepsJoined = "قف أمام البكرة العلوية وتراجع خطوة مع ميل خفيف للأمام.||حافظ على ثنية خفيفة جدًا في الكوعين واضغط البار للأسفل نحو فخذيك.||اشعر بعصر قوي في المجنص ثم اصعد ببطء لمستوى الرأس.",
            postureJoined = "ثبات كامل في الجذع وأسفل الظهر.||المفصل المتحرك هو الكتف فقط.",
            mistakesJoined = "ثني الكوعين وتحويل التمرين إلى دفع ترايسبس.||تقويس الظهر للأمام."
        ),
        ExerciseCatalogEntity(
            id = "barbell_bent_row",
            nameAr = "تجديف ظهر بالبار (Bent-Over Barbell Row)",
            muscleGroupAr = "منتصف الظهر",
            altGroup = "back_horizontal",
            equipmentAr = "بار أوليمبي",
            difficultyAr = "متوسط",
            illustrationKey = "pull",
            stepsJoined = "قف ممسكًا بالبار وامِل بجذعك للأمام بظهر مستقيم (45 درجة).||اسحب البار نحو أعلى البطن مع ضم لوحي الكتف للخلف.||انزل بالبار ببطء وتحكم دون تقويس أسفل الظهر.",
            postureJoined = "شد البطن والعمود الفقري محايد تمامًا.||الركبتان مثنيتان خفيفًا للتوازن.",
            mistakesJoined = "تقويس القطنية أو استخدام هز الظهر لرفع الوزن."
        ),
        ExerciseCatalogEntity(
            id = "cable_shrug",
            nameAr = "ترابيس بالدمبل أو الكابل (Shrugs)",
            muscleGroupAr = "الكتف الخلفي",
            altGroup = "rear_delt",
            equipmentAr = "دمبل أو كابل سفلي",
            difficultyAr = "مبتدئ",
            illustrationKey = "pull",
            stepsJoined = "قف مستقيمًا وأمسك الوزن بجانبي جسمك وذراعيك مفرودتين.||ارفع كتفيك عموديًا نحو أذنيك واعصر الترابيس ثانية.||انزل ببطء لتمديد العضلة دون تدوير الكتفين.",
            postureJoined = "الرقبة مريحة والنظر للأمام.||الحركة عمودية للأعلى والأسفل فقط.",
            mistakesJoined = "تدوير الكتفين بدائرة (غير مفيد ويجهد المفصل)."
        ),
        ExerciseCatalogEntity(
            id = "ez_bar_curl",
            nameAr = "بايسبس بالبار المتعرج (EZ-Bar Curl)",
            muscleGroupAr = "البايسبس",
            altGroup = "biceps",
            equipmentAr = "بار متعرج EZ",
            difficultyAr = "مبتدئ",
            illustrationKey = "pull",
            stepsJoined = "أمسك البار المتعرج عند الزاوية المريحة للرسغين.||ثبّت المرفقين بجانبي جسمك وارفع البار حتى أعلى الصدر.||انزل ببطء لمدة 2-3 ثوانٍ مع فرد شبه كامل للذراع.",
            postureJoined = "ثبات الظهر والبطن طوال الحركة.",
            mistakesJoined = "تأرجح الجسم للخلف لدفع البار."
        ),
        ExerciseCatalogEntity(
            id = "concentration_curl",
            nameAr = "بايسبس تركيز بالدمبل (Concentration Curl)",
            muscleGroupAr = "البايسبس",
            altGroup = "biceps",
            equipmentAr = "دمبل + مقعد",
            difficultyAr = "مبتدئ",
            illustrationKey = "pull",
            stepsJoined = "اجلس على البنش وافتح ساقيك وثبّت كوعك على السطح الداخلي للفخذ.||ارفع الدمبل ببطء نحو كتفك واعصر البايسبس في القمة.||انزل بتحكم كامل قبل تكرار اليد الأخرى.",
            postureJoined = "العضد ملاصق للفخذ وممنوع يتحرك.||الحركة معزولة من الكوع فقط.",
            mistakesJoined = "رفع الكتف أو استخدام ميل الظهر للمساعدة."
        ),
        ExerciseCatalogEntity(
            id = "bulgarian_split_squat",
            nameAr = "اسكوات بلغاري بالدمبل (Bulgarian Split Squat)",
            muscleGroupAr = "الأفخاذ الأمامية",
            altGroup = "quads",
            equipmentAr = "دمبل + بنش",
            difficultyAr = "متوسط",
            illustrationKey = "legs",
            stepsJoined = "ضع مشط القدم الخلفية فوق بنش خلفك وتقدم بالأمامية.||انزل بالورك للأسفل ببطء مع إبقاء الركبة الأمامية بمحاذات الأصابع.||ادفع بقدمك الأمامية كاملة للصعود بثبات.",
            postureJoined = "صدر مرفوع وجذع مائل قليلاً للأمام للتوازن.||شد البطن طوال العدة.",
            mistakesJoined = "الارتكاز على القدم الخلفية بدل الأمامية.||ميل الركبة للداخل."
        ),
        ExerciseCatalogEntity(
            id = "walking_lunges",
            nameAr = "طعن بالدمبل (Dumbbell Lunges)",
            muscleGroupAr = "الأفخاذ الأمامية",
            altGroup = "quads",
            equipmentAr = "دمبل",
            difficultyAr = "متوسط",
            illustrationKey = "legs",
            stepsJoined = "احمل دمبلين بجانبك وتقدم خطوة واسعة للأمام.||انزل حتى تقترب الركبة الخلفية من الأرض دون ضربها.||ادفع بكعب القدم الأمامية للوقوف أو التقدم للخطوة التالية.",
            postureJoined = "الظهر مستقيم والنظر للأمام.||خطوات متوازنة بعرض الحوض.",
            mistakesJoined = "المشي على خط واحد مما يفقدك التوازن."
        ),
        ExerciseCatalogEntity(
            id = "hip_adductor_machine",
            nameAr = "مقعدة داخلي أرجل (Hip Adductor Machine)",
            muscleGroupAr = "الأفخاذ الخلفية",
            altGroup = "hamstrings",
            equipmentAr = "جهاز Hip Adductor",
            difficultyAr = "مبتدئ",
            illustrationKey = "legs",
            stepsJoined = "اجلس على الجهاز وضع الوسادتين على السطح الداخلي للركبتين.||اضمم فخذيك معًا بسلاسة واعصر العضلات الداخلية ثانية.||افتح ببطء وتحكم دون ارتداد الأوزان.",
            postureJoined = "الظهر مستند بالكامل للوسادة والقدمان مرتاحتان.",
            mistakesJoined = "الفتح الواسع المفاجئ بوزن ثقيل يسبب شدًا عضليًا."
        ),
        ExerciseCatalogEntity(
            id = "seated_calf_raise",
            nameAr = "سمانة جالس على الجهاز (Seated Calf Raise)",
            muscleGroupAr = "السمانة",
            altGroup = "calves",
            equipmentAr = "جهاز Seated Calf Raise",
            difficultyAr = "مبتدئ",
            illustrationKey = "legs",
            stepsJoined = "اجلس وثبّت الوسادة فوق ركبتيك ومقدمة قدميك على الحافة.||انزل بالكعبين للأسفل ببطء لتمديد السمانة ثانيتين.||ادفع لأعلى على أمشاط القدمين واعصر العضلة ثانية.",
            postureJoined = "الظهر مستقيم والحركة كاملة بدون نط.",
            mistakesJoined = "نصف مدى حركي سريع دون تمدد كامل بالأسفل."
        ),
        ExerciseCatalogEntity(
            id = "stretch_triceps_overhead",
            nameAr = "استرتش ترايسبس وكتف فوق الرأس (Overhead Tricep Stretch)",
            muscleGroupAr = "استرتشات ومرونة",
            altGroup = "stretch_upper",
            equipmentAr = "بدون أدوات",
            difficultyAr = "مبتدئ",
            illustrationKey = "push",
            stepsJoined = "ارفع ذراعك اليمنى للأعلى واثنِ الكوع ليلمس الكف أعلى الظهر.||امسك الكوع برفق باليد الأخرى واسحبه بلطف نحو الرأس.||اثبت 25–30 ثانية ثم بدّل للذراع الأخرى.",
            postureJoined = "الظهر مستقيم والرأس غير مائل للأمام.",
            mistakesJoined = "دفع الرأس للأمام أو الضغط بعنف على مفصل الكتف."
        ),
        ExerciseCatalogEntity(
            id = "stretch_glute_figure4",
            nameAr = "استرتش جلوتس وورك شكل 4 (Figure-4 Glute Stretch)",
            muscleGroupAr = "استرتشات ومرونة",
            altGroup = "stretch_legs",
            equipmentAr = "مات تمرين",
            difficultyAr = "مبتدئ",
            illustrationKey = "legs",
            stepsJoined = "استلقِ على ظهرك واثنِ ركبتيك مع وضع كاحل رجل فوق ركبة الأخرى.||أمسك خلف الفخذ واسحب ساقيك برفق نحو صدرك حتى تشعر بشد الجلوتس.||اثبت 30 ثانية لكل جانب مع تنفس هادئ.",
            postureJoined = "الكتفان والرأس مرتاحان على المات.",
            mistakesJoined = "شد الرقبة للأعلى أو حبس النفس."
        ),
        // === DAY-SPECIFIC TARGETED STRETCHES (PUSH / ABS) ===
        ExerciseCatalogEntity(
            id = "stretch_cobra_abs",
            nameAr = "استرتش الكوبرا لعضلات البطن (Cobra Abs Stretch)",
            muscleGroupAr = "استرتشات الدفع والبطن",
            altGroup = "stretch_push",
            equipmentAr = "مات تمرين",
            difficultyAr = "مبتدئ",
            illustrationKey = "push",
            stepsJoined = "استلقِ على بطنك وضع كفيك أسفل كتفيك ومُد ساقيك للخلف.||ادفع صدرك للأعلى ببطء مع إبقاء الحوض ملامسًا للمات.||اشعر بتمدد مريح في عضلات البطن وأمام الجسم واثبت 30 ثانية مع تنفس عميق.",
            postureJoined = "الكتفان منخفضان بعيدًا عن الأذنين.||الحوض ثابت على المات دون رفع زائد.",
            mistakesJoined = "الضغط بعنف على أسفل الظهر أو إمالة الرأس للخلف بشكل مبالغ فيه."
        ),
        ExerciseCatalogEntity(
            id = "stretch_cross_body_shoulder",
            nameAr = "استرتش الكتف الجانبي والخلفي (Cross-Body Shoulder)",
            muscleGroupAr = "استرتشات الدفع والبطن",
            altGroup = "stretch_push",
            equipmentAr = "بدون أدوات",
            difficultyAr = "مبتدئ",
            illustrationKey = "push",
            stepsJoined = "اقف باستقامة ومُد ذراعك اليمنى أمام صدرك نحو الجهة اليسرى.||امسك الساعد برفق باليد الأخرى واسحبه نحو صدرك لتمديد الكتف.||اثبت 25–30 ثانية لكل كتف مع تنفس هادئ.",
            postureJoined = "حافظ على انخفاض الكتف بعيدًا عن الأذن.||لا تُدر جذعك أثناء السحب.",
            mistakesJoined = "الضغط مباشرة على مفصل الكوع أو رفع الكتف للأعلى."
        ),
        ExerciseCatalogEntity(
            id = "stretch_wrist_forearm",
            nameAr = "استرتش الرسغ والساعد بعد الدفع (Wrist Flexor Stretch)",
            muscleGroupAr = "استرتشات الدفع والبطن",
            altGroup = "stretch_push",
            equipmentAr = "بدون أدوات",
            difficultyAr = "مبتدئ",
            illustrationKey = "push",
            stepsJoined = "مُد ذراعك أمامك وكفك للأمام والأصابع متجهة للأسفل.||امسك أصابعك باليد الأخرى واسحبها برفق نحو جسمك حتى تشعر بشد الساعد.||اثبت 20–25 ثانية لكل يد ثم اعكس الاتجاه لراحة المعصم.",
            postureJoined = "الكوع مفرود والكتف مسترخٍ تمامًا.",
            mistakesJoined = "السحب المفاجئ أو القوي على الأصابع."
        ),
        // === DAY-SPECIFIC TARGETED STRETCHES (PULL / LOWER BACK) ===
        ExerciseCatalogEntity(
            id = "stretch_biceps_wall",
            nameAr = "استرتش البايسبس على الجدار (Wall Biceps Stretch)",
            muscleGroupAr = "استرتشات السحب والقطنية",
            altGroup = "stretch_pull",
            equipmentAr = "جدار أو عمود",
            difficultyAr = "مبتدئ",
            illustrationKey = "pull",
            stepsJoined = "ضع كف يدك مسطحًا على الجدار خلفك بذراع مفرودة في مستوى الكتف.||أدر صدرك وجسمك تدريجيًا بعيدًا عن الجدار لشد عضلة البايسبس والصدر الأمامي.||اثبت 25–30 ثانية لكل ذراع.",
            postureJoined = "الذراع مفرودة ومستوى الكف ثابت مع الكتف.||الرقبة مسترخية والنظر للأمام.",
            mistakesJoined = "رفع الكتف للأعلى أو الالتواء السريع."
        ),
        ExerciseCatalogEntity(
            id = "stretch_mid_back_hug",
            nameAr = "استرتش وسط الظهر ولوحي الكتف (Mid-Back Hug Stretch)",
            muscleGroupAr = "استرتشات السحب والقطنية",
            altGroup = "stretch_pull",
            equipmentAr = "بدون أدوات",
            difficultyAr = "مبتدئ",
            illustrationKey = "pull",
            stepsJoined = "اشبك أصابعك أمام صدرك أو عانق كتفيك بذراعيك معًا.||ادفع يديك للأمام وقوّس أعلى ظهرك برفق لتفكيك الشد بين لوحي الكتف.||اثبت 30 ثانية مع تنفس عميق يفتح القفص الصدري.",
            postureJoined = "الحوض ثابت والشد مركّز في منتصف وأعلى الظهر فقط.",
            mistakesJoined = "حبس النفس أو تقويس القطنية للأسفل."
        ),
        ExerciseCatalogEntity(
            id = "stretch_spine_twist",
            nameAr = "استرتش التفاف العمود الفقري (Supine Spinal Twist)",
            muscleGroupAr = "استرتشات السحب والقطنية",
            altGroup = "stretch_pull",
            equipmentAr = "مات تمرين",
            difficultyAr = "مبتدئ",
            illustrationKey = "pull",
            stepsJoined = "استلقِ على ظهرك وافرد ذراعيك على الجانبين مثل حرف T.||اثنِ ركبتيك واسقطهما برفق لجانب واحد بينما يبقى كتفاك ملتصقين بالمات.||اثبت 30 ثانية لكل جانب لتخفيف ضغط القطنية والظهر.",
            postureJoined = "الكتفان مفرودان على المات والرأس ينظر عكس الركبتين.",
            mistakesJoined = "رفع الكتف المعاكس عن الأرض أثناء اللف."
        ),
        // === DAY-SPECIFIC TARGETED STRETCHES (LEGS / PLANK) ===
        ExerciseCatalogEntity(
            id = "stretch_hip_flexor_lunge",
            nameAr = "استرتش مثنيات الورك والحوض (Kneeling Hip Flexor)",
            muscleGroupAr = "استرتشات الرجل والورك",
            altGroup = "stretch_legs",
            equipmentAr = "مات تمرين",
            difficultyAr = "مبتدئ",
            illustrationKey = "legs",
            stepsJoined = "انزل بوضع طعن على ركبة واحدة فوق المات مع تقديم القدم الأخرى بزاوية 90 درجة.||شد عضلة الجلوتس الخلفية وادفع الحوض للأمام برفق مع إبقاء الظهر مستقيمًا.||اثبت 30 ثانية لكل جانب لراحة الورك والقطنية.",
            postureJoined = "الظهر عمودي والبطن مشدود لتجنب تقويس القطنية.",
            mistakesJoined = "تقويس أسفل الظهر بدل دفع الحوض للأمام."
        ),
        ExerciseCatalogEntity(
            id = "stretch_calf_wall",
            nameAr = "استرتش السمانة على الجدار (Wall Calf Stretch)",
            muscleGroupAr = "استرتشات الرجل والورك",
            altGroup = "stretch_legs",
            equipmentAr = "جدار",
            difficultyAr = "مبتدئ",
            illustrationKey = "legs",
            stepsJoined = "قف أمام الجدار وضع يديك عليه وتراجع بإحدى ساقيك للخلف مستقيمة.||اضغط كعب القدم الخلفية جيدًا على الأرض مع ثني الركبة الأمامية للأمام.||اثبت 30 ثانية لكل رجل ثم كرر بثنية بسيطة للركبة الخلفية لتمديد العضلة العميقة.",
            postureJoined = "قدماك متوازيتان للأمام وليستا مائلتين للخارج.",
            mistakesJoined = "رفع الكعب الخلفي عن الأرض."
        ),
        ExerciseCatalogEntity(
            id = "stretch_adductor_butterfly",
            nameAr = "استرتش داخلي الأفخاذ — الفراشة (Butterfly Adductor)",
            muscleGroupAr = "استرتشات الرجل والورك",
            altGroup = "stretch_legs",
            equipmentAr = "مات تمرين",
            difficultyAr = "مبتدئ",
            illustrationKey = "legs",
            stepsJoined = "اجلس على المات واجمع باطني قدميك معًا واسحبهما برفق نحو جسمك.||امسك كاحليك واسمح لركبتيك بالهبوط تدريجيًا للجانبين بمساعدة خفيفة من الكوعين.||اثبت 30–35 ثانية بظهر مستقيم وتنفس هادئ.",
            postureJoined = "حافظ على استقامة الظهر وصدر مفتوح للأمام.",
            mistakesJoined = "هز الركبتين بسرعة للأعلى والأسفل (الارتداد قد يؤذي العضلة)."
        )
    )

    /**
     * Free Exercise DB image-folder mapping.
     *
     * The local Room entity is intentionally unchanged: keeping image metadata here avoids
     * a database schema migration while covering both the main and supplemental seed catalogs.
     */
    private const val FREE_EXERCISE_DB_IMAGES_BASE_URL =
        "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises"

    val freeExerciseDbExerciseSlugs = mapOf(
        "chest_press_machine" to "Leverage_Chest_Press",
        "dumbbell_bench_press" to "Dumbbell_Bench_Press",
        "incline_chest_press" to "Incline_Dumbbell_Press",
        "pec_deck_fly" to "Butterfly",
        "cable_crossover" to "Cable_Crossover",
        "shoulder_press_machine" to "Machine_Shoulder_Military_Press",
        "dumbbell_shoulder_press" to "Dumbbell_Shoulder_Press",
        "lateral_raise_dumbbell" to "Side_Lateral_Raise",
        "lateral_raise_cable" to "Cable_Seated_Lateral_Raise",
        "tricep_pushdown" to "Triceps_Pushdown_-_Rope_Attachment",
        "overhead_tricep_cable" to "Cable_Rope_Overhead_Triceps_Extension",
        "lat_pulldown" to "Wide-Grip_Lat_Pulldown",
        "assisted_pullup" to "Band_Assisted_Pull-Up",
        "seated_cable_row" to "Seated_Cable_Rows",
        "chest_supported_row" to "Leverage_Iso_Row",
        "face_pull" to "Face_Pull",
        "reverse_pec_deck" to "Reverse_Machine_Flyes",
        "dumbbell_bicep_curl" to "Dumbbell_Bicep_Curl",
        "cable_bicep_curl" to "Standing_Biceps_Cable_Curl",
        "leg_press" to "Leg_Press",
        "goblet_squat" to "Goblet_Squat",
        "leg_extension" to "Leg_Extensions",
        "seated_leg_curl" to "Seated_Leg_Curl",
        "romanian_deadlift_db" to "Romanian_Deadlift",
        "calf_raise_machine" to "Smith_Machine_Calf_Raise",
        "cable_crunch" to "Cable_Crunch",
        "barbell_bench_press" to "Barbell_Bench_Press_-_Medium_Grip",
        "smith_incline_press" to "Smith_Machine_Incline_Bench_Press",
        "chest_dip_machine" to "Dips_-_Chest_Version",
        "lateral_raise_machine" to "Side_Lateral_Raise",
        "cable_front_raise" to "Front_Cable_Raise",
        "tricep_dip_machine" to "Dip_Machine",
        "ez_skull_crusher" to "EZ-Bar_Skullcrusher",
        "tbar_row_machine" to "Lying_T-Bar_Row",
        "single_arm_db_row" to "One-Arm_Dumbbell_Row",
        "back_extension" to "Hyperextensions_Back_Extensions",
        "preacher_curl_machine" to "Machine_Preacher_Curls",
        "hammer_curl" to "Hammer_Curls",
        "hack_squat_machine" to "Hack_Squat",
        "smith_squat" to "Smith_Machine_Squat",
        "lying_leg_curl" to "Lying_Leg_Curls",
        "hip_thrust_machine" to "Smith_Machine_Hip_Raise",
        "hip_abductor_machine" to "Thigh_Abductor",
        "ab_crunch_machine" to "Ab_Crunch_Machine",
        "hanging_leg_raise" to "Hanging_Leg_Raise",
        "plank_hold" to "Plank",
        "side_plank" to "Side_Bridge",
        "stretch_chest_shoulder" to "Chest_And_Front_Of_Shoulder_Stretch",
        "stretch_lats_back" to "Childs_Pose",
        "stretch_lower_back" to "Cat_Stretch",
        "stretch_hamstring_hip" to "Seated_Floor_Hamstring_Stretch",
        "stretch_quad_calf" to "All_Fours_Quad_Stretch",
        "stretch_neck_traps" to "Side_Neck_Stretch",
        "decline_chest_press" to "Leverage_Decline_Chest_Press",
        "incline_db_fly" to "Incline_Dumbbell_Flyes",
        "arnold_press" to "Arnold_Dumbbell_Press",
        "upright_row_cable" to "Upright_Cable_Row",
        "close_grip_bench" to "Close-Grip_Barbell_Bench_Press",
        "tricep_kickback_db" to "Tricep_Dumbbell_Kickback",
        "neutral_lat_pulldown" to "Close-Grip_Front_Lat_Pulldown",
        "straight_arm_pulldown" to "Straight-Arm_Pulldown",
        "barbell_bent_row" to "Bent_Over_Barbell_Row",
        "cable_shrug" to "Cable_Shrugs",
        "ez_bar_curl" to "EZ-Bar_Curl",
        "concentration_curl" to "Concentration_Curls",
        "bulgarian_split_squat" to "Split_Squat_with_Dumbbells",
        "walking_lunges" to "Dumbbell_Lunges",
        "hip_adductor_machine" to "Cable_Hip_Adduction",
        "seated_calf_raise" to "Seated_Calf_Raise",
        "stretch_triceps_overhead" to "Overhead_Triceps",
        "stretch_glute_figure4" to "Lying_Glute",
        "stretch_cobra_abs" to "Spinal_Stretch",
        "stretch_cross_body_shoulder" to "Shoulder_Stretch",
        "stretch_wrist_forearm" to "Kneeling_Forearm_Stretch",
        "stretch_biceps_wall" to "Standing_Biceps_Stretch",
        "stretch_mid_back_hug" to "Middle_Back_Stretch",
        "stretch_spine_twist" to "Dancers_Stretch",
        "stretch_hip_flexor_lunge" to "Kneeling_Hip_Flexor",
        "stretch_calf_wall" to "Calf_Stretch_Hands_Against_Wall",
        "stretch_adductor_butterfly" to "Intermediate_Groin_Stretch",
        "barbell_back_squat" to "Barbell_Squat",
        "conventional_deadlift" to "Barbell_Deadlift",
        "barbell_rdl" to "Romanian_Deadlift",
        "pull_up" to "Band_Assisted_Pull-Up",
        "push_up" to "Pushups",
        "parallel_bar_dip" to "Dips_-_Chest_Version",
        "barbell_overhead_press" to "Barbell_Shoulder_Press",
        "glute_bridge" to "Barbell_Glute_Bridge",
        "floor_crunch" to "Crunches",
        "standing_calf_raise_bw" to "Standing_Calf_Raises",
        "dumbbell_shrug" to "Dumbbell_Shrug",
        "bodyweight_squat" to "Bodyweight_Squat"
    )

    /** Returns the verified Free Exercise DB image URL for frame 0 (start) or 1 (end). */
    fun freeExerciseDbImageUrl(exerciseId: String, frame: Int): String? {
        if (frame !in 0..1) return null
        val slug = freeExerciseDbExerciseSlugs[exerciseId] ?: return null
        return "$" + "{FREE_EXERCISE_DB_IMAGES_BASE_URL}/$" + "{slug}/$" + "{frame}.jpg"
    }

    val defaultPlanAssignments = listOf(
        // Day 0: Push A (السبت)
        WorkoutPlanExerciseEntity(dayIndex = 0, exerciseId = "chest_press_machine", orderIndex = 0, targetSets = 3, targetReps = "8-10"),
        WorkoutPlanExerciseEntity(dayIndex = 0, exerciseId = "incline_chest_press", orderIndex = 1, targetSets = 3, targetReps = "10-12"),
        WorkoutPlanExerciseEntity(dayIndex = 0, exerciseId = "shoulder_press_machine", orderIndex = 2, targetSets = 3, targetReps = "10-12"),
        WorkoutPlanExerciseEntity(dayIndex = 0, exerciseId = "lateral_raise_dumbbell", orderIndex = 3, targetSets = 3, targetReps = "12-15"),
        WorkoutPlanExerciseEntity(dayIndex = 0, exerciseId = "tricep_pushdown", orderIndex = 4, targetSets = 3, targetReps = "12-15"),

        // Day 1: Pull A (الأحد)
        WorkoutPlanExerciseEntity(dayIndex = 1, exerciseId = "lat_pulldown", orderIndex = 0, targetSets = 3, targetReps = "8-12"),
        WorkoutPlanExerciseEntity(dayIndex = 1, exerciseId = "seated_cable_row", orderIndex = 1, targetSets = 3, targetReps = "10-12"),
        WorkoutPlanExerciseEntity(dayIndex = 1, exerciseId = "face_pull", orderIndex = 2, targetSets = 3, targetReps = "12-15"),
        WorkoutPlanExerciseEntity(dayIndex = 1, exerciseId = "dumbbell_bicep_curl", orderIndex = 3, targetSets = 3, targetReps = "10-12"),

        // Day 2: Legs A (الاثنين)
        WorkoutPlanExerciseEntity(dayIndex = 2, exerciseId = "leg_press", orderIndex = 0, targetSets = 3, targetReps = "10-12"),
        WorkoutPlanExerciseEntity(dayIndex = 2, exerciseId = "seated_leg_curl", orderIndex = 1, targetSets = 3, targetReps = "10-12"),
        WorkoutPlanExerciseEntity(dayIndex = 2, exerciseId = "leg_extension", orderIndex = 2, targetSets = 3, targetReps = "12-15"),
        WorkoutPlanExerciseEntity(dayIndex = 2, exerciseId = "calf_raise_machine", orderIndex = 3, targetSets = 3, targetReps = "15-20"),
        WorkoutPlanExerciseEntity(dayIndex = 2, exerciseId = "cable_crunch", orderIndex = 4, targetSets = 3, targetReps = "12-15"),

        // Day 3: Push B (الثلاثاء)
        WorkoutPlanExerciseEntity(dayIndex = 3, exerciseId = "incline_chest_press", orderIndex = 0, targetSets = 3, targetReps = "8-12"),
        WorkoutPlanExerciseEntity(dayIndex = 3, exerciseId = "pec_deck_fly", orderIndex = 1, targetSets = 3, targetReps = "12-15"),
        WorkoutPlanExerciseEntity(dayIndex = 3, exerciseId = "dumbbell_shoulder_press", orderIndex = 2, targetSets = 3, targetReps = "10-12"),
        WorkoutPlanExerciseEntity(dayIndex = 3, exerciseId = "lateral_raise_cable", orderIndex = 3, targetSets = 3, targetReps = "12-15"),
        WorkoutPlanExerciseEntity(dayIndex = 3, exerciseId = "overhead_tricep_cable", orderIndex = 4, targetSets = 3, targetReps = "12-15"),

        // Day 4: Pull B (الأربعاء)
        WorkoutPlanExerciseEntity(dayIndex = 4, exerciseId = "assisted_pullup", orderIndex = 0, targetSets = 3, targetReps = "8-12"),
        WorkoutPlanExerciseEntity(dayIndex = 4, exerciseId = "chest_supported_row", orderIndex = 1, targetSets = 3, targetReps = "10-12"),
        WorkoutPlanExerciseEntity(dayIndex = 4, exerciseId = "reverse_pec_deck", orderIndex = 2, targetSets = 3, targetReps = "12-15"),
        WorkoutPlanExerciseEntity(dayIndex = 4, exerciseId = "cable_bicep_curl", orderIndex = 3, targetSets = 3, targetReps = "10-12"),

        // Day 5: Legs B (الخميس)
        WorkoutPlanExerciseEntity(dayIndex = 5, exerciseId = "goblet_squat", orderIndex = 0, targetSets = 3, targetReps = "10-12"),
        WorkoutPlanExerciseEntity(dayIndex = 5, exerciseId = "romanian_deadlift_db", orderIndex = 1, targetSets = 3, targetReps = "10-12"),
        WorkoutPlanExerciseEntity(dayIndex = 5, exerciseId = "leg_extension", orderIndex = 2, targetSets = 3, targetReps = "12-15"),
        WorkoutPlanExerciseEntity(dayIndex = 5, exerciseId = "calf_raise_machine", orderIndex = 3, targetSets = 3, targetReps = "15-20"),
        WorkoutPlanExerciseEntity(dayIndex = 5, exerciseId = "cable_crunch", orderIndex = 4, targetSets = 3, targetReps = "12-15")
    )

    val twoOnOneOffAssignments = listOf(
        // Day 0: دفع وبطن + استرتشات الدفع والبطن المخصصة (5 استرتشات)
        WorkoutPlanExerciseEntity(dayIndex = 0, exerciseId = "chest_press_machine", orderIndex = 0, targetSets = 3, targetReps = "8-10"),
        WorkoutPlanExerciseEntity(dayIndex = 0, exerciseId = "incline_chest_press", orderIndex = 1, targetSets = 3, targetReps = "10-12"),
        WorkoutPlanExerciseEntity(dayIndex = 0, exerciseId = "shoulder_press_machine", orderIndex = 2, targetSets = 3, targetReps = "10-12"),
        WorkoutPlanExerciseEntity(dayIndex = 0, exerciseId = "lateral_raise_dumbbell", orderIndex = 3, targetSets = 3, targetReps = "12-15"),
        WorkoutPlanExerciseEntity(dayIndex = 0, exerciseId = "tricep_pushdown", orderIndex = 4, targetSets = 3, targetReps = "12-15"),
        WorkoutPlanExerciseEntity(dayIndex = 0, exerciseId = "cable_crunch", orderIndex = 5, targetSets = 3, targetReps = "12-15"),
        WorkoutPlanExerciseEntity(dayIndex = 0, exerciseId = "stretch_chest_shoulder", orderIndex = 6, targetSets = 2, targetReps = "30ث"),
        WorkoutPlanExerciseEntity(dayIndex = 0, exerciseId = "stretch_cross_body_shoulder", orderIndex = 7, targetSets = 2, targetReps = "30ث"),
        WorkoutPlanExerciseEntity(dayIndex = 0, exerciseId = "stretch_triceps_overhead", orderIndex = 8, targetSets = 2, targetReps = "30ث"),
        WorkoutPlanExerciseEntity(dayIndex = 0, exerciseId = "stretch_wrist_forearm", orderIndex = 9, targetSets = 2, targetReps = "25ث"),
        WorkoutPlanExerciseEntity(dayIndex = 0, exerciseId = "stretch_cobra_abs", orderIndex = 10, targetSets = 2, targetReps = "30ث"),

        // Day 1: سحب وقطنية + استرتشات السحب والقطنية المخصصة (5 استرتشات)
        WorkoutPlanExerciseEntity(dayIndex = 1, exerciseId = "lat_pulldown", orderIndex = 0, targetSets = 3, targetReps = "8-12"),
        WorkoutPlanExerciseEntity(dayIndex = 1, exerciseId = "seated_cable_row", orderIndex = 1, targetSets = 3, targetReps = "10-12"),
        WorkoutPlanExerciseEntity(dayIndex = 1, exerciseId = "face_pull", orderIndex = 2, targetSets = 3, targetReps = "12-15"),
        WorkoutPlanExerciseEntity(dayIndex = 1, exerciseId = "dumbbell_bicep_curl", orderIndex = 3, targetSets = 3, targetReps = "10-12"),
        WorkoutPlanExerciseEntity(dayIndex = 1, exerciseId = "back_extension", orderIndex = 4, targetSets = 3, targetReps = "12-15"),
        WorkoutPlanExerciseEntity(dayIndex = 1, exerciseId = "stretch_lats_back", orderIndex = 5, targetSets = 2, targetReps = "35ث"),
        WorkoutPlanExerciseEntity(dayIndex = 1, exerciseId = "stretch_lower_back", orderIndex = 6, targetSets = 2, targetReps = "30ث"),
        WorkoutPlanExerciseEntity(dayIndex = 1, exerciseId = "stretch_biceps_wall", orderIndex = 7, targetSets = 2, targetReps = "30ث"),
        WorkoutPlanExerciseEntity(dayIndex = 1, exerciseId = "stretch_mid_back_hug", orderIndex = 8, targetSets = 2, targetReps = "30ث"),
        WorkoutPlanExerciseEntity(dayIndex = 1, exerciseId = "stretch_neck_traps", orderIndex = 9, targetSets = 2, targetReps = "25ث"),

        // Day 2: يوم راحة واستشفاء + استرتشات مرونة خفيفة للجسم
        WorkoutPlanExerciseEntity(dayIndex = 2, exerciseId = "stretch_lower_back", orderIndex = 0, targetSets = 2, targetReps = "30ث"),
        WorkoutPlanExerciseEntity(dayIndex = 2, exerciseId = "stretch_spine_twist", orderIndex = 1, targetSets = 2, targetReps = "30ث"),
        WorkoutPlanExerciseEntity(dayIndex = 2, exerciseId = "stretch_chest_shoulder", orderIndex = 2, targetSets = 2, targetReps = "30ث"),
        WorkoutPlanExerciseEntity(dayIndex = 2, exerciseId = "stretch_hip_flexor_lunge", orderIndex = 3, targetSets = 2, targetReps = "30ث"),

        // Day 3: رجل وبلانك + استرتشات الرجل والورك المخصصة (6 استرتشات)
        WorkoutPlanExerciseEntity(dayIndex = 3, exerciseId = "leg_press", orderIndex = 0, targetSets = 3, targetReps = "10-12"),
        WorkoutPlanExerciseEntity(dayIndex = 3, exerciseId = "seated_leg_curl", orderIndex = 1, targetSets = 3, targetReps = "10-12"),
        WorkoutPlanExerciseEntity(dayIndex = 3, exerciseId = "leg_extension", orderIndex = 2, targetSets = 3, targetReps = "12-15"),
        WorkoutPlanExerciseEntity(dayIndex = 3, exerciseId = "calf_raise_machine", orderIndex = 3, targetSets = 3, targetReps = "15-20"),
        WorkoutPlanExerciseEntity(dayIndex = 3, exerciseId = "plank_hold", orderIndex = 4, targetSets = 3, targetReps = "45ث"),
        WorkoutPlanExerciseEntity(dayIndex = 3, exerciseId = "side_plank", orderIndex = 5, targetSets = 2, targetReps = "30ث"),
        WorkoutPlanExerciseEntity(dayIndex = 3, exerciseId = "stretch_quad_calf", orderIndex = 6, targetSets = 2, targetReps = "30ث"),
        WorkoutPlanExerciseEntity(dayIndex = 3, exerciseId = "stretch_hip_flexor_lunge", orderIndex = 7, targetSets = 2, targetReps = "30ث"),
        WorkoutPlanExerciseEntity(dayIndex = 3, exerciseId = "stretch_hamstring_hip", orderIndex = 8, targetSets = 2, targetReps = "30ث"),
        WorkoutPlanExerciseEntity(dayIndex = 3, exerciseId = "stretch_glute_figure4", orderIndex = 9, targetSets = 2, targetReps = "30ث"),
        WorkoutPlanExerciseEntity(dayIndex = 3, exerciseId = "stretch_calf_wall", orderIndex = 10, targetSets = 2, targetReps = "30ث"),
        WorkoutPlanExerciseEntity(dayIndex = 3, exerciseId = "stretch_adductor_butterfly", orderIndex = 11, targetSets = 2, targetReps = "35ث"),


        // Day 5: يوم راحة واستشفاء + استرتشات تفكيك الشد العضلي
        WorkoutPlanExerciseEntity(dayIndex = 5, exerciseId = "stretch_lats_back", orderIndex = 0, targetSets = 2, targetReps = "35ث"),
        WorkoutPlanExerciseEntity(dayIndex = 5, exerciseId = "stretch_spine_twist", orderIndex = 1, targetSets = 2, targetReps = "30ث"),
        WorkoutPlanExerciseEntity(dayIndex = 5, exerciseId = "stretch_glute_figure4", orderIndex = 2, targetSets = 2, targetReps = "30ث"),
        WorkoutPlanExerciseEntity(dayIndex = 5, exerciseId = "stretch_neck_traps", orderIndex = 3, targetSets = 2, targetReps = "25ث"),
        // Day 4: علوي (دفع وسحب) + استرتشات
        WorkoutPlanExerciseEntity(dayIndex = 4, exerciseId = "neutral_lat_pulldown", orderIndex = 0, targetSets = 3, targetReps = "8-12"),
        WorkoutPlanExerciseEntity(dayIndex = 4, exerciseId = "dumbbell_bench_press", orderIndex = 1, targetSets = 3, targetReps = "8-10"),
        WorkoutPlanExerciseEntity(dayIndex = 4, exerciseId = "chest_supported_row", orderIndex = 2, targetSets = 3, targetReps = "10-12"),
        WorkoutPlanExerciseEntity(dayIndex = 4, exerciseId = "lateral_raise_cable", orderIndex = 3, targetSets = 3, targetReps = "12-15"),
        WorkoutPlanExerciseEntity(dayIndex = 4, exerciseId = "preacher_curl_machine", orderIndex = 4, targetSets = 3, targetReps = "10-12"),
        WorkoutPlanExerciseEntity(dayIndex = 4, exerciseId = "overhead_tricep_cable", orderIndex = 5, targetSets = 3, targetReps = "12-15"),
        WorkoutPlanExerciseEntity(dayIndex = 4, exerciseId = "ab_crunch_machine", orderIndex = 6, targetSets = 3, targetReps = "12-15"),
        WorkoutPlanExerciseEntity(dayIndex = 4, exerciseId = "stretch_lats_back", orderIndex = 7, targetSets = 2, targetReps = "35ث"),
        WorkoutPlanExerciseEntity(dayIndex = 4, exerciseId = "stretch_chest_shoulder", orderIndex = 8, targetSets = 2, targetReps = "30ث"),
        WorkoutPlanExerciseEntity(dayIndex = 4, exerciseId = "stretch_triceps_overhead", orderIndex = 9, targetSets = 2, targetReps = "30ث"),
        WorkoutPlanExerciseEntity(dayIndex = 4, exerciseId = "stretch_biceps_wall", orderIndex = 10, targetSets = 2, targetReps = "30ث")
    )

    /** Builds a balanced 7-day plan focusing on user-chosen muscle areas, with optional stretches. */
    fun buildFocusedSchedule(
        focusAreas: Set<com.example.data.model.FocusArea>,
        trainingDaysPerWeek: Int,
        includeStretches: Boolean,
        defaultSets: Int = 3
    ): Pair<List<WorkoutDayEntity>, List<WorkoutPlanExerciseEntity>> {
        val active = focusAreas.ifEmpty {
            setOf(
                com.example.data.model.FocusArea.CHEST,
                com.example.data.model.FocusArea.BACK_LOWER_BACK,
                com.example.data.model.FocusArea.LEGS,
                com.example.data.model.FocusArea.ABS_PLANK
            )
        }
        val count = trainingDaysPerWeek.coerceIn(3, 6)
        val restIndices = when (count) {
            3 -> setOf(1, 3, 5, 6)
            4 -> setOf(2, 5, 6)
            5 -> setOf(2, 5)
            else -> setOf(5)
        }

        val poolPush = mutableListOf("chest_press_machine", "incline_chest_press", "pec_deck_fly", "shoulder_press_machine", "lateral_raise_dumbbell", "tricep_pushdown")
        if (com.example.data.model.FocusArea.CHEST in active) poolPush.add(0, "dumbbell_bench_press")
        if (com.example.data.model.FocusArea.SHOULDERS in active) poolPush.add("lateral_raise_machine")
        if (com.example.data.model.FocusArea.ARMS in active) poolPush.add("tricep_dip_machine")
        if (com.example.data.model.FocusArea.ABS_PLANK in active) poolPush.add("cable_crunch")
        if (includeStretches || com.example.data.model.FocusArea.STRETCHES in active) {
            poolPush.addAll(listOf("stretch_chest_shoulder", "stretch_cross_body_shoulder", "stretch_triceps_overhead", "stretch_cobra_abs"))
        }

        val poolPull = mutableListOf("lat_pulldown", "seated_cable_row", "face_pull", "dumbbell_bicep_curl", "back_extension")
        if (com.example.data.model.FocusArea.BACK_LOWER_BACK in active) poolPull.add(1, "chest_supported_row")
        if (com.example.data.model.FocusArea.ARMS in active) poolPull.add("preacher_curl_machine")
        if (includeStretches || com.example.data.model.FocusArea.STRETCHES in active) {
            poolPull.addAll(listOf("stretch_lats_back", "stretch_lower_back", "stretch_biceps_wall", "stretch_mid_back_hug", "stretch_neck_traps"))
        }

        val poolLegs = mutableListOf("leg_press", "seated_leg_curl", "leg_extension", "calf_raise_machine")
        if (com.example.data.model.FocusArea.LEGS in active) poolLegs.add(1, "hip_thrust_machine")
        if (com.example.data.model.FocusArea.ABS_PLANK in active) {
            poolLegs.add("plank_hold")
            poolLegs.add("side_plank")
        }
        if (includeStretches || com.example.data.model.FocusArea.STRETCHES in active) {
            poolLegs.addAll(listOf("stretch_quad_calf", "stretch_hip_flexor_lunge", "stretch_hamstring_hip", "stretch_glute_figure4", "stretch_calf_wall"))
        }

        val poolAbsFocus = listOf("plank_hold", "side_plank", "cable_crunch", "hanging_leg_raise", "back_extension", "stretch_cobra_abs", "stretch_spine_twist", "stretch_lower_back")
        val dayTemplates = listOf(
            Triple("دفع وبطن", "صدر • أكتاف • ترايسبس" + if (includeStretches) " • استرتشات دفع" else "", poolPush.distinct()),
            Triple("سحب وقطنية", "ظهر • بايسبس • قطنية" + if (includeStretches) " • استرتشات سحب" else "", poolPull.distinct()),
            Triple("أرجل وبلانك", "أفخاذ • خلفيات • سمانة • بلانك" + if (includeStretches) " • استرتشات رجل" else "", poolLegs.distinct()),
            Triple("تركيز خاص", active.joinToString(" • ") { it.muscleHintAr }, (poolAbsFocus + poolPush.take(2)).distinct())
        )

        val safeSets = defaultSets.coerceIn(2, 5)
        val days = mutableListOf<WorkoutDayEntity>()
        val assignments = mutableListOf<WorkoutPlanExerciseEntity>()
        var tIdx = 0
        for (d in 0..6) {
            if (d in restIndices) {
                days.add(WorkoutDayEntity(d, "يوم راحة واستشفاء", "مشي خفيف وإطالات", true))
            } else {
                val (title, focus, exList) = dayTemplates[tIdx % dayTemplates.size]
                tIdx++
                days.add(WorkoutDayEntity(d, title, focus, false))
                exList.take(8).forEachIndexed { idx, exId ->
                    val isHold = exId == "plank_hold" || exId == "side_plank"
                    val isStretch = exId.startsWith("stretch_")
                    assignments.add(
                        WorkoutPlanExerciseEntity(
                            dayIndex = d,
                            exerciseId = exId,
                            orderIndex = idx,
                            targetSets = if (isStretch) 2 else safeSets,
                            targetReps = when {
                                isStretch -> "30ث"
                                isHold -> "45ث"
                                else -> "10-12"
                            }
                        )
                    )
                }
            }
        }
        return days to assignments
    }

    val egyptianPresetFoods = listOf(
        PresetFoodItem("صدور فراخ مشوية", "150 جرام", 248, 46, 0, 5, MealType.LUNCH),
        PresetFoodItem("وراك فراخ مشوية بدون جلد", "150 جرام", 275, 36, 0, 14, MealType.LUNCH),
        PresetFoodItem("شاورما فراخ بيتي خفيفة", "180 جرام", 290, 42, 6, 10, MealType.LUNCH),
        PresetFoodItem("كبدة مشوية", "150 جرام", 262, 39, 7, 8, MealType.LUNCH),
        PresetFoodItem("بيض مسلوق", "3 بيضات كاملة", 234, 19, 2, 16, MealType.BREAKFAST),
        PresetFoodItem("بياض بيض أومليت", "5 بياض + بيضة كاملة", 158, 24, 1, 5, MealType.BREAKFAST),
        PresetFoodItem("جبنة قريش خالية الدسم", "150 جرام", 140, 21, 5, 3, MealType.BREAKFAST),
        PresetFoodItem("فول مدمس بزيت خفيف", "كوب وسط (200 جم)", 240, 14, 34, 5, MealType.BREAKFAST),
        PresetFoodItem("طعمية فرن مشوية", "3 أقراص وسط", 190, 9, 24, 6, MealType.BREAKFAST),
        PresetFoodItem("شوفان بالحليب الخالي", "60 جم + كوب لبن", 310, 15, 48, 6, MealType.BREAKFAST),
        PresetFoodItem("لبن رايب قليل الدسم", "كوب (250 مل)", 125, 9, 12, 4, MealType.SNACK),
        PresetFoodItem("علبة تونة مصفاة بالماء", "140 جرام صافي", 160, 36, 0, 1, MealType.DINNER),
        PresetFoodItem("سردين مشوي أو معلب مصفى", "120 جرام", 215, 29, 0, 11, MealType.DINNER),
        PresetFoodItem("سمك ماكريل مشوي", "180 جرام", 340, 34, 0, 22, MealType.LUNCH),
        PresetFoodItem("سمك بلطي مشوي", "200 جرام", 256, 52, 0, 5, MealType.LUNCH),
        PresetFoodItem("جمبري مشوي", "150 جرام", 150, 31, 1, 2, MealType.LUNCH),
        PresetFoodItem("لحم بقري مشوي قليل الدهن", "150 جرام", 290, 38, 0, 15, MealType.LUNCH),
        PresetFoodItem("كفتة لحم مشوية قليلة الدهن", "150 جرام", 285, 31, 4, 16, MealType.LUNCH),
        PresetFoodItem("لحم مفروم أحمر مطبوخ", "150 جرام", 270, 36, 0, 13, MealType.LUNCH),
        PresetFoodItem("عدس أصفر مطبوخ", "كوب (200 جم)", 230, 18, 40, 1, MealType.LUNCH),
        PresetFoodItem("كشري بيتي خفيف", "طبق وسط (250 جم)", 360, 14, 68, 4, MealType.LUNCH),
        PresetFoodItem("أرز أبيض مطبوخ", "كوب ونص (220 جم)", 286, 6, 62, 1, MealType.LUNCH),
        PresetFoodItem("أرز بسمتي مطبوخ", "كوب ونص (220 جم)", 265, 6, 58, 1, MealType.LUNCH),
        PresetFoodItem("بطاطا حلوة مشوية", "200 جرام", 180, 4, 41, 0, MealType.SNACK),
        PresetFoodItem("بطاطس مسلوقة", "200 جرام", 174, 4, 40, 0, MealType.LUNCH),
        PresetFoodItem("مكرونة مسلوقة", "200 جرام مطبوخة", 262, 9, 51, 2, MealType.LUNCH),
        PresetFoodItem("توست أسمر", "شريحتان (60 جم)", 160, 6, 30, 2, MealType.BREAKFAST),
        PresetFoodItem("زبادي يوناني سادة", "170 جرام", 120, 17, 6, 3, MealType.SNACK),
        PresetFoodItem("حمص مسلوق بالكمون", "كوب (160 جم)", 210, 11, 34, 4, MealType.SNACK),
        PresetFoodItem("ترمس مملح خفيف", "كوب (120 جم)", 140, 18, 12, 3, MealType.SNACK),
        PresetFoodItem("سكوب واي بروتين بالماء", "30 جرام", 120, 24, 3, 1, MealType.SNACK),
        PresetFoodItem("تمر طبيعي", "3 تمرات", 70, 1, 18, 0, MealType.SNACK),
        PresetFoodItem("موزة متوسطة", "120 جرام", 105, 1, 27, 0, MealType.SNACK),
        PresetFoodItem("عيش بلدي أسمر", "رغيف كامل", 220, 8, 44, 1, MealType.BREAKFAST),
        PresetFoodItem("حفنة لوز / مكسرات نيئة", "25 جرام", 145, 5, 5, 13, MealType.SNACK),
        PresetFoodItem("فول سوداني غير مملح", "30 جرام", 175, 8, 5, 15, MealType.SNACK)
    )
}
