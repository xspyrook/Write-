package com.example.crossword.data

import com.example.crossword.model.ClueEntry
import com.example.crossword.model.CrosswordLevel
import com.example.crossword.model.Difficulty
import com.example.crossword.model.WordDirection

object CrosswordLevels {

  private fun clue(
    direction: WordDirection,
    row: Int,
    col: Int,
    answer: String,
    clueText: String,
  ): ClueEntry =
    ClueEntry(
      number = 0, // Assigned automatically by CrosswordEngine in RTL reading order
      direction = direction,
      startRow = row,
      startCol = col,
      answer = answer,
      clue = clueText,
      orthographyNote = ArabicNormalizer.orthographyHintFor(answer),
    )

  val levels: List<CrosswordLevel> =
    listOf(
      // Stage 1: Easy 5x5
      CrosswordLevel(
        id = 1,
        title = "بداية الطريق",
        category = "الطبيعة والبيت",
        difficulty = Difficulty.EASY,
        rows = 5,
        cols = 5,
        clues =
          listOf(
            clue(WordDirection.ACROSS, 0, 0, "قمر", "جرم سماوي يضيء السماء ليلاً"),
            clue(WordDirection.ACROSS, 2, 0, "محيط", "مسطح مائي شاسع أكبر من البحر"),
            clue(WordDirection.ACROSS, 3, 2, "عين", "عضو الإبصار في جسم الإنسان"),
            clue(WordDirection.DOWN, 0, 0, "قلم", "أداة نستخدمها للكتابة والرسم"),
            clue(WordDirection.DOWN, 0, 2, "ربيع", "فصل تتفتح فيه الأزهار ويعتدل الجو"),
            clue(WordDirection.DOWN, 2, 3, "طير", "كائن حي يحلّق في السماء بجناحين"),
          ),
      ),
      // Stage 2: Easy 5x5
      CrosswordLevel(
        id = 2,
        title = "خيرات الأرض",
        category = "الحياة اليومية",
        difficulty = Difficulty.EASY,
        rows = 5,
        cols = 5,
        clues =
          listOf(
            clue(WordDirection.ACROSS, 0, 0, "مكتب", "طاولة أو مكان مخصص للعمل والدراسة"),
            clue(WordDirection.ACROSS, 2, 0, "زيتون", "شجرة مباركة يُستخرج من ثمارها الزيت"),
            clue(WordDirection.ACROSS, 4, 2, "فجر", "وقت انبلاج النور في أول الصباح"),
            clue(WordDirection.DOWN, 0, 0, "موز", "فاكهة صفراء لينة غنية بالبوتاسيوم"),
            clue(WordDirection.DOWN, 0, 2, "توت", "ثمار صغيرة حلوة تنمو على الشجيرات"),
            clue(WordDirection.DOWN, 2, 4, "نهر", "مجرى مائي طبيعي عذب"),
          ),
      ),
      // Stage 3: Easy 6x6
      CrosswordLevel(
        id = 3,
        title = "عالم الحياة",
        category = "مفردات شائعة",
        difficulty = Difficulty.EASY,
        rows = 6,
        cols = 6,
        clues =
          listOf(
            clue(WordDirection.ACROSS, 0, 0, "أسد", "حيوان مفترس يُلقب بملك الغابة"),
            clue(WordDirection.ACROSS, 2, 2, "كتاب", "مجموعة أوراق مطبوعة للقراءة والعلم"),
            clue(WordDirection.ACROSS, 4, 0, "كرم", "الجود والعطاء والسخاء مع الآخرين"),
            clue(WordDirection.ACROSS, 5, 3, "ورد", "أزهار جميلة زكية الرائحة"),
            clue(WordDirection.DOWN, 0, 0, "أسماك", "مخلوقات مائية تتنفس بالخياشيم"),
            clue(WordDirection.DOWN, 0, 2, "ديك", "ذكر الدجاج يصيح عند الفجر"),
            clue(WordDirection.DOWN, 0, 4, "عصا", "عود خشبي يُتوكأ عليه"),
            clue(WordDirection.DOWN, 2, 5, "بلاد", "جمع بلد، أوطان وأقطار"),
          ),
      ),
      // Stage 4: Medium 7x7
      CrosswordLevel(
        id = 4,
        title = "مدن وآفاق",
        category = "جغرافيا وثقافة",
        difficulty = Difficulty.MEDIUM,
        rows = 7,
        cols = 7,
        clues =
          listOf(
            clue(WordDirection.ACROSS, 0, 0, "بغداد", "عاصمة العراق وتُعرف بدار السلام"),
            clue(WordDirection.ACROSS, 2, 0, "رحلات", "أسفار وتنقلات لاستكشاف البلدان"),
            clue(WordDirection.ACROSS, 4, 0, "تفكير", "إعمال العقل للوصول إلى المعرفة والحل"),
            clue(WordDirection.ACROSS, 6, 2, "فرعون", "لقب كان يُطلق على ملوك مصر القديمة"),
            clue(WordDirection.DOWN, 0, 0, "بيروت", "عاصمة لبنان الساحلية"),
            clue(WordDirection.DOWN, 0, 2, "دول", "جمع دولة، كيانات سياسية ذات سيادة"),
            clue(WordDirection.DOWN, 0, 4, "دستور", "القانون الأعلى الذي ينظم شؤون الدولة"),
            clue(WordDirection.DOWN, 2, 6, "لبنان", "بلد عربي يشتهر بشجرة الأرز"),
            clue(WordDirection.DOWN, 4, 2, "كهف", "تجويف طبيعي واسع داخل الجبل"),
          ),
      ),
      // Stage 5: Medium 7x7
      CrosswordLevel(
        id = 5,
        title = "أضواء المعرفة",
        category = "العلوم والفضاء",
        difficulty = Difficulty.MEDIUM,
        rows = 7,
        cols = 7,
        clues =
          listOf(
            clue(WordDirection.ACROSS, 0, 0, "كوكب", "جرم سماوي معتم يدور حول نجم"),
            clue(WordDirection.ACROSS, 2, 0, "معلومات", "بيانات ومعارف منظمة ذات قيمة"),
            clue(WordDirection.ACROSS, 6, 3, "شتلة", "نبتة صغيرة تُغرس في التربة لتنمو"),
            clue(WordDirection.DOWN, 0, 0, "كيمياء", "علم يدرس تركيب المادة وتفاعلاتها"),
            clue(WordDirection.DOWN, 0, 2, "كتلة", "كمية المادة التي يحتويها الجسم"),
            clue(WordDirection.DOWN, 2, 4, "مجرات", "تجمعات هائلة من النجوم والسدم في الكون"),
            clue(WordDirection.DOWN, 2, 6, "تجربة", "اختبار علمي عملي للتحقق من فرضية"),
          ),
      ),
      // Stage 6: Medium 8x8
      CrosswordLevel(
        id = 6,
        title = "عبق التاريخ",
        category = "الأدب والتراث",
        difficulty = Difficulty.MEDIUM,
        rows = 8,
        cols = 8,
        clues =
          listOf(
            clue(WordDirection.ACROSS, 0, 0, "تاريخ", "سجل أحداث الماضي وحضارات الأمم"),
            clue(WordDirection.ACROSS, 2, 2, "حجاز", "إقليم تاريخي في غرب شبه الجزيرة العربية"),
            clue(WordDirection.ACROSS, 4, 3, "عمران", "تشييد المدن وبناء الحضارة الإنسانية"),
            clue(WordDirection.ACROSS, 7, 3, "قصيدة", "أبيات شعرية موزونة ذات قافية"),
            clue(WordDirection.DOWN, 0, 0, "تجارة", "بيع وشراء وتبادل السلع والخدمات"),
            clue(WordDirection.DOWN, 0, 2, "رمح", "سلاح قديم طويل ذو نصل حاد"),
            clue(WordDirection.DOWN, 0, 4, "خواتم", "جمع خاتم، حلية تُلبس في الأصابع"),
            clue(WordDirection.DOWN, 4, 3, "عريق", "أصيل الجذور وذو تاريخ قديم"),
            clue(WordDirection.DOWN, 4, 7, "نهضة", "انطلاقة حضارية وتقدم بعد ركود"),
          ),
      ),
      // Stage 7: Medium 8x8
      CrosswordLevel(
        id = 7,
        title = "آفاق المجتمع",
        category = "ثقافة ومجتمع",
        difficulty = Difficulty.MEDIUM,
        rows = 8,
        cols = 8,
        clues =
          listOf(
            clue(WordDirection.ACROSS, 0, 0, "مكتب", "حجرة مجهزة لإنجاز الأعمال الإدارية"),
            clue(WordDirection.ACROSS, 1, 5, "تاج", "حلية مرصعة يضعها الملوك على رؤوسهم"),
            clue(WordDirection.ACROSS, 2, 0, "رمان", "فاكهة غنية بالحبوب الياقوتية الحمراء"),
            clue(WordDirection.ACROSS, 5, 3, "جامعة", "مؤسسة أكاديمية للتعليم العالي والبحث"),
            clue(WordDirection.ACROSS, 7, 2, "تكريم", "إشادة بالمبدعين وتقدير لجهودهم"),
            clue(WordDirection.DOWN, 0, 0, "مدرسة", "مؤسسة تربوية لتنشئة الطلاب وتعليمهم"),
            clue(WordDirection.DOWN, 0, 3, "برنامج", "خطة عمل منظمة أو تطبيق حاسوبي"),
            clue(WordDirection.DOWN, 1, 5, "تعليم", "عملية نقل المعرفة وبناء المهارات"),
            clue(WordDirection.DOWN, 1, 7, "جريدة", "صحيفة دورية تنقل الأخبار والمقالات"),
            clue(WordDirection.DOWN, 5, 6, "علم", "معرفة موثقة أو راية ترفرف للوطن"),
          ),
      ),
      // Stage 8: Hard 9x9
      CrosswordLevel(
        id = 8,
        title = "مفكرو الحضارة",
        category = "فلسفة وتاريخ",
        difficulty = Difficulty.HARD,
        rows = 9,
        cols = 9,
        clues =
          listOf(
            clue(WordDirection.ACROSS, 0, 0, "خوارزمي", "عالم مسلم رائد أسس علم الجبر"),
            clue(WordDirection.ACROSS, 2, 0, "دعامة", "ركيزة متينة يقوم عليها البناء أو الفكرة"),
            clue(WordDirection.ACROSS, 4, 0, "نور", "ضياء ساطع يبدد الظلمة"),
            clue(WordDirection.ACROSS, 4, 4, "مبعوث", "مُرسَل في مهمة رسمية أو دبلوماسية"),
            clue(WordDirection.ACROSS, 6, 1, "رابطة", "صلة قوية ووشيجة تجمع بين طرفين"),
            clue(WordDirection.ACROSS, 8, 0, "لغة", "نسق من الرموز والأصوات للتعبير والتواصل"),
            clue(WordDirection.ACROSS, 8, 5, "حكمة", "قول سديد نابع من عمق التجربة والعقل"),
            clue(WordDirection.DOWN, 0, 0, "خلدون", "مؤرخ وفيلسوف عربي اشتهر بالمقدمة (ابن ...)"),
            clue(WordDirection.DOWN, 0, 3, "رحمة", "رأفة وعطف ولين قلب تجاه الآخرين"),
            clue(WordDirection.DOWN, 0, 6, "ينبوع", "عين ماء طبيعية تتفجر من باطن الأرض"),
            clue(WordDirection.DOWN, 4, 2, "رواية", "عمل أدبي سردي طويل متعدد الشخصيات"),
            clue(WordDirection.DOWN, 4, 4, "منطق", "علم يدرس قواعد التفكير والاستدلال السليم"),
            clue(WordDirection.DOWN, 4, 8, "ثقافة", "منظومة القيم والآداب والفنون لدى مجتمع"),
          ),
      ),
      // Stage 9: Hard 9x9
      CrosswordLevel(
        id = 9,
        title = "ألغاز العقل",
        category = "أدب ومنطق",
        difficulty = Difficulty.HARD,
        rows = 9,
        cols = 9,
        clues =
          listOf(
            clue(WordDirection.ACROSS, 0, 0, "فيلسوف", "مفكر يبحث في أصول المعرفة والحقيقة"),
            clue(WordDirection.ACROSS, 2, 0, "ميزان", "رمز للعدالة وأداة لقياس الكتلة"),
            clue(WordDirection.ACROSS, 2, 6, "ثقل", "وزن محسوس أو رجاحة وأهمية"),
            clue(WordDirection.ACROSS, 4, 0, "طبيعة", "العالم الفطري من جبال وبحار وكائنات"),
            clue(WordDirection.ACROSS, 6, 2, "ياقوت", "حجر كريم نفيس يشتهر بلونه الأحمر المتألق"),
            clue(WordDirection.ACROSS, 8, 4, "معرفة", "إدراك الحقائق والوعي بالعلوم والخبرة"),
            clue(WordDirection.DOWN, 0, 0, "فهم", "استيعاب المعنى وإدراك المقصود"),
            clue(WordDirection.DOWN, 0, 2, "لغز", "مسألة غامضة تحتاج إلى ذكاء وفطنة لحلها"),
            clue(WordDirection.DOWN, 0, 4, "وطنية", "انتماء صادق وإخلاص للأرض والوطن"),
            clue(WordDirection.DOWN, 2, 6, "ثوابت", "أسس ومبادئ راسخة لا تتغير"),
            clue(WordDirection.DOWN, 2, 8, "لمعان", "توهج وبريق ينعكس عن الأسطح المصقولة"),
            clue(WordDirection.DOWN, 4, 0, "طريقة", "منهج وأسلوب منظم للوصول إلى غاية"),
            clue(WordDirection.DOWN, 4, 2, "يقين", "علم ثابت جازم لا يخالطه شك"),
            clue(WordDirection.DOWN, 6, 4, "قيم", "مبادئ أخلاقية سامية توجه السلوك"),
          ),
      ),
      // Stage 10: Hard 10x10
      CrosswordLevel(
        id = 10,
        title = "قمة الإبداع",
        category = "التحدي الكبير",
        difficulty = Difficulty.HARD,
        rows = 10,
        cols = 10,
        clues =
          listOf(
            clue(WordDirection.ACROSS, 0, 0, "موسوعة", "مرجع شامل يضم شتى حقول العلم والمعرفة"),
            clue(WordDirection.ACROSS, 2, 0, "توافق", "انسجام وتقارب تام في وجهات النظر"),
            clue(WordDirection.ACROSS, 2, 6, "مركب", "سفينة تمخر البحر أو مزيج من عناصر"),
            clue(WordDirection.ACROSS, 4, 4, "ينابيع", "جمع ينبوع، عيون ماء عذب متدفقة"),
            clue(WordDirection.ACROSS, 5, 0, "ليلة", "فترة السكون والظلام من الغروب حتى الفجر"),
            clue(WordDirection.ACROSS, 6, 4, "فردوس", "بستان وارف الظلال والجنة العليا"),
            clue(WordDirection.ACROSS, 8, 1, "بوصلة", "أداة ملاحية تشير إبرتها نحو الشمال"),
            clue(WordDirection.ACROSS, 9, 6, "وطن", "الأرض التي ينتمي إليها الإنسان ويسكنها"),
            clue(WordDirection.DOWN, 0, 0, "مستقبل", "الزمن الآتي وما يحمله الغد"),
            clue(WordDirection.DOWN, 0, 2, "سحاب", "غيم يتجمع في الأفق حاملاً الغيث"),
            clue(WordDirection.DOWN, 0, 4, "عبقري", "نابغة ذو ذكاء استثنائي وإبداع فريد"),
            clue(WordDirection.DOWN, 0, 7, "تدريب", "ممارسة منظمة متواصلة لإتقان المهارات"),
            clue(WordDirection.DOWN, 1, 9, "مبدع", "مبتكر يبدع أفكاراً وأعمالاً أصيلة"),
            clue(WordDirection.DOWN, 4, 5, "نظرية", "إطار علمي متكامل يفسر الظواهر المدروسة"),
            clue(WordDirection.DOWN, 4, 8, "ياسمين", "زهرة بيضاء عطرية تشتهر بعبقها"),
            clue(WordDirection.DOWN, 5, 1, "يكتب", "يدوّن الأفكار والكلمات بالحبر على الورق"),
          ),
      ),
    )

  fun findById(id: Int): CrosswordLevel = levels.firstOrNull { it.id == id } ?: levels.first()
}
