package com.example.data.questions

import com.example.model.McqQuestion

val limitationAct1908Part2Questions: List<McqQuestion> = listOf(
    McqQuestion(
        id = "la_23", actId = "limitation_1908",
        topicEn = "General Rules & Bar of Limitation", topicBn = "সাধারণ নিয়ম ও তামাদির বাধা",
        questionEn = "What is the famous legal maxim underlying the Limitation Act 1908?",
        questionBn = "তামাদি আইন ১৯০৮-এর মূল আইনগত নীতি (Legal Maxim) কোনটি?",
        optionsEn = listOf("Ignorantia juris non excusat", "Interest reipublicae ut sit finis litium (and Vigilantibus non dormientibus jura subveniunt)", "Audi alteram partem", "Res ipsa loquitur"),
        optionsBn = listOf("আইনের অজ্ঞতা অজুহাত নয়", "মামলার শেষ হওয়া রাষ্ট্রের স্বার্থে এবং আইন সতর্কদের সাহায্য করে, ঘুমন্তদের নয়", "অপর পক্ষকেও শোনো", "ঘটনা নিজেই কথা বলে"),
        correctIndex = 1, reference = "Preamble & s.3, Limitation Act 1908",
        explanationEn = "Limitation laws are 'statutes of repose' — bringing finality to disputes and helping vigilant claimants rather than those who sleep over their rights.",
        explanationBn = "তামাদি আইন সতর্ক বাদীকে সহায়তা করে এবং বিরোধের স্থায়ী নিষ্পত্তি নিশ্চিত করে।"
    ),
    McqQuestion(
        id = "la_24", actId = "limitation_1908",
        topicEn = "General Rules & Bar of Limitation", topicBn = "সাধারণ নিয়ম ও তামাদির বাধা",
        questionEn = "Does the Limitation Act 1908 generally bar the RIGHT itself or only the REMEDY (by suit)?",
        questionBn = "তামাদি আইন ১৯০৮ সাধারণত মূল অধিকারকে বিলুপ্ত করে নাকি কেবল প্রতিকারকে (মামলার অধিকার) বারিত করে?",
        optionsEn = listOf("Extinguishes every right", "Bars the REMEDY only — EXCEPT under Section 28 (property title extinguishment)", "Bars neither", "Applies only to criminal cases"),
        optionsBn = listOf("সব অধিকার বিলুপ্ত করে", "কেবল প্রতিকার (মামলা) বারিত করে—তবে ধারা ২৮ (স্থাবর সম্পত্তিতে স্বত্ব বিলুপ্তি) ব্যতিক্রম", "কোনোটিই নয়", "কেবল ফৌজদারি মামলায়"),
        correctIndex = 1, reference = "Sections 3 & 28, Limitation Act 1908",
        explanationEn = "A time-barred debt still exists (cannot be sued upon, yet may be adjusted or acknowledged in writing). Only s.28 extinguishes the substantive right to possession of property.",
        explanationBn = "তামাদি ঋণের অধিকার বিলুপ্ত হয় না, কেবল মামলা করার প্রতিকার বন্ধ হয়। কেবল ধারা ২৮-এ সম্পত্তির অধিকারই বিলুপ্ত হয়।"
    ),
    McqQuestion(
        id = "la_25", actId = "limitation_1908",
        topicEn = "General Rules & Bar of Limitation", topicBn = "সাধারণ নিয়ম ও তামাদির বাধা",
        questionEn = "Under Section 3 of the Limitation Act, can a defendant WAIVE the plea of limitation and let a time-barred suit be decreed?",
        questionBn = "ধারা ৩ অনুযায়ী বিবাদী কি তামাদির আপত্তি ত্যাগ (Waive) করতে পারেন?",
        optionsEn = listOf("Yes, parties can waive it", "No, the Court is under a mandatory duty to dismiss a time-barred suit even if limitation is NOT set up as a defence", "Only with Tk. 500 fee", "Only in appeal"),
        optionsBn = listOf("হ্যাঁ, ত্যাগ করা যায়", "না, বিবাদী আপত্তি না তুললেও আদালত নিজেই তামাদি মামলা খারিজ করতে বাধ্য", "ফি দিলে", "কেবল আপিলে"),
        correctIndex = 1, reference = "Section 3, Limitation Act 1908",
        explanationEn = "Section 3 is mandatory ('shall be dismissed'); limitation cannot be waived by agreement or oversight.",
        explanationBn = "ধারা ৩ বাধ্যতামূলক—বিবাদী উল্লেখ না করলেও আদালত তামাদিযুক্ত মামলা খারিজ করবেন।"
    ),
    McqQuestion(
        id = "la_26", actId = "limitation_1908",
        topicEn = "General Rules & Bar of Limitation", topicBn = "সাধারণ নিয়ম ও তামাদির বাধা",
        questionEn = "Under Section 3 Explanation, when is a suit 'instituted' in an ordinary case?",
        questionBn = "ধারা ৩-এর ব্যাখ্যা অনুযায়ী সাধারণ ক্ষেত্রে কখন একটি মামলা দায়ের (Instituted) হয়েছে বলে গণ্য হয়?",
        optionsEn = listOf("When summons is served", "When the plaint is presented to the proper officer", "When the Judge writes judgment", "When lawyer is hired"),
        optionsBn = listOf("সমন জারি হলে", "যথাযথ কর্মকর্তার নিকট আরজি দাখিল করলে", "রায় লিখলে", "আইনজীবী নিয়োগ করলে"),
        correctIndex = 1, reference = "Section 3 Explanation, Limitation Act 1908",
        explanationEn = "For limitation purposes, a suit is instituted on the date the plaint is presented to the proper officer (in pauper suits, when application for leave to sue as pauper is made).",
        explanationBn = "তামাদি গণনার জন্য যথাযথ কর্মকর্তার কাছে আরজি দাখিলের দিনই মামলা দায়েরের তারিখ হিসেবে ধরা হয়।"
    ),
    McqQuestion(
        id = "la_27", actId = "limitation_1908",
        topicEn = "General Rules & Bar of Limitation", topicBn = "সাধারণ নিয়ম ও তামাদির বাধা",
        questionEn = "Does Section 5 (Condonation of Delay for 'sufficient cause') apply to ORIGINAL SUITS or execution applications?",
        questionBn = "ধারা ৫ ('পর্যাপ্ত কারণ' দেখিয়ে বিলম্ব মওকুফ) কি মূল মামলা (Original Suit) বা ডিক্রি জারির আবেদনে প্রযোজ্য?",
        optionsEn = listOf("Yes, applies to all suits", "No, Section 5 applies ONLY to appeals and specified applications (like review/leave to appeal) — NEVER to original suits or Order XXI executions", "Only to suits under Tk. 10,000", "Only to land suits"),
        optionsBn = listOf("হ্যাঁ, সব মামলায়", "না, ধারা ৫ কেবল আপিল ও নির্দিষ্ট আবেদনে (যেমন রিভিউ) প্রযোজ্য—মূল মামলা বা ডিক্রি জারিতে কখনোই নয়", "১০,০০০ টাকার নিচের মামলায়", "জমির মামলায়"),
        correctIndex = 1, reference = "Section 5, Limitation Act 1908",
        explanationEn = "Crucial Bar Council distinction: Section 5 CANNOT extend limitation for filing a fresh original suit or an execution application (O.XXI CPC).",
        explanationBn = "গুরুত্বপূর্ণ নিয়ম: মূল মামলা দায়ের বা ডিক্রি জারির আবেদনে ধারা ৫-এর বিলম্ব মওকুফ প্রযোজ্য নয়।"
    ),
    McqQuestion(
        id = "la_28", actId = "limitation_1908",
        topicEn = "General Rules & Bar of Limitation", topicBn = "সাধারণ নিয়ম ও তামাদির বাধা",
        questionEn = "Under Section 6 of the Limitation Act, what are the three categories of 'Legal Disability'?",
        questionBn = "ধারা ৬ অনুযায়ী 'আইনগত অক্ষমতা' (Legal Disability)-এর তিনটি শ্রেণি কী কী?",
        optionsEn = listOf("Poverty, illiteracy, illness", "Minority, insanity, and idiocy", "Pregnancy, old age, absence", "Bankruptcy, imprisonment, exile"),
        optionsBn = listOf("দারিদ্র্য, নিরক্ষরতা, অসুস্থতা", "নাবালকত্ব, উন্মত্ততা (Insanity) এবং জড়বুদ্ধিতা (Idiocy)", "বার্ধক্য, অসুস্থতা, বিদেশবাস", "দেউলিয়াত্ব, কারাবাস, নির্বাসন"),
        correctIndex = 1, reference = "Section 6, Limitation Act 1908",
        explanationEn = "Section 6 strictly covers ONLY minority, insanity, and idiocy existing AT THE TIME from which limitation is to be reckoned — and applies to suits and execution applications (NOT appeals).",
        explanationBn = "ধারা ৬-এর আইনগত অক্ষমতা কেবল নাবালকত্ব, উন্মত্ততা ও জড়বুদ্ধিতা (এবং এটি আপিলে প্রযোজ্য নয়)।"
    ),
    McqQuestion(
        id = "la_29", actId = "limitation_1908",
        topicEn = "General Rules & Bar of Limitation", topicBn = "সাধারণ নিয়ম ও তামাদির বাধা",
        questionEn = "Under Section 7 of the Limitation Act, where one of several persons jointly entitled to sue is under a disability, and a VALID DISCHARGE can be given without his concurrence:",
        questionBn = "ধারা ৭ অনুযায়ী যৌথভাবে মামলা করার অধিকারীদের একজন অক্ষম হলেও তার সম্মতি ছাড়া বৈধ নিষ্পত্তি (Discharge) সম্ভব হলে:",
        optionsEn = listOf("Time is suspended for all", "Time runs against them ALL", "Time doubles", "Only Government may sue"),
        optionsBn = listOf("সবার জন্য সময় স্থগিত থাকে", "সবার বিরুদ্ধেই তামাদি চলতে থাকে", "সময় দ্বিগুণ হয়", "কেবল সরকার মামলা করে"),
        correctIndex = 1, reference = "Section 7, Limitation Act 1908",
        explanationEn = "If discharge CAN be given without concurrence, time runs against all; if it CANNOT be given, time does NOT run against any until one becomes capable or disability ceases.",
        explanationBn = "অক্ষম ব্যক্তির সম্মতি ছাড়া বৈধ নিষ্পত্তি সম্ভব হলে সবার বিরুদ্ধেই তামাদি গণনা চলবে; অন্যথায় স্থগিত থাকবে।"
    ),
    McqQuestion(
        id = "la_30", actId = "limitation_1908",
        topicEn = "General Rules & Bar of Limitation", topicBn = "সাধারণ নিয়ম ও তামাদির বাধা",
        questionEn = "Under Section 8 of the Limitation Act, the extension of time under Sections 6 and 7 CANNOT extend limitation for more than how many years from the cessation of disability?",
        questionBn = "ধারা ৮ অনুযায়ী অক্ষমতা শেষ হওয়ার পর ধারা ৬ ও ৭-এর অধীনে অতিরিক্ত তামাদি সর্বোচ্চ কত বছরের বেশি হবে না?",
        optionsEn = listOf("1 year", "2 years", "3 years", "5 years"),
        optionsBn = listOf("১ বছর", "২ বছর", "৩ বছর", "৫ বছর"),
        correctIndex = 2, reference = "Section 8, Limitation Act 1908",
        explanationEn = "Section 8 caps the post-disability grace period at 3 years (and also clarifies ss.6–7 do NOT apply to pre-emption suits).",
        explanationBn = "ধারা ৮ অনুযায়ী অক্ষমতা শেষ হওয়ার পর সর্বোচ্চ ৩ বছরের অতিরিক্ত সময় পাওয়া যায় (অগ্রক্রয় বা pre-emption মামলায় এটি প্রযোজ্য নয়)।"
    ),
    McqQuestion(
        id = "la_31", actId = "limitation_1908",
        topicEn = "General Rules & Bar of Limitation", topicBn = "সাধারণ নিয়ম ও তামাদির বাধা",
        questionEn = "Under Section 9 of the Limitation Act, 'where once time has begun to run, no subsequent disability or inability to sue stops it'. What is the sole statutory exception in its Proviso?",
        questionBn = "ধারা ৯ অনুযায়ী একবার তামাদি শুরু হলে পরবর্তী কোনো অক্ষমতা তা থামায় না; শর্তাংশে একমাত্র ব্যতিক্রম কী?",
        optionsEn = listOf("Illness of lawyer", "Letters of administration to the estate of a creditor granted to his debtor (suspended while administration continues)", "Flood or strike", "Defendant going abroad"),
        optionsBn = listOf("আইনজীবীর অসুস্থতা", "পাওনাদারের সম্পত্তির প্রশাসনপত্র (Letters of administration) খাতককে দেওয়া হলে ওই প্রশাসন চলাকালে তামাদি স্থগিত থাকে", "বন্যা বা হরতাল", "বিবাদীর বিদেশ গমন"),
        correctIndex = 1, reference = "Section 9 Proviso, Limitation Act 1908",
        explanationEn = "Note: Defendant's absence from Bangladesh is handled separately under Section 13 (exclusion of time), NOT as a stoppage under Section 9.",
        explanationBn = "ধারা ৯-এর শর্তাংশে খাতককে পাওনাদারের সম্পত্তির প্রশাসনপত্র দেওয়ার সময়টুকু স্থগিত থাকে; বিবাদীর বিদেশ অবস্থান ধারা ১৩-এ বাদ যায়।"
    ),
    McqQuestion(
        id = "la_32", actId = "limitation_1908",
        topicEn = "General Rules & Bar of Limitation", topicBn = "সাধারণ নিয়ম ও তামাদির বাধা",
        questionEn = "Under Section 11 of the Limitation Act, suits instituted in Bangladesh on contracts entered into in a FOREIGN country are governed by:",
        questionBn = "ধারা ১১ অনুযায়ী বিদেশে সম্পাদিত চুক্তির ওপর বাংলাদেশে মামলা করলে কোন দেশের তামাদি আইন প্রযোজ্য হবে?",
        optionsEn = listOf("The foreign country's law", "The law of limitation of Bangladesh (Lex fori)", "International law only", "Whichever is shorter"),
        optionsBn = listOf("বিদেশি দেশের আইন", "বাংলাদেশের তামাদি আইন (Lex fori)", "আন্তর্জাতিক আইন", "যেটি কম"),
        correctIndex = 1, reference = "Section 11, Limitation Act 1908",
        explanationEn = "Limitation is procedural — governed by the law of the forum (lex fori), Bangladesh, unless the foreign rule actually extinguished the contract itself.",
        explanationBn = "তামাদি পদ্ধতিগত আইন হওয়ায় বাংলাদেশে দায়েরকৃত মামলায় বাংলাদেশের তামাদি আইনই প্রযোজ্য হয়।"
    ),
    McqQuestion(
        id = "la_33", actId = "limitation_1908",
        topicEn = "Computation & Exclusion of Time", topicBn = "সময় গণনা ও বাদ দেওয়া",
        questionEn = "Under Section 12(1) of the Limitation Act, in computing the period of limitation for ANY suit, appeal, or application, which day MUST be excluded?",
        questionBn = "ধারা ১২(১) অনুযায়ী যেকোনো মামলা, আপিল বা আবেদনের তামাদি গণনায় কোন দিনটি বাদ দিতে হবে?",
        optionsEn = listOf("The last day", "The day from which such period is to be reckoned", "All Fridays", "The day of judgment"),
        optionsBn = listOf("শেষ দিন", "যে দিন থেকে মেয়াদ গণনা শুরু হয় সেই প্রথম দিনটি", "সকল শুক্রবার", "রায়ের দিন"),
        correctIndex = 1, reference = "Section 12(1), Limitation Act 1908",
        explanationEn = "Section 12(1) always excludes the starting day ('from which period is reckoned'); ss.12(2)–(3) exclude the requisite time for obtaining certified copies of decree/judgment/order.",
        explanationBn = "ধারা ১২(১) প্রথম দিনটি বাদ দেয় এবং ধারা ১২(২)–(৩) রায়/ডিক্রির প্রত্যয়িত কপি পাওয়ার প্রয়োজনীয় সময় বাদ দেয়।"
    ),
    McqQuestion(
        id = "la_34", actId = "limitation_1908",
        topicEn = "Computation & Exclusion of Time", topicBn = "সময় গণনা ও বাদ দেওয়া",
        questionEn = "Under Section 13 of the Limitation Act, in computing the period of limitation for any suit, what time is excluded regarding the DEFENDANT?",
        questionBn = "ধারা ১৩ অনুযায়ী মামলার তামাদি গণনায় বিবাদী সংক্রান্ত কোন সময়টি বাদ দেওয়া হয়?",
        optionsEn = listOf("Time defendant spent in office", "Time during which the defendant has been absent from Bangladesh", "Time defendant was sick", "Time defendant changed lawyers"),
        optionsBn = listOf("বিবাদীর অফিসের সময়", "বিবাদী বাংলাদেশের বাইরে (বিদেশে) অবস্থান করার সময়কাল", "বিবাদীর অসুস্থতার সময়", "আইনজীবী বদলের সময়"),
        correctIndex = 1, reference = "Section 13, Limitation Act 1908",
        explanationEn = "Time during which the defendant is absent from Bangladesh (or territories administered by Bangladesh Government) is excluded under Section 13.",
        explanationBn = "ধারা ১৩ অনুযায়ী বিবাদী বাংলাদেশের বাইরে অবস্থানকালে অতিবাহিত সময় তামাদি থেকে বাদ যায়।"
    ),
    McqQuestion(
        id = "la_35", actId = "limitation_1908",
        topicEn = "Computation & Exclusion of Time", topicBn = "সময় গণনা ও বাদ দেওয়া",
        questionEn = "Under Section 14 of the Limitation Act, time spent prosecuting a prior civil proceeding in a Court lacking jurisdiction is excluded ONLY if prosecuted:",
        questionBn = "ধারা ১৪ অনুযায়ী এখতিয়ারহীন আদালতে পূর্ববর্তী মামলা চালানোর সময় বাদ দিতে হলে মামলাটি কীভাবে পরিচালিত হতে হবে?",
        optionsEn = listOf("Negligently", "With due diligence and in good faith", "Secretly", "Without paying court fee"),
        optionsBn = listOf("অবহেলায়", "যথাযথ অধ্যবসায় (Due diligence) ও সরল বিশ্বাসে (Good faith)", "গোপনে", "কোর্ট ফি ছাড়া"),
        correctIndex = 1, reference = "Section 14, Limitation Act 1908",
        explanationEn = "Section 14 applies to suits/applications (note: NOT directly to appeals — for appeals use Section 5 sufficient cause!).",
        explanationBn = "ধারা ১৪ সরল বিশ্বাস ও যথাযথ যত্নসহকারে মামলা চালানোর সময় বাদ দেয় (আপিলের ক্ষেত্রে সরাসরি ধারা ৫ ব্যবহার হয়)।"
    ),
    McqQuestion(
        id = "la_36", actId = "limitation_1908",
        topicEn = "Computation & Exclusion of Time", topicBn = "সময় গণনা ও বাদ দেওয়া",
        questionEn = "Under Section 15(2) of the Limitation Act, where statutory NOTICE is required before filing a suit (e.g., s.80 CPC 2-month notice to Government):",
        questionBn = "ধারা ১৫(২) অনুযায়ী মামলা করার আগে আইনত নোটিশ দেওয়া বাধ্যতামূলক হলে (যেমন ধারা ৮০ CPC নোটিশ):",
        optionsEn = listOf("Notice time counts against plaintiff", "The period of such notice is excluded in computing limitation", "Limitation doubles", "Notice waives limitation forever"),
        optionsBn = listOf("নোটিশের সময় বাদীর বিপক্ষে গণ্য হয়", "উক্ত নোটিশের মেয়াদ তামাদি গণনা থেকে বাদ দেওয়া হয়", "তামাদি দ্বিগুণ হয়", "তামাদি স্থায়ীভাবে মওকুফ হয়"),
        correctIndex = 1, reference = "Section 15(2), Limitation Act 1908",
        explanationEn = "Notice periods required by law (e.g., 2 months under s.80 CPC) are excluded so plaintiffs aren't penalized for mandatory statutory waiting.",
        explanationBn = "আইনানুগ নোটিশের মেয়াদ (যেমন ধারা ৮০ CPC-এর ২ মাস) তামাদি গণনা থেকে বাদ যায়।"
    ),
    McqQuestion(
        id = "la_37", actId = "limitation_1908",
        topicEn = "Computation & Exclusion of Time", topicBn = "সময় গণনা ও বাদ দেওয়া",
        questionEn = "Under Section 16 of the Limitation Act, in computing limitation for a suit to set aside a SALE in execution of a decree, what time is excluded?",
        questionBn = "ধারা ১৬ অনুযায়ী ডিক্রি জারির নিলাম বিক্রয় রদের মামলার তামাদি গণনায় কোন সময়টি বাদ যায়?",
        optionsEn = listOf("Time buyer lived abroad", "Time during which the purchaser has been prosecuting a proceeding to set aside the sale", "Time since filing original plaint", "Court vacation only"),
        optionsBn = listOf("ক্রেতার বিদেশবাস", "ক্রেতা নিজেই বিক্রয় রদের কার্যধারা পরিচালনা করলে সেই সময়", "মূল আরজি দাখিলের সময়", "কেবল আদালতের ছুটি"),
        correctIndex = 1, reference = "Section 16, Limitation Act 1908",
        explanationEn = "Section 16 excludes the period spent in a bona fide proceeding to set aside the execution sale.",
        explanationBn = "ডিক্রি জারির নিলাম বিক্রয় রদের কার্যধারায় অতিবাহিত সময় ধারা ১৬ অনুযায়ী বাদ দেওয়া হয়।"
    ),
    McqQuestion(
        id = "la_38", actId = "limitation_1908",
        topicEn = "Computation & Exclusion of Time", topicBn = "সময় গণনা ও বাদ দেওয়া",
        questionEn = "Under Section 17 of the Limitation Act, where a person who would have a right to sue dies BEFORE the right accrues, when does limitation begin to run?",
        questionBn = "ধারা ১৭ অনুযায়ী মামলার অধিকার জন্মানোর আগেই বাদী মারা গেলে তামাদি কখন থেকে গণনা শুরু হয়?",
        optionsEn = listOf("Date of death", "When there is a legal representative of the deceased who is capable of instituting the suit", "Never runs", "After 12 years"),
        optionsBn = listOf("মৃত্যুর তারিখ থেকে", "যখন মামলা করার সক্ষম বৈধ উত্তরাধিকারী বা প্রতিনিধি (Legal representative) থাকেন তখন থেকে", "কখনোই শুরু হয় না", "১২ বছর পর"),
        correctIndex = 1, reference = "Section 17, Limitation Act 1908",
        explanationEn = "Section 17 ensures limitation doesn't run against an estate with no capable legal representative (though excluded for pre-emption and suits for possession of immovable property).",
        explanationBn = "ধারা ১৭ অনুযায়ী মামলা করার সক্ষম বৈধ প্রতিনিধি না থাকা পর্যন্ত তামাদি শুরু হয় না।"
    ),
    McqQuestion(
        id = "la_39", actId = "limitation_1908",
        topicEn = "Acknowledgment, Payment & Easements", topicBn = "স্বীকারোক্তি, পরিশোধ ও সুখাধিকার",
        questionEn = "Under Section 19 of the Limitation Act, an acknowledgment of liability starts a FRESH period of limitation ONLY if it is:",
        questionBn = "ধারা ১৯ অনুযায়ী দায়ের লিখিত স্বীকারোক্তি থেকে নতুন তামাদি মেয়াদ শুরু হবে কেবল তখনই যখন তা:",
        optionsEn = listOf("Made orally after expiry", "Made in WRITING, SIGNED by the party/agent, and made BEFORE expiration of the prescribed period", "Made in a newspaper", "Made after decree"),
        optionsBn = listOf("মেয়াদ শেষে মৌখিকভাবে", "নির্ধারিত মেয়াদ শেষ হওয়ার আগেই লিখিতভাবে এবং পক্ষ/এজেন্টের স্বাক্ষরে করা", "পত্রিকায় প্রকাশিত", "ডিক্রির পর"),
        correctIndex = 1, reference = "Section 19, Limitation Act 1908",
        explanationEn = "An acknowledgment AFTER limitation has already expired does NOT revive the claim under s.19 (though under Contract Act s.25(3) a fresh express promise to pay a time-barred debt in writing can create a valid new contract).",
        explanationBn = "মেয়াদ উত্তীর্ণ হওয়ার পরের স্বীকারোক্তি ধারা ১৯-এ তামাদি পুনরুজ্জীবিত করে না; এটি অবশ্যই মেয়াদ শেষের আগে লিখিত ও স্বাক্ষরিত হতে হবে।"
    ),
    McqQuestion(
        id = "la_40", actId = "limitation_1908",
        topicEn = "Acknowledgment, Payment & Easements", topicBn = "স্বীকারোক্তি, পরিশোধ ও সুখাধিকার",
        questionEn = "Under Section 20 of the Limitation Act, payment of interest OR part of principal before expiry starts a fresh period of limitation provided:",
        questionBn = "ধারা ২০ অনুযায়ী মেয়াদ শেষের আগে সুদ বা আসলের অংশ পরিশোধে নতুন তামাদি শুরু হতে হলে কী আবশ্যক?",
        optionsEn = listOf("Nothing else", "An acknowledgment of the payment appears in the handwriting of, or in a writing signed by, the person making the payment", "Payment is above Tk. 10,000", "Paid in Court only"),
        optionsBn = listOf("আর কিছু নয়", "পরিশোধকারী ব্যক্তির হাতের লেখায় বা স্বাক্ষরে উক্ত পরিশোধের স্বীকারোক্তি থাকতে হবে", "১০,০০০ টাকার বেশি হতে হবে", "আদালতে দিতে হবে"),
        correctIndex = 1, reference = "Section 20 Proviso, Limitation Act 1908",
        explanationEn = "The Proviso to s.20 strictly demands written/signed acknowledgment of the payment by the payer.",
        explanationBn = "ধারা ২০-এর শর্তাংশ অনুযায়ী পরিশোধকারীর স্বাক্ষর বা হাতের লেখায় পরিশোধের প্রমাণ থাকতে হবে।"
    ),
    McqQuestion(
        id = "la_41", actId = "limitation_1908",
        topicEn = "Acknowledgment, Payment & Easements", topicBn = "স্বীকারোক্তি, পরিশোধ ও সুখাধিকার",
        questionEn = "Under Section 22 of the Limitation Act, when a NEW plaintiff or defendant is substituted or added after institution of a suit, the suit as regards him is deemed instituted:",
        questionBn = "ধারা ২২ অনুযায়ী মামলা চলাকালে নতুন বাদী বা বিবাদী যুক্ত করা হলে তার ক্ষেত্রে মামলাটি কখন দায়ের হয়েছে বলে গণ্য হবে?",
        optionsEn = listOf("On the original filing date", "When he was so made a party (except assignment/devolution during suit)", "When judgment is delivered", "After 30 days"),
        optionsBn = listOf("মূল আরজি দাখিলের দিন", "যখন তাকে মামলায় পক্ষভুক্ত করা হয় সেই দিন (হস্তান্তর বা উত্তরাধিকার ব্যতীত)", "রায়ের দিন", "৩০ দিন পর"),
        correctIndex = 1, reference = "Section 22, Limitation Act 1908",
        explanationEn = "Section 22 protects newly joined defendants from stale claims — except when interest devolved or was assigned pendente lite.",
        explanationBn = "নতুন পক্ষ যুক্ত হলে সাধারণত সেই দিনই তার বিরুদ্ধে মামলা দায়ের হয়েছে বলে গণ্য হয় (উত্তরাধিকার/স্বত্ব হস্তান্তর ব্যতীত)।"
    ),
    McqQuestion(
        id = "la_42", actId = "limitation_1908",
        topicEn = "Acknowledgment, Payment & Easements", topicBn = "স্বীকারোক্তি, পরিশোধ ও সুখাধিকার",
        questionEn = "Under Section 23 of the Limitation Act, in the case of a continuing breach of contract or continuing wrong (e.g., continuing trespass/nuisance):",
        questionBn = "ধারা ২৩ অনুযায়ী চলমান চুক্তিভঙ্গ বা চলমান অন্যায়ের ক্ষেত্রে (যেমন চলমান উপদ্রব/অনধিকার প্রবেশ):",
        optionsEn = listOf("Only one limitation period runs forever", "A fresh period of limitation begins to run at every moment of the time during which the breach or wrong continues", "Limitation is 6 months total", "No suit lies"),
        optionsBn = listOf("একবারই তামাদি চলে", "চুক্তিভঙ্গ বা অন্যায় যতক্ষণ চলতে থাকে তার প্রতিটি মুহূর্তে নতুন তামাদি মেয়াদ শুরু হয়", "মোট ৬ মাস", "মামলা চলে না"),
        correctIndex = 1, reference = "Section 23, Limitation Act 1908",
        explanationEn = "Every day a continuing nuisance or trespass persists creates a fresh cause of action and fresh limitation period.",
        explanationBn = "চলমান অন্যায় বা চুক্তিভঙ্গের প্রতিটি মুহূর্তে নতুন করে তামাদি গণনা শুরু হয়।"
    ),
    McqQuestion(
        id = "la_43", actId = "limitation_1908",
        topicEn = "Acknowledgment, Payment & Easements", topicBn = "স্বীকারোক্তি, পরিশোধ ও সুখাধিকার",
        questionEn = "Under Section 26 of the Limitation Act, how many years of peaceable, open, uninterrupted enjoyment as of right creates a prescriptive EASEMENT against a PRIVATE owner?",
        questionBn = "ধারা ২৬ অনুযায়ী ব্যক্তিগত মালিকের বিরুদ্ধে শান্তিপূর্ণ ও প্রকাশ্য ভোগদখলের মাধ্যমে সুখাধিকার (Easement) অর্জনে কত বছর লাগে?",
        optionsEn = listOf("12 years", "15 years", "20 years (ending within 2 years before suit)", "60 years"),
        optionsBn = listOf("১২ বছর", "১৫ বছর", "২০ বছর (মামলার পূর্ববর্তী ২ বছরের মধ্যে সমাপ্ত)", "৬০ বছর"),
        correctIndex = 2, reference = "Section 26, Limitation Act 1908",
        explanationEn = "Private land easement = 20 years; Government property easement = 60 years under s.26(2). Enjoyment must be uninterrupted ending within 2 years prior to suit.",
        explanationBn = "ব্যক্তিগত জমিতে সুখাধিকার ২০ বছর; সরকারি জমিতে ৬০ বছর (মামলার পূর্ববর্তী ২ বছরের মধ্যে সমাপ্ত হতে হবে)।"
    ),
    McqQuestion(
        id = "la_44", actId = "limitation_1908",
        topicEn = "Acknowledgment, Payment & Easements", topicBn = "স্বীকারোক্তি, পরিশোধ ও সুখাধিকার",
        questionEn = "Under Section 26 Explanation, when is an interruption NOT deemed to break the 20-year easement enjoyment?",
        questionBn = "ধারা ২৬-এর ব্যাখ্যা অনুযায়ী কোন বিঘ্নকে ভোগদখলের বিরতি হিসেবে গণ্য করা হয় না?",
        optionsEn = listOf("Interrupted for 5 years", "Submitted to or acquiesced in for LESS than 1 year after notice thereof", "Stopped by Court injunction", "Stopped for 2 years"),
        optionsBn = listOf("৫ বছরের বিরতি", "বিঘ্নের নোটিশের পর ১ বছরের কম সময় মেনে নিলে", "আদালতের নিষেধাজ্ঞায়", "২ বছরের বিরতি"),
        correctIndex = 1, reference = "Section 26 Explanation, Limitation Act 1908",
        explanationEn = "Only an interruption submitted to or acquiesced in for one year after notice actually breaks prescription under s.26.",
        explanationBn = "নোটিশের পর পূর্ণ ১ বছর মেনে না নেওয়া পর্যন্ত বিঘ্নটিকে বিরতি বলে ধরা হয় না।"
    ),
    McqQuestion(
        id = "la_45", actId = "limitation_1908",
        topicEn = "Acknowledgment, Payment & Easements", topicBn = "স্বীকারোক্তি, পরিশোধ ও সুখাধিকার",
        questionEn = "Under Section 28 of the Limitation Act, what happens at the determination of the period limited for instituting a suit for possession of property?",
        questionBn = "ধারা ২৮ অনুযায়ী সম্পত্তির দখল পুনরুদ্ধারের মামলার তামাদি মেয়াদ শেষ হলে কী ঘটে?",
        optionsEn = listOf("Right still remains alive", "The person's RIGHT to such property is EXTINGUISHED (basis of adverse possession)", "Only fine applies", "Government takes it"),
        optionsBn = listOf("অধিকার বেঁচে থাকে", "ওই সম্পত্তিতে উক্ত ব্যক্তির মূল অধিকার/স্বত্বই বিলুপ্ত হয়ে যায় (বিরুদ্ধ দখলের ভিত্তি)", "কেবল জরিমানা হয়", "সরকার নিয়ে নেয়"),
        correctIndex = 1, reference = "Section 28, Limitation Act 1908",
        explanationEn = "Section 28 is the famous exception to the general rule: after 12 years (private) or 60 years (Govt), title itself is extinguished.",
        explanationBn = "ধারা ২৮ অনুযায়ী ১২ বছর (বেসরকারি) বা ৬০ বছর (সরকারি) পর কেবল মামলা নয়, সম্পত্তির স্বত্বই বিলুপ্ত হয়।"
    ),
    McqQuestion(
        id = "la_46", actId = "limitation_1908",
        topicEn = "First Schedule Articles", topicBn = "প্রথম তফসিলের অনুচ্ছেদসমূহ",
        questionEn = "Under Article 1 of the Limitation Act First Schedule, how many parts is the First Schedule divided into?",
        questionBn = "তামাদি আইনের প্রথম তফসিল কয়টি ভাগে বিভক্ত?",
        optionsEn = listOf("Two (Suits & Appeals)", "Three: Suits (Arts. 1–149), Appeals (Arts. 150–157), and Applications (Arts. 158–183)", "Four", "Five"),
        optionsBn = listOf("২টি ভাগে", "৩টি ভাগে: মামলা (অনু. ১–১৪৯), আপিল (১৫০–১৫৭) এবং আবেদন (১৫৮–১৮৩)", "৪টি ভাগে", "৫টি ভাগে"),
        correctIndex = 1, reference = "First Schedule, Limitation Act 1908",
        explanationEn = "Knowing the 3 Divisions — Suits (1–149), Appeals (150–157), Applications (158–183) — instantly helps eliminate wrong options on the Bar exam.",
        explanationBn = "প্রথম তফসিলের ৩টি ভাগ: মামলা (১–১৪৯), আপিল (১৫০–১৫৭) এবং আবেদন (১৫৮–১৮৩)।"
    ),
    McqQuestion(
        id = "la_47", actId = "limitation_1908",
        topicEn = "First Schedule Articles", topicBn = "প্রথম তফসিলের অনুচ্ছেদসমূহ",
        questionEn = "Under Article 10 of the Limitation Act, what is the period of limitation to enforce a right of pre-emption?",
        questionBn = "অনুচ্ছেদ ১০ অনুযায়ী অগ্রক্রয়ের (Pre-emption) অধিকার বলবৎ করার মামলার তামাদি মেয়াদ কত?",
        optionsEn = listOf("6 months", "1 year", "3 years", "12 years"),
        optionsBn = listOf("৬ মাস", "১ বছর", "৩ বছর", "১২ বছর"),
        correctIndex = 1, reference = "Article 10, Limitation Act 1908",
        explanationEn = "Under Art. 10, pre-emption suits carry 1 year from possession taken or registration of instrument (Note: under SAT Act s.96 it is 2 months from notice/knowledge for co-sharers).",
        explanationBn = "তামাদি আইনের অনুচ্ছেদ ১০ অনুযায়ী অগ্রক্রয় মামলার মেয়াদ ১ বছর (রাষ্ট্রীয় অধিগ্রহণ আইনের ধারা ৯৬-এ সহ-শরিকের জন্য নোটিশের ২ মাস)।"
    ),
    McqQuestion(
        id = "la_48", actId = "limitation_1908",
        topicEn = "First Schedule Articles", topicBn = "প্রথম তফসিলের অনুচ্ছেদসমূহ",
        questionEn = "Under Article 22 & 23 of the Limitation Act, what is the limitation period for compensation for assault/battery/false imprisonment or malicious prosecution?",
        questionBn = "অনুচ্ছেদ ২২ ও ২৩ অনুযায়ী শারীরিক আক্রমণ, অবৈধ আটক বা বিদ্বেষপূর্ণ মামলার ক্ষতিপূরণের তামাদি কত?",
        optionsEn = listOf("6 months", "1 year", "3 years", "6 years"),
        optionsBn = listOf("৬ মাস", "১ বছর", "৩ বছর", "৬ বছর"),
        correctIndex = 1, reference = "Articles 22 & 23, Limitation Act 1908",
        explanationEn = "Tort suits for personal injury, assault (Art. 22), malicious prosecution (Art. 23), and libel/slander (Arts. 24–25) all carry 1 year.",
        explanationBn = "ব্যক্তিগত টর্ট যেমন আক্রমণ, বিদ্বেষপূর্ণ মামলা ও মানহানির ক্ষতিপূরণের মামলার মেয়াদ ১ বছর।"
    ),
    McqQuestion(
        id = "la_49", actId = "limitation_1908",
        topicEn = "First Schedule Articles", topicBn = "প্রথম তফসিলের অনুচ্ছেদসমূহ",
        questionEn = "Under Article 57 & 59 of the Limitation Act, what is the limitation period for a suit to recover money lent (not under registered instrument)?",
        questionBn = "অনুচ্ছেদ ৫৭ ও ৫৯ অনুযায়ী ধার দেওয়া টাকা (অনিবন্ধিত) আদায়ের মামলার তামাদি মেয়াদ কত?",
        optionsEn = listOf("1 year", "2 years", "3 years", "6 years"),
        optionsBn = listOf("১ বছর", "২ বছর", "৩ বছর", "৬ বছর"),
        correctIndex = 2, reference = "Articles 57 & 59, Limitation Act 1908",
        explanationEn = "Most ordinary money/contract recovery suits carry 3 years (registered written contracts carry 6 years under Art. 116).",
        explanationBn = "সাধারণ ঋণ বা অনিবন্ধিত চুক্তির অর্থ আদায়ের মেয়াদ ৩ বছর (নিবন্ধিত চুক্তির ক্ষেত্রে অনুচ্ছেদ ১১৬-এ ৬ বছর)।"
    ),
    McqQuestion(
        id = "la_50", actId = "limitation_1908",
        topicEn = "First Schedule Articles", topicBn = "প্রথম তফসিলের অনুচ্ছেদসমূহ",
        questionEn = "Under Article 91 of the Limitation Act, what is the limitation period to cancel or set aside an instrument (not otherwise provided for)?",
        questionBn = "অনুচ্ছেদ ৯১ অনুযায়ী কোনো দলিল বাতিল বা রদ করার মামলার তামাদি মেয়াদ কত?",
        optionsEn = listOf("1 year", "3 years from when facts entitling plaintiff become known", "6 years", "12 years"),
        optionsBn = listOf("১ বছর", "কারণ জানার তারিখ থেকে ৩ বছর", "৬ বছর", "১২ বছর"),
        correctIndex = 1, reference = "Article 91, Limitation Act 1908",
        explanationEn = "Art. 91 prescribes 3 years from the date when the facts entitling the plaintiff to cancel the instrument become known to him.",
        explanationBn = "দলিল বাতিলের মামলার মেয়াদ (অনুচ্ছেদ ৯১) বাদী তথ্য জানার তারিখ থেকে ৩ বছর।"
    ),
    McqQuestion(
        id = "la_51", actId = "limitation_1908",
        topicEn = "First Schedule Articles", topicBn = "প্রথম তফসিলের অনুচ্ছেদসমূহ",
        questionEn = "Under Article 116 of the Limitation Act, what is the period of limitation for compensation for breach of a contract in writing and REGISTERED?",
        questionBn = "অনুচ্ছেদ ১১৬ অনুযায়ী লিখিত ও নিবন্ধিত (Registered) চুক্তিভঙ্গের ক্ষতিপূরণের মামলার তামাদি কত?",
        optionsEn = listOf("1 year", "3 years", "6 years", "12 years"),
        optionsBn = listOf("১ বছর", "৩ বছর", "৬ বছর", "১২ বছর"),
        correctIndex = 2, reference = "Article 116, Limitation Act 1908",
        explanationEn = "Ordinary breach of contract (Art. 115) = 3 years; breach of a registered contract (Art. 116) = 6 years.",
        explanationBn = "সাধারণ চুক্তিভঙ্গের মেয়াদ ৩ বছর (অনুচ্ছেদ ১১৫); নিবন্ধিত চুক্তিভঙ্গের মেয়াদ ৬ বছর (অনুচ্ছেদ ১১৬)।"
    ),
    McqQuestion(
        id = "la_52", actId = "limitation_1908",
        topicEn = "First Schedule Articles", topicBn = "প্রথম তফসিলের অনুচ্ছেদসমূহ",
        questionEn = "Under Article 120 of the Limitation Act, what is the residuary period for a suit (including declaratory suits under s.42 SRA) where NO specific period is provided?",
        questionBn = "অনুচ্ছেদ ১২০ অনুযায়ী যেসব মামলার (যেমন ধারা ৪২ ঘোষণামূলক মামলা) নির্দিষ্ট মেয়াদ নেই, তার সাধারণ অবশিষ্ট তামাদি কত?",
        optionsEn = listOf("1 year", "3 years", "6 years", "12 years"),
        optionsBn = listOf("১ বছর", "৩ বছর", "৬ বছর", "১২ বছর"),
        correctIndex = 2, reference = "Article 120, Limitation Act 1908",
        explanationEn = "Article 120 (6 years for suits) is the residuary article for suits; Article 181 (3 years) is the residuary article for applications.",
        explanationBn = "মামলার অবশিষ্ট অনুচ্ছেদ ১২০ (৬ বছর) এবং আবেদনের অবশিষ্ট অনুচ্ছেদ ১৮১ (৩ বছর)।"
    )
)
