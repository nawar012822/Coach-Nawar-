# دليل المجسمات 3D المتحركة

التطبيق بقى يعرض زرار **«مجسم 3D متحرك»** في شاشة أي تمرين عنده ملف مجسم. لو التمرين مالوش ملف، بيفضل شكله القديم زي ما هو.

## الخطوات
1. نزّل حركة التمرين بصيغة **GLB** (مجسم بشري + الحركة جواه).
2. سمّي الملف باسم رقم التمرين من الجدول تحت، مثال: `leg_press.glb`.
3. حطه في `app/src/main/assets/models/` وابنِ التطبيق.

## من أين تنزّل
- **Mixamo (mixamo.com):** حساب Adobe مجاني. اختار شخصية، وابحث عن الحركة بالإنجليزي (العمود التالت في الجدول فكرة للبحث)، ونزّلها FBX مع Skin. بعدين حوّلها لـ GLB من Blender (File ← Import ← FBX، بعدين Export ← glTF Binary .glb).
- **Sketchfab:** فلتر Downloadable و Animated واختار صيغة glTF. راجع الرخصة (CC) قبل الاستخدام.
- **Quaternius و Poly Pizza:** مجسمات مجانية CC0.

## نصايح
- خلّي كل ملف أقل من 5 ميجا عشان حجم التطبيق.
- مجسم واحد ممكن يتكرر لتمارين مشابهة: انسخ الملف بأسماء مختلفة.
- أول مرة العارض محتاج إنترنت لتحميل مكتبة model-viewer. لو عايزه من غير نت، نزّل `model-viewer.min.js` (من موقع modelviewer.dev) وحطه في `app/src/main/assets/web/`.

## أسماء الملفات
| الملف | التمرين | فكرة للبحث |
|---|---|---|
| `chest_press_machine.glb` | دفع صدر على الجهاز (Chest Press) | chest press machine |
| `dumbbell_bench_press.glb` | بنش برس بالدمبل مستوي | dumbbell bench press |
| `incline_chest_press.glb` | دفع صدر علوي (Incline Press) | incline chest press |
| `pec_deck_fly.glb` | تجميع صدر على الجهاز (Pec Deck / الفراشة) | pec deck fly |
| `cable_crossover.glb` | تفتيح كابل للصدر (Cable Fly) | cable crossover |
| `shoulder_press_machine.glb` | دفع كتف على الجهاز (Shoulder Press) | shoulder press machine |
| `dumbbell_shoulder_press.glb` | دفع كتف بالدمبل جالس | dumbbell shoulder press |
| `lateral_raise_dumbbell.glb` | رفرفة جانبي بالدمبل (Lateral Raise) | lateral raise dumbbell |
| `lateral_raise_cable.glb` | رفرفة جانبي بالكابل | lateral raise cable |
| `tricep_pushdown.glb` | دفع ترايسبس بالكابل (Rope Pushdown) | tricep pushdown |
| `overhead_tricep_cable.glb` | تمديد ترايسبس فوق الرأس بالكابل | overhead tricep cable |
| `lat_pulldown.glb` | سحب عالي للظهر (Lat Pulldown) | lat pulldown |
| `assisted_pullup.glb` | عقلة مساعدة على الجهاز (Assisted Pull-up) | assisted pullup |
| `seated_cable_row.glb` | سحب أرضي جالس (Seated Cable Row) | seated cable row |
| `chest_supported_row.glb` | سحب ظهر بمسند صدر (Machine Row) | chest supported row |
| `face_pull.glb` | سحب للوجه (Face Pull) | face pull |
| `reverse_pec_deck.glb` | رفرفة خلفي على الجهاز (Reverse Pec Deck) | reverse pec deck |
| `dumbbell_bicep_curl.glb` | مرجحة بايسبس بالدمبل (Dumbbell Curl) | dumbbell bicep curl |
| `cable_bicep_curl.glb` | بايسبس بالكابل (Cable Curl) | cable bicep curl |
| `leg_press.glb` | دفع أرجل على الجهاز (Leg Press) | leg press |
| `goblet_squat.glb` | سكوات بالدمبل (Goblet Squat) | goblet squat |
| `leg_extension.glb` | فرد أرجل أمامي (Leg Extension) | leg extension |
| `seated_leg_curl.glb` | مرجحة خلفيات جالس (Leg Curl) | seated leg curl |
| `romanian_deadlift_db.glb` | رفعة رومانية بالدمبل (RDL) | romanian deadlift db |
| `calf_raise_machine.glb` | سمانة واقف أو على جهاز الدفع (Calf Raise) | calf raise machine |
| `cable_crunch.glb` | بطن بالكابل (Cable Crunch) | cable crunch |
| `barbell_bench_press.glb` | بنش برس بالبار مستوي (Barbell Bench Press) | barbell bench press |
| `smith_incline_press.glb` | صدر علوي على جهاز السميث (Smith Incline) | smith incline press |
| `chest_dip_machine.glb` | متوازي صدر (Chest Dips / Machine) | chest dip machine |
| `lateral_raise_machine.glb` | رفرفة جانبي على الجهاز (Lateral Raise Machine) | lateral raise machine |
| `cable_front_raise.glb` | رفرفة أمامي بالكابل (Cable Front Raise) | cable front raise |
| `tricep_dip_machine.glb` | ترايسبس ديبس على الجهاز (Seated Dip Machine) | tricep dip machine |
| `ez_skull_crusher.glb` | ترايسبس نائم بالبار المتعرج (Skull Crusher) | ez skull crusher |
| `tbar_row_machine.glb` | سحب ظهر تي بار (Chest-Supported T-Bar Row) | tbar row machine |
| `single_arm_db_row.glb` | سحب منشار بالدمبل يد واحدة (One-Arm DB Row) | single arm db row |
| `back_extension.glb` | قطنية على الجهاز (Back Extension / Hyperextension) | back extension |
| `preacher_curl_machine.glb` | بايسبس ارتكاز على الجهاز (Preacher Curl Machine) | preacher curl machine |
| `hammer_curl.glb` | هامر كيرل بالدمبل (Hammer Curl) | hammer curl |
| `hack_squat_machine.glb` | هاك سكوات على الجهاز (Hack Squat) | hack squat machine |
| `smith_squat.glb` | سكوات على جهاز السميث (Smith Squat) | smith squat |
| `lying_leg_curl.glb` | مرجحة خلفيات نائم (Lying Leg Curl) | lying leg curl |
| `hip_thrust_machine.glb` | دفع الحوض جلوتس (Hip Thrust Machine) | hip thrust machine |
| `hip_abductor_machine.glb` | مقعدة خارجي أرجل (Hip Abductor Machine) | hip abductor machine |
| `ab_crunch_machine.glb` | جهاز البطن الجالس (Ab Crunch Machine) | ab crunch machine |
| `hanging_leg_raise.glb` | رفع الأرجل على المتوازي (Captain's Chair Leg Raise) | hanging leg raise |
| `plank_hold.glb` | بلانك أمامي (Plank Hold) | plank hold |
| `side_plank.glb` | بلانك جانبي (Side Plank) | side plank |
| `stretch_chest_shoulder.glb` | استرتش صدر وأكتاف (Chest & Shoulder Stretch) | stretch chest shoulder |
| `stretch_lats_back.glb` | استرتش ظهر ومجنص (Child's Pose Lat Stretch) | stretch lats back |
| `stretch_lower_back.glb` | استرتش قطنية وعمود فقري (Cat-Cow Stretch) | stretch lower back |
| `stretch_hamstring_hip.glb` | استرتش خلفيات وأسفل الظهر (Seated Hamstring Stretch) | stretch hamstring hip |
| `stretch_quad_calf.glb` | استرتش أفخاذ أمامية وسمانة (Quad & Calf Stretch) | stretch quad calf |
| `stretch_neck_traps.glb` | استرتش رقبة وترابيس (Neck & Trap Release) | stretch neck traps |
| `decline_chest_press.glb` | دفع صدر سفلي على الجهاز (Decline Chest Press) | decline chest press |
| `incline_db_fly.glb` | تفتيح صدر علوي بالدمبل (Incline Dumbbell Fly) | incline db fly |
| `arnold_press.glb` | دفع أرنولد للكتف بالدمبل (Arnold Press) | arnold press |
| `upright_row_cable.glb` | سحب كتف عمودي بالكابل (Cable Upright Row) | upright row cable |
| `close_grip_bench.glb` | بنش قبضة ضيقة للترايسبس (Close-Grip Press) | close grip bench |
| `tricep_kickback_db.glb` | ترايسبس كيك باك بالدمبل (Dumbbell Kickback) | tricep kickback db |
| `neutral_lat_pulldown.glb` | سحب عالي مقبض ضيق متوازي (Close-Grip Pulldown) | neutral lat pulldown |
| `straight_arm_pulldown.glb` | سحب مجنص ذراع مفرودة (Straight-Arm Pulldown) | straight arm pulldown |
| `barbell_bent_row.glb` | تجديف ظهر بالبار (Bent-Over Barbell Row) | barbell bent row |
| `cable_shrug.glb` | ترابيس بالدمبل أو الكابل (Shrugs) | cable shrug |
| `ez_bar_curl.glb` | بايسبس بالبار المتعرج (EZ-Bar Curl) | ez bar curl |
| `concentration_curl.glb` | بايسبس تركيز بالدمبل (Concentration Curl) | concentration curl |
| `bulgarian_split_squat.glb` | اسكوات بلغاري بالدمبل (Bulgarian Split Squat) | bulgarian split squat |
| `walking_lunges.glb` | طعن بالدمبل (Dumbbell Lunges) | walking lunges |
| `hip_adductor_machine.glb` | مقعدة داخلي أرجل (Hip Adductor Machine) | hip adductor machine |
| `seated_calf_raise.glb` | سمانة جالس على الجهاز (Seated Calf Raise) | seated calf raise |
| `stretch_triceps_overhead.glb` | استرتش ترايسبس وكتف فوق الرأس (Overhead Tricep Stretch) | stretch triceps overhead |
| `stretch_glute_figure4.glb` | استرتش جلوتس وورك شكل 4 (Figure-4 Glute Stretch) | stretch glute figure4 |
| `stretch_cobra_abs.glb` | استرتش الكوبرا لعضلات البطن (Cobra Abs Stretch) | stretch cobra abs |
| `stretch_cross_body_shoulder.glb` | استرتش الكتف الجانبي والخلفي (Cross-Body Shoulder) | stretch cross body shoulder |
| `stretch_wrist_forearm.glb` | استرتش الرسغ والساعد بعد الدفع (Wrist Flexor Stretch) | stretch wrist forearm |
| `stretch_biceps_wall.glb` | استرتش البايسبس على الجدار (Wall Biceps Stretch) | stretch biceps wall |
| `stretch_mid_back_hug.glb` | استرتش وسط الظهر ولوحي الكتف (Mid-Back Hug Stretch) | stretch mid back hug |
| `stretch_spine_twist.glb` | استرتش التفاف العمود الفقري (Supine Spinal Twist) | stretch spine twist |
| `stretch_hip_flexor_lunge.glb` | استرتش مثنيات الورك والحوض (Kneeling Hip Flexor) | stretch hip flexor lunge |
| `stretch_calf_wall.glb` | استرتش السمانة على الجدار (Wall Calf Stretch) | stretch calf wall |
| `stretch_adductor_butterfly.glb` | استرتش داخلي الأفخاذ — الفراشة (Butterfly Adductor) | stretch adductor butterfly |
| `barbell_back_squat.glb` | سكوات بالبار (Back Squat) | barbell back squat |
| `conventional_deadlift.glb` | ديدلفت تقليدي | conventional deadlift |
| `barbell_rdl.glb` | ديدلفت روماني بالبار | barbell rdl |
| `pull_up.glb` | عقلة (Pull-Up) | pull up |
| `push_up.glb` | ضغط (Push-Up) | push up |
| `parallel_bar_dip.glb` | متوازي (Dips) | parallel bar dip |
| `barbell_overhead_press.glb` | ضغط كتف واقف بالبار | barbell overhead press |
| `glute_bridge.glb` | جسر الجلوتس (Glute Bridge) | glute bridge |
| `floor_crunch.glb` | كرانش أرضي | floor crunch |
| `standing_calf_raise_bw.glb` | رفع سمانة واقف بوزن الجسم | standing calf raise bw |
| `dumbbell_shrug.glb` | هز كتف بالدمبل (Shrug) | dumbbell shrug |
| `bodyweight_squat.glb` | سكوات بوزن الجسم | bodyweight squat |
