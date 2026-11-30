package com.example.data.model

import java.util.Calendar

object AyahOfTheDayCatalog {

    val ayahs: List<AyahOfTheDay> = listOf(
        AyahOfTheDay(
            surahNumber = 13,
            surahName = "الرعد",
            ayahNumber = 28,
            pageNumber = 252,
            uthmaniText = "ٱلَّذِينَ ءَامَنُوا۟ وَتَطْمَئِنُّ قُلُوبُهُم بِذِكْرِ ٱللَّهِ ۗ أَلَا بِذِكْرِ ٱللَّهِ تَطْمَئِنُّ ٱلْقُلُوبُ",
            muyassarNote = "الذين آمنوا بالله وتستقر نفوسهم وتأنس بذكره؛ فبذكر الله وحده تسكن القلوب وتزول وحشتها."
        ),
        AyahOfTheDay(
            surahNumber = 94,
            surahName = "الشرح",
            ayahNumber = 5,
            pageNumber = 596,
            uthmaniText = "فَإِنَّ مَعَ ٱلْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ ٱلْعُسْرِ يُسْرًا",
            muyassarNote = "لا يغلب عسرٌ يسرين؛ فإن مع الشدة والضيق فرجاً وتيسيراً قريباً من الله تعالى."
        ),
        AyahOfTheDay(
            surahNumber = 2,
            surahName = "البقرة",
            ayahNumber = 186,
            pageNumber = 29,
            uthmaniText = "وَإِذَا سَأَلَكَ عِبَادِى عَنِّى فَإِنِّى قَرِيبٌ ۖ أُجِيبُ دَعْوَةَ ٱلدَّاعِ إِذَا دَعَانِ",
            muyassarNote = "الله قريب من عباده المؤمنين، يسمع دعاءهم ويجيب رجاءهم متى أخلصوا له القصد."
        ),
        AyahOfTheDay(
            surahNumber = 39,
            surahName = "الزمر",
            ayahNumber = 53,
            pageNumber = 464,
            uthmaniText = "قُلْ يَٰعِبَادِىَ ٱلَّذِينَ أَسْرَفُوا۟ عَلَىٰٓ أَنفُسِهِمْ لَا تَقْنَطُوا۟ مِن رَّحْمَةِ ٱللَّهِ ۚ إِنَّ ٱللَّهَ يَغْفِرُ ٱلذُّنُوبَ جَمِيعًا",
            muyassarNote = "نداء رحمة واسع يفتح باب الأمل والتوبة لكل من أذنب؛ فإن الله يغفر الذنوب كلها لمن تاب."
        ),
        AyahOfTheDay(
            surahNumber = 65,
            surahName = "الطلاق",
            ayahNumber = 3,
            pageNumber = 558,
            uthmaniText = "وَمَن يَتَوَكَّلْ عَلَى ٱللَّهِ فَهُوَ حَسْبُهُۥٓ ۚ إِنَّ ٱللَّهَ بَٰلِغُ أَمْرِهِۦ",
            muyassarNote = "من فوّض أمره إلى الله واعتمد عليه كفاه ما أهمّه وأصلح شأنه."
        ),
        AyahOfTheDay(
            surahNumber = 2,
            surahName = "البقرة",
            ayahNumber = 152,
            pageNumber = 23,
            uthmaniText = "فَٱذْكُرُونِىٓ أَذْكُرْكُمْ وَٱشْكُرُوا۟ لِى وَلَا تَكْفُرُونِ",
            muyassarNote = "اذكروا الله بالطاعة والثناء يذكركم بالرحمة والمغفرة، واشكروا نعمه يزدكم من فضله."
        ),
        AyahOfTheDay(
            surahNumber = 14,
            surahName = "إبراهيم",
            ayahNumber = 7,
            pageNumber = 256,
            uthmaniText = "لَئِن شَكَرْتُمْ لَأَزِيدَنَّكُمْ",
            muyassarNote = "وعدٌ إلهي ثابت بأن شكر النعم بالقلب واللسان والعمل سبب لزيادتها وبركتها."
        ),
        AyahOfTheDay(
            surahNumber = 3,
            surahName = "آل عمران",
            ayahNumber = 139,
            pageNumber = 67,
            uthmaniText = "وَلَا تَهِنُوا۟ وَلَا تَحْزَنُوا۟ وَأَنتُمُ ٱلْأَعْلَوْنَ إِن كُنتُم مُّؤْمِنِينَ",
            muyassarNote = "دعوة للثبات وعلو الهمة وعدم الضعف أو الحزن ما دام المؤمن معتصماً بإيمانه بالله."
        ),
        AyahOfTheDay(
            surahNumber = 17,
            surahName = "الإسراء",
            ayahNumber = 9,
            pageNumber = 283,
            uthmaniText = "إِنَّ هَٰذَا ٱلْقُرْءَانَ يَهْدِى لِلَّتِى هِىَ أَقْوَمُ وَيُبَشِّرُ ٱلْمُؤْمِنِينَ",
            muyassarNote = "يرشد هذا القرآن إلى أعدل الطرق وأصوبها في العقيدة والعمل والأخلاق."
        ),
        AyahOfTheDay(
            surahNumber = 29,
            surahName = "العنكبوت",
            ayahNumber = 69,
            pageNumber = 404,
            uthmaniText = "وَٱلَّذِينَ جَٰهَدُوا۟ فِينَا لَنَهْدِيَنَّهُمْ سُبُلَنَا ۚ وَإِنَّ ٱللَّهَ لَمَعَ ٱلْمُحْسِنِينَ",
            muyassarNote = "من صدق في السعي والاجتهاد إلى مرضاة الله وفّقه الله وفتح له أبواب الهداية."
        ),
        AyahOfTheDay(
            surahNumber = 40,
            surahName = "غافر",
            ayahNumber = 60,
            pageNumber = 474,
            uthmaniText = "وَقَالَ رَبُّكُمُ ٱدْعُونِىٓ أَسْتَجِبْ لَكُمْ",
            muyassarNote = "الدعاء عبادة عظيمة فتح الله بها باب القرب والإجابة لعباده الصادقين."
        ),
        AyahOfTheDay(
            surahNumber = 41,
            surahName = "فصلت",
            ayahNumber = 34,
            pageNumber = 480,
            uthmaniText = "ٱدْفَعْ بِٱلَّتِى هِىَ أَحْسَنُ فَإِذَا ٱلَّذِى بَيْنَكَ وَبَيْنَهُۥ عَدَٰوَةٌ كَأَنَّهُۥ وَلِىٌّ حَمِيمٌ",
            muyassarNote = "قابِل الإساءة بالإحسان والصفح؛ فإن ذلك يطفئ الخصومة ويحوّل العداوة إلى مودة."
        ),
        AyahOfTheDay(
            surahNumber = 93,
            surahName = "الضحى",
            ayahNumber = 5,
            pageNumber = 596,
            uthmaniText = "وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ",
            muyassarNote = "بشارة جبر وطمأنينة بأن عطاء الله وفضله يرضي القلب ويكفي العبد."
        ),
        AyahOfTheDay(
            surahNumber = 2,
            surahName = "البقرة",
            ayahNumber = 286,
            pageNumber = 49,
            uthmaniText = "لَا يُكَلِّفُ ٱللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
            muyassarNote = "من رحمة الله وعدله أنه لا يكلف أحداً فوق طاقته وقدرته."
        )
    )

    fun forToday(): AyahOfTheDay {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return ayahs[dayOfYear % ayahs.size]
    }
}
