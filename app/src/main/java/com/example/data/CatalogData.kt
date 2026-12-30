package com.example.data

import com.example.R

object CatalogData {

    val books: List<CatalogBook> = listOf(
        CatalogBook(
            id = "bk_mpsc_polity",
            title = "भारताची राज्यघटना व प्रशासन",
            subtitle = "MPSC राज्यसेवा आणि गट ब साठी संपूर्ण राज्यशास्त्र",
            author = "दृष्टी AI",
            examTrack = ExamTrack.MPSC,
            format = BookFormat.COMBO,
            price = 485,
            mrp = 690,
            rating = 4.9,
            reviewCount = 2480,
            pages = 612,
            edition = "२०२६ सुधारित आवृत्ती",
            language = "मराठी + इंग्रजी संज्ञा",
            badge = "सर्वाधिक विक्री",
            description = "संविधानिक रचना, मूलभूत हक्क, संसद, सर्वोच्च न्यायालय, पंचायतराज (७३ व ७४ वी घटनादुरुस्ती) आणि महाराष्ट्र प्रशासनाचे सखोल व सोप्या भाषेतील विवेचन.",
            highlights = listOf(
                "१,२००+ प्रकरणनिहाय MPSC पूर्व व मुख्य PYQ प्रश्न",
                "कलम तुलना तक्ते आणि घटनादुरुस्ती कालरेषा",
                "उजळणीसाठी मोफत PDF पुस्तिका समाविष्ट"
            ),
            spineColorHex = 0xFF0B2341,
            imageRes = R.drawable.img_books_collection
        ),
        CatalogBook(
            id = "bk_upsc_history",
            title = "आधुनिक भारताचा इतिहास (१७५७–१९४७)",
            subtitle = "UPSC नागरी सेवा परीक्षेसाठी विश्लेषणात्मक संदर्भग्रंथ",
            author = "दृष्टी AI",
            examTrack = ExamTrack.UPSC,
            format = BookFormat.PAPERBACK,
            price = 520,
            mrp = 750,
            rating = 4.8,
            reviewCount = 3110,
            pages = 548,
            edition = "११ वी आवृत्ती",
            language = "मराठी",
            badge = "टॉप रेटेड",
            description = "ब्रिटिश विस्तार, सामाजिक-धार्मिक सुधारणा चळवळी, शेतकरी उठाव, गांधीयुगीन आंदोलने आणि संविधानिक विकासाचा सखोल आढावा.",
            highlights = listOf(
                "प्रत्येक प्रकरणानंतर मुख्य परीक्षा उत्तरलेखन साचे",
                "राष्ट्रीय चळवळीची कालक्रमानुसार नकाशा मालिका",
                "UPSC पूर्व परीक्षेच्या धर्तीवर विधाननिहाय प्रश्नसंच"
            ),
            spineColorHex = 0xFF5A1E2B,
            imageRes = R.drawable.img_hero_exam_prep
        ),
        CatalogBook(
            id = "bk_police_guide",
            title = "पोलीस भरती संपूर्ण मार्गदर्शक",
            subtitle = "मराठी, गणित, बुद्धिमत्ता, GK + २५ प्रश्नपत्रिका संच",
            author = "दृष्टी AI",
            examTrack = ExamTrack.POLICE,
            format = BookFormat.PAPERBACK,
            price = 340,
            mrp = 499,
            rating = 4.9,
            reviewCount = 5620,
            pages = 480,
            edition = "२०२६ भरती विशेष",
            language = "मराठी",
            badge = "मोठी मागणी",
            description = "महाराष्ट्र पोलीस शिपाई, SRPF व चालक भरतीच्या लेखी परीक्षेसाठी अंकगणित व बुद्धिमत्तेच्या शॉर्टकट ट्रिक्ससह परिपूर्ण पुस्तक.",
            highlights = listOf(
                "२५ जिल्हास्तरीय सोडवलेल्या मागील प्रश्नपत्रिका",
                "पोलीस प्रशासन व महाराष्ट्र जिल्हा विशेष GK तक्ते",
                "वेगवान गणित व बुद्धिमत्ता शॉर्टकट पुस्तिका"
            ),
            spineColorHex = 0xFF1B4332,
            imageRes = R.drawable.img_books_collection
        ),
        CatalogBook(
            id = "bk_talathi_combo",
            title = "तलाठी व सरळसेवा ४-इन-१ संच",
            subtitle = "मराठी, इंग्रजी, बुद्धिमत्ता व GS (TCS पॅटर्न)",
            author = "दृष्टी AI",
            examTrack = ExamTrack.TALATHI,
            format = BookFormat.COMBO,
            price = 599,
            mrp = 950,
            rating = 4.7,
            reviewCount = 1940,
            pages = 720,
            edition = "TCS / IBPS पॅटर्न",
            language = "मराठी + इंग्रजी",
            badge = "३७% सूट",
            description = "तलाठी भरती, जिल्हा परिषद, नगर परिषद व वनरक्षक परीक्षांसाठी नवीनतम TCS/IBPS प्रश्नप्रणालीवर आधारित चार पुस्तकांचा परिपूर्ण संच.",
            highlights = listOf(
                "१,८००+ TCS पॅटर्न स्पष्टीकरणासह सोडवलेले MCQ",
                "मराठी व्याकरण, वाक्प्रचार व म्हणींचा विशेष विभाग",
                "प्रवासात अभ्यासासाठी त्वरित ई-बुक प्रवेश"
            ),
            spineColorHex = 0xFF7A4B00,
            imageRes = R.drawable.img_books_collection
        ),
        CatalogBook(
            id = "bk_gatbc_pyq",
            title = "MPSC संयुक्त गट ब व क PYQ बँक",
            subtitle = "PSI • STI • ASO • लिपिक-टंकलेखक (२०१५–२०२५)",
            author = "दृष्टी AI",
            examTrack = ExamTrack.GAT_BC,
            format = BookFormat.EBOOK,
            price = 219,
            mrp = 350,
            rating = 4.8,
            reviewCount = 1425,
            pages = 390,
            edition = "डिजिटल स्मार्ट PDF",
            language = "मराठी + इंग्रजी",
            badge = "त्वरित ई-बुक",
            description = "संयुक्त पूर्व परीक्षेतील इतिहास, भूगोल, राज्यशास्त्र, अर्थशास्त्र, विज्ञान व चालू घडामोडींचे प्रकरणनिहाय विश्लेषणात्मक प्रश्नसंच.",
            highlights = listOf(
                "क्लिकेबल विषय सूची व सविस्तर स्पष्टीकरण",
                "मागील १० वर्षांचे गुणभार विश्लेषण",
                "प्रिंट करण्यायोग्य A4 उजळणी फ्लॅशकार्ड्स"
            ),
            spineColorHex = 0xFF284266,
            imageRes = R.drawable.img_live_class_studio
        ),
        CatalogBook(
            id = "bk_upsc_econ",
            title = "भारतीय अर्थव्यवस्था व अर्थसंकल्प सार",
            subtitle = "आर्थिक पाहणी, केंद्रीय अर्थसंकल्प व बँकिंग संकल्पना",
            author = "दृष्टी AI",
            examTrack = ExamTrack.UPSC,
            format = BookFormat.COMBO,
            price = 445,
            mrp = 620,
            rating = 4.8,
            reviewCount = 1830,
            pages = 468,
            edition = "२०२६–२७ आवृत्ती",
            language = "मराठी + इंग्रजी",
            badge = "अद्ययावत",
            description = "मौद्रिक धोरण, राजकोषीय तूट, चलनवाढ निर्देशांक, WTO, कृषी MSP आणि ताज्या अर्थसंकल्पाचे सोपे व चित्रमय स्पष्टीकरण.",
            highlights = listOf(
                "केंद्रीय अर्थसंकल्प व आर्थिक पाहणीचे इन्फोग्राफिक सार",
                "MPSC साठी महाराष्ट्र अर्थव्यवस्था पूरक प्रकरण",
                "२५०+ विश्लेषणात्मक सराव MCQ प्रश्न"
            ),
            spineColorHex = 0xFF1B5E9A,
            imageRes = R.drawable.img_hero_exam_prep
        )
    )

    val courses: List<CatalogCourse> = listOf(
        CatalogCourse(
            id = "crs_rajyaseva_2026",
            title = "MPSC राज्यसेवा एकत्रित बॅच",
            subtitle = "पूर्व + वर्णनात्मक मुख्य परीक्षा GS + CSAT",
            instructor = "दृष्टी AI",
            instructorTitle = "विशेष एकत्रित बॅच",
            examTrack = ExamTrack.MPSC,
            language = "मराठी + इंग्रजी",
            rating = 4.9,
            learnersLabel = "१४.२ हजार विद्यार्थी",
            durationHours = 320,
            badge = "प्रमुख बॅच",
            includedInPro = true,
            singleCoursePrice = 4999,
            overview = "MPSC च्या नवीन वर्णनात्मक अभ्यासक्रमानुसार पायाभूत ते प्रगत मार्गदर्शन, साप्ताहिक उत्तरलेखन सराव आणि द्विभाषिक संकल्पना नकाशे.",
            thumbnailRes = R.drawable.img_course_foundation,
            lessons = listOf(
                CourseLesson("l_rs_1", "अभ्यासक्रम नियोजन व पुस्तक यादी", "मार्गदर्शन", 28, true, "GS पेपर १–४ चा गुणभार, दैनंदिन वेळापत्रक व नोट्स काढण्याची पद्धत."),
                CourseLesson("l_rs_2", "ऐतिहासिक पार्श्वभूमी व रेग्युलेटिंग ॲक्ट", "राज्यशास्त्र", 54, true, "१७७३ पासून भारत सरकार कायदा १९३५ पर्यंतची संविधानिक वाटचाल."),
                CourseLesson("l_rs_3", "उद्देशिका, सार्वभौमत्व व मूलभूत संरचना", "राज्यशास्त्र", 62, false, "केशवानंद भारती निकाल आणि पूर्व परीक्षेसाठी महत्त्वाचे शब्द."),
                CourseLesson("l_rs_4", "महाराष्ट्राचा प्राकृतिक भूगोल व नद्या", "भूगोल", 49, false, "सह्याद्री घाट, गोदावरी-कृष्णा खोरे आणि मान्सून पर्जन्यमान."),
                CourseLesson("l_rs_5", "राजकोषीय धोरण, FRBM व राज्य अर्थसंकल्प", "अर्थशास्त्र", 58, false, "महसुली व भांडवली खर्च, GST आणि तुटीची उद्दिष्टे.")
            )
        ),
        CatalogCourse(
            id = "crs_upsc_gs",
            title = "UPSC CSE संकल्प GS फाउंडेशन",
            subtitle = "पूर्व + मुख्य परीक्षा संपूर्ण संकल्पना स्पष्टता",
            instructor = "दृष्टी AI",
            instructorTitle = "फाउंडेशन बॅच",
            examTrack = ExamTrack.UPSC,
            language = "मराठी + इंग्रजी",
            rating = 4.9,
            learnersLabel = "१९.८ हजार विद्यार्थी",
            durationHours = 450,
            badge = "प्रो मध्ये समाविष्ट",
            includedInPro = true,
            singleCoursePrice = 6999,
            overview = "NCERT पासून प्रगत संदर्भग्रंथांपर्यंत सखोल अभ्यास, चालू घडामोडींची सांगड आणि १५०/२५० शब्दांचे प्रभावी मुख्य उत्तरलेखन.",
            thumbnailRes = R.drawable.img_hero_exam_prep,
            lessons = listOf(
                CourseLesson("l_up_1", "UPSC प्रश्नप्रणाली विश्लेषण (मागील ५ वर्षे)", "रणनीती", 35, true, "पर्याय बाद करण्याची पद्धत आणि स्थिर-चालू घडामोडी दुवा."),
                CourseLesson("l_up_2", "सिंधू संस्कृती ते मौर्य प्रशासन", "प्राचीन इतिहास", 52, false, "नगररचना, अर्थशास्त्र स्तंभ आणि अशोकाचे शिलालेख."),
                CourseLesson("l_up_3", "मौद्रिक धोरण व RBI साधने", "अर्थशास्त्र", 64, false, "रेपो दर, SDF, CRR आणि महागाई नियंत्रण."),
                CourseLesson("l_up_4", "संसदीय विशेषाधिकार व समित्या", "राज्यशास्त्र", 48, false, "लोकलेखा समिती, अंदाज समिती व पक्षांतर बंदी कायदा.")
            )
        ),
        CatalogCourse(
            id = "crs_police_fast",
            title = "पोलीस भरती ९०-दिवस निवड बॅच",
            subtitle = "गणित, बुद्धिमत्ता, मराठी व्याकरण व GK",
            instructor = "दृष्टी AI",
            instructorTitle = "वेगवान निवड बॅच",
            examTrack = ExamTrack.POLICE,
            language = "मराठी",
            rating = 4.8,
            learnersLabel = "२६.४ हजार विद्यार्थी",
            durationHours = 140,
            badge = "लोकप्रिय",
            includedInPro = true,
            singleCoursePrice = 1499,
            overview = "१०० गुणांच्या पोलीस भरती लेखी परीक्षेसाठी शॉर्टकट गणित, अचूक मराठी व्याकरण आणि दैनंदिन वेगवान प्रश्नसराव असलेली बॅच.",
            thumbnailRes = R.drawable.img_live_class_studio,
            lessons = listOf(
                CourseLesson("l_pb_1", "टक्केवारी व सरळव्याज शॉर्टकट ट्रिक्स", "अंकगणित", 42, true, "३० सेकंदात टक्केवारी, नफा-तोटा आणि सरळव्याज प्रश्न सोडवा."),
                CourseLesson("l_pb_2", "वर्णमाला, संधी आणि विभक्ती विचार", "मराठी व्याकरण", 46, false, "परीक्षेत वारंवार येणारे नियम आणि अपवाद उदाहरणे."),
                CourseLesson("l_pb_3", "दिशाबोध व नातेसंबंध प्रश्नसराव", "बुद्धिमत्ता", 38, false, "आकृती काढून अचूक उत्तर काढण्याची पद्धत."),
                CourseLesson("l_pb_4", "महाराष्ट्र जिल्हे व पोलीस प्रशासन GK", "सामान्य ज्ञान", 50, false, "प्रशासकीय विभाग, राष्ट्रीय उद्याने व कायदा-सुव्यवस्था.")
            )
        ),
        CatalogCourse(
            id = "crs_combine_gatbc",
            title = "MPSC संयुक्त गट ब व क क्रॅश कोर्स",
            subtitle = "PSI • STI • ASO • कर सहाय्यक",
            instructor = "दृष्टी AI",
            instructorTitle = "संयुक्त पूर्व व मुख्य बॅच",
            examTrack = ExamTrack.GAT_BC,
            language = "मराठी + इंग्रजी",
            rating = 4.8,
            learnersLabel = "११.५ हजार विद्यार्थी",
            durationHours = 190,
            badge = "उजळणी प्रो",
            includedInPro = true,
            singleCoursePrice = 2499,
            overview = "संयुक्त गट ब व क पूर्व परीक्षेतील ६० मिनिटांत १०० प्रश्नांचे वेळेचे अचूक नियोजन व उच्च-गुणभार विषयांची वेगवान उजळणी.",
            thumbnailRes = R.drawable.img_course_foundation,
            lessons = listOf(
                CourseLesson("l_gb_1", "६०-मिनिटे वेळ व्यवस्थापन आराखडा", "परीक्षा रणनीती", 25, true, "नकारात्मक गुणांकनात कमाल गुण मिळवण्याचे नियोजन."),
                CourseLesson("l_gb_2", "महाराष्ट्रातील समाजसुधारक", "इतिहास", 56, false, "फुले, शाहू, आंबेडकर, आगरकर व कर्वे यांचे कार्य."),
                CourseLesson("l_gb_3", "पंचवार्षिक योजना व नीती आयोग", "अर्थशास्त्र", 44, false, "विकासदर, दारिद्र्य समित्या व प्रमुख योजना.")
            )
        ),
        CatalogCourse(
            id = "crs_talathi_tcs",
            title = "तलाठी व ZP सरळसेवा बूस्टर",
            subtitle = "TCS/IBPS पॅटर्न पूर्ण सराव कोर्स",
            instructor = "दृष्टी AI",
            instructorTitle = "TCS / IBPS पॅटर्न बॅच",
            examTrack = ExamTrack.TALATHI,
            language = "मराठी + इंग्रजी",
            rating = 4.7,
            learnersLabel = "१६.९ हजार विद्यार्थी",
            durationHours = 125,
            badge = "TCS पॅटर्न",
            includedInPro = true,
            singleCoursePrice = 1299,
            overview = "मराठी, इंग्रजी, बुद्धिमत्ता आणि सामान्य ज्ञान या चारही स्तंभांवर आधारित शिफ्टनिहाय प्रश्नपत्रिका विश्लेषण.",
            thumbnailRes = R.drawable.img_books_collection,
            lessons = listOf(
                CourseLesson("l_tl_1", "समानार्थी, विरुद्धार्थी व Active-Passive", "इंग्रजी", 40, true, "TCS मधील सर्वाधिक वारंवार येणारा शब्दसंग्रह व नियम."),
                CourseLesson("l_tl_2", "प्रयोग, समास आणि अलंकार सराव", "मराठी", 45, false, "उदाहरणांसह अचूक ओळखण्याची सोपी पद्धत."),
                CourseLesson("l_tl_3", "RTI २००५ व महसूल विभाग मूलतत्त्वे", "GS विशेष", 36, false, "परीक्षेत विचारली जाणारी महत्त्वाची कलमे व कालमर्यादा.")
            )
        )
    )

    val liveSessions: List<LiveClassSession> = listOf(
        LiveClassSession(
            id = "live_now_polity",
            title = "मूलभूत हक्क विरुद्ध मार्गदर्शक तत्त्वे — महत्त्वाचे खटले",
            subject = "भारतीय राज्यशास्त्र",
            educator = "दृष्टी AI",
            examTrack = ExamTrack.MPSC,
            status = LiveStatus.LIVE_NOW,
            dayGroup = "सध्या सुरू",
            timeLabel = "लाईव्ह • ४२ मिनिटे झाली",
            durationMinutes = 75,
            learnersCount = 1284,
            topicSummary = "कलम १४, १९, २१ आणि मिनर्व्हा मिल्स खटल्याचे MPSC राज्यसेवा व UPSC पूर्व परीक्षेच्या दृष्टीने लाईव्ह विश्लेषण.",
            keyBoardNotes = listOf(
                "कलम १३(२): राज्य मूलभूत हक्क कमी करू शकत नाही; न्यायालयीन पुनर्विलोकन लागू.",
                "मिनर्व्हा मिल्स (१९८०): भाग ३ व भाग ४ मधील समतोल ही मूलभूत संरचना आहे.",
                "कलम २१अ (८६ वी दुरुस्ती, २००२): ६ ते १४ वयोगटासाठी मोफत व सक्तीचे शिक्षण.",
                "रिट अधिकारक्षेत्र: सर्वोच्च न्यायालय (कलम ३२) विरुद्ध उच्च न्यायालय (कलम २२६)."
            ),
            thumbnailRes = R.drawable.img_course_foundation
        ),
        LiveClassSession(
            id = "live_today_current",
            title = "दैनंदिन चालू घडामोडी व PIB संपादकीय विश्लेषण",
            subject = "चालू घडामोडी",
            educator = "दृष्टी AI",
            examTrack = ExamTrack.UPSC,
            status = LiveStatus.UPCOMING,
            dayGroup = "आज",
            timeLabel = "आज • रात्री ८:०० वा.",
            durationMinutes = 60,
            learnersCount = 940,
            topicSummary = "राष्ट्रीय निर्देशांक, RBI अद्यतने, संरक्षण सराव आणि महाराष्ट्र मंत्रिमंडळ निर्णयांचे परीक्षेसाठी उपयुक्त सार.",
            keyBoardNotes = listOf(
                "प्रत्येक सरकारी योजना संबंधित मंत्रालय व उद्दिष्ट वर्षाशी जोडून लक्षात ठेवा.",
                "बातमीतील संविधानिक व वैधानिक संस्थांमधील फरक टिपून घ्या."
            ),
            thumbnailRes = R.drawable.img_hero_exam_prep
        ),
        LiveClassSession(
            id = "live_today_police",
            title = "पोलीस भरती: गणित व बुद्धिमत्ता वेगवान सराव",
            subject = "गणित व बुद्धिमत्ता",
            educator = "दृष्टी AI",
            examTrack = ExamTrack.POLICE,
            status = LiveStatus.UPCOMING,
            dayGroup = "आज",
            timeLabel = "आज • रात्री ९:१५ वा.",
            durationMinutes = 50,
            learnersCount = 1620,
            topicSummary = "रेल्वे, काम-काळ-वेग, टक्केवारी व सांकेतिक भाषा यांवरील पोलीस भरतीतील निवडक प्रश्नांचा लाईव्ह वेगवान सराव.",
            keyBoardNotes = listOf(
                "km/hr ते m/s रूपांतरणासाठी ५/१८ ने गुणा.",
                "काम व वेळ: एकूण काम काढण्यासाठी लसावि (LCM) पद्धत वापरा."
            ),
            thumbnailRes = R.drawable.img_live_class_studio
        ),
        LiveClassSession(
            id = "live_tmrw_talathi",
            title = "तलाठी इंग्रजी व्याकरण व TCS प्रश्नपत्रिका मार्गदर्शन",
            subject = "इंग्रजी व्याकरण",
            educator = "दृष्टी AI",
            examTrack = ExamTrack.TALATHI,
            status = LiveStatus.UPCOMING,
            dayGroup = "उद्या",
            timeLabel = "उद्या • सकाळी ७:३० वा.",
            durationMinutes = 55,
            learnersCount = 610,
            topicSummary = "Error spotting, Question tags, Reported speech व अलीकडील TCS शिफ्टमधील महत्त्वाचे शब्दप्रयोग.",
            keyBoardNotes = listOf(
                "वाक्यरचना तपासताना आधी कर्ता-क्रियापद एकमत (Subject-Verb agreement) पहा."
            ),
            thumbnailRes = R.drawable.img_books_collection
        ),
        LiveClassSession(
            id = "live_rec_maharashtra",
            title = "महाराष्ट्राचा आधुनिक इतिहास: समाजसुधारक महामॅरेथॉन",
            subject = "इतिहास",
            educator = "दृष्टी AI",
            examTrack = ExamTrack.GAT_BC,
            status = LiveStatus.RECORDED,
            dayGroup = "मागील रेकॉर्डिंग्ज",
            timeLabel = "रेकॉर्डेड • २ तास १० मि.",
            durationMinutes = 130,
            learnersCount = 4810,
            topicSummary = "सत्यशोधक समाज, प्रार्थना समाज, डिप्रेस्ड क्लासेस मिशन आणि संयुक्त महाराष्ट्र चळवळीची परिपूर्ण उजळणी.",
            keyBoardNotes = listOf(
                "१८७३: महात्मा जोतीराव फुले यांनी पुण्यात सत्यशोधक समाजाची स्थापना केली.",
                "१८६७: डॉ. आत्माराम पांडुरंग यांनी मुंबईत प्रार्थना समाजाची स्थापना केली."
            ),
            thumbnailRes = R.drawable.img_course_foundation
        )
    )

    val mockTests: List<MockTestPaper> = listOf(
        MockTestPaper(
            id = "tst_mpsc_mini",
            title = "MPSC राज्यसेवा पूर्व मिनी मॉक #१",
            examTrack = ExamTrack.MPSC,
            difficulty = "मध्यम",
            durationMinutes = 12,
            positiveMarks = 2.0,
            negativeMarks = 0.5,
            badge = "शिफारस केलेली",
            description = "राज्यशास्त्र, महाराष्ट्राचा इतिहास, भूगोल व अर्थशास्त्रावरील ८ उच्च-गुणभार प्रश्न (+२ / -०.५).",
            questions = listOf(
                MockQuestion(
                    id = "q_rs_1",
                    subject = "राज्यशास्त्र",
                    prompt = "मूलभूत हक्कांच्या अंमलबजावणीसाठी सर्वोच्च न्यायालयाला रिट जारी करण्याचा अधिकार कोणत्या कलमान्वये दिला आहे?",
                    options = listOf("कलम २२६", "कलम ३२", "कलम १३६", "कलम १४२"),
                    correctIndex = 1,
                    explanation = "कलम ३२ अन्वये नागरिक थेट सर्वोच्च न्यायालयात दाद मागू शकतात. डॉ. बाबासाहेब आंबेडकर यांनी याला संविधानाचा 'आत्मा' म्हटले आहे. कलम २२६ हे उच्च न्यायालयाशी संबंधित आहे."
                ),
                MockQuestion(
                    id = "q_rs_2",
                    subject = "इतिहास",
                    prompt = "२४ सप्टेंबर १८७३ रोजी पुण्यात सत्यशोधक समाजाची स्थापना कोणी केली?",
                    options = listOf("गोपाळ गणेश आगरकर", "महादेव गोविंद रानडे", "महात्मा जोतीराव फुले", "राजर्षी शाहू महाराज"),
                    correctIndex = 2,
                    explanation = "बहुजन समाजाच्या उद्धारासाठी आणि सामाजिक समतेसाठी महात्मा जोतीराव फुले यांनी १८७३ मध्ये सत्यशोधक समाजाची स्थापना केली."
                ),
                MockQuestion(
                    id = "q_rs_3",
                    subject = "भूगोल",
                    prompt = "'दक्षिण गंगा' म्हणून ओळखली जाणारी कोणती नदी महाराष्ट्रातील त्र्यंबकेश्वर येथे उगम पावते?",
                    options = listOf("कृष्णा", "तापी", "गोदावरी", "नर्मदा"),
                    correctIndex = 2,
                    explanation = "गोदावरी नदी नाशिक जिल्ह्यातील त्र्यंबकेश्वरजवळ उगम पावते. ती द्वीपकल्पीय भारतातील सर्वात लांब नदी असून तिला दक्षिण गंगा म्हणतात."
                ),
                MockQuestion(
                    id = "q_rs_4",
                    subject = "अर्थशास्त्र",
                    prompt = "भारतात रेपो दर (Repo Rate) निश्चित करण्याचा अधिकार कोणत्या संस्थेला आहे?",
                    options = listOf("वित्त आयोग", "नीती आयोग", "मौद्रिक धोरण समिती (MPC)", "सेबी मंडळ"),
                    correctIndex = 2,
                    explanation = "रिझर्व्ह बँकेच्या गव्हर्नरच्या अध्यक्षतेखालील ६ सदस्यीय मौद्रिक धोरण समिती (MPC) चलनवाढ नियंत्रणात ठेवण्यासाठी रेपो दर ठरवते."
                ),
                MockQuestion(
                    id = "q_rs_5",
                    subject = "राज्यशास्त्र",
                    prompt = "७३ व्या घटनादुरुस्ती कायद्याने (१९९२) संविधानात कोणते परिशिष्ट जोडले गेले?",
                    options = listOf("९ वे परिशिष्ट", "१० वे परिशिष्ट", "११ वे परिशिष्ट", "१२ वे परिशिष्ट"),
                    correctIndex = 2,
                    explanation = "७३ व्या घटनादुरुस्तीने पंचायतराज संस्थांना संवैधानिक दर्जा देऊन ११ वे परिशिष्ट (२९ विषय) समाविष्ट केले."
                ),
                MockQuestion(
                    id = "q_rs_6",
                    subject = "इतिहास",
                    prompt = "ब्रिटिशांच्या आर्थिक शोषणावर आधारित 'संपत्तीचा निचरा' (Drain of Wealth) सिद्धांत कोणी मांडला?",
                    options = listOf("दादाभाई नौरोजी", "लोकमान्य टिळक", "सुरेंद्रनाथ बॅनर्जी", "गोपाळ कृष्ण गोखले"),
                    correctIndex = 0,
                    explanation = "दादाभाई नौरोजी यांनी आपल्या 'पॉव्हर्टी अँड अन-ब्रिटिश रूल इन इंडिया' (१९०१) या ग्रंथात संपत्तीच्या निचऱ्याचा सिद्धांत मांडला."
                ),
                MockQuestion(
                    id = "q_rs_7",
                    subject = "भूगोल",
                    prompt = "सह्याद्रीतील कोणता घाट मुंबई आणि पुणे या शहरांना जोडतो?",
                    options = listOf("थळ घाट", "भोर घाट", "आंबा घाट", "कुंभार्ली घाट"),
                    correctIndex = 1,
                    explanation = "भोर घाट (खंडाळा घाट) मुंबई आणि पुण्याला जोडतो, तर थळ घाट मुंबई व नाशिकला जोडतो."
                ),
                MockQuestion(
                    id = "q_rs_8",
                    subject = "चालू घडामोडी",
                    prompt = "वस्तू व सेवा कर (GST) परिषदेचे अध्यक्ष कोण असतात?",
                    options = listOf("पंतप्रधान", "RBI गव्हर्नर", "केंद्रीय अर्थमंत्री", "महालेखापाल (CAG)"),
                    correctIndex = 2,
                    explanation = "कलम २७९अ नुसार GST परिषदेचे अध्यक्ष केंद्रीय अर्थमंत्री असतात आणि सर्व राज्यांचे अर्थमंत्री सदस्य असतात."
                )
            )
        ),
        MockTestPaper(
            id = "tst_upsc_polity",
            title = "UPSC पूर्व राज्यशास्त्र व अर्थशास्त्र सराव",
            examTrack = ExamTrack.UPSC,
            difficulty = "मध्यम-कठीण",
            durationMinutes = 10,
            positiveMarks = 2.0,
            negativeMarks = 0.66,
            badge = "UPSC पॅटर्न",
            description = "संवैधानिक संस्था, मौद्रिक धोरण आणि संसदीय तरतुदींवरील ५ संकल्पनात्मक प्रश्न (+२ / -०.६६).",
            questions = listOf(
                MockQuestion(
                    id = "q_up_1",
                    subject = "राज्यशास्त्र",
                    prompt = "खालीलपैकी कोणती संस्था संवैधानिक (Constitutional) नाही?",
                    options = listOf("निवडणूक आयोग", "वित्त आयोग", "नीती आयोग", "नियंत्रक व महालेखापरीक्षक"),
                    correctIndex = 2,
                    explanation = "नीती आयोगाची स्थापना १ जानेवारी २०१५ रोजी केंद्रीय मंत्रिमंडळाच्या ठरावाद्वारे झाली; म्हणून ती संवैधानिक किंवा वैधानिक संस्था नाही."
                ),
                MockQuestion(
                    id = "q_up_2",
                    subject = "अर्थशास्त्र",
                    prompt = "RBI ने रोख राखीव प्रमाण (CRR) वाढवले तर व्यापारी बँकांवर त्याचा तात्काळ परिणाम काय होतो?",
                    options = listOf(
                        "कर्ज देण्यासाठी अधिक निधी उपलब्ध होतो",
                        "कर्ज देण्यासाठी कमी निधी उपलब्ध राहतो",
                        "रेपो दर आपोआप शून्य होतो",
                        "राजकोषीय तूट थेट वाढते"
                    ),
                    correctIndex = 1,
                    explanation = "CRR म्हणजे बँकांनी RBI कडे रोख स्वरूपात ठेवावयाच्या ठेवींचा हिस्सा. CRR वाढवल्यास बँकांमधील रोखता कमी होते व कर्जक्षमता घटते."
                ),
                MockQuestion(
                    id = "q_up_3",
                    subject = "राज्यशास्त्र",
                    prompt = "संसदेत धनविधेयक (Money Bill) फक्त कोणत्या सभागृहात मांडले जाऊ शकते?",
                    options = listOf("राज्यसभा", "लोकसभा", "संयुक्त बैठक", "दोन्हीपैकी कोणत्याही सभागृहात"),
                    correctIndex = 1,
                    explanation = "कलम १०९ नुसार धनविधेयक राष्ट्रपतींच्या पूर्वसंमतीने केवळ लोकसभेतच सादर करता येते."
                ),
                MockQuestion(
                    id = "q_up_4",
                    subject = "इतिहास",
                    prompt = "'पूर्ण स्वराज्य' हा ऐतिहासिक ठराव काँग्रेसच्या कोणत्या अधिवेशनात मंजूर झाला?",
                    options = listOf("कलकत्ता १९२८", "लाहोर १९२९", "कराची १९३१", "सुरत १९०७"),
                    correctIndex = 1,
                    explanation = "डिसेंबर १९२९ च्या लाहोर अधिवेशनात पंडित जवाहरलाल नेहरूंच्या अध्यक्षतेखाली पूर्ण स्वराज्याचा ठराव संमत झाला."
                ),
                MockQuestion(
                    id = "q_up_5",
                    subject = "चालू घडामोडी",
                    prompt = "'वर्ल्ड इकॉनॉमिक आउटलुक' (World Economic Outlook) हा अहवाल कोणती संस्था प्रसिद्ध करते?",
                    options = listOf("जागतिक बँक", "जागतिक व्यापार संघटना", "आंतरराष्ट्रीय नाणेनिधी (IMF)", "UNCTAD"),
                    correctIndex = 2,
                    explanation = "IMF वर्षातून दोनदा (एप्रिल व ऑक्टोबर) जागतिक आर्थिक कल दर्शविणारा 'वर्ल्ड इकॉनॉमिक आउटलुक' अहवाल प्रकाशित करते."
                )
            )
        ),
        MockTestPaper(
            id = "tst_police_rapid",
            title = "पोलीस भरती वेगवान सराव संच",
            examTrack = ExamTrack.POLICE,
            difficulty = "सोपे-मध्यम",
            durationMinutes = 8,
            positiveMarks = 1.0,
            negativeMarks = 0.0,
            badge = "नकारात्मक गुण नाही",
            description = "मराठी व्याकरण, बुद्धिमत्ता व महाराष्ट्र सामान्य ज्ञानाचे ६ प्रश्न (+१ / ०).",
            questions = listOf(
                MockQuestion(
                    id = "q_pb_1",
                    subject = "भूगोल",
                    prompt = "महाराष्ट्रातील सर्वात उंच शिखर कोणते आहे?",
                    options = listOf("साल्हेर", "कळसूबाई", "महाबळेश्वर", "तोरणा"),
                    correctIndex = 1,
                    explanation = "कळसूबाई (१,६४६ मीटर) हे अहिल्यानगर व नाशिक सीमेवरील महाराष्ट्रातील सर्वात उंच शिखर आहे."
                ),
                MockQuestion(
                    id = "q_pb_2",
                    subject = "मराठी",
                    prompt = "'कमळ' या शब्दाचा समानार्थी शब्द कोणता?",
                    options = listOf("पंकज", "नभ", "सूर्य", "वारा"),
                    correctIndex = 0,
                    explanation = "पंकज (चिखलात जन्मणारे), जलज, सरोज, नीरज हे 'कमळ' चे समानार्थी शब्द आहेत."
                ),
                MockQuestion(
                    id = "q_pb_3",
                    subject = "बुद्धिमत्ता",
                    prompt = "पुढील संख्यामालिकेतील पुढील संख्या कोणती: ४, ९, १६, २५, ?",
                    options = listOf("३२", "३४", "३६", "४९"),
                    correctIndex = 2,
                    explanation = "ही क्रमिक वर्ग संख्यांची मालिका आहे: २², ३², ४², ५², म्हणून पुढील संख्या ६² = ३६ आहे."
                ),
                MockQuestion(
                    id = "q_pb_4",
                    subject = "राज्यशास्त्र",
                    prompt = "महाराष्ट्राचे पहिले मुख्यमंत्री कोण होते?",
                    options = listOf("वसंतराव नाईक", "यशवंतराव चव्हाण", "शरद पवार", "विलासराव देशमुख"),
                    correctIndex = 1,
                    explanation = "१ मे १९६० रोजी महाराष्ट्र राज्याच्या स्थापनेनंतर यशवंतराव चव्हाण हे पहिले मुख्यमंत्री बनले."
                ),
                MockQuestion(
                    id = "q_pb_5",
                    subject = "बुद्धिमत्ता",
                    prompt = "एक रेल्वे ३ तासांत १८० किमी अंतर पार करते, तर तिचा सरासरी वेग किती?",
                    options = listOf("५० किमी/तास", "६० किमी/तास", "६५ किमी/तास", "७२ किमी/तास"),
                    correctIndex = 1,
                    explanation = "वेग = अंतर / वेळ = १८० / ३ = ६० किमी/तास."
                ),
                MockQuestion(
                    id = "q_pb_6",
                    subject = "मराठी",
                    prompt = "'मी पुस्तक वाचले' या वाक्याचा काळ ओळखा.",
                    options = listOf("वर्तमानकाळ", "भूतकाळ", "भविष्यकाळ", "रीती वर्तमानकाळ"),
                    correctIndex = 1,
                    explanation = "'वाचले' हे क्रियापद पूर्ण झालेली क्रिया दर्शवते, म्हणून हे वाक्य भूतकाळातील आहे."
                )
            )
        ),
        MockTestPaper(
            id = "tst_talathi_tcs",
            title = "तलाठी TCS पॅटर्न मिनी चाचणी",
            examTrack = ExamTrack.TALATHI,
            difficulty = "मध्यम",
            durationMinutes = 10,
            positiveMarks = 2.0,
            negativeMarks = 0.0,
            badge = "TCS ट्रेंड",
            description = "माहिती अधिकार कायदा २००५, मराठी, गणित आणि महाराष्ट्र GK वरील ५ प्रश्न (+२ / ०).",
            questions = listOf(
                MockQuestion(
                    id = "q_tl_1",
                    subject = "राज्यशास्त्र",
                    prompt = "माहितीचा अधिकार (RTI) कायदा २००५ अंतर्गत सामान्य माहिती किती दिवसांत देणे बंधनकारक आहे?",
                    options = listOf("१५ दिवस", "३० दिवस", "४५ दिवस", "६० दिवस"),
                    correctIndex = 1,
                    explanation = "कलम ७(१) नुसार सामान्य माहिती ३० दिवसांत देणे आवश्यक असते (जीविताशी संबंधित माहिती ४८ तासांत)."
                ),
                MockQuestion(
                    id = "q_tl_2",
                    subject = "बुद्धिमत्ता",
                    prompt = "४८० च्या २५% म्हणजे किती?",
                    options = listOf("९६", "११०", "१२०", "१४०"),
                    correctIndex = 2,
                    explanation = "२५% म्हणजे १/४ भाग. म्हणून ४८० ÷ ४ = १२०."
                ),
                MockQuestion(
                    id = "q_tl_3",
                    subject = "मराठी",
                    prompt = "'आकाशाला गवसणी घालणे' या वाक्प्रचाराचा योग्य अर्थ कोणता?",
                    options = listOf("खूप झोप येणे", "अशक्यप्राय गोष्ट साध्य करणे", "खूप रागावणे", "हार मानणे"),
                    correctIndex = 1,
                    explanation = "'आकाशाला गवसणी घालणे' म्हणजे अत्यंत अवघड किंवा अशक्य वाटणारी गोष्ट साध्य करणे."
                ),
                MockQuestion(
                    id = "q_tl_4",
                    subject = "भूगोल",
                    prompt = "महाराष्ट्र दिन दरवर्षी कोणत्या तारखेला साजरा केला जातो?",
                    options = listOf("१५ ऑगस्ट", "१ मे", "२६ जानेवारी", "१७ सप्टेंबर"),
                    correctIndex = 1,
                    explanation = "बॉम्बे पुनर्रचना कायद्यानुसार १ मे १९६० रोजी महाराष्ट्र राज्याची स्थापना झाली."
                ),
                MockQuestion(
                    id = "q_tl_5",
                    subject = "चालू घडामोडी",
                    prompt = "हिवाळी अधिवेशनादरम्यान महाराष्ट्राची उपराजधानी कोणते शहर असते?",
                    options = listOf("पुणे", "नाशिक", "नागपूर", "छत्रपती संभाजीनगर"),
                    correctIndex = 2,
                    explanation = "नागपूर ही महाराष्ट्राची दुसरी (हिवाळी) राजधानी आहे."
                )
            )
        ),
        MockTestPaper(
            id = "tst_gatbc_combine",
            title = "MPSC संयुक्त गट ब व क PYQ संच",
            examTrack = ExamTrack.GAT_BC,
            difficulty = "मध्यम",
            durationMinutes = 10,
            positiveMarks = 1.0,
            negativeMarks = 0.25,
            badge = "PYQ विशेष",
            description = "इतिहास, अर्थशास्त्र, राज्यशास्त्र व भूगोलावरील ५ महत्त्वाचे प्रश्न (+१ / -०.२५).",
            questions = listOf(
                MockQuestion(
                    id = "q_gb_1",
                    subject = "इतिहास",
                    prompt = "१८८१ मध्ये प्रसिद्ध 'केसरी' हे मराठी वृत्तपत्र कोणी सुरू केले?",
                    options = listOf("गोपाळ कृष्ण गोखले", "लोकमान्य बाळ गंगाधर टिळक", "न्यायमूर्ती रानडे", "विष्णुशास्त्री चिपळूणकर"),
                    correctIndex = 1,
                    explanation = "लोकमान्य टिळकांनी जानेवारी १८८१ मध्ये मराठीत 'केसरी' आणि इंग्रजीत 'मराठा' ही वृत्तपत्रे सुरू केली."
                ),
                MockQuestion(
                    id = "q_gb_2",
                    subject = "अर्थशास्त्र",
                    prompt = "'गरिबी हटाओ' हा मुख्य भर कोणत्या पंचवार्षिक योजनेचा होता?",
                    options = listOf("दुसरी योजना", "तिसरी योजना", "पाचवी योजना", "आठवी योजना"),
                    correctIndex = 2,
                    explanation = "पाचव्या पंचवार्षिक योजनेत (१९७४–१९७८) दारिद्र्य निर्मूलन व स्वावलंबन यांवर भर देण्यात आला."
                ),
                MockQuestion(
                    id = "q_gb_3",
                    subject = "राज्यशास्त्र",
                    prompt = "राज्यसभेचे पदसिद्ध अध्यक्ष कोण असतात?",
                    options = listOf("राष्ट्रपती", "उपराष्ट्रपती", "पंतप्रधान", "लोकसभा अध्यक्ष"),
                    correctIndex = 1,
                    explanation = "कलम ६४ नुसार भारताचे उपराष्ट्रपती हे राज्यसभेचे पदसिद्ध सभापती असतात."
                ),
                MockQuestion(
                    id = "q_gb_4",
                    subject = "भूगोल",
                    prompt = "महाराष्ट्रातील कापूस पिकासाठी कोणती मृदा सर्वात उपयुक्त मानली जाते?",
                    options = listOf("जांभी मृदा", "काळी रेगूर मृदा", "किनारी वालुकामय मृदा", "तांबडी मृदा"),
                    correctIndex = 1,
                    explanation = "दख्खनच्या बेसाल्ट खडकापासून बनलेली काळी रेगूर मृदा ओलावा टिकवून ठेवते व विदर्भ-मराठवाड्यात कापसासाठी उत्तम ठरते."
                ),
                MockQuestion(
                    id = "q_gb_5",
                    subject = "बुद्धिमत्ता",
                    prompt = "एका विद्यार्थ्याला ९० पैकी ७२ गुण मिळाले, तर त्याला किती टक्के गुण मिळाले?",
                    options = listOf("७५%", "७८%", "८०%", "८४%"),
                    correctIndex = 2,
                    explanation = "(७२ ÷ ९०) × १०० = ०.८ × १०० = ८०%."
                )
            )
        )
    )

    val allQuestionsById: Map<String, MockQuestion> =
        mockTests.flatMap { it.questions }.associateBy { it.id }

    fun findTestById(id: String): MockTestPaper? = mockTests.firstOrNull { it.id == id }
    fun findBookById(id: String): CatalogBook? = books.firstOrNull { it.id == id }
    fun findCourseById(id: String): CatalogCourse? = courses.firstOrNull { it.id == id }
}
