package com.example.data.questions

import com.example.model.McqQuestion

val cpc1908Questions: List<McqQuestion> = listOf(
    McqQuestion(
        id = "cpc_01", actId = "cpc_1908",
        topicEn = "Jurisdiction & Res Judicata", topicBn = "এখতিয়ার ও রেস জুডিকাটা",
        questionEn = "Which section of the Code of Civil Procedure, 1908 deals with the doctrine of Res Sub-Judice (Stay of Suit)?",
        questionBn = "দেওয়ানি কার্যবিধি, ১৯০৮-এর কোন ধারায় রেস সাব-জুডিস (মামলা স্থগিতকরণ) নীতি বর্ণিত আছে?",
        optionsEn = listOf("Section 9", "Section 10", "Section 11", "Section 12"),
        optionsBn = listOf("ধারা ৯", "ধারা ১০", "ধারা ১১", "ধারা ১২"),
        correctIndex = 1, reference = "Section 10, CPC 1908",
        explanationEn = "Section 10 provides for Res Sub-Judice (stay of a subsequently instituted suit involving the same matter in issue between the same parties). Section 9 covers civil nature jurisdiction, Section 11 deals with Res Judicata (finally decided suits), and Section 12 bars further suits in specified cases.",
        explanationBn = "ধারা ১০-এ রেস সাব-জুডিস অর্থাৎ পূর্ববর্তী মামলা বিচারাধীন থাকলে পরবর্তী মামলা স্থগিত রাখার বিধান রয়েছে। ধারা ৯ দেওয়ানি প্রকৃতির মামলার এখতিয়ার, ধারা ১১ রেস জুডিকাটা (চূড়ান্তভাবে নিষ্পত্তিকৃত মামলা) এবং ধারা ১২ পুনরায় মামলা দায়েরের বাধা সম্পর্কিত।"
    ),
    McqQuestion(
        id = "cpc_02", actId = "cpc_1908",
        topicEn = "Jurisdiction & Res Judicata", topicBn = "এখতিয়ার ও রেস জুডিকাটা",
        questionEn = "Under Section 11 of the CPC, 1908, which essential condition must exist for Res Judicata to apply?",
        questionBn = "দেওয়ানি কার্যবিধির ১১ ধারা অনুযায়ী রেস জুডিকাটা প্রযোজ্য হওয়ার জন্য কোনটি আবশ্যকীয় শর্ত?",
        optionsEn = listOf("The former suit must be pending", "The matter must be heard and finally decided", "Both suits must be filed in the same month", "Only government parties may invoke it"),
        optionsBn = listOf("পূর্ববর্তী মামলা বিচারাধীন থাকতে হবে", "বিষয়বস্তু শুনানি ও চূড়ান্তভাবে নিষ্পত্তি হতে হবে", "উভয় মামলা একই মাসে দায়ের করতে হবে", "শুধুমাত্র সরকার পক্ষ এটি দাবি করতে পারে"),
        correctIndex = 1, reference = "Section 11, CPC 1908",
        explanationEn = "Res Judicata requires that the matter directly and substantially in issue was heard and finally decided by a competent Court in a former suit between the same parties litigating under the same title. A pending suit attracts Section 10 (Res Sub-Judice), not Section 11.",
        explanationBn = "রেস জুডিকাটার জন্য পূর্ববর্তী মামলায় একই পক্ষদের মধ্যে একই স্বত্বে এখতিয়ারসম্পন্ন আদালত কর্তৃক বিষয়টি শুনানি ও চূড়ান্তভাবে নিষ্পত্তি হওয়া আবশ্যক। মামলা বিচারাধীন থাকলে ১১ ধারার বদলে ১০ ধারা (রেস সাব-জুডিস) প্রযোজ্য হয়।"
    ),
    McqQuestion(
        id = "cpc_03", actId = "cpc_1908",
        topicEn = "Jurisdiction & Res Judicata", topicBn = "এখতিয়ার ও রেস জুডিকাটা",
        questionEn = "Constructive Res Judicata is contained in which Explanation to Section 11 of the CPC?",
        questionBn = "পরোক্ষ বা গঠনমূলক রেস জুডিকাটা দেওয়ানি কার্যবিধির ১১ ধারার কোন ব্যাখ্যায় অন্তর্ভুক্ত?",
        optionsEn = listOf("Explanation I", "Explanation III", "Explanation IV", "Explanation VI"),
        optionsBn = listOf("ব্যাখ্যা ১", "ব্যাখ্যা ৩", "ব্যাখ্যা ৪", "ব্যাখ্যা ৬"),
        correctIndex = 2, reference = "Section 11, Explanation IV, CPC 1908",
        explanationEn = "Explanation IV states that any matter which might and ought to have been made a ground of defence or attack in a former suit shall be deemed to have been directly and substantially in issue. Explanation I defines 'former suit', III covers alleged & admitted/denied matters, and VI covers representative suits.",
        explanationBn = "ব্যাখ্যা ৪ অনুযায়ী পূর্ববর্তী মামলায় যে বিষয়টি পক্ষ হিসেবে উত্থাপন করা উচিত ছিল এবং সম্ভব ছিল, তা উত্থাপিত হয়েছে বলে গণ্য হবে। ব্যাখ্যা ১ 'পূর্ববর্তী মামলা' সংজ্ঞায়িত করে এবং ব্যাখ্যা ৬ প্রতিনিধিত্বমূলক মামলার বিধান দেয়।"
    ),
    McqQuestion(
        id = "cpc_04", actId = "cpc_1908",
        topicEn = "Place of Suing", topicBn = "মামলা দায়েরের স্থান",
        questionEn = "According to Section 15 of the CPC, 1908, every suit shall be instituted in the Court of the:",
        questionBn = "দেওয়ানি কার্যবিধির ১৫ ধারা অনুযায়ী প্রতিটি মামলা কোন আদালতে দায়ের করতে হবে?",
        optionsEn = listOf("Highest grade competent to try it", "Lowest grade competent to try it", "High Court Division directly", "District Judge's Court always"),
        optionsBn = listOf("বিচারে সক্ষম সর্বোচ্চ স্তরের আদালতে", "বিচারে সক্ষম সর্বনিম্ন স্তরের আদালতে", "সরাসরি হাইকোর্ট বিভাগে", "সর্বদা জেলা জজ আদালতে"),
        correctIndex = 1, reference = "Section 15, CPC 1908",
        explanationEn = "Section 15 mandates instituting every suit in the Court of the lowest grade competent to try it, to prevent overcrowding higher courts and preserve appellate hierarchy. Higher courts may try it only if transferred or conferred original jurisdiction.",
        explanationBn = "উচ্চতর আদালতের মামলার চাপ কমাতে এবং আপিলের ক্রম বজায় রাখতে ধারা ১৫ অনুযায়ী বিচারে সক্ষম সর্বনিম্ন স্তরের আদালতে মামলা দায়ের করা বাধ্যতামূলক।"
    ),
    McqQuestion(
        id = "cpc_05", actId = "cpc_1908",
        topicEn = "Place of Suing", topicBn = "মামলা দায়েরের স্থান",
        questionEn = "Where must a suit for recovery of immovable property generally be instituted under Section 16?",
        questionBn = "ধারা ১৬ অনুযায়ী স্থাবর সম্পত্তি পুনরুদ্ধারের মামলা সাধারণত কোথায় দায়ের করতে হবে?",
        optionsEn = listOf("Where the plaintiff resides", "Where the defendant works", "Where the property is situate", "Where the High Court sits"),
        optionsBn = listOf("যেখানে বাদী বসবাস করেন", "যেখানে বিবাদী কাজ করেন", "যেখানে সম্পত্তিটি অবস্থিত", "যেখানে হাইকোর্ট অবস্থিত"),
        correctIndex = 2, reference = "Section 16, CPC 1908",
        explanationEn = "Under Section 16, suits relating to immovable property (recovery, partition, foreclosure, redemption, determination of right) must be filed within the local limits of the Court where the property is situated. Defendant's residence applies to personal/movable suits under Section 20.",
        explanationBn = "ধারা ১৬ অনুযায়ী স্থাবর সম্পত্তি সংক্রান্ত মামলা (পুনরুদ্ধার, বাটোয়ারা, বন্ধক ইত্যাদি) সেই আদালতে দায়ের করতে হবে যার স্থানীয় এখতিয়ারের মধ্যে সম্পত্তিটি অবস্থিত।"
    ),
    McqQuestion(
        id = "cpc_06", actId = "cpc_1908",
        topicEn = "Place of Suing", topicBn = "মামলা দায়েরের স্থান",
        questionEn = "Which section empowers the High Court Division or District Court to transfer any suit, appeal, or proceeding?",
        questionBn = "কোন ধারা হাইকোর্ট বিভাগ বা জেলা জজ আদালতকে মামলা বা আপিল স্থানান্তরের সাধারণ ক্ষমতা দেয়?",
        optionsEn = listOf("Section 22", "Section 23", "Section 24", "Section 25"),
        optionsBn = listOf("ধারা ২২", "ধারা ২৩", "ধারা ২৪", "ধারা ২৫"),
        correctIndex = 2, reference = "Section 24, CPC 1908",
        explanationEn = "Section 24 grants general power of transfer and withdrawal to both the High Court Division and the District Court at any stage, either on application or suo motu. Section 22 deals only with defendant's application where suit could be filed in multiple courts.",
        explanationBn = "ধারা ২৪ হাইকোর্ট বিভাগ এবং জেলা জজ আদালতকে যেকোনো পর্যায়ে আবেদনের ভিত্তিতে বা স্বতঃপ্রণোদিতভাবে মামলা স্থানান্তর ও প্রত্যাহারের সাধারণ ক্ষমতা প্রদান করে।"
    ),
    McqQuestion(
        id = "cpc_07", actId = "cpc_1908",
        topicEn = "Pleadings & Plaint", topicBn = "প্লিডিংস ও আরজি",
        questionEn = "Under Order 7, Rule 11 of the CPC, which of the following is a mandatory ground for rejection of a plaint?",
        questionBn = "দেওয়ানি কার্যবিধির আদেশ ৭ বিধি ১১ অনুযায়ী নিচের কোনটি আরজি প্রত্যাখ্যানের বাধ্যতামূলক কারণ?",
        optionsEn = listOf("Plaintiff is absent on first day", "Plaint does not disclose a cause of action", "Defendant denies the claim", "Witness list is incomplete"),
        optionsBn = listOf("প্রথম দিন বাদী অনুপস্থিত থাকা", "আরজিতে মামলার কারণ (Cause of Action) উল্লেখ না থাকা", "বিবাদী দাবি অস্বীকার করা", "সাক্ষীর তালিকা অসম্পূর্ণ থাকা"),
        correctIndex = 1, reference = "Order VII, Rule 11(a), CPC 1908",
        explanationEn = "Order VII Rule 11 mandates rejection where the plaint: (a) fails to disclose a cause of action, (b) is undervalued and not corrected, (c) is insufficiently stamped and not remedied, or (d) appears barred by law. Mere denial by the defendant leads to framing issues, not rejection.",
        explanationBn = "আদেশ ৭ বিধি ১১ অনুযায়ী আরজিতে মামলার কারণ না থাকলে, মূল্য কম দেখালে, স্ট্যাম্প ঘাটতি থাকলে বা আইনে বারিত হলে আদালত আরজি প্রত্যাখ্যান করবেন। বিবাদীর অস্বীকার আরজি প্রত্যাখ্যানের কারণ নয়।"
    ),
    McqQuestion(
        id = "cpc_08", actId = "cpc_1908",
        topicEn = "Pleadings & Plaint", topicBn = "প্লিডিংস ও আরজি",
        questionEn = "When a plaint is presented to a Court lacking jurisdiction, what must the Court do under Order 7, Rule 10?",
        questionBn = "এখতিয়ারহীন আদালতে আরজি দাখিল করা হলে আদেশ ৭ বিধি ১০ অনুযায়ী আদালত কী করবেন?",
        optionsEn = listOf("Dismiss the suit with costs", "Reject the plaint under Rule 11", "Return the plaint to be presented to the proper Court", "Transfer it automatically to Supreme Court"),
        optionsBn = listOf("খরচসহ মামলা খারিজ করবেন", "বিধি ১১ অনুযায়ী আরজি প্রত্যাখ্যান করবেন", "উপযুক্ত আদালতে দাখিলের জন্য আরজি ফেরত দেবেন", "স্বয়ংক্রিয়ভাবে সুপ্রিম কোর্টে পাঠাবেন"),
        correctIndex = 2, reference = "Order VII, Rule 10, CPC 1908",
        explanationEn = "Order VII Rule 10 requires returning the plaint at any stage for presentation to the proper Court having jurisdiction. Rejection (Rule 11) operates differently and is treated as a decree under Section 2(2), whereas return of plaint is an appealable order under Order XLIII Rule 1(a).",
        explanationBn = "আদেশ ৭ বিধি ১০ অনুযায়ী এখতিয়ারের অভাবে আরজি খারিজ বা প্রত্যাখ্যান না করে সঠিক আদালতে দাখিলের জন্য ফেরত দিতে হয়। আরজি ফেরত দেওয়ার আদেশটি আপিলযোগ্য আদেশ।"
    ),
    McqQuestion(
        id = "cpc_09", actId = "cpc_1908",
        topicEn = "Pleadings & Plaint", topicBn = "প্লিডিংস ও আরজি",
        questionEn = "According to Order 6, Rule 17 of the CPC, at what stage may the Court allow amendment of pleadings?",
        questionBn = "আদেশ ৬ বিধি ১৭ অনুযায়ী আদালত কোন পর্যায়ে প্লিডিংস সংশোধনের অনুমতি দিতে পারেন?",
        optionsEn = listOf("Only before summons are issued", "At any stage of the proceedings", "Only within 7 days of filing", "Only after decree is executed"),
        optionsBn = listOf("শুধুমাত্র সমন জারির আগে", "কার্যধারার যেকোনো পর্যায়ে", "মামলা দায়েরের ৭ দিনের মধ্যে", "ডিক্রি জারির পরে"),
        correctIndex = 1, reference = "Order VI, Rule 17, CPC 1908",
        explanationEn = "Order VI Rule 17 allows the Court, at any stage of the proceedings, to permit either party to alter or amend their pleadings in a just manner when necessary to determine the real questions in controversy between the parties.",
        explanationBn = "আদেশ ৬ বিধি ১৭ অনুযায়ী পক্ষদের মধ্যে প্রকৃত বিরোধীয় প্রশ্ন নির্ধারণের জন্য প্রয়োজনীয় হলে আদালত কার্যধারার যেকোনো পর্যায়ে প্লিডিংস সংশোধনের অনুমতি দিতে পারেন।"
    ),
    McqQuestion(
        id = "cpc_10", actId = "cpc_1908",
        topicEn = "Summons & Written Statement", topicBn = "সমন ও লিখিত জবাব",
        questionEn = "Under Order 8, Rule 1 of the CPC (as amended in Bangladesh), what is the normal period to file a Written Statement?",
        questionBn = "বাংলাদেশে সংশোধিত আদেশ ৮ বিধি ১ অনুযায়ী বিবাদীকে লিখিত জবাব দাখিলের সাধারণ সময়সীমা কত?",
        optionsEn = listOf("15 days", "30 working days (extendable up to 60 days)", "90 days fixed", "120 days"),
        optionsBn = listOf("১৫ দিন", "৩০ কার্যদিবস (সর্বোচ্চ ৬০ কার্যদিবস পর্যন্ত বর্ধিতযোগ্য)", "৯০ দিন নির্ধারিত", "১২০ দিন"),
        correctIndex = 1, reference = "Order VIII, Rule 1, CPC 1908 (BD Amendment)",
        explanationEn = "Under the Bangladesh amendment to Order VIII Rule 1, the defendant must file the written statement within 30 working days from the date of service of summons, or if extended for sufficient cause, within a period not exceeding 60 working days in total.",
        explanationBn = "বাংলাদেশের সংশোধনী অনুযায়ী সমন জারির তারিখ থেকে ৩০ কার্যদিবসের মধ্যে (এবং যথেষ্ট কারণ দেখিয়ে সর্বোচ্চ ৬০ কার্যদিবসের মধ্যে) বিবাদীকে লিখিত জবাব দাখিল করতে হয়।"
    ),
    McqQuestion(
        id = "cpc_11", actId = "cpc_1908",
        topicEn = "Summons & Written Statement", topicBn = "সমন ও লিখিত জবাব",
        questionEn = "What is the maximum period of civil imprisonment for disobedience of a court injunction under Order 39, Rule 2(3)?",
        questionBn = "আদেশ ৩৯ বিধি ২(৩) অনুযায়ী আদালতের নিষেধাজ্ঞা অমান্য করলে সর্বোচ্চ কতদিনের দেওয়ানি কারাদণ্ড হতে পারে?",
        optionsEn = listOf("1 month", "3 months", "6 months", "1 year"),
        optionsBn = listOf("১ মাস", "৩ মাস", "৬ মাস", "১ বছর"),
        correctIndex = 2, reference = "Order XXXIX, Rule 2(3), CPC 1908",
        explanationEn = "Order XXXIX Rule 2(3) empowers the Court to order property attachment and detain the disobedient person in civil prison for a term not exceeding six months. Three months applies to shorter detention caps under Section 58 for small decrees.",
        explanationBn = "অস্থায়ী নিষেধাজ্ঞা ভঙ্গ করলে আদেশ ৩৯ বিধি ২(৩) অনুযায়ী আদালত দায়ী ব্যক্তির সম্পত্তি ক্রোক এবং তাকে সর্বোচ্চ ৬ মাসের জন্য দেওয়ানি কারাগারে আটক রাখার নির্দেশ দিতে পারেন।"
    ),
    McqQuestion(
        id = "cpc_12", actId = "cpc_1908",
        topicEn = "Appearance & Ex-Parte", topicBn = "হাজিরা ও একতরফা ডিক্রি",
        questionEn = "Under which rule can a defendant apply to set aside an ex-parte decree passed against them?",
        questionBn = "একতরফা (Ex-parte) ডিক্রি রদের জন্য বিবাদী কোন বিধিতে আবেদন করতে পারেন?",
        optionsEn = listOf("Order IX, Rule 4", "Order IX, Rule 9", "Order IX, Rule 13", "Order XVII, Rule 3"),
        optionsBn = listOf("আদেশ ৯, বিধি ৪", "আদেশ ৯, বিধি ৯", "আদেশ ৯, বিধি ১৩", "আদেশ ১৭, বিধি ৩"),
        correctIndex = 2, reference = "Order IX, Rule 13, CPC 1908",
        explanationEn = "Order IX Rule 13 allows a defendant to apply to set aside an ex-parte decree by showing summons was not duly served or they were prevented by sufficient cause from appearing. Rule 9 is for plaintiffs restoring a suit dismissed for default.",
        explanationBn = "সমন সঠিকভাবে জারি না হলে বা যথেষ্ট কারণে হাজির হতে ব্যর্থ হলে বিবাদী আদেশ ৯ বিধি ১৩ অনুযায়ী একতরফা ডিক্রি রদের আবেদন করেন। বিধি ৯ হলো বাদীর খারিজ হওয়া মামলা পুনরুজ্জীবনের জন্য।"
    ),
    McqQuestion(
        id = "cpc_13", actId = "cpc_1908",
        topicEn = "Appearance & Ex-Parte", topicBn = "হাজিরা ও একতরফা ডিক্রি",
        questionEn = "Which rule allows direct restoration of a suit dismissed for default under Rule 8 upon payment of costs (BD Amendment)?",
        questionBn = "আদেশ ৯-এর কোন বিধি অনুযায়ী নির্দিষ্ট খরচ প্রদান সাপেক্ষে খারিজ মামলা সরাসরি পুনরুজ্জীবন করা যায় (বাংলাদেশ সংশোধনী)?",
        optionsEn = listOf("Order IX, Rule 9A", "Order IX, Rule 13A", "Order IX, Rule 1", "Order VII, Rule 14"),
        optionsBn = listOf("আদেশ ৯, বিধি ৯ক", "আদেশ ৯, বিধি ১৩ক", "আদেশ ৯, বিধি ১", "আদেশ ৭, বিধি ১৪"),
        correctIndex = 0, reference = "Order IX, Rule 9A, CPC 1908 (BD)",
        explanationEn = "Rule 9A (introduced in Bangladesh in 2003) enables a plaintiff to get a dismissed suit restored without proving sufficient cause upon filing an affidavit and depositing Tk. 1,000 within 30 days. Rule 13A does the same for defendants setting aside ex-parte decrees (Tk. 3,000).",
        explanationBn = "বাংলাদেশ সংশোধনীতে যুক্ত বিধি ৯ক অনুযায়ী ৩০ দিনের মধ্যে হলফনামাসহ ১,০০০ টাকা জমা দিয়ে বাদী খারিজ মামলা সরাসরি পুনরুজ্জীবিত করতে পারেন। বিবাদীর ক্ষেত্রে একতরফা ডিক্রি রদের অনুরূপ বিধান বিধি ১৩ক।"
    ),
    McqQuestion(
        id = "cpc_14", actId = "cpc_1908",
        topicEn = "Inherent Powers & Definitions", topicBn = "সহজাত ক্ষমতা ও সংজ্ঞা",
        questionEn = "Which section preserves the 'inherent powers' of a Civil Court to make orders necessary for the ends of justice?",
        questionBn = "ন্যায়বিচারের প্রয়োজনে দেওয়ানি আদালতের সহজাত ক্ষমতা (Inherent Powers) কোন ধারায় সংরক্ষিত?",
        optionsEn = listOf("Section 148", "Section 149", "Section 151", "Section 152"),
        optionsBn = listOf("ধারা ১৪৮", "ধারা ১৪৯", "ধারা ১৫১", "ধারা ১৫২"),
        correctIndex = 2, reference = "Section 151, CPC 1908",
        explanationEn = "Section 151 saves the inherent power of the Court to meet the ends of justice or prevent abuse of the process of the Court. Section 148 covers enlargement of time, Section 149 deficiency in court-fees, and Section 152 clerical corrections in judgments.",
        explanationBn = "ধারা ১৫১ ন্যায়বিচার প্রতিষ্ঠা ও আদালতের কার্যপ্রণালীর অপব্যবহার রোধে আদালতের সহজাত ক্ষমতা সংরক্ষণ করে। ধারা ১৪৮ সময় বৃদ্ধি, ১৪৯ কোর্ট ফি ঘাটতি পূরণ এবং ১৫২ করণিক ভুল সংশোধন সম্পর্কিত।"
    ),
    McqQuestion(
        id = "cpc_15", actId = "cpc_1908",
        topicEn = "Inherent Powers & Definitions", topicBn = "সহজাত ক্ষমতা ও সংজ্ঞা",
        questionEn = "Under Section 2(2) of the CPC, which of the following IS deemed to be a 'decree'?",
        questionBn = "দেওয়ানি কার্যবিধির ধারা ২(২) অনুযায়ী নিচের কোনটি 'ডিক্রি' হিসেবে গণ্য হয়?",
        optionsEn = listOf("Order of dismissal for default", "Rejection of a plaint", "Any adjudication from which an appeal lies as an order", "Interim order granting adjournment"),
        optionsBn = listOf("অনুপস্থিতির কারণে খারিজের আদেশ", "আরজি প্রত্যাখ্যান", "যে সিদ্ধান্তের বিরুদ্ধে আদেশ হিসেবে আপিল চলে", "মুলতবি মঞ্জুরের অন্তর্বর্তী আদেশ"),
        correctIndex = 1, reference = "Section 2(2), CPC 1908",
        explanationEn = "Section 2(2) expressly includes the rejection of a plaint (Order VII Rule 11) and determination of any question within Section 144 as a decree. It expressly excludes dismissal for default and any adjudication from which an appeal lies as an appeal from an order.",
        explanationBn = "ধারা ২(২) অনুযায়ী আরজি প্রত্যাখ্যান এবং ধারা ১৪৪-এর অধীনে নির্ধারিত প্রশ্ন ডিক্রি হিসেবে গণ্য হয়। পক্ষান্তরে অনুপস্থিতির জন্য খারিজ বা আপিলযোগ্য আদেশ ডিক্রি নয়।"
    ),
    McqQuestion(
        id = "cpc_16", actId = "cpc_1908",
        topicEn = "Inherent Powers & Definitions", topicBn = "সহজাত ক্ষমতা ও সংজ্ঞা",
        questionEn = "What is 'Mesne Profits' as defined in Section 2(12) of the CPC, 1908?",
        questionBn = "ধারা ২(১২) অনুযায়ী 'অন্তর্বর্তীকালীন মুনাফা' (Mesne Profits) বলতে কী বোঝায়?",
        optionsEn = listOf("Profits earned by a lawful tenant", "Profits actually received or with ordinary diligence might have been received by a person in wrongful possession", "Bank interest on court deposit", "Costs awarded to a winning plaintiff"),
        optionsBn = listOf("বৈধ ভাড়াটিয়ার অর্জিত মুনাফা", "অবৈধ দখলকারীর অর্জিত বা সাধারণ যত্নে অর্জনযোগ্য মুনাফা ও তার সুদ", "আদালতে জমা অর্থের ব্যাংক সুদ", "জয়ী বাদীকে প্রদত্ত মামলার খরচ"),
        correctIndex = 1, reference = "Section 2(12), CPC 1908",
        explanationEn = "Mesne profits are the profits (with interest) which a person in wrongful possession actually received or might with ordinary diligence have received, excluding profits due to improvements made by that wrongful possessor.",
        explanationBn = "অবৈধ দখলে থাকা ব্যক্তি যে মুনাফা প্রকৃতপক্ষে অর্জন করেছেন বা সাধারণ যত্নে অর্জন করতে পারতেন (সুদসহ), তাকে অন্তর্বর্তীকালীন মুনাফা বলে। তবে দখলকারীর নিজস্ব উন্নয়নের কারণে অর্জিত মুনাফা এতে বাদ যাবে।"
    ),
    McqQuestion(
        id = "cpc_17", actId = "cpc_1908",
        topicEn = "Appeal, Review & Revision", topicBn = "আপিল, রিভিউ ও রিভিশন",
        questionEn = "Under Section 96 of the CPC, from which decree does NO appeal lie?",
        questionBn = "দেওয়ানি কার্যবিধির ৯৬ ধারা অনুযায়ী কোন ডিক্রির বিরুদ্ধে আপিল চলে না?",
        optionsEn = listOf("Ex-parte decree", "Decree passed with the consent of parties", "Preliminary decree", "Decree of Senior Assistant Judge"),
        optionsBn = listOf("একতরফা ডিক্রি", "পক্ষগণের সম্মতিতে প্রদত্ত (আপোষ) ডিক্রি", "প্রাথমিক ডিক্রি", "সিনিয়র সহকারী জজের ডিক্রি"),
        correctIndex = 1, reference = "Section 96(3), CPC 1908",
        explanationEn = "Section 96(3) expressly bars an appeal from a decree passed with the consent of parties (compromise decree). An appeal expressly lies from an ex-parte original decree under Section 96(2).",
        explanationBn = "ধারা ৯৬(৩) অনুযায়ী পক্ষগণের সম্মতিতে প্রদত্ত ডিক্রির বিরুদ্ধে কোনো আপিল চলে না। তবে একতরফা ডিক্রির বিরুদ্ধে ধারা ৯৬(২) অনুযায়ী আপিল চলে।"
    ),
    McqQuestion(
        id = "cpc_18", actId = "cpc_1908",
        topicEn = "Appeal, Review & Revision", topicBn = "আপিল, রিভিউ ও রিভিশন",
        questionEn = "Under Section 115(1) of the CPC (Bangladesh), Revision lies before the High Court Division against:",
        questionBn = "বাংলাদেশের দেওয়ানি কার্যবিধির ধারা ১১৫(১) অনুযায়ী হাইকোর্ট বিভাগে রিভিশন দায়ের করা যায়:",
        optionsEn = listOf("Any appealable decree", "A decree or order of a District Judge or Additional District Judge where no appeal lies", "Only Assistant Judge's interlocutory orders", "Executive Magistrate's orders"),
        optionsBn = listOf("যেকোনো আপিলযোগ্য ডিক্রির বিরুদ্ধে", "যেখানে আপিল চলে না এমন জেলা জজ বা অতিরিক্ত জেলা জজের ডিক্রি বা আদেশের বিরুদ্ধে", "শুধুমাত্র সহকারী জজের অন্তর্বর্তী আদেশের বিরুদ্ধে", "নির্বাহী ম্যাজিস্ট্রেটের আদেশের বিরুদ্ধে"),
        correctIndex = 1, reference = "Section 115(1), CPC 1908 (BD)",
        explanationEn = "Under Bangladesh's Section 115(1), the High Court Division exercises revision over decrees/orders of a District Judge or Additional District Judge (when no appeal lies) for error of law resulting in failure of justice. Under Section 115(2), the District Judge hears revisions from Joint District/Senior Assistant/Assistant Judges.",
        explanationBn = "ধারা ১১৫(১) অনুযায়ী জেলা জজ বা অতিরিক্ত জেলা জজের আপিল অযোগ্য ডিক্রি বা আদেশের বিরুদ্ধে হাইকোর্ট বিভাগে রিভিশন চলে। যুগ্ম জেলা জজ ও সহকারী জজের আদেশের বিরুদ্ধে রিভিশন ধারা ১১৫(২) অনুযায়ী জেলা জজ আদালতে দায়ের করতে হয়।"
    ),
    McqQuestion(
        id = "cpc_19", actId = "cpc_1908",
        topicEn = "Appeal, Review & Revision", topicBn = "আপিল, রিভিউ ও রিভিশন",
        questionEn = "A party aggrieved by a decree/order where no appeal is preferred may apply for Review under Section 114 to:",
        questionBn = "আপিল না করে রিভিউ (ধারা ১১৪) করার আবেদন কোন আদালতে দাখিল করতে হয়?",
        optionsEn = listOf("The High Court Division only", "The Appellate Division", "The very same Court that passed the decree or order", "The District Judge always"),
        optionsBn = listOf("শুধুমাত্র হাইকোর্ট বিভাগে", "আপিল বিভাগে", "যে আদালত ডিক্রি বা আদেশ দিয়েছেন সেই একই আদালতে", "সর্বদা জেলা জজ আদালতে"),
        correctIndex = 2, reference = "Section 114 & Order XLVII, CPC 1908",
        explanationEn = "Review under Section 114 and Order XLVII Rule 1 is always sought before the very Court that passed the decree or made the order (e.g., discovery of new important matter or error apparent on the face of the record). Revision and Appeal go to superior courts.",
        explanationBn = "রিভিউ (ধারা ১১৪ ও আদেশ ৪৭) সর্বদা সেই একই আদালতে দাখিল করতে হয় যে আদালত ডিক্রি বা আদেশ দিয়েছেন। নতুন গুরুত্বপূর্ণ তথ্য উদ্ঘাটন বা রেকর্ডে স্পষ্ট ভুল থাকলে এটি করা যায়।"
    ),
    McqQuestion(
        id = "cpc_20", actId = "cpc_1908",
        topicEn = "Appeal, Review & Revision", topicBn = "আপিল, রিভিউ ও রিভিশন",
        questionEn = "What is the current pecuniary jurisdiction limit of a District Judge in civil appeal in Bangladesh (post-2021 amendment)?",
        questionBn = "বাংলাদেশে ২০২১ সালের সংশোধনীর পর জেলা জজ আদালতের দেওয়ানি আপিলের আর্থিক এখতিয়ার কত?",
        optionsEn = listOf("Up to Tk. 5 Lakh", "Up to Tk. 5 Crore", "Up to Tk. 25 Lakh", "Unlimited"),
        optionsBn = listOf("৫ লক্ষ টাকা পর্যন্ত", "৫ কোটি টাকা পর্যন্ত", "২৫ লক্ষ টাকা পর্যন্ত", "অসীম"),
        correctIndex = 1, reference = "Civil Courts (Amendment) Act, 2021 / s.21",
        explanationEn = "Following the Civil Courts (Amendment) Act 2021, Assistant Judge hears up to Tk. 15 Lakh, Senior Assistant Judge up to Tk. 25 Lakh, Joint District Judge above Tk. 25 Lakh (unlimited), and District Judge hears appeals valued up to Tk. 5 Crore.",
        explanationBn = "সিভিল কোর্টস (অ্যামেন্ডমেন্ট) অ্যাক্ট ২০২১ অনুযায়ী জেলা জজ ৫ কোটি টাকা মূল্যমানের মামলা পর্যন্ত আপিল শুনবেন। এর বেশি হলে আপিল হাইকোর্ট বিভাগে দায়ের করতে হয়।"
    ),
    McqQuestion(
        id = "cpc_21", actId = "cpc_1908",
        topicEn = "Execution of Decree", topicBn = "ডিক্রি জারি",
        questionEn = "Which section provides that a decree may be executed either by the Court which passed it or the Court to which it is sent?",
        questionBn = "কোন ধারা অনুযায়ী ডিক্রি যে আদালত দিয়েছেন অথবা যে আদালতে প্রেরণ করা হয়েছে সেই আদালত কর্তৃক জারি করা যায়?",
        optionsEn = listOf("Section 36", "Section 38", "Section 42", "Section 47"),
        optionsBn = listOf("ধারা ৩৬", "ধারা ৩৮", "ধারা ৪২", "ধারা ৪৭"),
        correctIndex = 1, reference = "Section 38, CPC 1908",
        explanationEn = "Section 38 specifies that a decree may be executed either by the Court which passed it or by the Court to which it is sent for execution. Section 47 requires all execution-related questions between parties to be determined by the executing Court, not by a separate suit.",
        explanationBn = "ধারা ৩৮ অনুযায়ী ডিক্রি প্রদানকারী আদালত অথবা জারির জন্য প্রেরিত আদালত ডিক্রি জারি করতে পারেন। ডিক্রি জারি সংক্রান্ত সকল প্রশ্ন ধারা ৪৭ অনুযায়ী জারি আদালতই নিষ্পত্তি করবেন।"
    ),
    McqQuestion(
        id = "cpc_22", actId = "cpc_1908",
        topicEn = "Execution of Decree", topicBn = "ডিক্রি জারি",
        questionEn = "Under Section 56 of the CPC, which person CANNOT be arrested or detained in civil prison in execution of a decree for payment of money?",
        questionBn = "ধারা ৫৬ অনুযায়ী অর্থ পরিশোধের ডিক্রি জারিতে কাকে গ্রেফতার বা দেওয়ানি কারাগারে আটক করা যাবে না?",
        optionsEn = listOf("A government employee", "A woman", "A minor businessman's father", "A surety"),
        optionsBn = listOf("সরকারি চাকরিজীবী", "একজন নারী", "ব্যবসায়ীর পিতা", "জামিনদার"),
        correctIndex = 1, reference = "Section 56, CPC 1908",
        explanationEn = "Section 56 expressly prohibits arresting or detaining a woman in the civil prison in execution of a decree for the payment of money. Note that Section 56 applies specifically to money decrees.",
        explanationBn = "ধারা ৫৬ স্পষ্টভাবে নির্দেশ দেয় যে অর্থ আদায়ের ডিক্রি জারির ক্ষেত্রে কোনো নারীকে গ্রেফতার বা দেওয়ানি কারাগারে আটক করা যাবে না।"
    ),
    McqQuestion(
        id = "cpc_23", actId = "cpc_1908",
        topicEn = "Execution of Decree", topicBn = "ডিক্রি জারি",
        questionEn = "Under Section 48 of the CPC, what is the maximum overall period for executing a civil decree from its date?",
        questionBn = "ধারা ৪৮ অনুযায়ী ডিক্রি প্রদানের তারিখ থেকে সর্বোচ্চ কত বছরের মধ্যে ডিক্রি জারির আবেদন করা যায়?",
        optionsEn = listOf("3 years", "6 years", "12 years", "20 years"),
        optionsBn = listOf("৩ বছর", "৬ বছর", "১২ বছর", "২০ বছর"),
        correctIndex = 2, reference = "Section 48, CPC 1908",
        explanationEn = "Section 48 bars any fresh order for execution after the expiration of 12 years from the date of the decree sought to be executed (except cases of fraud/force by the judgment-debtor). The first execution application must still meet the 3-year period under Article 182 of the Limitation Act.",
        explanationBn = "ধারা ৪৮ অনুযায়ী ডিক্রি প্রদানের তারিখ থেকে ১২ বছর অতিক্রান্ত হলে (প্রতারণা বা বলপ্রয়োগ ব্যতীত) নতুন করে ডিক্রি জারির আদেশ দেওয়া যাবে না।"
    ),
    McqQuestion(
        id = "cpc_24", actId = "cpc_1908",
        topicEn = "Special Suits & Interim Relief", topicBn = "বিশেষ মামলা ও অন্তর্বর্তী প্রতিকার",
        questionEn = "Before instituting a suit against the Government under Section 80 of the CPC, a prior written notice is required of:",
        questionBn = "ধারা ৮০ অনুযায়ী সরকারের বিরুদ্ধে মামলা দায়েরের পূর্বে কত দিনের লিখিত নোটিশ দেওয়া আবশ্যক?",
        optionsEn = listOf("15 days", "1 month", "2 months", "6 months"),
        optionsBn = listOf("১৫ দিন", "১ মাস", "২ মাস", "৬ মাস"),
        correctIndex = 2, reference = "Section 80, CPC 1908",
        explanationEn = "Section 80 mandates serving a two-month prior written notice before filing a suit against the Government or a public officer in respect of an official act, allowing the Government time to examine and settle the claim without litigation.",
        explanationBn = "ধারা ৮০ অনুযায়ী সরকারের বিরুদ্ধে বা সরকারি কর্মকর্তার দাপ্তরিক কাজের বিরুদ্ধে মামলা করার পূর্বে ২ মাসের লিখিত নোটিশ প্রদান করা বাধ্যতামূলক।"
    ),
    McqQuestion(
        id = "cpc_25", actId = "cpc_1908",
        topicEn = "Special Suits & Interim Relief", topicBn = "বিশেষ মামলা ও অন্তর্বর্তী প্রতিকার",
        questionEn = "Which Order of the CPC governs Temporary Injunctions and Interlocutory Orders?",
        questionBn = "অস্থায়ী নিষেধাজ্ঞা ও অন্তর্বর্তী আদেশ দেওয়ানি কার্যবিধির কোন আদেশে বর্ণিত আছে?",
        optionsEn = listOf("Order XXXVII", "Order XXXVIII", "Order XXXIX", "Order XL"),
        optionsBn = listOf("আদেশ ৩৭", "আদেশ ৩৮", "আদেশ ৩৯", "আদেশ ৪০"),
        correctIndex = 2, reference = "Order XXXIX, CPC 1908",
        explanationEn = "Order XXXIX deals with Temporary Injunctions and Interlocutory Orders. Order XXXVIII covers Arrest and Attachment before Judgment, Order XL deals with Appointment of Receivers, and Order XXXVII deals with Summary Procedure.",
        explanationBn = "আদেশ ৩৯-এ অস্থায়ী নিষেধাজ্ঞা ও অন্তর্বর্তী আদেশ, আদেশ ৩৮-এ রায়ের পূর্বে গ্রেফতার ও ক্রোক এবং আদেশ ৪০-এ রিসিভার নিয়োগের বিধান রয়েছে।"
    ),
    McqQuestion(
        id = "cpc_26", actId = "cpc_1908",
        topicEn = "Special Suits & Interim Relief", topicBn = "বিশেষ মামলা ও অন্তর্বর্তী প্রতিকার",
        questionEn = "Which Order deals with the Appointment of Receivers?",
        questionBn = "রিসিভার (Receiver) নিয়োগের বিধান দেওয়ানি কার্যবিধির কোন আদেশে রয়েছে?",
        optionsEn = listOf("Order XXXVIII", "Order XXXIX", "Order XL", "Order XLI"),
        optionsBn = listOf("আদেশ ৩৮", "আদেশ ৩৯", "আদেশ ৪০", "আদেশ ৪১"),
        correctIndex = 2, reference = "Order XL, CPC 1908",
        explanationEn = "Order XL Rule 1 empowers the Court to appoint a receiver whenever it appears just and convenient to protect and preserve the disputed property. Order XLI deals with Appeals from Original Decrees.",
        explanationBn = "বিরোধীয় সম্পত্তি রক্ষণাবেক্ষণের জন্য ন্যায়সঙ্গত ও সুবিধাজনক মনে হলে আদেশ ৪০ বিধি ১ অনুযায়ী আদালত রিসিভার নিয়োগ করতে পারেন। আদেশ ৪১ মূল ডিক্রির বিরুদ্ধে আপিল সম্পর্কিত।"
    ),
    McqQuestion(
        id = "cpc_27", actId = "cpc_1908",
        topicEn = "ADR & Compromise", topicBn = "বিকল্প বিরোধ নিষ্পত্তি ও আপোষ",
        questionEn = "Alternative Dispute Resolution (Mediation) in Civil Suits in Bangladesh is mandated under which section of the CPC?",
        questionBn = "বাংলাদেশে দেওয়ানি মামলায় বিকল্প বিরোধ নিষ্পত্তি বা মধ্যস্থতা (Mediation) কোন ধারায় বাধ্যতামূলক করা হয়েছে?",
        optionsEn = listOf("Section 89A", "Section 89D", "Section 92", "Section 94"),
        optionsBn = listOf("ধারা ৮৯ক", "ধারা ৮৯ঘ", "ধারা ৯২", "ধারা ৯৪"),
        correctIndex = 0, reference = "Section 89A, CPC 1908 (BD)",
        explanationEn = "Section 89A mandates mediation after the filing of a written statement in civil suits. Section 89B deals with Arbitration, and Section 89C covers mediation in appeals.",
        explanationBn = "বাংলাদেশের সংশোধিত দেওয়ানি কার্যবিধির ধারা ৮৯ক অনুযায়ী লিখিত জবাব দাখিলের পর মধ্যস্থতা (Mediation) বাধ্যতামূলক। ধারা ৮৯খ সালিশ (Arbitration) এবং ৮৯গ আপিলে মধ্যস্থতা সম্পর্কিত।"
    ),
    McqQuestion(
        id = "cpc_28", actId = "cpc_1908",
        topicEn = "ADR & Compromise", topicBn = "বিকল্প বিরোধ নিষ্পত্তি ও আপোষ",
        questionEn = "Under Order 23, Rule 3, what is required for a Court to record a compromise between the parties?",
        questionBn = "আদেশ ২৩ বিধি ৩ অনুযায়ী পক্ষগণের মধ্যে আপোষ নথিভুক্ত করার জন্য কী প্রয়োজন?",
        optionsEn = listOf("Oral claim by plaintiff alone", "Lawful agreement or compromise satisfying the suit", "Approval of the Attorney General", "Unanimous consent of witnesses"),
        optionsBn = listOf("শুধুমাত্র বাদীর মৌখিক দাবি", "মামলা নিষ্পত্তিকারী বৈধ চুক্তি বা আপোষনামা", "অ্যাটর্নি জেনারেলের অনুমোদন", "সাক্ষীদের সর্বসম্মত অনুমোদন"),
        correctIndex = 1, reference = "Order XXIII, Rule 3, CPC 1908",
        explanationEn = "Under Order XXIII Rule 3, the Court records a compromise only when proved to its satisfaction that the suit has been adjusted wholly or in part by a lawful agreement or compromise in writing and signed by the parties.",
        explanationBn = "আদেশ ২৩ বিধি ৩ অনুযায়ী বৈধ চুক্তি বা আপোষের মাধ্যমে মামলাটি সম্পূর্ণ বা আংশিক নিষ্পত্তি হয়েছে বলে আদালত সন্তুষ্ট হলেই কেবল আপোষমূলক ডিক্রি প্রদান করবেন।"
    ),
    McqQuestion(
        id = "cpc_29", actId = "cpc_1908",
        topicEn = "Costs & Legal Representatives", topicBn = "খরচ ও বৈধ প্রতিনিধি",
        questionEn = "Under Section 35A of the CPC (Bangladesh), what is the maximum compensatory cost for false or vexatious claims/defences?",
        questionBn = "বাংলাদেশের দেওয়ানি কার্যবিধির ধারা ৩৫ক অনুযায়ী মিথ্যা বা হয়রানিমূলক দাবি/জবাবের জন্য সর্বোচ্চ ক্ষতিপূরণমূলক খরচ কত?",
        optionsEn = listOf("Tk. 5,000", "Tk. 10,000", "Tk. 20,000", "Tk. 50,000"),
        optionsBn = listOf("৫,০০০ টাকা", "১০,০০০ টাকা", "২০,০০০ টাকা", "৫০,০০০ টাকা"),
        correctIndex = 2, reference = "Section 35A, CPC 1908 (BD)",
        explanationEn = "Under the Bangladesh amendment to Section 35A, the Court may award compensatory costs up to Tk. 20,000 (or within the pecuniary limit of its jurisdiction, whichever is less) for false or vexatious claims or defences.",
        explanationBn = "বাংলাদেশের সংশোধিত ধারা ৩৫ক অনুযায়ী মিথ্যা বা হয়রানিমূলক দাবি বা জবাবের জন্য আদালত সর্বোচ্চ ২০,০০০ টাকা পর্যন্ত ক্ষতিপূরণমূলক খরচ দিতে পারেন।"
    ),
    McqQuestion(
        id = "cpc_30", actId = "cpc_1908",
        topicEn = "Costs & Legal Representatives", topicBn = "খরচ ও বৈধ প্রতিনিধি",
        questionEn = "Within what time must an application be made to bring legal representatives of a deceased defendant on record under Order 22?",
        questionBn = "মৃত বিবাদীর বৈধ প্রতিনিধিদের পক্ষভুক্ত করার জন্য সাধারণত কত দিনের মধ্যে আবেদন করতে হয়?",
        optionsEn = listOf("30 days", "60 days", "90 days", "180 days"),
        optionsBn = listOf("৩০ দিন", "৬০ দিন", "৯০ দিন", "১৮০ দিন"),
        correctIndex = 2, reference = "Order XXII, Rule 4 & Art. 177 Limitation Act",
        explanationEn = "Under Order XXII Rule 4 read with Article 177 of the Limitation Act, 1908, an application to substitute the legal representative of a deceased plaintiff or defendant must be filed within 90 days of the death; otherwise the suit abates as against the deceased.",
        explanationBn = "আদেশ ২২ বিধি ৪ এবং তামাদি আইনের অনুচ্ছেদ ১৭৭ অনুযায়ী মৃত্যু তারিখ থেকে ৯০ দিনের মধ্যে বৈধ প্রতিনিধি পক্ষভুক্তির আবেদন না করলে মামলাটি অ্যাবেট (অকার্যকর) হয়ে যায়।"
    )
)
