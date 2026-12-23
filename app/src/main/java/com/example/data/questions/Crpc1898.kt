package com.example.data.questions

import com.example.model.McqQuestion

val crpc1898Questions: List<McqQuestion> = listOf(
    McqQuestion(
        id = "crpc_01", actId = "crpc_1898",
        topicEn = "Definitions & Courts", topicBn = "সংজ্ঞা ও আদালত",
        questionEn = "Under Section 4(1)(f) of the CrPC, 1898, what is a 'Cognizable Offence'?",
        questionBn = "ফৌজদারি কার্যবিধির ধারা ৪(১)(চ) অনুযায়ী 'আমলযোগ্য অপরাধ' (Cognizable Offence) কী?",
        optionsEn = listOf("An offence where police cannot arrest without warrant", "An offence where a police officer may arrest without warrant", "An offence triable only by Sessions Court", "A compoundable offence only"),
        optionsBn = listOf("যে অপরাধে পুলিশ পরোয়ানা ছাড়া গ্রেফতার করতে পারে না", "যে অপরাধে পুলিশ পরোয়ানা ছাড়াই গ্রেফতার করতে পারে", "যে অপরাধ কেবল দায়রা আদালতে বিচার্য", "কেবল আপোষযোগ্য অপরাধ"),
        correctIndex = 1, reference = "Section 4(1)(f), CrPC 1898",
        explanationEn = "A cognizable offence is one in which a police officer may arrest without a warrant in accordance with the Second Schedule or any law in force. A non-cognizable offence (s.4(1)(n)) requires a warrant to arrest.",
        explanationBn = "দ্বিতীয় তফসিল অনুযায়ী যে অপরাধে পুলিশ পরোয়ানা ছাড়াই গ্রেফতার করতে পারে তাকে আমলযোগ্য অপরাধ বলে। আর পরোয়ানা ছাড়া গ্রেফতার করা না গেলে তাকে আমল-অযোগ্য অপরাধ (ধারা ৪(১)(ঢ)) বলে।"
    ),
    McqQuestion(
        id = "crpc_02", actId = "crpc_1898",
        topicEn = "Definitions & Courts", topicBn = "সংজ্ঞা ও আদালত",
        questionEn = "According to Section 6 of the CrPC (as amended in Bangladesh), how many classes of Criminal Courts exist besides the Supreme Court?",
        questionBn = "বাংলাদেশে সংশোধিত ফৌজদারি কার্যবিধির ধারা ৬ অনুযায়ী সুপ্রিম কোর্ট ছাড়া ফৌজদারি আদালত কয় শ্রেণির?",
        optionsEn = listOf("Two classes", "Three classes", "Four classes", "Five classes"),
        optionsBn = listOf("২ শ্রেণির", "৩ শ্রেণির", "৪ শ্রেণির", "৫ শ্রেণির"),
        correctIndex = 0, reference = "Section 6, CrPC 1898 (BD)",
        explanationEn = "Under Section 6 (BD Amendment 2009), besides the Supreme Court and special law courts, there are two broad classes of Criminal Courts: (a) Courts of Session, and (b) Courts of Magistrates (Judicial Magistrates and Executive Magistrates).",
        explanationBn = "ধারা ৬ অনুযায়ী সুপ্রিম কোর্ট ও বিশেষ আইন দ্বারা গঠিত আদালত ছাড়া ২ শ্রেণির ফৌজদারি আদালত রয়েছে: (ক) দায়রা আদালত, এবং (খ) ম্যাজিস্ট্রেট আদালত (বিচারিক ও নির্বাহী ম্যাজিস্ট্রেট)।"
    ),
    McqQuestion(
        id = "crpc_03", actId = "crpc_1898",
        topicEn = "Definitions & Courts", topicBn = "সংজ্ঞা ও আদালত",
        questionEn = "What is the maximum sentence of imprisonment a Chief Judicial Magistrate may pass under Section 32/33A of the CrPC?",
        questionBn = "ফৌজদারি কার্যবিধির ধারা ৩২/৩৩ক অনুযায়ী চিফ জুডিশিয়াল ম্যাজিস্ট্রেট সর্বোচ্চ কত বছরের কারাদণ্ড দিতে পারেন?",
        optionsEn = listOf("3 years", "5 years", "7 years", "10 years"),
        optionsBn = listOf("৩ বছর", "৫ বছর", "৭ বছর", "১০ বছর"),
        correctIndex = 1, reference = "Section 32, CrPC 1898",
        explanationEn = "A Magistrate of the First Class (including CJM) may pass imprisonment up to 5 years and fine up to Tk. 10,000 under Section 32. However, when specially empowered under Section 29C/33A, he may pass up to 7 years.",
        explanationBn = "ধারা ৩২ অনুযায়ী প্রথম শ্রেণির ম্যাজিস্ট্রেট সর্বোচ্চ ৫ বছর কারাদণ্ড ও ১০,০০০ টাকা জরিমানা করতে পারেন। তবে ধারা ২৯গ অনুযায়ী বিশেষ ক্ষমতা প্রাপ্ত হলে ৭ বছর পর্যন্ত দণ্ড দিতে পারেন।"
    ),
    McqQuestion(
        id = "crpc_04", actId = "crpc_1898",
        topicEn = "Definitions & Courts", topicBn = "সংজ্ঞা ও আদালত",
        questionEn = "A sentence of death passed by a Court of Session must be confirmed by which Court under Section 374?",
        questionBn = "দায়রা আদালত কর্তৃক প্রদত্ত মৃত্যুদণ্ড ধারা ৩৭৪ অনুযায়ী কোন আদালত কর্তৃক অনুমোদিত হতে হবে?",
        optionsEn = listOf("The District Magistrate", "The Chief Justice alone", "The High Court Division", "The President of Bangladesh"),
        optionsBn = listOf("জেলা ম্যাজিস্ট্রেট", "কেবল প্রধান বিচারপতি", "হাইকোর্ট বিভাগ", "বাংলাদেশের রাষ্ট্রপতি"),
        correctIndex = 2, reference = "Section 374, CrPC 1898",
        explanationEn = "Under Section 374, whenever a Court of Session passes a sentence of death, the proceedings must be submitted to the High Court Division, and the sentence shall NOT be executed unless confirmed by the High Court Division (Death Reference).",
        explanationBn = "ধারা ৩৭৪ অনুযায়ী দায়রা আদালত মৃত্যুদণ্ড প্রদান করলে হাইকোর্ট বিভাগ কর্তৃক অনুমোদিত (ডেথ রেফারেন্স) না হওয়া পর্যন্ত তা কার্যকর করা যাবে না।"
    ),
    McqQuestion(
        id = "crpc_05", actId = "crpc_1898",
        topicEn = "Arrest & Remand", topicBn = "গ্রেফতার ও রিমান্ড",
        questionEn = "Under Section 61 of the CrPC, a person arrested without warrant must be produced before a Magistrate within:",
        questionBn = "ধারা ৬১ অনুযায়ী পরোয়ানা ছাড়া গ্রেফতারকৃত ব্যক্তিকে সর্বোচ্চ কত ঘণ্টার মধ্যে ম্যাজিস্ট্রেটের সামনে হাজির করতে হবে?",
        optionsEn = listOf("12 hours", "24 hours (excluding journey time)", "48 hours", "72 hours"),
        optionsBn = listOf("১২ ঘণ্টা", "২৪ ঘণ্টা (যাত্রাকাল বাদে)", "৪৮ ঘণ্টা", "৭২ ঘণ্টা"),
        correctIndex = 1, reference = "Section 61, CrPC 1898 & Art. 33(2) Constitution",
        explanationEn = "Section 61 CrPC and Article 33(2) of the Constitution of Bangladesh mandate that no police officer shall detain a person arrested without warrant beyond 24 hours (exclusive of the time necessary for the journey to the Magistrate's Court) without a special order under Section 167.",
        explanationBn = "ধারা ৬১ এবং বাংলাদেশের সংবিধানের ৩৩(২) অনুচ্ছেদ অনুযায়ী যাত্রার সময় বাদে ২৪ ঘণ্টার বেশি পুলিশ কাউকে আটক রাখতে পারবে না; এর বেশি প্রয়োজন হলে ম্যাজিস্ট্রেটের আদেশ (ধারা ১৬৭) নিতে হবে।"
    ),
    McqQuestion(
        id = "crpc_06", actId = "crpc_1898",
        topicEn = "Arrest & Remand", topicBn = "গ্রেফতার ও রিমান্ড",
        questionEn = "What is the maximum TOTAL period of police remand (custody) a Magistrate can authorize at one time or in aggregate under Section 167(2)?",
        questionBn = "ধারা ১৬৭(২) অনুযায়ী তদন্ত চলাকালে ম্যাজিস্ট্রেট সর্বোচ্চ কত দিনের পুলিশ রিমান্ড মঞ্জুর করতে পারেন?",
        optionsEn = listOf("7 days", "10 days", "15 days", "30 days"),
        optionsBn = listOf("৭ দিন", "১০ দিন", "১৫ দিন", "৩০ দিন"),
        correctIndex = 2, reference = "Section 167(2), CrPC 1898",
        explanationEn = "Under Section 167(2), a Magistrate may authorize detention in police custody for a term not exceeding 15 days in the whole. Any further detention after 15 days must be in judicial (jail) custody.",
        explanationBn = "ধারা ১৬৭(২) অনুযায়ী ম্যাজিস্ট্রেট সর্বমোট ১৫ দিনের বেশি পুলিশ হেফাজতে (রিমান্ড) আটক রাখার আদেশ দিতে পারেন না। ১৫ দিনের পর কেবল বিচারিক হেফাজতে রাখা যায়।"
    ),
    McqQuestion(
        id = "crpc_07", actId = "crpc_1898",
        topicEn = "Arrest & Remand", topicBn = "গ্রেফতার ও রিমান্ড",
        questionEn = "Under Section 167(5) of the CrPC (Bangladesh), within how many days must police complete investigation before the accused gets statutory bail?",
        questionBn = "বাংলাদেশের ফৌজদারি কার্যবিধির ধারা ১৬৭(৫) অনুযায়ী তদন্ত কত দিনের মধ্যে শেষ না হলে আসামি জামিনের অধিকারী হতে পারেন?",
        optionsEn = listOf("60 days", "90 days", "120 days", "180 days"),
        optionsBn = listOf("৬০ দিন", "৯০ দিন", "১২০ দিন", "১৮০ দিন"),
        correctIndex = 2, reference = "Section 167(5), CrPC 1898 (BD)",
        explanationEn = "Under Section 167(5) in Bangladesh, if the investigation is not concluded within 120 days from the date of receipt of information relating to the offence (or order of the Magistrate), the Court may release the accused on bail on executing a bond.",
        explanationBn = "বাংলাদেশের ধারা ১৬৭(৫) অনুযায়ী ১২০ দিনের মধ্যে তদন্ত সম্পন্ন না হলে ম্যাজিস্ট্রেট বা দায়রা আদালত শর্তসাপেক্ষে আসামিকে জামিনে মুক্তি দিতে পারেন।"
    ),
    McqQuestion(
        id = "crpc_08", actId = "crpc_1898",
        topicEn = "Arrest & Remand", topicBn = "গ্রেফতার ও রিমান্ড",
        questionEn = "Which section empowers a police officer to arrest a person without a warrant in nine specified categories?",
        questionBn = "কোন ধারায় পুলিশ পরোয়ানা ছাড়াই ৯টি নির্দিষ্ট ক্ষেত্রে ব্যক্তিকে গ্রেফতার করতে পারে?",
        optionsEn = listOf("Section 46", "Section 54", "Section 57", "Section 60"),
        optionsBn = listOf("ধারা ৪৬", "ধারা ৫৪", "ধারা ৫৭", "ধারা ৬০"),
        correctIndex = 1, reference = "Section 54, CrPC 1898",
        explanationEn = "Section 54 lists the circumstances where a police officer may arrest without an order from a Magistrate or warrant (e.g., credible suspicion of cognizable offence, proclaimed offender, possession of house-breaking implements). Section 46 defines how an arrest is physically made.",
        explanationBn = "ধারা ৫৪ অনুযায়ী পুলিশ ম্যাজিস্ট্রেটের আদেশ বা পরোয়ানা ছাড়া ৯টি ক্ষেত্রে গ্রেফতার করতে পারে। ধারা ৪৬ গ্রেফতারের পদ্ধতি বর্ণনা করে।"
    ),
    McqQuestion(
        id = "crpc_09", actId = "crpc_1898",
        topicEn = "FIR & Investigation", topicBn = "এজাহার ও তদন্ত",
        questionEn = "A First Information Report (FIR) regarding a cognizable offence is recorded under which section of the CrPC?",
        questionBn = "আমলযোগ্য অপরাধের প্রাথমিক তথ্য বিবরণী (এজাহার বা FIR) কোন ধারায় নথিভুক্ত করা হয়?",
        optionsEn = listOf("Section 154", "Section 155", "Section 156", "Section 161"),
        optionsBn = listOf("ধারা ১৫৪", "ধারা ১৫৫", "ধারা ১৫৬", "ধারা ১৬১"),
        correctIndex = 0, reference = "Section 154, CrPC 1898",
        explanationEn = "Section 154 governs FIR for cognizable offences (reduced to writing, read over, and signed by informant). Section 155 covers non-cognizable information (GD entry), Section 156 gives police power to investigate cognizable cases, and Section 161 covers witness statements.",
        explanationBn = "ধারা ১৫৪ আমলযোগ্য অপরাধের এজাহার (FIR) সম্পর্কিত। ধারা ১৫৫ আমল-অযোগ্য অপরাধের তথ্য (জিডি), ধারা ১৫৬ তদন্তের ক্ষমতা এবং ধারা ১৬১ সাক্ষীদের জবানবন্দি গ্রহণ সম্পর্কিত।"
    ),
    McqQuestion(
        id = "crpc_10", actId = "crpc_1898",
        topicEn = "FIR & Investigation", topicBn = "এজাহার ও তদন্ত",
        questionEn = "Under Section 162 of the CrPC, should a statement recorded by police under Section 161 be signed by the witness?",
        questionBn = "ধারা ১৬২ অনুযায়ী ধারা ১৬১-এ পুলিশের কাছে দেওয়া জবানবন্দিতে সাক্ষীর স্বাক্ষর নেওয়া যাবে কি?",
        optionsEn = listOf("Yes, mandatory", "No, expressly prohibited", "Only in murder cases", "Only if ordered by Officer-in-Charge"),
        optionsBn = listOf("হ্যাঁ, বাধ্যতামূলক", "না, স্পষ্টভাবে নিষিদ্ধ", "কেবল হত্যা মামলায়", "কেবল ওসির নির্দেশে"),
        correctIndex = 1, reference = "Section 162, CrPC 1898",
        explanationEn = "Section 162 prohibits signing any statement made to a police officer during investigation and restricts its use at trial solely to contradict the prosecution witness under Section 145 of the Evidence Act.",
        explanationBn = "ধারা ১৬২ অনুযায়ী তদন্তকালে পুলিশের কাছে প্রদত্ত ১৬১ ধারার জবানবন্দিতে স্বাক্ষর নেওয়া নিষিদ্ধ এবং এটি কেবল সাক্ষীর বক্তব্যের অসঙ্গতি (Contradiction) প্রমাণের জন্য ব্যবহার করা যায়।"
    ),
    McqQuestion(
        id = "crpc_11", actId = "crpc_1898",
        topicEn = "FIR & Investigation", topicBn = "এজাহার ও তদন্ত",
        questionEn = "Who is authorized to record a judicial confession of an accused under Section 164 of the CrPC?",
        questionBn = "ধারা ১৬৪ অনুযায়ী আসামির স্বীকারোক্তিমূলক জবানবন্দি কে লিপিবদ্ধ করতে পারেন?",
        optionsEn = listOf("Any Sub-Inspector of Police", "Any Executive Magistrate", "Any Metropolitan or Judicial Magistrate of the 1st Class (or specially empowered 2nd Class)", "Public Prosecutor"),
        optionsBn = listOf("যেকোনো পুলিশ সাব-ইন্সপেক্টর", "যেকোনো নির্বাহী ম্যাজিস্ট্রেট", "প্রথম শ্রেণির মেট্রোপলিটন/জুডিশিয়াল ম্যাজিস্ট্রেট (বা বিশেষ ক্ষমতাপ্রাপ্ত ২য় শ্রেণি)", "পাবলিক প্রসিকিউটর"),
        correctIndex = 2, reference = "Section 164(1), CrPC 1898",
        explanationEn = "Only a Metropolitan Magistrate or Judicial Magistrate of the 1st Class (or 2nd Class specially empowered by Government) may record confessions/statements under Section 164, after warning the accused that they are not bound to confess.",
        explanationBn = "ধারা ১৬৪ অনুযায়ী কেবল মেট্রোপলিটন বা প্রথম শ্রেণির জুডিশিয়াল ম্যাজিস্ট্রেট (অথবা বিশেষ ক্ষমতাপ্রাপ্ত ২য় শ্রেণি) আসামিকে সতর্ক করার পর স্বেচ্ছাপ্রণোদিত স্বীকারোক্তি লিপিবদ্ধ করতে পারেন।"
    ),
    McqQuestion(
        id = "crpc_12", actId = "crpc_1898",
        topicEn = "FIR & Investigation", topicBn = "এজাহার ও তদন্ত",
        questionEn = "The final police report (Charge-sheet or Final Report) upon completion of investigation is submitted under:",
        questionBn = "তদন্ত শেষে পুলিশ যে প্রতিবেদন (চার্জশিট বা চূড়ান্ত প্রতিবেদন) দাখিল করে তা কোন ধারায়?",
        optionsEn = listOf("Section 168", "Section 170", "Section 173", "Section 174"),
        optionsBn = listOf("ধারা ১৬৮", "ধারা ১৭০", "ধারা ১৭৩", "ধারা ১৭৪"),
        correctIndex = 2, reference = "Section 173, CrPC 1898",
        explanationEn = "Section 173 mandates submitting the police report (either Charge-sheet or Final Report) to the Magistrate upon completing investigation. Section 174 relates to inquest reports on unnatural/suspicious deaths.",
        explanationBn = "ধারা ১৭৩ অনুযায়ী তদন্ত শেষে পুলিশ ম্যাজিস্ট্রেটের কাছে চার্জশিট বা ফাইনাল রিপোর্ট দাখিল করে। ধারা ১৭৪ অপমৃত্যুর সুরতহাল প্রতিবেদন সম্পর্কিত।"
    ),
    McqQuestion(
        id = "crpc_13", actId = "crpc_1898",
        topicEn = "FIR & Investigation", topicBn = "এজাহার ও তদন্ত",
        questionEn = "What is the common Bengali term for a protest petition filed by an informant against a Final Report?",
        questionBn = "পুলিশের ফাইনাল রিপোর্টের বিরুদ্ধে বাদীর আপত্তিমূলক আবেদন কী নামে পরিচিত?",
        optionsEn = listOf("Naraji Petition", "Ejahar", "Surothal", "Warrant Petition"),
        optionsBn = listOf("নারাজি পিটিশন", "এজাহার", "সুরতহাল", "ওয়ারেন্ট পিটিশন"),
        correctIndex = 0, reference = "Practice under s.173 & s.200, CrPC 1898",
        explanationEn = "A 'Naraji' (dissatisfaction/protest) petition is filed by the informant when police submit a Final Report releasing accused persons. The Magistrate may treat it as a complaint under Section 200 or order further investigation.",
        explanationBn = "পুলিশ ফাইনাল রিপোর্ট দাখিল করলে সংক্ষুব্ধ বাদী যে আপত্তির আবেদন করেন তাকে নারাজি পিটিশন বলে। আদালত এটিকে নালিশি মামলা (ধারা ২০০) হিসেবে গ্রহণ বা অধিকতর তদন্তের আদেশ দিতে পারেন।"
    ),
    McqQuestion(
        id = "crpc_14", actId = "crpc_1898",
        topicEn = "Preventive Orders & Inquiry", topicBn = "প্রতিরোধমূলক আদেশ ও অনুসন্ধান",
        questionEn = "An urgent order in cases of nuisance or apprehended danger under Section 144 normally remains in force for no more than:",
        questionBn = "ধারা ১৪৪ অনুযায়ী উপদ্রব বা আশঙ্কাজনক বিপদে প্রদত্ত আদেশ সাধারণত সর্বোচ্চ কত সময় বলবৎ থাকে?",
        optionsEn = listOf("15 days", "1 month", "2 months", "6 months"),
        optionsBn = listOf("১৫ দিন", "১ মাস", "২ মাস", "৬ মাস"),
        correctIndex = 2, reference = "Section 144(6), CrPC 1898",
        explanationEn = "Under Section 144(6), no order under Section 144 shall remain in force for more than two months from the making thereof, unless the Government by notification directs otherwise (up to a further period in cases of danger to human life/riot).",
        explanationBn = "ধারা ১৪৪(৬) অনুযায়ী ১৪৪ ধারার আদেশ প্রদানের তারিখ থেকে ২ মাসের বেশি বলবৎ থাকবে না (সরকারি বিশেষ প্রজ্ঞাপন ব্যতীত)।"
    ),
    McqQuestion(
        id = "crpc_15", actId = "crpc_1898",
        topicEn = "Preventive Orders & Inquiry", topicBn = "প্রতিরোধমূলক আদেশ ও অনুসন্ধান",
        questionEn = "Under Section 145 of the CrPC, a Magistrate determines disputes concerning immovable property based on:",
        questionBn = "ধারা ১৪৫ অনুযায়ী স্থাবর সম্পত্তি নিয়ে বিরোধে ম্যাজিস্ট্রেট কীসের ভিত্তিতে আদেশ দেন?",
        optionsEn = listOf("Title and ownership deeds only", "Actual possession on the date of preliminary order (or within 2 months prior)", "Market value of land", "Payment of land tax"),
        optionsBn = listOf("কেবল মালিকানার দলিলের ভিত্তিতে", "প্রাথমিক আদেশের তারিখে বা তার পূর্ববর্তী ২ মাসের মধ্যে প্রকৃত দখলের ভিত্তিতে", "জমির বাজারমূল্যের ভিত্তিতে", "ভূমি কর পরিশোধের ভিত্তিতে"),
        correctIndex = 1, reference = "Section 145(4), CrPC 1898",
        explanationEn = "Under Section 145, the Magistrate cannot decide title/ownership (which belongs to Civil Courts). The inquiry is restricted strictly to which party was in actual physical possession when the order was made, or forcibly dispossessed within two months preceding it.",
        explanationBn = "ধারা ১৪৫-এ ম্যাজিস্ট্রেট স্বত্ব বা মালিকানা নির্ধারণ করেন না; বরং আদেশের তারিখে বা পূর্ববর্তী ২ মাসের মধ্যে কে প্রকৃত দখলে ছিলেন তা নির্ধারণ করেন।"
    ),
    McqQuestion(
        id = "crpc_16", actId = "crpc_1898",
        topicEn = "Complaint & Cognizance", topicBn = "নালিশ ও আমলে গ্রহণ",
        questionEn = "Under Section 190(1) of the CrPC, a Magistrate may take cognizance of an offence upon:",
        questionBn = "ধারা ১৯০(১) অনুযায়ী ম্যাজিস্ট্রেট নিচের কোন ভিত্তিতে অপরাধ আমলে নিতে পারেন?",
        optionsEn = listOf("Complaint only", "Police report only", "Complaint, Police report, or Information/own knowledge", "High Court order only"),
        optionsBn = listOf("কেবল নালিশের ভিত্তিতে", "কেবল পুলিশ রিপোর্টের ভিত্তিতে", "নালিশ, পুলিশ রিপোর্ট বা অন্য কারও তথ্য/নিজ জ্ঞানের ভিত্তিতে", "কেবল হাইকোর্টের আদেশে"),
        correctIndex = 2, reference = "Section 190(1), CrPC 1898",
        explanationEn = "Section 190(1) authorizes taking cognizance in three ways: (a) upon receiving a complaint, (b) upon a police report, or (c) upon information received from any person other than a police officer, or upon the Magistrate's own knowledge or suspicion.",
        explanationBn = "ধারা ১৯০(১) অনুযায়ী (ক) নালিশ (CR), (খ) পুলিশ রিপোর্ট (GR), অথবা (গ) পুলিশ ভিন্ন অন্য কারও তথ্য বা নিজ জ্ঞানের ভিত্তিতে অপরাধ আমলে নেওয়া যায়।"
    ),
    McqQuestion(
        id = "crpc_17", actId = "crpc_1898",
        topicEn = "Complaint & Cognizance", topicBn = "নালিশ ও আমলে গ্রহণ",
        questionEn = "A Magistrate examining a complainant on oath immediately upon taking cognizance of a complaint acts under:",
        questionBn = "নালিশ আমলে নিয়ে ম্যাজিস্ট্রেট শপথপূর্বক ফরিয়াদীকে পরীক্ষা করেন কোন ধারায়?",
        optionsEn = listOf("Section 195", "Section 200", "Section 203", "Section 204"),
        optionsBn = listOf("ধারা ১৯৫", "ধারা ২০০", "ধারা ২০৩", "ধারা ২০৪"),
        correctIndex = 1, reference = "Section 200, CrPC 1898",
        explanationEn = "Section 200 mandates examination of the complainant (and witnesses present) upon oath when taking cognizance on complaint. Section 203 allows dismissal of the complaint if no sufficient ground exists, and Section 204 covers issue of process.",
        explanationBn = "ধারা ২০০ অনুযায়ী নালিশকারীর জবানবন্দি শপথপূর্বক গ্রহণ করতে হয়। পর্যাপ্ত ভিত্তি না থাকলে ধারা ২০৩-এ নালিশ খারিজ হয় এবং ভিত্তি থাকলে ধারা ২০৪-এ পরোয়ানা/সমন জারি হয়।"
    ),
    McqQuestion(
        id = "crpc_18", actId = "crpc_1898",
        topicEn = "Charge & Trial", topicBn = "অভিযোগ গঠন ও বিচার",
        questionEn = "Discharge of an accused by a Magistrate (before charge is framed) is governed by:",
        questionBn = "ম্যাজিস্ট্রেট আদালতে অভিযোগ গঠনের পূর্বে আসামিকে অব্যাহতি (Discharge) দেওয়া হয় কোন ধারায়?",
        optionsEn = listOf("Section 241A", "Section 245", "Section 265C", "Section 265H"),
        optionsBn = listOf("ধারা ২৪১ক", "ধারা ২৪৫", "ধারা ২৬৫গ", "ধারা ২৬৫জ"),
        correctIndex = 0, reference = "Section 241A, CrPC 1898",
        explanationEn = "Section 241A covers discharge before framing of charge in Magistrate trials; Section 265C covers discharge in Sessions trials. Sections 245 and 265H deal with acquittal/conviction after trial.",
        explanationBn = "ম্যাজিস্ট্রেট আদালতে চার্জ গঠনের পূর্বে অব্যাহতি ধারা ২৪১ক এবং দায়রা আদালতে অব্যাহতি ধারা ২৬৫গ অনুযায়ী দেওয়া হয়। ধারা ২৪৫ ও ২৬৫জ হলো বিচার শেষে খালাস বা দণ্ড।"
    ),
    McqQuestion(
        id = "crpc_19", actId = "crpc_1898",
        topicEn = "Charge & Trial", topicBn = "অভিযোগ গঠন ও বিচার",
        questionEn = "Under Section 247 of the CrPC, if the complainant is absent on the day of hearing in a summons/complaint case, the Magistrate may:",
        questionBn = "নালিশি মামলায় শুনানির দিন ফরিয়াদী অনুপস্থিত থাকলে ধারা ২৪৭ অনুযায়ী ম্যাজিস্ট্রেট কী করতে পারেন?",
        optionsEn = listOf("Always convict the accused", "Acquit the accused unless proper to adjourn", "Transfer the case to High Court", "Sentence complainant to jail"),
        optionsBn = listOf("সর্বদা আসামিকে দণ্ড দেবেন", "মুলতবি উপযুক্ত না হলে আসামিকে খালাস দেবেন", "মামলা হাইকোর্টে পাঠাবেন", "ফরিয়াদীকে কারাদণ্ড দেবেন"),
        correctIndex = 1, reference = "Section 247, CrPC 1898",
        explanationEn = "Under Section 247, non-appearance of the complainant on the hearing date in a summons case initiated on complaint empowers the Magistrate to acquit the accused unless for some reason he thinks it proper to adjourn the hearing.",
        explanationBn = "ধারা ২৪৭ অনুযায়ী নালিশি মামলায় ফরিয়াদী অনুপস্থিত থাকলে মুলতবির উপযুক্ত কারণ না থাকলে ম্যাজিস্ট্রেট আসামিকে খালাস দিতে পারেন।"
    ),
    McqQuestion(
        id = "crpc_20", actId = "crpc_1898",
        topicEn = "Charge & Trial", topicBn = "অভিযোগ গঠন ও বিচার",
        questionEn = "Which section allows a Court to alter or add to any charge at any time before judgment is pronounced?",
        questionBn = "রায় ঘোষণার পূর্বে যেকোনো সময় আদালত কোন ধারায় অভিযোগ (Charge) পরিবর্তন বা সংযোজন করতে পারেন?",
        optionsEn = listOf("Section 221", "Section 227", "Section 233", "Section 239"),
        optionsBn = listOf("ধারা ২২১", "ধারা ২২৭", "ধারা ২৩৩", "ধারা ২৩৯"),
        correctIndex = 1, reference = "Section 227, CrPC 1898",
        explanationEn = "Section 227 allows any Court to alter or add to any charge at any time before judgment is pronounced, after which the alteration must be read and explained to the accused.",
        explanationBn = "ধারা ২২৭ অনুযায়ী রায় ঘোষণার পূর্বে যেকোনো সময় আদালত অভিযোগ পরিবর্তন বা সংযোজন করতে পারেন এবং তা আসামিকে পড়ে শোনাতে হবে।"
    ),
    McqQuestion(
        id = "crpc_21", actId = "crpc_1898",
        topicEn = "Charge & Trial", topicBn = "অভিযোগ গঠন ও বিচার",
        questionEn = "The rule against Double Jeopardy (person once convicted or acquitted not to be tried again for same offence) is in:",
        questionBn = "একই অপরাধে দুইবার বিচার না করার নীতি (Double Jeopardy) ফৌজদারি কার্যবিধির কোন ধারায় রয়েছে?",
        optionsEn = listOf("Section 342", "Section 403", "Section 404", "Section 439"),
        optionsBn = listOf("ধারা ৩৪২", "ধারা ৪০৩", "ধারা ৪০৪", "ধারা ৪৩৯"),
        correctIndex = 1, reference = "Section 403, CrPC 1898 & Art. 35(2) Constitution",
        explanationEn = "Section 403 embeds the doctrines of 'autrefois acquit' and 'autrefois convict' (double jeopardy), complementing Article 35(2) of the Constitution. Section 342 relates to examining the accused to explain incriminating evidence.",
        explanationBn = "ধারা ৪০৩ একই অপরাধে পূর্বে দণ্ডিত বা খালাসপ্রাপ্ত ব্যক্তির পুনরায় বিচার নিষিদ্ধ করে (সংবিধানের অনুচ্ছেদ ৩৫(২) অনুযায়ী)।"
    ),
    McqQuestion(
        id = "crpc_22", actId = "crpc_1898",
        topicEn = "Charge & Trial", topicBn = "অভিযোগ গঠন ও বিচার",
        questionEn = "What is the purpose of examining the accused under Section 342 of the CrPC?",
        questionBn = "ধারা ৩৪২ অনুযায়ী আসামিকে পরীক্ষা করার মূল উদ্দেশ্য কী?",
        optionsEn = listOf("To cross-examine him under oath", "To enable him to explain any circumstances appearing in evidence against him", "To force a confession", "To read out the FIR"),
        optionsBn = listOf("শপথপূর্বক জেরা করা", "তার বিরুদ্ধে প্রাপ্ত সাক্ষ্যগত পরিস্থিতি ব্যাখ্যা করার সুযোগ দেওয়া", "স্বীকারোক্তি আদায় করা", "এজাহার পড়ে শোনানো"),
        correctIndex = 1, reference = "Section 342, CrPC 1898",
        explanationEn = "Under Section 342, NO oath is administered to the accused; the Court questions the accused solely to afford a personal opportunity to explain any adverse circumstances appearing in the prosecution evidence.",
        explanationBn = "ধারা ৩৪২ অনুযায়ী আসামিকে কোনো শপথ দেওয়া হয় না; বরং তার বিরুদ্ধে আসা সাক্ষ্যগুলোর বিষয়ে নিজের ব্যাখ্যা দেওয়ার সুযোগ দেওয়া হয়।"
    ),
    McqQuestion(
        id = "crpc_23", actId = "crpc_1898",
        topicEn = "Bail & Bonds", topicBn = "জামিন ও মুচলেকা",
        questionEn = "In a Bailable Offence, bail under Section 496 of the CrPC is:",
        questionBn = "জামিনযোগ্য অপরাধে ধারা ৪৯৬ অনুযায়ী জামিন হলো:",
        optionsEn = listOf("Purely discretionary with the Judge", "A matter of right of the accused", "Granted only by the High Court", "Not available before charge-sheet"),
        optionsBn = listOf("বিচারকের সম্পূর্ণ ইচ্ছাধীন", "আসামির আইনগত অধিকার", "কেবল হাইকোর্ট দ্বারা প্রদেয়", "চার্জশিটের আগে প্রাপ্য নয়"),
        correctIndex = 1, reference = "Section 496, CrPC 1898",
        explanationEn = "Under Section 496, bail in a bailable offence is a matter of right once the accused is prepared to give bail/execute bond. In non-bailable offences (Section 497), bail is discretionary subject to statutory restrictions.",
        explanationBn = "ধারা ৪৯৬ অনুযায়ী জামিনযোগ্য অপরাধে জামিন আসামির অধিকার। পক্ষান্তরে অজামিনযোগ্য অপরাধে (ধারা ৪৯৭) জামিন আদালতের বিবেচনাধীন।"
    ),
    McqQuestion(
        id = "crpc_24", actId = "crpc_1898",
        topicEn = "Bail & Bonds", topicBn = "জামিন ও মুচলেকা",
        questionEn = "Anticipatory bail (direction for release before arrest) is sought under which section of the CrPC?",
        questionBn = "গ্রেফতারের পূর্বে আগাম জামিন (Anticipatory Bail) কোন ধারায় চাওয়া হয়?",
        optionsEn = listOf("Section 496", "Section 497", "Section 498", "Section 500"),
        optionsBn = listOf("ধারা ৪৯৬", "ধারা ৪৯৭", "ধারা ৪৯৮", "ধারা ৫০০"),
        correctIndex = 2, reference = "Section 498, CrPC 1898",
        explanationEn = "In Bangladesh, Section 498 empowers the High Court Division and the Court of Session to direct release on bail (including anticipatory bail) in apprehension of arrest, and to reduce bail bond amounts.",
        explanationBn = "বাংলাদেশে ধারা ৪৯৮ অনুযায়ী হাইকোর্ট বিভাগ এবং দায়রা আদালত গ্রেফতারের আশঙ্কায় আগাম জামিন মঞ্জুর করার ক্ষমতা রাখেন।"
    ),
    McqQuestion(
        id = "crpc_25", actId = "crpc_1898",
        topicEn = "Bail & Bonds", topicBn = "জামিন ও মুচলেকা",
        questionEn = "Under the proviso to Section 497(1), special consideration for bail in non-bailable offences may be given to:",
        questionBn = "ধারা ৪৯৭(১)-এর শর্তানুযায়ী অজামিনযোগ্য অপরাধে কাদের জামিনে বিশেষ বিবেচনা করা যায়?",
        optionsEn = listOf("Any graduate student", "A person under 16 years, a woman, or any sick or infirm person", "A first-time complainant", "A government contractor"),
        optionsBn = listOf("যেকোনো স্নাতক ছাত্র", "১৬ বছরের কম বয়সী ব্যক্তি, নারী, বা অসুস্থ/দুর্বল ব্যক্তি", "প্রথমবারের বাদী", "সরকারি ঠিকাদার"),
        correctIndex = 1, reference = "Section 497(1) Proviso, CrPC 1898",
        explanationEn = "Even where reasonable grounds exist to believe the accused committed an offence punishable with death or life imprisonment, the Court may grant bail if the accused is under 16 years, a woman, or a sick or infirm person.",
        explanationBn = "মৃত্যুদণ্ড বা যাবজ্জীবন কারাদণ্ডযোগ্য অপরাধের ক্ষেত্রেও আসামি ১৬ বছরের কম বয়সী, নারী, বা অসুস্থ/অক্ষম ব্যক্তি হলে ধারা ৪৯৭(১)-এর শর্তানুযায়ী আদালত জামিন বিবেচনা করতে পারেন।"
    ),
    McqQuestion(
        id = "crpc_26", actId = "crpc_1898",
        topicEn = "Appeal, Revision & Inherent Power", topicBn = "আপিল, রিভিশন ও সহজাত ক্ষমতা",
        questionEn = "Which section saves the inherent powers of the High Court Division to prevent abuse of court process (quashing)?",
        questionBn = "ফৌজদারি কার্যধারা বাতিল (Quashing) সহ হাইকোর্ট বিভাগের সহজাত ক্ষমতা কোন ধারায় সংরক্ষিত?",
        optionsEn = listOf("Section 439", "Section 491", "Section 526", "Section 561A"),
        optionsBn = listOf("ধারা ৪৩৯", "ধারা ৪৯১", "ধারা ৫২৬", "ধারা ৫৬১ক"),
        correctIndex = 3, reference = "Section 561A, CrPC 1898",
        explanationEn = "Section 561A preserves the inherent power of the High Court Division alone (not subordinate courts) to give effect to orders under the Code, prevent abuse of process, or secure the ends of justice. Section 491 covers Habeas Corpus directions.",
        explanationBn = "ধারা ৫৬১ক কেবল হাইকোর্ট বিভাগের সহজাত ক্ষমতা সংরক্ষণ করে, যার মাধ্যমে কার্যপ্রণালীর অপব্যবহার রোধে মামলা বাতিল (Quash) করা যায়। ধারা ৪৯১ হেবিয়াস কর্পাস নির্দেশ সম্পর্কিত।"
    ),
    McqQuestion(
        id = "crpc_27", actId = "crpc_1898",
        topicEn = "Appeal, Revision & Inherent Power", topicBn = "আপিল, রিভিশন ও সহজাত ক্ষমতা",
        questionEn = "Against an order of acquittal in a police report (GR) case, an appeal may be preferred by:",
        questionBn = "পুলিশ রিপোর্টের মামলায় খালাসের আদেশের বিরুদ্ধে কে আপিল দায়ের করতে পারেন?",
        optionsEn = listOf("Any bystander", "The Government (through Public Prosecutor)", "The investigating officer directly", "The witness"),
        optionsBn = listOf("যেকোনো দর্শক", "সরকার (পাবলিক প্রসিকিউটরের মাধ্যমে)", "সরাসরি তদন্তকারী কর্মকর্তা", "সাক্ষী"),
        correctIndex = 1, reference = "Section 417(1), CrPC 1898",
        explanationEn = "Under Section 417(1), the Government may direct the Public Prosecutor to present an appeal against an original or appellate order of acquittal. Under Section 417(2), in a complaint case the complainant may appeal with special leave of the High Court Division.",
        explanationBn = "ধারা ৪১৭(১) অনুযায়ী সরকার পাবলিক প্রসিকিউটরের মাধ্যমে খালাসের বিরুদ্ধে আপিল করতে পারে। নালিশি মামলায় ফরিয়াদী হাইকোর্টের বিশেষ অনুমতি নিয়ে (৪১৭(২)) আপিল করতে পারেন।"
    ),
    McqQuestion(
        id = "crpc_28", actId = "crpc_1898",
        topicEn = "Appeal, Revision & Inherent Power", topicBn = "আপিল, রিভিশন ও সহজাত ক্ষমতা",
        questionEn = "Under Section 412 of the CrPC, when an accused pleads guilty and is convicted by a High Court Division/Sessions Court/1st Class Magistrate, an appeal lies only on:",
        questionBn = "ধারা ৪১২ অনুযায়ী আসামি দোষ স্বীকার করে দণ্ডিত হলে কেবল কোন বিষয়ে আপিল চলে?",
        optionsEn = listOf("Facts of the case", "The extent or legality of the sentence", "Character of the witness", "Jurisdiction of police"),
        optionsBn = listOf("মামলার ঘটনাগত বিষয়ে", "দণ্ডের পরিমাণ বা বৈধতা সম্পর্কে", "সাক্ষীর চরিত্র সম্পর্কে", "পুলিশের এখতিয়ার সম্পর্কে"),
        correctIndex = 1, reference = "Section 412, CrPC 1898",
        explanationEn = "When an accused has pleaded guilty and been convicted on such plea, Section 412 bars any appeal except as to the extent or legality of the sentence imposed.",
        explanationBn = "ধারা ৪১২ অনুযায়ী দোষ স্বীকারের ভিত্তিতে দণ্ডিত হলে ঘটনার বিরুদ্ধে আপিল চলে না; কেবল প্রদত্ত দণ্ডের পরিমাণ বা বৈধতা বিষয়ে আপিল করা যায়।"
    ),
    McqQuestion(
        id = "crpc_29", actId = "crpc_1898",
        topicEn = "Appeal, Revision & Inherent Power", topicBn = "আপিল, রিভিশন ও সহজাত ক্ষমতা",
        questionEn = "Which section empowers the High Court Division to transfer a criminal case from one subordinate court to another?",
        questionBn = "কোন ধারায় হাইকোর্ট বিভাগ একটি অধস্তন আদালত থেকে অন্য আদালতে ফৌজদারি মামলা স্থানান্তর করতে পারেন?",
        optionsEn = listOf("Section 525", "Section 526", "Section 528", "Section 537"),
        optionsBn = listOf("ধারা ৫২৫", "ধারা ৫২৬", "ধারা ৫২৮", "ধারা ৫৩৭"),
        correctIndex = 1, reference = "Section 526, CrPC 1898",
        explanationEn = "Section 526 empowers the High Court Division to transfer criminal cases for fair and impartial trial. Section 526B/528 empowers the Sessions Judge and Chief Judicial Magistrate to transfer cases within their jurisdiction.",
        explanationBn = "নিরপেক্ষ ও সুষ্ঠু বিচারের স্বার্থে হাইকোর্ট বিভাগ ধারা ৫২৬ অনুযায়ী ফৌজদারি মামলা স্থানান্তর করতে পারেন। ধারা ৫২৬খ দায়রা জজের স্থানান্তর ক্ষমতা সম্পর্কিত।"
    ),
    McqQuestion(
        id = "crpc_30", actId = "crpc_1898",
        topicEn = "Appeal, Revision & Inherent Power", topicBn = "আপিল, রিভিশন ও সহজাত ক্ষমতা",
        questionEn = "Under Section 439(4) of the CrPC, in exercising Revisional jurisdiction, the High Court Division CANNOT:",
        questionBn = "ধারা ৪৩৯(৪) অনুযায়ী রিভিশনাল ক্ষমতা প্রয়োগ করে হাইকোর্ট বিভাগ নিচের কোনটি করতে পারেন না?",
        optionsEn = listOf("Call for lower court records", "Convert a finding of acquittal into one of conviction", "Order further inquiry", "Reduce the sentence"),
        optionsBn = listOf("নিম্ন আদালতের নথি তলব করা", "খালাসের সিদ্ধান্তকে সরাসরি দণ্ডে রূপান্তর করা", "অধিকতর তদন্তের আদেশ দেওয়া", "দণ্ড হ্রাস করা"),
        correctIndex = 1, reference = "Section 439(4), CrPC 1898",
        explanationEn = "Section 439(4) explicitly forbids the High Court Division from converting a finding of acquittal into one of conviction in revision. It may only set aside the acquittal and order a retrial.",
        explanationBn = "ধারা ৪৩৯(৪) স্পষ্টভাবে নিষেধ করে যে রিভিশন ক্ষমতায় হাইকোর্ট বিভাগ খালাসের আদেশকে সরাসরি দণ্ডে পরিণত করতে পারবেন না; তবে পুনর্বিচারের আদেশ দিতে পারবেন।"
    )
)
