package com.example.data.questions

import com.example.model.McqQuestion

val limitationAct1908Questions: List<McqQuestion> = listOf(
    McqQuestion(
        id = "la_01", actId = "limitation_1908",
        topicEn = "Core Statutory Bars", topicBn = "মূল তামাদি বিধি",
        questionEn = "Under Section 3 of the Limitation Act, 1908, what must a Court do with a suit filed after the prescribed period?",
        questionBn = "তামাদি আইন, ১৯০৮-এর ধারা ৩ অনুযায়ী নির্ধারিত সময়সীমার পরে দায়ের করা মামলা আদালত কী করবেন?",
        optionsEn = listOf("Admit it with penalty", "Dismiss it, even if limitation has not been set up as a defence", "Wait for defendant's objection", "Condone the delay under Section 5"),
        optionsBn = listOf("জরিমানাসহ গ্রহণ করবেন", "বিবাদী আপত্তি না করলেও তা খারিজ করবেন", "বিবাদীর আপত্তির অপেক্ষা করবেন", "ধারা ৫-এ বিলম্ব মওকুফ করবেন"),
        correctIndex = 1, reference = "Section 3, Limitation Act 1908",
        explanationEn = "Section 3 is mandatory and peremptory: every suit, appeal, or application made after the prescribed period SHALL be dismissed even if limitation is not pleaded as a defence. Note: Section 5 condonation does NOT apply to original suits!",
        explanationBn = "ধারা ৩ বাধ্যতামূলক: বিবাদী তামাদির আপত্তি না তুললেও তামাদি-বারিত মামলা আদালত অবশ্যই খারিজ করবেন। মনে রাখবেন, মূল মামলায় ধারা ৫-এর বিলম্ব মওকুফ প্রযোজ্য হয় না!"
    ),
    McqQuestion(
        id = "la_02", actId = "limitation_1908",
        topicEn = "Core Statutory Bars", topicBn = "মূল তামাদি বিধি",
        questionEn = "To which proceedings does Section 5 (Condonation of Delay for sufficient cause) NOT apply?",
        questionBn = "ধারা ৫ (যথেষ্ট কারণে বিলম্ব মওকুফ) নিচের কোনটির ক্ষেত্রে প্রযোজ্য নয়?",
        optionsEn = listOf("Appeals", "Applications for Review", "Original Suits", "Leave to appeal applications"),
        optionsBn = listOf("আপিল", "রিভিউ আবেদন", "মূল মামলা (Original Suits)", "আপিলের অনুমতির আবেদন"),
        correctIndex = 2, reference = "Section 5, Limitation Act 1908",
        explanationEn = "Section 5 applies to appeals, applications for review, revision, leave to appeal, and other specified applications — NEVER to original suits (or execution applications under O.21 CPC).",
        explanationBn = "ধারা ৫ কেবল আপিল, রিভিউ, আপিলের অনুমতির আবেদন ইত্যাদিতে প্রযোজ্য; মূল মামলা (Original Suit) বা ডিক্রি জারির আবেদনে কখনোই প্রযোজ্য নয়।"
    ),
    McqQuestion(
        id = "la_03", actId = "limitation_1908",
        topicEn = "Core Statutory Bars", topicBn = "মূল তামাদি বিধি",
        questionEn = "If the prescribed period of limitation expires on a day when the Court is closed, what does Section 4 allow?",
        questionBn = "আদালত বন্ধ থাকার দিনে তামাদির মেয়াদ শেষ হলে ধারা ৪ অনুযায়ী কী করা যায়?",
        optionsEn = listOf("Claim is permanently barred", "Suit/appeal/application may be filed on the day the Court re-opens", "Must be mailed to the Judge's house", "Extra 30 days are added"),
        optionsBn = listOf("দাবি চিরতরে তামাদি হবে", "আদালত পুনরায় খোলার দিন দাখিল করা যাবে", "বিচারকের বাসায় পাঠাতে হবে", "অতিরিক্ত ৩০ দিন পাওয়া যাবে"),
        correctIndex = 1, reference = "Section 4, Limitation Act 1908",
        explanationEn = "Section 4 embodies the maxim 'lex non cogit ad impossibilia' (law does not compel the impossible): when the Court is closed on the expiry date, filing on the re-opening day is valid.",
        explanationBn = "ধারা ৪ অনুযায়ী তামাদির শেষ দিনে আদালত বন্ধ থাকলে আদালত পুনরায় খোলার প্রথম দিনেই মামলা, আপিল বা আবেদন দাখিল করা যায়।"
    ),
    McqQuestion(
        id = "la_04", actId = "limitation_1908",
        topicEn = "Legal Disability & Time Running", topicBn = "আইনগত অক্ষমতা ও সময় গণনা",
        questionEn = "Under Section 6 (Legal Disability), who qualifies as legally disabled to extend limitation for filing a suit?",
        questionBn = "ধারা ৬ অনুযায়ী আইনগত অক্ষম ব্যক্তি হিসেবে কারা তামাদি মেয়াদের সুবিধা পান?",
        optionsEn = listOf("Only government officers", "Minor, insane, or idiot person at the time limitation starts", "An insolvent debtor", "A person living abroad"),
        optionsBn = listOf("কেবল সরকারি কর্মকর্তা", "সময় গণনা শুরুর সময়ে নাবালক, উন্মাদ বা জড়বুদ্ধি ব্যক্তি", "দেউলিয়া দেনাদার", "বিদেশে বসবাসকারী ব্যক্তি"),
        correctIndex = 1, reference = "Section 6, Limitation Act 1908",
        explanationEn = "Section 6 recognizes three legal disabilities: minority, insanity, and idiocy existing AT THE TIME from which the period is reckoned. Section 8 caps the post-disability extension at a maximum of 3 years.",
        explanationBn = "ধারা ৬ অনুযায়ী নাবালকত্ব, উন্মাদনা এবং জড়বুদ্ধিতা—এই ৩টি আইনগত অক্ষমতা সময় গণনা শুরুর সময় বিদ্যমান থাকলে সুবিধা মেলে। ধারা ৮ অনুযায়ী অক্ষমতা শেষ হওয়ার পর সর্বোচ্চ ৩ বছর সময় পাওয়া যায়।"
    ),
    McqQuestion(
        id = "la_05", actId = "limitation_1908",
        topicEn = "Legal Disability & Time Running", topicBn = "আইনগত অক্ষমতা ও সময় গণনা",
        questionEn = "Under Section 8, after legal disability ceases, the maximum extended period allowed is:",
        questionBn = "ধারা ৮ অনুযায়ী আইনগত অক্ষমতা শেষ হওয়ার পর সর্বোচ্চ কত বছর পর্যন্ত বর্ধিত সময় পাওয়া যায়?",
        optionsEn = listOf("1 year", "2 years", "3 years", "5 years"),
        optionsBn = listOf("১ বছর", "২ বছর", "৩ বছর", "৫ বছর"),
        correctIndex = 2, reference = "Section 8, Limitation Act 1908",
        explanationEn = "Section 8 limits Sections 6 and 7: nothing in them extends limitation for more than 3 years from the cessation of the disability or the death of the disabled person.",
        explanationBn = "ধারা ৮ স্পষ্ট করে যে ধারা ৬ ও ৭-এর অধীনে অক্ষমতা দূর হওয়ার বা মৃত্যুর পর কোনো অবস্থাতেই ৩ বছরের বেশি বর্ধিত সময় দেওয়া যাবে না।"
    ),
    McqQuestion(
        id = "la_06", actId = "limitation_1908",
        topicEn = "Legal Disability & Time Running", topicBn = "আইনগত অক্ষমতা ও সময় গণনা",
        questionEn = "Section 9 states that once time has begun to run:",
        questionBn = "ধারা ৯ অনুযায়ী একবার তামাদির সময় গণনা শুরু হলে:",
        optionsEn = listOf("It stops if plaintiff becomes insane", "No subsequent disability or inability to sue stops it", "It pauses during every festival", "It resets every 2 years"),
        optionsBn = listOf("বাদী উন্মাদ হলে তা থেমে যায়", "পরবর্তী কোনো অক্ষমতা বা অসামর্থ্য তা থামাতে পারে না", "প্রতিটি উৎসবে থামে", "প্রতি ২ বছরে রিসেট হয়"),
        correctIndex = 1, reference = "Section 9, Limitation Act 1908",
        explanationEn = "Section 9 declares the fundamental rule of continuous running of time: once limitation starts running, NO subsequent disability or inability to institute a suit stops it (except where administration letters are granted to the debtor).",
        explanationBn = "ধারা ৯ অনুযায়ী একবার তামাদির সময় চলা শুরু হলে পরবর্তী কোনো আইনগত অক্ষমতা (যেমন পরে উন্মাদ হওয়া) সেই সময়ের গণনা থামাতে পারে না।"
    ),
    McqQuestion(
        id = "la_07", actId = "limitation_1908",
        topicEn = "Exclusion & Fresh Period", topicBn = "সময় বাদ ও নতুন তামাদি",
        questionEn = "Under Section 12(2), which time is excluded when computing limitation for an appeal, review, or revision?",
        questionBn = "ধারা ১২(২) অনুযায়ী আপিল, রিভিউ বা রিভিশনের তামাদি গণনায় কোন সময়টি বাদ যাবে?",
        optionsEn = listOf("Time spent consulting relatives", "Time requisite for obtaining a certified copy of the decree/judgment", "Time taken to arrange money", "Travel time to Dhaka"),
        optionsBn = listOf("আত্মীয়দের সাথে পরামর্শের সময়", "ডিক্রি বা রায়ের প্রত্যয়িত অনুলিপি (Certified Copy) তোলার প্রয়োজনীয় সময়", "টাকা জোগাড়ের সময়", "ঢাকায় ভ্রমণের সময়"),
        correctIndex = 1, reference = "Section 12(2), Limitation Act 1908",
        explanationEn = "Section 12(2) excludes the day judgment was pronounced and the time requisite for obtaining a copy of the decree/order appealed from or sought to be reviewed/revised.",
        explanationBn = "ধারা ১২(২) অনুযায়ী রায় ঘোষণার দিন এবং ডিক্রি বা আদেশের প্রত্যয়িত অনুলিপি সংগ্রহ করতে যে প্রয়োজনীয় সময় লাগে তা তামাদির হিসাব থেকে বাদ যায়।"
    ),
    McqQuestion(
        id = "la_08", actId = "limitation_1908",
        topicEn = "Exclusion & Fresh Period", topicBn = "সময় বাদ ও নতুন তামাদি",
        questionEn = "Which section excludes the time during which a plaintiff was prosecuting another civil proceeding bona fide in a Court WITHOUT jurisdiction?",
        questionBn = "সৎ বিশ্বাসে এখতিয়ারহীন আদালতে মামলা চালানোর সময় কোন ধারায় তামাদি থেকে বাদ দেওয়া হয়?",
        optionsEn = listOf("Section 12", "Section 13", "Section 14", "Section 15"),
        optionsBn = listOf("ধারা ১২", "ধারা ১৩", "ধারা ১৪", "ধারা ১৫"),
        correctIndex = 2, reference = "Section 14, Limitation Act 1908",
        explanationEn = "Section 14 protects litigants acting in good faith and with due diligence who mistakenly prosecuted the same matter in a Court unable to entertain it from defect of jurisdiction or like cause. Section 13 excludes time defendant was absent from Bangladesh.",
        explanationBn = "ধারা ১৪ অনুযায়ী এখতিয়ারের ত্রুটির কারণে সৎ বিশ্বাসে ও যথাযথ যত্নসহ অন্য আদালতে মামলা চালিয়ে ব্যর্থ হলে সেই সময়টি তামাদি থেকে বাদ যাবে।"
    ),
    McqQuestion(
        id = "la_09", actId = "limitation_1908",
        topicEn = "Exclusion & Fresh Period", topicBn = "সময় বাদ ও নতুন তামাদি",
        questionEn = "For an 'Acknowledgment in writing' under Section 19 to start a fresh period of limitation, it must be made:",
        questionBn = "ধারা ১৯ অনুযায়ী লিখিত স্বীকৃতি (Acknowledgment) দ্বারা নতুন তামাদি শুরু হতে হলে তা কখন করতে হবে?",
        optionsEn = listOf("After limitation has expired", "Before the expiration of the prescribed period of limitation", "Only in the presence of a Judge", "Orally before two witnesses"),
        optionsBn = listOf("তামাদির মেয়াদ শেষ হওয়ার পরে", "নির্ধারিত তামাদির মেয়াদ শেষ হওয়ার পূর্বে", "কেবল বিচারকের সামনে", "মৌখিকভাবে ২ জন সাক্ষীর সামনে"),
        correctIndex = 1, reference = "Section 19, Limitation Act 1908",
        explanationEn = "An acknowledgment under Section 19 must be: (a) in writing, (b) signed by the party liable (or agent), and (c) made BEFORE expiration of the prescribed period. An expired debt cannot be revived under Section 19!",
        explanationBn = "ধারা ১৯ অনুযায়ী স্বীকৃতিটি অবশ্যই লিখিত, স্বাক্ষরিত এবং তামাদির মেয়াদ শেষ হওয়ার আগেই হতে হবে। মেয়াদ উত্তীর্ণ ঋণ ধারা ১৯-এ পুনরুজ্জীবিত হয় না।"
    ),
    McqQuestion(
        id = "la_10", actId = "limitation_1908",
        topicEn = "Exclusion & Fresh Period", topicBn = "সময় বাদ ও নতুন তামাদি",
        questionEn = "Effect of Fraud on limitation (delaying start until fraud is discovered) is covered in:",
        questionBn = "প্রতারণার মাধ্যমে অধিকার গোপন রাখলে প্রতারণা উদঘাটনের পর তামাদি গণনা শুরুর বিধান কোন ধারায়?",
        optionsEn = listOf("Section 16", "Section 17", "Section 18", "Section 20"),
        optionsBn = listOf("ধারা ১৬", "ধারা ১৭", "ধারা ১৮", "ধারা ২০"),
        correctIndex = 2, reference = "Section 18, Limitation Act 1908",
        explanationEn = "Section 18 postpones the starting point of limitation when a person has been kept from knowledge of their right by means of fraud, until the fraud first became known. Section 20 deals with part payment of debt/interest.",
        explanationBn = "ধারা ১৮ অনুযায়ী প্রতারণার কারণে অধিকার বা দলিল সম্পর্কে জানতে না পারলে প্রতারণা জানার দিন থেকে তামাদির গণনা শুরু হয়।"
    ),
    McqQuestion(
        id = "la_11", actId = "limitation_1908",
        topicEn = "Easement & Extinguishment", topicBn = "ইজমেন্ট ও স্বত্ব বিলুপ্তি",
        questionEn = "Under Section 26, how many years of peaceable, open, continuous enjoyment as of right creates an Easement over PRIVATE property?",
        questionBn = "ধারা ২৬ অনুযায়ী ব্যক্তিগত সম্পত্তির ওপর সুখাধিকার (Easement) অর্জনের জন্য কত বছর নিরবচ্ছিন্ন ভোগদখল প্রয়োজন?",
        optionsEn = listOf("12 years", "20 years", "30 years", "60 years"),
        optionsBn = listOf("১২ বছর", "২০ বছর", "৩০ বছর", "৬০ বছর"),
        correctIndex = 1, reference = "Section 26, Limitation Act 1908",
        explanationEn = "Section 26 requires 20 years of peaceable, open, uninterrupted enjoyment as an easement and as of right (ending within 2 years before suit) for private property, and 60 years for Government property.",
        explanationBn = "ধারা ২৬ অনুযায়ী ব্যক্তিগত সম্পত্তির ওপর ইজমেন্ট বা সুখাধিকার অর্জনে ২০ বছর এবং সরকারি সম্পত্তির ক্ষেত্রে ৬০ বছর নিরবচ্ছিন্ন ভোগদখল প্রয়োজন।"
    ),
    McqQuestion(
        id = "la_12", actId = "limitation_1908",
        topicEn = "Easement & Extinguishment", topicBn = "ইজমেন্ট ও স্বত্ব বিলুপ্তি",
        questionEn = "Which section extinguishes not just the remedy, but the very RIGHT to immovable property once limitation expires?",
        questionBn = "তামাদি শেষ হলে কেবল প্রতিকার নয়, বরং সম্পত্তির মূল স্বত্ব বা অধিকারও বিলুপ্ত হয় কোন ধারায়?",
        optionsEn = listOf("Section 3", "Section 10", "Section 26", "Section 28"),
        optionsBn = listOf("ধারা ৩", "ধারা ১০", "ধারা ২৬", "ধারা ২৮"),
        correctIndex = 3, reference = "Section 28, Limitation Act 1908",
        explanationEn = "Generally, 'limitation bars the remedy, not the right'. Section 28 is the famous exception: at the expiration of the period for instituting a suit for possession of any property, the RIGHT to such property is extinguished (Adverse Possession).",
        explanationBn = "সাধারণ নিয়ম হলো 'তামাদি প্রতিকার বারিত করে, অধিকার নয়'। এর ব্যতিক্রম হলো ধারা ২৮: সম্পত্তির দখলের মামলার তামাদি শেষ হলে মালিকের স্বত্বও বিলুপ্ত হয়ে যায় (জবর দখল/Adverse Possession)।"
    ),
    McqQuestion(
        id = "la_13", actId = "limitation_1908",
        topicEn = "Key Limitation Articles", topicBn = "গুরুত্বপূর্ণ অনুচ্ছেদসমূহ",
        questionEn = "Under Article 113 of the Limitation Act, what is the period for filing a suit for Specific Performance of a contract?",
        questionBn = "তামাদি আইনের অনুচ্ছেদ ১১৩ অনুযায়ী চুক্তির সুনির্দিষ্ট কার্যসম্পাদনের মামলার তামাদি মেয়াদ কত?",
        optionsEn = listOf("6 months", "1 year", "3 years", "6 years"),
        optionsBn = listOf("৬ মাস", "১ বছর", "৩ বছর", "৬ বছর"),
        correctIndex = 1, reference = "Article 113, Limitation Act 1908 (BD)",
        explanationEn = "In Bangladesh (amended by Act XXVII of 2004), Article 113 reduced the limitation period for specific performance of a contract from 3 years to 1 year from the date fixed for performance, or when the plaintiff has notice that performance is refused.",
        explanationBn = "বাংলাদেশে ২০০৪ সালের সংশোধনী অনুযায়ী অনুচ্ছেদ ১১৩-এ চুক্তির সুনির্দিষ্ট কার্যসম্পাদনের মামলার তামাদি মেয়াদ ৩ বছর থেকে কমিয়ে ১ বছর করা হয়েছে (নির্ধারিত তারিখ বা অস্বীকারের নোটিশ থেকে)।"
    ),
    McqQuestion(
        id = "la_14", actId = "limitation_1908",
        topicEn = "Key Limitation Articles", topicBn = "গুরুত্বপূর্ণ অনুচ্ছেদসমূহ",
        questionEn = "What is the residuary limitation period under Article 120 for a suit where no period is provided elsewhere (e.g., Declaratory Suit)?",
        questionBn = "অনুচ্ছেদ ১২০ অনুযায়ী যে মামলার কোনো নির্দিষ্ট তামাদি উল্লেখ নেই (যেমন ঘোষণামূলক মামলা), তার তামাদি মেয়াদ কত?",
        optionsEn = listOf("1 year", "3 years", "6 years", "12 years"),
        optionsBn = listOf("১ বছর", "৩ বছর", "৬ বছর", "১২ বছর"),
        correctIndex = 2, reference = "Article 120, Limitation Act 1908",
        explanationEn = "Article 120 is the general residuary article providing 6 years from when the right to sue accrues (applicable to declaratory suits under s.42 SRA, among others).",
        explanationBn = "অনুচ্ছেদ ১২০ অনুযায়ী নির্দিষ্ট মেয়াদ উল্লেখ না থাকলে মামলা করার অধিকার জন্মানোর তারিখ থেকে ৬ বছর তামাদি পাওয়া যায় (ঘোষণামূলক মামলাসহ)।"
    ),
    McqQuestion(
        id = "la_15", actId = "limitation_1908",
        topicEn = "Key Limitation Articles", topicBn = "গুরুত্বপূর্ণ অনুচ্ছেদসমূহ",
        questionEn = "Under Articles 142 and 144, what is the period of limitation for a suit for possession of immovable property based on title/adverse possession?",
        questionBn = "অনুচ্ছেদ ১৪২ ও ১৪৪ অনুযায়ী স্থাবর সম্পত্তির দখল পুনরুদ্ধারের মামলার তামাদি মেয়াদ কত?",
        optionsEn = listOf("3 years", "6 years", "12 years", "30 years"),
        optionsBn = listOf("৩ বছর", "৬ বছর", "১২ বছর", "৩০ বছর"),
        correctIndex = 2, reference = "Articles 142 & 144, Limitation Act 1908",
        explanationEn = "Articles 142 (dispossession/discontinuance) and 144 (adverse possession) prescribe a 12-year limitation period for private immovable property. Suits by or on behalf of the Government enjoy 60 years under Article 149.",
        explanationBn = "ব্যক্তিগত স্থাবর সম্পত্তির দখল পুনরুদ্ধারের তামাদি মেয়াদ ১২ বছর (অনুচ্ছেদ ১৪২ ও ১৪৪)। আর সরকারের পক্ষে মামলার তামাদি মেয়াদ ৬০ বছর (অনুচ্ছেদ ১৪৯)।"
    ),
    McqQuestion(
        id = "la_16", actId = "limitation_1908",
        topicEn = "Key Limitation Articles", topicBn = "গুরুত্বপূর্ণ অনুচ্ছেদসমূহ",
        questionEn = "What is the limitation period for a suit by the Government under Article 149 of the Limitation Act?",
        questionBn = "অনুচ্ছেদ ১৪৯ অনুযায়ী সরকারের পক্ষে দায়েরকৃত যেকোনো মামলার তামাদি মেয়াদ কত?",
        optionsEn = listOf("12 years", "20 years", "30 years", "60 years"),
        optionsBn = listOf("১২ বছর", "২০ বছর", "৩০ বছর", "৬০ বছর"),
        correctIndex = 3, reference = "Article 149, Limitation Act 1908",
        explanationEn = "Article 149 grants 60 years for any suit (except appeal) instituted by or on behalf of the Government (compared to 12 years for private citizens).",
        explanationBn = "অনুচ্ছেদ ১৪৯ অনুযায়ী সরকারের পক্ষে যেকোনো দেওয়ানি মামলার তামাদি মেয়াদ ৬০ বছর।"
    ),
    McqQuestion(
        id = "la_17", actId = "limitation_1908",
        topicEn = "Key Limitation Articles", topicBn = "গুরুত্বপূর্ণ অনুচ্ছেদসমূহ",
        questionEn = "What is the limitation period for filing an appeal to the District Judge under the CPC (Article 152)?",
        questionBn = "অনুচ্ছেদ ১৫২ অনুযায়ী দেওয়ানি কার্যবিধিতে জেলা জজ আদালতে আপিল দায়েরের তামাদি মেয়াদ কত?",
        optionsEn = listOf("15 days", "30 days", "60 days", "90 days"),
        optionsBn = listOf("১৫ দিন", "৩০ দিন", "৬০ দিন", "৯০ দিন"),
        correctIndex = 1, reference = "Article 152, Limitation Act 1908",
        explanationEn = "An appeal to the District Judge under CPC has 30 days (Article 152). An appeal to the High Court Division under CPC has 90 days (Article 156).",
        explanationBn = "অনুচ্ছেদ ১৫২ অনুযায়ী জেলা জজ আদালতে আপিলের তামাদি ৩০ দিন এবং অনুচ্ছেদ ১৫৬ অনুযায়ী হাইকোর্ট বিভাগে আপিলের তামাদি ৯০ দিন।"
    ),
    McqQuestion(
        id = "la_18", actId = "limitation_1908",
        topicEn = "Key Limitation Articles", topicBn = "গুরুত্বপূর্ণ অনুচ্ছেদসমূহ",
        questionEn = "What is the limitation period to apply to set aside an ex-parte decree under Article 164?",
        questionBn = "অনুচ্ছেদ ১৬৪ অনুযায়ী একতরফা ডিক্রি রদের আবেদনের তামাদি মেয়াদ কত?",
        optionsEn = listOf("15 days", "30 days", "60 days", "90 days"),
        optionsBn = listOf("১৫ দিন", "৩০ দিন", "৬০ দিন", "৯০ দিন"),
        correctIndex = 1, reference = "Article 164, Limitation Act 1908",
        explanationEn = "Under Article 164, a defendant has 30 days from the date of the decree (or where summons was not duly served, from the date of knowledge of the decree) to apply to set aside an ex-parte decree.",
        explanationBn = "অনুচ্ছেদ ১৬৪ অনুযায়ী ডিক্রির তারিখ থেকে (অথবা সমন জারি না হয়ে থাকলে জানার তারিখ থেকে) ৩০ দিনের মধ্যে একতরফা ডিক্রি রদের আবেদন করতে হয়।"
    ),
    McqQuestion(
        id = "la_19", actId = "limitation_1908",
        topicEn = "Key Limitation Articles", topicBn = "গুরুত্বপূর্ণ অনুচ্ছেদসমূহ",
        questionEn = "Under Article 148, what is the period for a suit against a mortgagee to redeem or recover possession of mortgaged immovable property?",
        questionBn = "অনুচ্ছেদ ১৪৮ অনুযায়ী বন্ধককৃত স্থাবর সম্পত্তি খালাসের (Redemption) মামলার তামাদি মেয়াদ কত?",
        optionsEn = listOf("12 years", "20 years", "30 years", "60 years"),
        optionsBn = listOf("১২ বছর", "২০ বছর", "৩০ বছর", "৬০ বছর"),
        correctIndex = 3, reference = "Article 148, Limitation Act 1908",
        explanationEn = "Article 148 prescribes a period of 60 years from when the right to redeem or recover possession accrues.",
        explanationBn = "অনুচ্ছেদ ১৪৮ অনুযায়ী বন্ধকী সম্পত্তি খালাস বা দখল পুনরুদ্ধারের মামলার তামাদি মেয়াদ ৬০ বছর।"
    ),
    McqQuestion(
        id = "la_20", actId = "limitation_1908",
        topicEn = "Core Statutory Bars", topicBn = "মূল তামাদি বিধি",
        questionEn = "Under Section 10 of the Limitation Act, is there any limitation period for a suit against a trustee of an express trust to recover trust property?",
        questionBn = "ধারা ১০ অনুযায়ী নির্দিষ্ট ট্রাস্টের সম্পত্তি উদ্ধারের জন্য ট্রাস্টির বিরুদ্ধে মামলার তামাদি মেয়াদ কত?",
        optionsEn = listOf("3 years", "12 years", "60 years", "No length of time bars such a suit"),
        optionsBn = listOf("৩ বছর", "১২ বছর", "৬০ বছর", "কোনো তামাদি মেয়াদই প্রযোজ্য নয়"),
        correctIndex = 3, reference = "Section 10, Limitation Act 1908",
        explanationEn = "Section 10 provides that NO suit against a person in whom property has become vested in trust for any specific purpose (or his legal representatives/assigns, not valuable consideration purchasers) shall be barred by any length of time.",
        explanationBn = "ধারা ১০ অনুযায়ী নির্দিষ্ট উদ্দেশ্যে ন্যস্ত ট্রাস্ট সম্পত্তি উদ্ধারের ক্ষেত্রে ট্রাস্টির বিরুদ্ধে মামলায় কোনো তামাদি বাধা প্রযোজ্য হয় না।"
    ),
    McqQuestion(
        id = "la_21", actId = "limitation_1908",
        topicEn = "Key Limitation Articles", topicBn = "গুরুত্বপূর্ণ অনুচ্ছেদসমূহ",
        questionEn = "Under Article 156, the limitation period for an appeal to the High Court Division under the Code of Civil Procedure is:",
        questionBn = "অনুচ্ছেদ ১৫৬ অনুযায়ী দেওয়ানি কার্যবিধিতে হাইকোর্ট বিভাগে আপিলের তামাদি মেয়াদ কত?",
        optionsEn = listOf("30 days", "60 days", "90 days", "120 days"),
        optionsBn = listOf("৩০ দিন", "৬০ দিন", "৯০ দিন", "১২০ দিন"),
        correctIndex = 2, reference = "Article 156, Limitation Act 1908",
        explanationEn = "Article 156 prescribes 90 days from the date of the decree or order appealed from when filing an appeal to the High Court Division under the CPC. (Criminal appeals under Art. 154/155 have 30 or 60 days).",
        explanationBn = "অনুচ্ছেদ ১৫৬ অনুযায়ী দেওয়ানি কার্যবিধিতে হাইকোর্ট বিভাগে আপিলের মেয়াদ ডিক্রি/আদেশের তারিখ থেকে ৯০ দিন।"
    ),
    McqQuestion(
        id = "la_22", actId = "limitation_1908",
        topicEn = "Key Limitation Articles", topicBn = "গুরুত্বপূর্ণ অনুচ্ছেদসমূহ",
        questionEn = "What is the limitation period under Article 157 for an appeal by the Government against an acquittal in a criminal case?",
        questionBn = "অনুচ্ছেদ ১৫৭ অনুযায়ী ফৌজদারি মামলায় খালাসের বিরুদ্ধে সরকারের আপিলের তামাদি মেয়াদ কত?",
        optionsEn = listOf("30 days", "60 days", "90 days", "6 months"),
        optionsBn = listOf("৩০ দিন", "৬০ দিন", "৯০ দিন", "৬ মাস"),
        correctIndex = 3, reference = "Article 157, Limitation Act 1908",
        explanationEn = "Under Article 157 of the Limitation Act, 1908, the period of limitation for an appeal under Section 417 CrPC from an order of acquittal is 6 months from the date of the order appealed from.",
        explanationBn = "অনুচ্ছেদ ১৫৭ অনুযায়ী ফৌজদারি কার্যবিধির ধারা ৪১৭-এর অধীনে খালাসের বিরুদ্ধে আপিলের তামাদি মেয়াদ ৬ মাস।"
    )
)
