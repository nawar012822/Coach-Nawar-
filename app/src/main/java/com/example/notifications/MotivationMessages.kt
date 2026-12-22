package com.example.notifications

import android.content.Context
import kotlin.random.Random

object MotivationMessages {

    private const val PREFS_NAME = "nawar_motivation_state"
    private const val KEY_LAST_PERIODIC_IDX = "last_periodic_idx"
    private const val KEY_LAST_PREWORKOUT_IDX = "last_preworkout_idx"

    private val periodicTitles = listOf(
        "رسالة من Nawar كوتش",
        "كمّل يا بطل!",
        "تذكير تشجيعي سريع",
        "الالتزام هو السر",
        "خطوة صغيرة النهاردة = فرق كبير"
    )

    private val preWorkoutTitles = listOf(
        "فاضل 45 دقيقة على الجيم!",
        "يلا جهّز شنطتك يا بطل",
        "وقت التسخين الذهني للجيم",
        "النهاردة يومك في الصالة"
    )

    private val periodicPool = listOf(
        "مفيش تمرينة وحشة — الوحشة بس اللي منزلتهاش! حتى 30 دقيقة تركيز بتصنع فرق كبير.",
        "فكّر في نفسك بعد 6 شهور، هتشكرك على كل مجموعة لعبتها النهاردة وأنت مكسل.",
        "كوباية مية دلوقتي ووجبة فيها بروتين كويس = طاقة أعلى في تمرينك الجاي.",
        "لو حسيت إنك مش طايق الجيم، ابدأ بس بأول تمرين وتسخين — الحماس بيجي بعد ما تبدأ.",
        "مش لازم تشيل أثقل وزن في الصالة، المهم تشيل أحسن فورم وتتطور عن الأسبوع اللي فات.",
        "جسمك بيتبني برا الجيم وقت الأكل والنوم مش بس جوه الصالة — حافظ على بروتينك ونومك.",
        "كل مرة بتسجل أوزانك وتلتزم بمجموعاتك أنت بتقفل ملف المبتدئ وتقرب لمستوى تاني خالص.",
        "خد بالك من ضهرك واسترتشاتك بعد التمرين — المرونة بتحميك وتخليك تتمرن سنين طويلة.",
        "التفاصيل الصغيرة بتفرق: اشرب مية، نظّم نفسك، وخُد وقت راحتك صح بين المجموعات.",
        "لو يومك مضغوط ومفيش طاقة كاملة، خلّي النهاردة تمرينة خفيفة أو مشي — المهم السلسلة متتقطعش.",
        "العضلة بتحب الاستمرارية مش الحماس بتاع يوم واحد. يوم بعد يوم هتشوف فرق واضح في المراية.",
        "راجع سعراتك دلوقتي! ناقصك كام جرام بروتين تقفّل هدفك اليومي؟",
        "النوم الكويس أهم مكمل طبيعي في الدنيا — ظبّط ميعاد نومك عشان استشفاءك يبقى مية مية.",
        "انزل الجيم النهاردة بنية إنك تستمتع بالحركة وتطلع أفضل من ما دخلت."
    )

    private val restDayPool = listOf(
        "النهاردة راحة يا بطل! العضلات بتكبر وأنت مرتاح، ركّز على مشي خفيف 20 دقيقة واسترتشات.",
        "يوم الاستشفاء جزء أساسي من التمرين: اشرب ميتك وكمل بروتينك وخد نفسك بهدوء.",
        "استغل يوم الراحة في تفكيك الشد العضلي باسترتشات بسيطة وشور دافي عشان ترجع أقوى."
    )

    private val preWorkoutPool = listOf(
        "اشرب كوباية مية دلوقتي وجهّز شنطتك — فاضل 45 دقيقة على معاد تمرينك يا بطل!",
        "سناك خفيف زي موزة أو تمرة دلوقتي هيديك طاقة حلوة جدًا في التمرين.",
        "جهّز دماغك: سخّن كويس أول ما توصل وركز في الأداء البطيء والتحكم في الوزن.",
        "ميعادك قرب! النهاردة فرصة تكسر رقم جديد أو تثبّت فورم مثالي على كل جهاز.",
        "افتح Nawar كوتش وشوف تمرين النهاردة قبل ما توصل عشان تدخل عارف هتلعب إيه بالظبط."
    )

    fun pickPeriodic(context: Context, isRestDay: Boolean = false, todayTitle: String = ""): Pair<String, String> {
        val list = if (isRestDay) restDayPool + periodicPool.take(4) else periodicPool
        val idx = nextNonRepeatingIndex(context, KEY_LAST_PERIODIC_IDX, list.size)
        val raw = list[idx]
        val body = if (todayTitle.isNotBlank() && !isRestDay && idx % 3 == 0) {
            "تمرين النهاردة: $todayTitle — $raw"
        } else {
            raw
        }
        val title = periodicTitles[Random.nextInt(periodicTitles.size)]
        return title to body
    }

    fun pickPreWorkout(context: Context, todayTitle: String = ""): Pair<String, String> {
        val idx = nextNonRepeatingIndex(context, KEY_LAST_PREWORKOUT_IDX, preWorkoutPool.size)
        val base = preWorkoutPool[idx]
        val body = if (todayTitle.isNotBlank()) "اليوم «$todayTitle»: $base" else base
        val title = preWorkoutTitles[Random.nextInt(preWorkoutTitles.size)]
        return title to body
    }

    private fun nextNonRepeatingIndex(context: Context, key: String, size: Int): Int {
        if (size <= 1) return 0
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val last = prefs.getInt(key, -1)
        var next = Random.nextInt(size)
        if (next == last) {
            next = (next + 1) % size
        }
        prefs.edit().putInt(key, next).apply()
        return next
    }
}
