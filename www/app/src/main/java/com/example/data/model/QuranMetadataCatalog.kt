package com.example.data.model

import com.example.util.ArabicTextUtils

object QuranMetadataCatalog {

    const val TOTAL_PAGES = 604

    val surahs: List<SurahMetadata> = listOf(
        SurahMetadata(1, "الفاتحة", RevelationType.MAKKI, 7, 5, 1, "أمّ الكتاب والسبع المثاني، أعظم سورة في القرآن الكريم ولا تصح الصلاة إلا بها، وهي شفاء ورقية وحمد وثناء ودعاء بالهداية."),
        SurahMetadata(2, "البقرة", RevelationType.MADANI, 286, 87, 2, "سنام القرآن وفسطاطه؛ فيها آية الكرسي أعظم آية في كتاب الله، وخواتيمها كنز من تحت العرش، وقراءتها في البيت تطرد الشيطان."),
        SurahMetadata(3, "آل عمران", RevelationType.MADANI, 200, 89, 50, "إحدى الزهراوين اللتين تأتيان يوم القيامة كغمامتين تحاجّان عن صاحبهما، وتدعو إلى الثبات على العقيدة والوحدة."),
        SurahMetadata(4, "النساء", RevelationType.MADANI, 176, 92, 77, "سورة العدل الأسري والاجتماعي، تنظّم حقوق الضعفاء واليتامى والمواريث، وتؤصل للمسؤولية والإنصاف."),
        SurahMetadata(5, "المائدة", RevelationType.MADANI, 120, 112, 106, "من أواخر ما نزل من القرآن، تفتتح بالوفاء بالعقود وتستجمع أحكام الحلال والحرام ومواثيق الأمم."),
        SurahMetadata(6, "الأنعام", RevelationType.MAKKI, 165, 55, 128, "نزلت جملة واحدة يشيعها سبعون ألف ملك، وتقرر أصول التوحيد والربوبية ودلائل قدرة الله في الكون."),
        SurahMetadata(7, "الأعراف", RevelationType.MAKKI, 206, 39, 151, "تستعرض قصص الأنبياء وسنن الله في الأمم، ومشاهد أهل الجنة والنار وأصحاب الأعراف."),
        SurahMetadata(8, "الأنفال", RevelationType.MADANI, 75, 88, 177, "نزلت في غزوة بدر الكبرى، وتبيّن أسباب النصر بالثبات والإيمان والتوكل والطاعة."),
        SurahMetadata(9, "التوبة", RevelationType.MADANI, 129, 113, 187, "السورة الوحيدة التي تبدأ بلا بسملة، وتفضح صفات المنافقين وتفتح باب التوبة الصادقة."),
        SurahMetadata(10, "يونس", RevelationType.MAKKI, 109, 51, 208, "ترسّخ الإيمان بالوحي والقدر، وتضرب المثل بقصة قوم يونس الذين آمنوا فكشف الله عنهم العذاب."),
        SurahMetadata(11, "هود", RevelationType.MAKKI, 123, 52, 221, "من السور التي شيّبت النبي ﷺ لعظم ما فيها من أهوال القيامة وقصص الأنبياء والأمر بالاستقامة."),
        SurahMetadata(12, "يوسف", RevelationType.MAKKI, 111, 53, 235, "أحسن القصص؛ تسلّي قلب المحزون وتبيّن أن مع العسر يسراً وأن عاقبة الصبر والتقوى التمكين."),
        SurahMetadata(13, "الرعد", RevelationType.MADANI, 43, 96, 249, "تمزج بين براهين الكون المهيبة وحلاوة الإيمان، وفيها أن بذكر الله تطمئن القلوب."),
        SurahMetadata(14, "إبراهيم", RevelationType.MAKKI, 52, 72, 255, "تبيّن نعمة الشكر وزيادته، ودعاء نبي الله إبراهيم عليه السلام، وثبات القول الثابت في الدنيا والآخرة."),
        SurahMetadata(15, "الحجر", RevelationType.MAKKI, 99, 54, 262, "تكفّل الله فيها بحفظ القرآن الكريم، وأمر نبيه بالثبات والتسبيح عند ضيق الصدر."),
        SurahMetadata(16, "النحل", RevelationType.MAKKI, 128, 70, 267, "سورة النعم؛ تعدّد آلاء الله في الخلق والرزق، وتأمر بالدعوة إلى الله بالحكمة والموعظة الحسنة."),
        SurahMetadata(17, "الإسراء", RevelationType.MAKKI, 111, 50, 282, "تفتتح بمعجزة الإسراء، وتشتمل على وصايا البر والأخلاق، وتؤكد أن هذا القرآن يهدي للتي هي أقوم."),
        SurahMetadata(18, "الكهف", RevelationType.MAKKI, 110, 69, 293, "قراءتها يوم الجمعة نور ما بين الجمعتين، وعشر آيات من أولها عصمة من فتنة الدجال، وتستعرض أربع فتن كبرى."),
        SurahMetadata(19, "مريم", RevelationType.MAKKI, 98, 44, 305, "سورة الرحمة والاستجابة للدعاء، تروي قصص زكريا ويحيى ومريم وعيسى عليهم السلام بأسلوب وجداني رقيق."),
        SurahMetadata(20, "طه", RevelationType.MAKKI, 135, 45, 312, "تثبّت قلب النبي ﷺ وتؤكد أن القرآن تذكرة لمن يخشى، وتفصّل قصة موسى عليه السلام منذ الوادي المقدس."),
        SurahMetadata(21, "الأنبياء", RevelationType.MAKKI, 112, 73, 322, "تجمع أنوار استجابة دعاء الأنبياء في الكربات، وتؤكد أن محمداً ﷺ أُرسل رحمة للعالمين."),
        SurahMetadata(22, "الحج", RevelationType.MADANI, 78, 103, 332, "تجمع بين أهوال الساعة وشعائر الحج وتعظيم حرمات الله وشعائره."),
        SurahMetadata(23, "المؤمنون", RevelationType.MAKKI, 118, 74, 342, "تبدأ ببشرى «قد أفلح المؤمنون» وتذكر سبع صفات للفلاح تبلغ بصاحبها الفردوس الأعلى."),
        SurahMetadata(24, "النور", RevelationType.MADANI, 64, 102, 350, "سورة العفة والطهارة وصيانة الأعراض وآداب الاستئذان، وفيها مثل نور الله في قلب المؤمن."),
        SurahMetadata(25, "الفرقان", RevelationType.MAKKI, 77, 42, 359, "ترد شبهات المعاندين وتختتم بصفات عباد الرحمن الرفيعة في السكينة والعبادة والأسرة."),
        SurahMetadata(26, "الشعراء", RevelationType.MAKKI, 227, 47, 367, "تتابع قصص الرسل مع أقوامهم بنفس الآية المطمئنة «إن ربك لهو العزيز الرحيم»."),
        SurahMetadata(27, "النمل", RevelationType.MAKKI, 93, 48, 377, "تظهر حكمة سليمان عليه السلام وتواضع مخلوقات الله، ووجوب الشكر عند النعمة."),
        SurahMetadata(28, "القصص", RevelationType.MAKKI, 88, 49, 385, "تفصّل قصة موسى عليه السلام منذ الولادة إلى النبوة، وتنصر المستضعفين على الطغيان والمال."),
        SurahMetadata(29, "العنكبوت", RevelationType.MAKKI, 69, 85, 396, "سورة الثبات عند الابتلاء والفتن، وتضرب أوهن البيوت مثلاً لمن اتخذ من دون الله أولياء."),
        SurahMetadata(30, "الروم", RevelationType.MAKKI, 60, 84, 404, "تحمل نبوءة صادقة بانتصار الروم وتفصّل آيات الله في الأنفس والآفاق."),
        SurahMetadata(31, "لقمان", RevelationType.MAKKI, 34, 57, 411, "تخلّد وصايا لقمان الحكيم لابنه في التوحيد وبر الوالدين والصلاة والتواضع."),
        SurahMetadata(32, "السجدة", RevelationType.MAKKI, 30, 75, 415, "كان النبي ﷺ يقرؤها مع سورة الإنسان في فجر الجمعة، وتذكّر بالبعث والقيام في جوف الليل."),
        SurahMetadata(33, "الأحزاب", RevelationType.MADANI, 73, 90, 418, "توثّق غزوة الأحزاب وبني قريظة، وتعلي مكانة النبي ﷺ وأهل بيته وتفرض الحجاب."),
        SurahMetadata(34, "سبأ", RevelationType.MAKKI, 54, 58, 428, "تقرّر شكر النعم كما في قصة داود وسليمان، وتحذّر من الاغترار بالدنيا كما في قصة سبأ."),
        SurahMetadata(35, "فاطر", RevelationType.MAKKI, 45, 43, 434, "تذكّر بعظمة الخالق وتفاوت الخلق، وتبشّر أهل القرآن بأن تجارتهم لن تبور."),
        SurahMetadata(36, "يس", RevelationType.MAKKI, 83, 41, 440, "تبرز دلائل البعث والنشور وقصة مؤمن آل ياسين الذي نصح قومه فاستحق الجنة."),
        SurahMetadata(37, "الصافات", RevelationType.MAKKI, 182, 56, 446, "تقسم بالملائكة الصافّين على وحدانية الله، وتقص صبر إبراهيم وإسماعيل في الفداء العظيم."),
        SurahMetadata(38, "ص", RevelationType.MAKKI, 88, 38, 453, "تروي أوبة داود وسليمان وأيوب عليهم السلام وتبرز أهمية الاستغفار والإنابة."),
        SurahMetadata(39, "الزمر", RevelationType.MAKKI, 75, 59, 458, "سورة الإخلاص والرجاء، وفيها أعظم آية في السعة والرحمة «لا تقنطوا من رحمة الله»."),
        SurahMetadata(40, "غافر", RevelationType.MAKKI, 85, 60, 467, "أولى الحواميم السبع، تبرز شفاعة الملائكة للمؤمنين ودعاء مؤمن آل فرعون وثباته."),
        SurahMetadata(41, "فصلت", RevelationType.MAKKI, 54, 61, 477, "تدعو إلى الاستقامة والدفع بالتي هي أحسن، وتصف عظمة كلام الله الذي لا يأتيه الباطل."),
        SurahMetadata(42, "الشورى", RevelationType.MAKKI, 53, 62, 483, "تجمع بين وحدة رسالة الأنبياء ومبدأ الشورى والتسامح والعفو عند المقدرة."),
        SurahMetadata(43, "الزخرف", RevelationType.MAKKI, 89, 63, 489, "تحرّر القلوب من فتنة المال والزينة، وتبيّن أن الأخلاء يومئذ بعضهم لبعض عدو إلا المتقين."),
        SurahMetadata(44, "الدخان", RevelationType.MAKKI, 59, 64, 496, "تستعرض الليلة المباركة ليلة القدر ونعيم المتقين ومآل فرعون وقومه."),
        SurahMetadata(45, "الجاثية", RevelationType.MAKKI, 37, 65, 499, "تقرّر الحساب بالحق يوم تجثو كل أمة على ركبها وتُدعى إلى كتابها."),
        SurahMetadata(46, "الأحقاف", RevelationType.MAKKI, 35, 66, 502, "تختتم الحواميم، وتذكر برّ الوالدين واستماع نفر من الجن للقرآن وتأثرهم به."),
        SurahMetadata(47, "محمد", RevelationType.MADANI, 38, 95, 507, "تأمر بتدبر القرآن، وتقرر سنة الله في نصرة دينه «إن تنصروا الله ينصركم ويثبت أقدامكم»."),
        SurahMetadata(48, "الفتح", RevelationType.MADANI, 29, 111, 511, "أحبّ سورة إلى قلب النبي ﷺ عند نزولها في صلح الحديبية، وتبشر بالفتح والسكينة."),
        SurahMetadata(49, "الحجرات", RevelationType.MADANI, 18, 106, 515, "سورة الآداب والأخلاق؛ تضبط الأدب مع النبي ﷺ والتثبت من الأخبار والأخوة الإيمانية."),
        SurahMetadata(50, "ق", RevelationType.MAKKI, 45, 34, 518, "تقرأ في الخطب والمجامع لتذكيرها بالموت والبعث ورقابة الملائكة ومشهد القيامة."),
        SurahMetadata(51, "الذاريات", RevelationType.MAKKI, 60, 67, 520, "تحدد غاية الخلق في عبادة الله، وتؤكد أن الرزق في السماء وما توعدون."),
        SurahMetadata(52, "الطور", RevelationType.MAKKI, 49, 76, 523, "تحجّج المنكرين ببراهين العقل السليم، وتأمر بالصبر لحكم الله والتسبيح بالأسحار."),
        SurahMetadata(53, "النجم", RevelationType.MAKKI, 62, 23, 526, "أول سورة فيها سجدة تلاوة نزلت، وتثبت صدق الوحي ومشاهدة النبي ﷺ لآيات ربه الكبرى."),
        SurahMetadata(54, "القمر", RevelationType.MAKKI, 55, 37, 528, "تذكر معجزة انشقاق القمر، وتكرر تيسير القرآن للذكر في أربع مواضع."),
        SurahMetadata(55, "الرحمن", RevelationType.MADANI, 78, 97, 531, "عروس القرآن؛ تفيض ببيان نعم الله في الدنيا والآخرة وتكرر «فبأي آلاء ربكما تكذبان»."),
        SurahMetadata(56, "الواقعة", RevelationType.MAKKI, 96, 46, 534, "تفصل مصير الناس إلى ثلاثة أصناف: السابقون وأصحاب الميمنة وأصحاب المشأمة."),
        SurahMetadata(57, "الحديد", RevelationType.MADANI, 29, 94, 537, "ترقق القلوب القاسية وتدعو إلى خشوع القلب لذكر الله والإنفاق في سبيله."),
        SurahMetadata(58, "المجادلة", RevelationType.MADANI, 22, 105, 542, "سورة سمع الله لمن تشكو إليه؛ وتذكر لفظ الجلالة «الله» في كل آية من آياتها."),
        SurahMetadata(59, "الحشر", RevelationType.MADANI, 24, 101, 545, "تختتم بآيات عظيمة في خشية القرآن وأسماء الله الحسنى، وتأمر بتقوى الله والعمل للغد."),
        SurahMetadata(60, "الممتحنة", RevelationType.MADANI, 13, 91, 549, "تضع ميزان الولاء والبر والقسط في التعامل مع الناس كافة."),
        SurahMetadata(61, "الصف", RevelationType.MADANI, 14, 109, 551, "تأمر بمطابقة القول للعمل والاصطفاف في سبيل الله والتجارة المنجية من العذاب."),
        SurahMetadata(62, "الجمعة", RevelationType.MADANI, 11, 110, 553, "تبيّن وظيفة الرسالة النبوية في التزكية والتعليم، وتشرع السعي لذكر الله يوم الجمعة."),
        SurahMetadata(63, "المنافقون", RevelationType.MADANI, 11, 104, 554, "تحذر من خصال النفاق ومن أن تلهي الأموال والأولاد عن ذكر الله."),
        SurahMetadata(64, "التغابن", RevelationType.MADANI, 18, 108, 556, "تذكر بيوم التغابن وتدعو إلى التوكل والعفو والإنفاق ومضاعفة الحسنات."),
        SurahMetadata(65, "الطلاق", RevelationType.MADANI, 12, 99, 558, "تنظم أحكام الفراق والعدة وتقرن التقوى دائماً بالمخرج والرزق من حيث لا يحتسب العبد."),
        SurahMetadata(66, "التحريم", RevelationType.MADANI, 12, 107, 560, "تأمر بوقاية النفس والأهل من النار والتوبة النصوح وتضرب أمثلة لنساء مؤمنات."),
        SurahMetadata(67, "الملك", RevelationType.MAKKI, 30, 77, 562, "المانعة المنجية من عذاب القبر؛ تشفع لصاحبها حتى يُغفر له، ويستحب قراءتها كل ليلة."),
        SurahMetadata(68, "القلم", RevelationType.MAKKI, 52, 2, 564, "من أوائل ما نزل، تشهد لخلق النبي ﷺ العظيم وتقص عبرة أصحاب الجنة."),
        SurahMetadata(69, "الحاقة", RevelationType.MAKKI, 52, 78, 566, "تصوّر أهوال القيامة وانقسام الناس إلى آخذ كتابه بيمينه وآخذ بشماله."),
        SurahMetadata(70, "المعارج", RevelationType.MAKKI, 44, 79, 568, "تشخص ضعف الإنسان عند الجزع وكيف تعالجه المحافظة على الصلاة والصدقة."),
        SurahMetadata(71, "نوح", RevelationType.MAKKI, 28, 71, 570, "تروي صبر نبي الله نوح ألف سنة إلا خمسين عاماً، وتبين ثمار الاستغفار العظيمة."),
        SurahMetadata(72, "الجن", RevelationType.MAKKI, 28, 40, 572, "تسجل شهادة الجن بعظمة القرآن وإفراد المساجد لله وحده."),
        SurahMetadata(73, "المزمل", RevelationType.MAKKI, 20, 3, 574, "تشرع قيام الليل وترتيل القرآن ترتيلاً لإعداد القلب للقول الثقيل."),
        SurahMetadata(74, "المدثر", RevelationType.MAKKI, 56, 4, 575, "نداء الدعوة والتبليغ وتعظيم الرب وتطهير الثياب وهجر الرجز."),
        SurahMetadata(75, "القيامة", RevelationType.MAKKI, 40, 31, 577, "تقسم بيوم القيامة والنفس اللوامة على أن الله قادر على إعادة تسوية البنان."),
        SurahMetadata(76, "الإنسان", RevelationType.MADANI, 31, 98, 578, "تصف إيثار الأبرار وإطعامهم الطعام لوجه الله، وما أعده لهم في الجنة من نعيم."),
        SurahMetadata(77, "المرسلات", RevelationType.MAKKI, 50, 33, 580, "تذكّر المكذبين بيوم الفصل وتكشف عظمة خلق الإنسان والكون."),
        SurahMetadata(78, "النبأ", RevelationType.MAKKI, 40, 80, 582, "افتتاح جزء عمّ؛ تصوّر النبأ العظيم ونعيم المتقين في جنات وحدائق."),
        SurahMetadata(79, "النازعات", RevelationType.MAKKI, 46, 81, 583, "تبيّن مصير من طغى وآثر الحياة الدنيا ومصير من خاف مقام ربه ونهى النفس عن الهوى."),
        SurahMetadata(80, "عبس", RevelationType.MAKKI, 42, 24, 585, "ترسي ميزان الكرامة عند الله بالتقوى والإقبال على من يخشى."),
        SurahMetadata(81, "التكوير", RevelationType.MAKKI, 29, 7, 586, "تذكر انكدار النجوم وتكوير الشمس لتعرف كل نفس ما أحضرت من عمل."),
        SurahMetadata(82, "الانفطار", RevelationType.MAKKI, 19, 82, 587, "تعجب من اغترار الإنسان بربه الكريم الذي خلقه فسواه فعدله."),
        SurahMetadata(83, "المطففين", RevelationType.MAKKI, 36, 86, 587, "تحذر من الغش في الكيل والميزان والران على القلوب، وتبشر الأبرار بالرحيق المختوم."),
        SurahMetadata(84, "الانشقاق", RevelationType.MAKKI, 25, 83, 589, "تقرّر كدح الإنسان في هذه الدنيا حتى يلاقي ربه فيحاسَب حساباً يسيراً أو عسيراً."),
        SurahMetadata(85, "البروج", RevelationType.MAKKI, 22, 27, 590, "قصة أصحاب الأخدود؛ درس خالد في الثبات على الإيمان وحفظ الله للقرآن في لوح محفوظ."),
        SurahMetadata(86, "الطارق", RevelationType.MAKKI, 17, 36, 591, "تؤكد أن على كل نفس حافظاً، وأن القرآن قول فصل وما هو بالهزل."),
        SurahMetadata(87, "الأعلى", RevelationType.MAKKI, 19, 8, 591, "سورة التسبيح والفلاح، كان النبي ﷺ يحبها ويقرؤها في الجمعة والعيدين والوتر."),
        SurahMetadata(88, "الغاشية", RevelationType.MAKKI, 26, 68, 592, "تقارن بين وجوه خاشعة ناصبة ووجوه ناعمة لسعيها راضية، وتدعو للتفكر في المخلوقات."),
        SurahMetadata(89, "الفجر", RevelationType.MAKKI, 30, 10, 593, "تروي مصير الطغاة وتختم بأعظم نداء للنفس المطمئنة الراجعة إلى ربها راضية مرضية."),
        SurahMetadata(90, "البلد", RevelationType.MAKKI, 20, 35, 594, "تسمي البلد الحرام وتدعو لاقتحام العقبة بفك الرقاب وإطعام اليتيم والمسكين."),
        SurahMetadata(91, "الشمس", RevelationType.MAKKI, 15, 26, 595, "أحد عشر قسماً متوالياً على حقيقة واحدة: «قد أفلح من زكاها وقد خاب من دساها»."),
        SurahMetadata(92, "الليل", RevelationType.MAKKI, 21, 9, 595, "تقابل بين سعي من أعطى واتقى وصدق بالحسنى وبين سعي من بخل واستغنى."),
        SurahMetadata(93, "الضحى", RevelationType.MAKKI, 11, 11, 596, "سورة الجبر والطمأنينة؛ تؤكد أن الله ما ودّع عبده وما قلى، وتأمر بالإحسان والشكر."),
        SurahMetadata(94, "الشرح", RevelationType.MAKKI, 8, 12, 596, "بشارة عظيمة بأن «مع العسر يسراً» وتوجيه للاجتهاد في العبادة عند الفراغ."),
        SurahMetadata(95, "التين", RevelationType.MAKKI, 8, 28, 597, "تقرّر تكريم الإنسان في أحسن تقويم، وأن أجر المؤمنين العاملين غير ممنون."),
        SurahMetadata(96, "العلق", RevelationType.MAKKI, 19, 1, 597, "أولى السور نزولاً، تبدأ بالأمر بالقراءة والتعلم وتختم بالأمر بالسجود والاقتراب من الله."),
        SurahMetadata(97, "القدر", RevelationType.MAKKI, 5, 25, 598, "تشيد بليلة القدر المباركة التي نزل فيها القرآن وهي خير من ألف شهر."),
        SurahMetadata(98, "البينة", RevelationType.MADANI, 8, 100, 598, "تلخّص دين القيمة: عبادة الله مخلصين له الدين وإقام الصلاة وإيتاء الزكاة."),
        SurahMetadata(99, "الزلزلة", RevelationType.MADANI, 8, 93, 599, "سورة الجامعة الفاذة؛ فمن يعمل مثقال ذرة خيراً يره ومن يعمل مثقال ذرة شراً يره."),
        SurahMetadata(100, "العاديات", RevelationType.MAKKI, 11, 14, 599, "تحذّر من كنود الإنسان لنعم ربه وحبه الشديد للمال وتذكر ببعثرة القبور."),
        SurahMetadata(101, "القارعة", RevelationType.MAKKI, 11, 30, 600, "تصوّر ثقل الموازين وخفتها يوم يكون الناس كالفراش المبثوث."),
        SurahMetadata(102, "التكاثر", RevelationType.MAKKI, 8, 16, 600, "تنهى عن التلهي بالتكاثر بالدنيا وتذكر بالسؤال عن النعيم يوم القيامة."),
        SurahMetadata(103, "العصر", RevelationType.MAKKI, 3, 13, 601, "قال عنها الإمام الشافعي: لو ما أنزل الله حجة على خلقه إلا هذه السورة لكفتهم."),
        SurahMetadata(104, "الهمزة", RevelationType.MAKKI, 9, 32, 601, "تنهى عن الغيبة واللمز والاغترار بجمع المال وتعديده."),
        SurahMetadata(105, "الفيل", RevelationType.MAKKI, 5, 19, 601, "تذكر بقدرة الله في حماية بيته الحرام وإهلاك أصحاب الفيل."),
        SurahMetadata(106, "قريش", RevelationType.MAKKI, 4, 29, 602, "تذكّر بنعمتي الطعام والأمن وتوجب عبادة رب هذا البيت شكراً له."),
        SurahMetadata(107, "الماعون", RevelationType.MAKKI, 7, 17, 602, "تربط صحة الإيمان بإكرام اليتيم وإطعام المسكين والخشوع في الصلاة وبذل المعروف."),
        SurahMetadata(108, "الكوثر", RevelationType.MAKKI, 3, 15, 602, "أقصر سورة في القرآن؛ تبشّر النبي ﷺ بنهر الكوثر وتأمره بالصلاة والنحر."),
        SurahMetadata(109, "الكافرون", RevelationType.MAKKI, 6, 18, 603, "براءة من الشرك؛ وتعدل ربع القرآن في تأسيس التوحيد الخالص."),
        SurahMetadata(110, "النصر", RevelationType.MADANI, 3, 114, 603, "آخر سورة نزلت كاملة؛ وتأمر بالتسبيح والحمد والاستغفار عند تحقق النصر والفتح."),
        SurahMetadata(111, "المسد", RevelationType.MAKKI, 5, 6, 603, "تؤكد أن المال والجاه لا يغنيان عن محاربي دعوة الحق شيئاً."),
        SurahMetadata(112, "الإخلاص", RevelationType.MAKKI, 4, 22, 604, "تعدل ثلث القرآن؛ لأنها تُخلص وصف الله بالوحدانية والصمدية والتنزيه الكامل."),
        SurahMetadata(113, "الفلق", RevelationType.MAKKI, 5, 20, 604, "إحدى المعوذتين؛ حرز يومي بالاعتصام برب الفلق من كل شر وحسد."),
        SurahMetadata(114, "الناس", RevelationType.MAKKI, 6, 21, 604, "خاتمة المصحف الشريف، وفيها الاستعاذة برب الناس ومَلِكهم وإلههم من وسوسة الشيطان.")
    )

    val juzList: List<JuzMetadata> = listOf(
        JuzMetadata(1, "الجزء الأول", 1, 1),
        JuzMetadata(2, "الجزء الثاني", 22, 2),
        JuzMetadata(3, "الجزء الثالث", 42, 2),
        JuzMetadata(4, "الجزء الرابع", 62, 3),
        JuzMetadata(5, "الجزء الخامس", 82, 4),
        JuzMetadata(6, "الجزء السادس", 102, 4),
        JuzMetadata(7, "الجزء السابع", 121, 5),
        JuzMetadata(8, "الجزء الثامن", 142, 6),
        JuzMetadata(9, "الجزء التاسع", 162, 7),
        JuzMetadata(10, "الجزء العاشر", 182, 8),
        JuzMetadata(11, "الجزء الحادي عشر", 201, 9),
        JuzMetadata(12, "الجزء الثاني عشر", 222, 11),
        JuzMetadata(13, "الجزء الثالث عشر", 242, 12),
        JuzMetadata(14, "الجزء الرابع عشر", 262, 15),
        JuzMetadata(15, "الجزء الخامس عشر", 282, 17),
        JuzMetadata(16, "الجزء السادس عشر", 302, 18),
        JuzMetadata(17, "الجزء السابع عشر", 322, 21),
        JuzMetadata(18, "الجزء الثامن عشر", 342, 23),
        JuzMetadata(19, "الجزء التاسع عشر", 362, 25),
        JuzMetadata(20, "الجزء العشرون", 382, 27),
        JuzMetadata(21, "الجزء الحادي والعشرون", 402, 29),
        JuzMetadata(22, "الجزء الثاني والعشرون", 422, 33),
        JuzMetadata(23, "الجزء الثالث والعشرون", 442, 36),
        JuzMetadata(24, "الجزء الرابع والعشرون", 462, 39),
        JuzMetadata(25, "الجزء الخامس والعشرون", 482, 41),
        JuzMetadata(26, "الجزء السادس والعشرون", 502, 46),
        JuzMetadata(27, "الجزء السابع والعشرون", 522, 51),
        JuzMetadata(28, "الجزء الثامن والعشرون", 542, 58),
        JuzMetadata(29, "الجزء التاسع والعشرون", 562, 67),
        JuzMetadata(30, "الجزء الثلاثون", 582, 78)
    )

    val hizbList: List<HizbMetadata> by lazy {
        buildList {
            for (i in juzList.indices) {
                val juz = juzList[i]
                val nextStart = if (i < juzList.lastIndex) juzList[i + 1].startPage else TOTAL_PAGES + 1
                val firstHizbNum = (juz.number - 1) * 2 + 1
                val secondHizbNum = firstHizbNum + 1
                val midPage = juz.startPage + ((nextStart - juz.startPage) / 2)
                add(HizbMetadata(firstHizbNum, juz.number, juz.startPage))
                add(HizbMetadata(secondHizbNum, juz.number, midPage.coerceAtMost(TOTAL_PAGES)))
            }
        }
    }

    fun getSurahByNumber(surahNumber: Int): SurahMetadata {
        return surahs.getOrNull(surahNumber - 1) ?: surahs.first()
    }

    fun surahForPage(page: Int): SurahMetadata {
        val safePage = page.coerceIn(1, TOTAL_PAGES)
        var matched = surahs.first()
        for (surah in surahs) {
            if (surah.startPage <= safePage) {
                matched = surah
            } else {
                break
            }
        }
        return matched
    }

    fun juzForPage(page: Int): JuzMetadata {
        val safePage = page.coerceIn(1, TOTAL_PAGES)
        var matched = juzList.first()
        for (juz in juzList) {
            if (juz.startPage <= safePage) {
                matched = juz
            } else {
                break
            }
        }
        return matched
    }

    fun hizbForPage(page: Int): Int {
        val safePage = page.coerceIn(1, TOTAL_PAGES)
        var matched = 1
        for (hizb in hizbList) {
            if (hizb.startPage <= safePage) {
                matched = hizb.number
            } else {
                break
            }
        }
        return matched
    }

    /**
     * Authentic Page 1 (Al-Fatihah) & Page 2 (Al-Baqarah 1-5) bundled seed
     * so initial launch displays complete Uthmani & Tajweed Mushaf immediately.
     */
    fun getSeedPage(pageNumber: Int): MushafPageData? {
        return when (pageNumber) {
            1 -> MushafPageData(
                pageNumber = 1,
                primarySurahNumber = 1,
                primarySurahName = "سُورَةُ ٱلْفَاتِحَةِ",
                juzNumber = 1,
                hizbNumber = 1,
                isFromCache = true,
                ayahs = listOf(
                    seedAyah(1, 1, "سُورَةُ ٱلْفَاتِحَةِ", 1, 1, 1, 1,
                        "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                        "بِسْمِ [h:1[ٱ]للَّهِ [h:2[ٱ][l[ل]رَّحْمَ[n[ـٰ]نِ [h:3[ٱ][l[ل]رَّح[p[ِي]مِ"),
                    seedAyah(2, 1, "سُورَةُ ٱلْفَاتِحَةِ", 2, 1, 1, 1,
                        "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ",
                        "ٱلْحَمْدُ لِلَّهِ رَبِّ [h:4[ٱ]لْعَ[n[ـٰ]لَم[p[ِي]نَ"),
                    seedAyah(3, 1, "سُورَةُ ٱلْفَاتِحَةِ", 3, 1, 1, 1,
                        "ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                        "ٱ[l[ل]رَّحْمَ[n[ـٰ]نِ [h:5[ٱ][l[ل]رَّح[p[ِي]مِ"),
                    seedAyah(4, 1, "سُورَةُ ٱلْفَاتِحَةِ", 4, 1, 1, 1,
                        "مَٰلِكِ يَوْمِ ٱلدِّينِ",
                        "مَ[n[ـٰ]لِكِ يَوْمِ [h:6[ٱ][l[ل]دّ[p[ِي]نِ"),
                    seedAyah(5, 1, "سُورَةُ ٱلْفَاتِحَةِ", 5, 1, 1, 1,
                        "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
                        "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَع[p[ِي]نُ"),
                    seedAyah(6, 1, "سُورَةُ ٱلْفَاتِحَةِ", 6, 1, 1, 1,
                        "ٱهْدِنَا ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ",
                        "ٱهْدِنَا [h:7[ٱ][l[ل]صِّرَ[n[ـٰ]طَ [h:8[ٱ]لْمُسْتَق[p[ِي]مَ"),
                    seedAyah(7, 1, "سُورَةُ ٱلْفَاتِحَةِ", 7, 1, 1, 1,
                        "صِرَٰطَ ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ ٱلْمَغْضُوبِ عَلَيْهِمْ وَلَا ٱلضَّآلِّينَ",
                        "صِرَ[n[ـٰ]طَ [h:9[ٱ]لَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ [h:10[ٱ]لْمَغْضُوبِ عَلَيْهِمْ وَلَا [h:11[ٱ][l[ل]ضّ[m[َا]ٓلّ[p[ِي]نَ")
                )
            )
            2 -> MushafPageData(
                pageNumber = 2,
                primarySurahNumber = 2,
                primarySurahName = "سُورَةُ البَقَرَةِ",
                juzNumber = 1,
                hizbNumber = 1,
                isFromCache = true,
                ayahs = listOf(
                    seedAyah(8, 2, "سُورَةُ البَقَرَةِ", 1, 2, 1, 1,
                        "الٓمٓ",
                        "ال[m[ٓ]م[m[ٓ]"),
                    seedAyah(9, 2, "سُورَةُ البَقَرَةِ", 2, 2, 1, 1,
                        "ذَٰلِكَ ٱلْكِتَٰبُ لَا رَيْبَ ۛ فِيهِ ۛ هُدًى لِّلْمُتَّقِينَ",
                        "ذَ[n[ـٰ]لِكَ [h:12[ٱ]لْكِتَ[n[ـٰ]بُ لَا رَيْبَ ۛ فِيهِ ۛ هُد[G:13[ًى ل]ِّلْمُتَّق[p[ِي]نَ"),
                    seedAyah(10, 2, "سُورَةُ البَقَرَةِ", 3, 2, 1, 1,
                        "ٱلَّذِينَ يُؤْمِنُونَ بِٱلْغَيْبِ وَيُقِيمُونَ ٱلصَّلَوٰةَ وَمِمَّا رَزَقْنَٰهُمْ يُنفِقُونَ",
                        "ٱلَّذِينَ يُؤْمِنُونَ بِ[h:14[ٱ]لْغَيْبِ وَيُقِيمُونَ [h:15[ٱ][l[ل]صَّلَ[s[و][n[ٰ]ةَ وَمِ[g[مّ]َا رَزَ[q:16[قْ]نَ[n[ـٰ]هُمْ يُ[i:17[ن]فِق[p[ُو]نَ"),
                    seedAyah(11, 2, "سُورَةُ البَقَرَةِ", 4, 2, 1, 1,
                        "وَٱلَّذِينَ يُؤْمِنُونَ بِمَآ أُنزِلَ إِلَيْكَ وَمَآ أُنزِلَ مِن قَبْلِكَ وَبِٱلْءَاخِرَةِ هُمْ يُوقِنُونَ",
                        "وَ[h:18[ٱ]لَّذِينَ يُؤْمِنُونَ بِم[p[َا]ٓ أُ[i:19[ن]زِلَ إِلَيْكَ وَم[p[َا]ٓ أُ[i:20[ن]زِلَ مِ[i:21[ن] [q:22[قَ][q:23[بْ]لِكَ وَبِ[h:24[ٱ]لْءَاخِرَةِ هُمْ يُوقِن[p[ُو]نَ"),
                    seedAyah(12, 2, "سُورَةُ البَقَرَةِ", 5, 2, 1, 1,
                        "أُو۟لَٰٓئِكَ عَلَىٰ هُدًى مِّن رَّبِّهِمْ ۖ وَأُو۟لَٰٓئِكَ هُمُ ٱلْمُفْلِحُونَ",
                        "أُ[s[و]۟لَ[m[ـٰ]ٓئِكَ عَلَىٰ هُد[g:25[ًى م]ّ[G:26[ِن ر]َّبِّهِمْ ۖ وَأُ[s[و]۟لَ[m[ـٰ]ٓئِكَ هُمُ [h:27[ٱ]لْمُفْلِح[p[ُو]نَ")
                )
            )
            else -> null
        }
    }

    private fun seedAyah(
        globalNumber: Int,
        surahNumber: Int,
        surahName: String,
        numberInSurah: Int,
        page: Int,
        juz: Int,
        hizbQuarter: Int,
        uthmani: String,
        tajweed: String
    ): AyahItem = AyahItem(
        globalNumber = globalNumber,
        surahNumber = surahNumber,
        surahName = surahName,
        numberInSurah = numberInSurah,
        pageNumber = page,
        juzNumber = juz,
        hizbQuarter = hizbQuarter,
        uthmaniText = uthmani,
        tajweedText = tajweed,
        cleanText = ArabicTextUtils.normalizeArabic(uthmani),
        isSajda = false
    )
}
