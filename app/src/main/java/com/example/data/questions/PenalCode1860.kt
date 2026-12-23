package com.example.data.questions

import com.example.model.McqQuestion

val penalCode1860Questions: List<McqQuestion> = listOf(
    McqQuestion(
        id = "pc_01", actId = "penal_1860",
        topicEn = "General Principles & Liability", topicBn = "সাধারণ নীতি ও দায়বদ্ধতা",
        questionEn = "Under Section 34 of the Penal Code, 1860, what is the key element establishing joint criminal liability?",
        questionBn = "দণ্ডবিধির ধারা ৩৪ অনুযায়ী যৌথ ফৌজদারি দায়বদ্ধতার মূল উপাদান কোনটি?",
        optionsEn = listOf("Same object with 5 persons", "Common intention with prior meeting of minds", "Abetment by letter", "Negligent omission"),
        optionsBn = listOf("৫ জন ব্যক্তির একই উদ্দেশ্য", "পূর্ব-পরিকল্পিত সাধারণ অভিপ্রায় (Common Intention)", "চিঠির মাধ্যমে প্ররোচনা", "অবহেলাজনিত বিচ্যুতি"),
        correctIndex = 1, reference = "Section 34, Penal Code 1860",
        explanationEn = "Section 34 requires a 'common intention' (pre-arranged plan/meeting of minds) shared by two or more persons participating in a criminal act. Five or more persons with a 'common object' falls under Section 149 (unlawful assembly).",
        explanationBn = "ধারা ৩৪-এ দুই বা ততোধিক ব্যক্তির মধ্যে পূর্ব-পরিকল্পিত 'সাধারণ অভিপ্রায়' (Common Intention) থাকতে হয়। আর ৫ বা ততোধিক ব্যক্তির 'সাধারণ উদ্দেশ্য' (Common Object) হলে ধারা ১৪৯ প্রযোজ্য।"
    ),
    McqQuestion(
        id = "pc_02", actId = "penal_1860",
        topicEn = "General Principles & Liability", topicBn = "সাধারণ নীতি ও দায়বদ্ধতা",
        questionEn = "How many minimum persons are required to constitute an 'Unlawful Assembly' under Section 141?",
        questionBn = "দণ্ডবিধির ১৪১ ধারা অনুযায়ী 'বেআইনি সমাবেশ' গঠনের জন্য ন্যূনতম কতজন ব্যক্তি প্রয়োজন?",
        optionsEn = listOf("Two", "Three", "Five", "Seven"),
        optionsBn = listOf("২ জন", "৩ জন", "৫ জন", "৭ জন"),
        correctIndex = 2, reference = "Section 141, Penal Code 1860",
        explanationEn = "An unlawful assembly requires five or more persons sharing a common object enumerated in Section 141. Two persons suffice for criminal conspiracy (s.120A) or affray (s.159), and five persons also define dacoity (s.391).",
        explanationBn = "ধারা ১৪১ অনুযায়ী বেআইনি সমাবেশের জন্য ন্যূনতম ৫ জন ব্যক্তি প্রয়োজন। ষড়যন্ত্র (১২০ক) ও মারামারি/হাঙ্গামা (১৫৯)-এর জন্য ২ জন যথেষ্ট।"
    ),
    McqQuestion(
        id = "pc_03", actId = "penal_1860",
        topicEn = "General Principles & Liability", topicBn = "সাধারণ নীতি ও দায়বদ্ধতা",
        questionEn = "What is the maximum period of solitary confinement that a Court may award under Section 73?",
        questionBn = "দণ্ডবিধির ৭৩ ধারা অনুযায়ী আদালত সর্বোচ্চ কত মাসের নির্জন কারাবাস দিতে পারেন?",
        optionsEn = listOf("1 month", "2 months", "3 months", "6 months"),
        optionsBn = listOf("১ মাস", "২ মাস", "৩ মাস", "৬ মাস"),
        correctIndex = 2, reference = "Section 73, Penal Code 1860",
        explanationEn = "Section 73 caps solitary confinement at: 1 month if sentence ≤ 6 months; 2 months if > 6 months and ≤ 1 year; and 3 months maximum if sentence exceeds 1 year.",
        explanationBn = "ধারা ৭৩ অনুযায়ী নির্জন কারাবাসের সর্বোচ্চ সীমা ৩ মাস (সাজা ১ বছরের বেশি হলে)। ৬ মাস পর্যন্ত সাজায় সর্বোচ্চ ১ মাস এবং ৬ মাস থেকে ১ বছর পর্যন্ত সাজায় সর্বোচ্চ ২ মাস।"
    ),
    McqQuestion(
        id = "pc_04", actId = "penal_1860",
        topicEn = "General Exceptions", topicBn = "সাধারণ ব্যতিক্রমসমূহ",
        questionEn = "Under Section 82 of the Penal Code (as amended in Bangladesh), nothing is an offence committed by a child under the age of:",
        questionBn = "বাংলাদেশে সংশোধিত দণ্ডবিধির ৮২ ধারা অনুযায়ী কত বছরের কম বয়সী শিশুর কোনো কাজ অপরাধ নয়?",
        optionsEn = listOf("7 years", "9 years", "12 years", "14 years"),
        optionsBn = listOf("৭ বছর", "৯ বছর", "১২ বছর", "১৪ বছর"),
        correctIndex = 1, reference = "Section 82, Penal Code 1860 (BD Amendment 2004)",
        explanationEn = "By the Penal Code (Amendment) Act, 2004 in Bangladesh, the age of absolute criminal immunity (doli incapax) under Section 82 was raised from 7 years to 9 years. Between 9 and 12 years, maturity of understanding is tested under Section 83.",
        explanationBn = "বাংলাদেশে ২০০৪ সালের সংশোধনী অনুযায়ী ধারা ৮২-এ শিশুর পূর্ণ ফৌজদারি অব্যাহতির বয়স ৭ বছর থেকে বাড়িয়ে ৯ বছর করা হয়েছে। ৯ থেকে ১২ বছরের ক্ষেত্রে ধারা ৮৩ অনুযায়ী বোধশক্তি বিচার্য।"
    ),
    McqQuestion(
        id = "pc_05", actId = "penal_1860",
        topicEn = "General Exceptions", topicBn = "সাধারণ ব্যতিক্রমসমূহ",
        questionEn = "The defence of unsoundness of mind (M'Naghten Rule) is embodied in which section of the Penal Code?",
        questionBn = "দণ্ডবিধির কোন ধারায় অপ্রকৃতিস্থতা বা পাগলামির কারণে অপরাধ থেকে অব্যাহতি (M'Naghten Rule) দেওয়া হয়েছে?",
        optionsEn = listOf("Section 81", "Section 83", "Section 84", "Section 85"),
        optionsBn = listOf("ধারা ৮১", "ধারা ৮৩", "ধারা ৮৪", "ধারা ৮৫"),
        correctIndex = 2, reference = "Section 84, Penal Code 1860",
        explanationEn = "Section 84 exempts acts done by a person incapable of knowing the nature of the act, or that it is wrong or contrary to law, due to unsoundness of mind. Section 85 deals with involuntary intoxication.",
        explanationBn = "ধারা ৮৪ অনুযায়ী অপ্রকৃতিস্থতার কারণে কাজের প্রকৃতি বা তা বেআইনি/ভুল তা বুঝতে অক্ষম ব্যক্তির কাজ অপরাধ নয়। ধারা ৮৫ অনিচ্ছাকৃত নেশা সম্পর্কিত।"
    ),
    McqQuestion(
        id = "pc_06", actId = "penal_1860",
        topicEn = "General Exceptions", topicBn = "সাধারণ ব্যতিক্রমসমূহ",
        questionEn = "Under Section 100 of the Penal Code, the right of private defence of the body extends to causing death in cases of:",
        questionBn = "দণ্ডবিধির ১০০ ধারা অনুযায়ী শরীরের ব্যক্তিগত প্রতিরক্ষার অধিকার নিচের কোন ক্ষেত্রে মৃত্যু ঘটানো পর্যন্ত বিস্তৃত?",
        optionsEn = listOf("Simple hurt", "Minor verbal abuse", "Reasonable apprehension of death, grievous hurt, rape, or kidnapping", "Trespass into an empty field"),
        optionsBn = listOf("সামান্য আঘাত", "মৌখিক গালিগালাজ", "মৃত্যু, গুরুতর আঘাত, ধর্ষণ বা অপহরণের যুক্তিসঙ্গত আশঙ্কা", "খালি মাঠে অনধিকার প্রবেশ"),
        correctIndex = 2, reference = "Section 100, Penal Code 1860",
        explanationEn = "Section 100 specifies seven situations where private defence of the body extends to voluntarily causing death: assault reasonably causing apprehension of death, grievous hurt, rape, unnatural lust, kidnapping/abduction, wrongful confinement with no recourse, or acid attack.",
        explanationBn = "ধারা ১০০ অনুযায়ী মৃত্যু বা গুরুতর আঘাতের আশঙ্কা, ধর্ষণ, অপ্রাকৃতিক লালসা, অপহরণ, অবৈধ আটক বা এসিড নিক্ষেপের আশঙ্কায় শরীরের আত্মরক্ষায় মৃত্যু ঘটানো পর্যন্ত অধিকার বিস্তৃত।"
    ),
    McqQuestion(
        id = "pc_07", actId = "penal_1860",
        topicEn = "General Exceptions", topicBn = "সাধারণ ব্যতিক্রমসমূহ",
        questionEn = "Which section covers the maxim 'de minimis non curat lex' (the law takes no account of trifles)?",
        questionBn = "'আইন তুচ্ছ বিষয় আমলে নেয় না' (de minimis non curat lex) নীতিটি দণ্ডবিধির কোন ধারায় বর্ণিত?",
        optionsEn = listOf("Section 92", "Section 93", "Section 94", "Section 95"),
        optionsBn = listOf("ধারা ৯২", "ধারা ৯৩", "ধারা ৯৪", "ধারা ৯৫"),
        correctIndex = 3, reference = "Section 95, Penal Code 1860",
        explanationEn = "Section 95 excuses acts causing harm so slight that no person of ordinary sense and temper would complain of such harm. Section 94 deals with acts compelled by threat of instant death.",
        explanationBn = "ধারা ৯৫ অনুযায়ী অতি সামান্য ক্ষতি যা সাধারণ বিবেকসম্পন্ন মানুষ অভিযোগ করেন না তা অপরাধ নয়। ধারা ৯৪ তাৎক্ষণিক মৃত্যুর হুমকিতে বাধ্য হয়ে করা কাজ সম্পর্কিত।"
    ),
    McqQuestion(
        id = "pc_08", actId = "penal_1860",
        topicEn = "Abetment & Conspiracy", topicBn = "প্ররোচনা ও ষড়যন্ত্র",
        questionEn = "According to Section 107, a person abets the doing of a thing by:",
        questionBn = "দণ্ডবিধির ১০৭ ধারা অনুযায়ী একজন ব্যক্তি কীভাবে কোনো কাজে প্ররোচনা (Abetment) দেন?",
        optionsEn = listOf("Instigation, engaging in conspiracy, or intentional aiding", "Remaining silent as a bystander", "Being a relative of the accused", "Reporting a crime late"),
        optionsBn = listOf("উস্কানি, ষড়যন্ত্রে অংশগ্রহণ, বা ইচ্ছাকৃত সহায়তা দ্বারা", "দর্শক হিসেবে নীরব থেকে", "আসামির আত্মীয় হয়ে", "দেরিতে অপরাধের খবর দিয়ে"),
        correctIndex = 0, reference = "Section 107, Penal Code 1860",
        explanationEn = "Section 107 defines three modes of abetment: (1) instigation, (2) engaging in a conspiracy where an act or illegal omission takes place, and (3) intentional aiding by act or illegal omission.",
        explanationBn = "ধারা ১০৭ অনুযায়ী প্ররোচনার ৩টি উপায়: উস্কানি দেওয়া, ষড়যন্ত্রে লিপ্ত হওয়া (কোনো কাজ বা অবৈধ বিচ্যুতি ঘটলে), এবং ইচ্ছাকৃতভাবে সাহায্য করা।"
    ),
    McqQuestion(
        id = "pc_09", actId = "penal_1860",
        topicEn = "Abetment & Conspiracy", topicBn = "প্ররোচনা ও ষড়যন্ত্র",
        questionEn = "Which section defines 'Criminal Conspiracy' in the Penal Code, 1860?",
        questionBn = "দণ্ডবিধি, ১৮৬০-এর কোন ধারায় 'অপরাধমূলক ষড়যন্ত্র' (Criminal Conspiracy) সংজ্ঞায়িত?",
        optionsEn = listOf("Section 118", "Section 120A", "Section 121", "Section 124A"),
        optionsBn = listOf("ধারা ১১৮", "ধারা ১২০ক", "ধারা ১২১", "ধারা ১২৪ক"),
        correctIndex = 1, reference = "Section 120A, Penal Code 1860",
        explanationEn = "Section 120A defines criminal conspiracy (agreement between two or more persons to do an illegal act, or a legal act by illegal means), punishable under Section 120B. Section 124A defines Sedition.",
        explanationBn = "ধারা ১২০ক অপরাধমূলক ষড়যন্ত্রের সংজ্ঞা এবং ধারা ১২০খ এর শাস্তি বর্ণনা করে। ধারা ১২৪ক রাষ্ট্রদ্রোহ (Sedition) সম্পর্কিত।"
    ),
    McqQuestion(
        id = "pc_10", actId = "penal_1860",
        topicEn = "Offences Against Public Peace", topicBn = "জনশান্তি বিরোধী অপরাধ",
        questionEn = "When force or violence is used by an unlawful assembly or any member thereof in prosecution of its common object, the offence is:",
        questionBn = "বেআইনি সমাবেশ বা এর কোনো সদস্য সাধারণ উদ্দেশ্য সাধনে বলপ্রয়োগ বা সহিংসতা করলে তাকে কী বলে?",
        optionsEn = listOf("Affray (s.159)", "Rioting (s.146)", "Public Nuisance (s.268)", "Assault (s.351)"),
        optionsBn = listOf("হাঙ্গামা/মারামারি (ধারা ১৫৯)", "দাঙ্গা (ধারা ১৪৬)", "গণ-উপদ্রব (ধারা ২৬৮)", "আক্রমণ (ধারা ৩৫১)"),
        correctIndex = 1, reference = "Section 146, Penal Code 1860",
        explanationEn = "Rioting (s.146) requires an unlawful assembly (5+ persons) using force or violence, punishable under Section 147. Affray (s.159) occurs when two or more persons fight in a public place disturbing public peace.",
        explanationBn = "ধারা ১৪৬ অনুযায়ী বেআইনি সমাবেশ বলপ্রয়োগ করলে তাকে দাঙ্গা (Rioting) বলে। আর ২ বা ততোধিক ব্যক্তি জনস্থানে মারামারি করে শান্তি ভঙ্গ করলে তাকে হাঙ্গামা (Affray, ধারা ১৫৯) বলে।"
    ),
    McqQuestion(
        id = "pc_11", actId = "penal_1860",
        topicEn = "Offences Against Human Body", topicBn = "মানবদেহ বিরোধী অপরাধ",
        questionEn = "Culpable homicide is defined in Section 299, whereas Murder is defined in:",
        questionBn = "দণ্ডবিধির ২৯৯ ধারায় নরহত্যা সংজ্ঞায়িত, আর 'খুন' (Murder) কোন ধারায় সংজ্ঞায়িত?",
        optionsEn = listOf("Section 300", "Section 302", "Section 304", "Section 307"),
        optionsBn = listOf("ধারা ৩০০", "ধারা ৩০২", "ধারা ৩০৪", "ধারা ৩০৭"),
        correctIndex = 0, reference = "Section 300, Penal Code 1860",
        explanationEn = "Section 300 defines Murder (culpable homicide with higher degree of intention/knowledge, unless covered by its five Exceptions). Section 302 prescribes the punishment for murder (death or imprisonment for life, and fine).",
        explanationBn = "ধারা ৩০০ খুনের সংজ্ঞা দেয় (পাঁচটি ব্যতিক্রম ব্যতীত)। ধারা ৩০২ খুনের শাস্তি (মৃত্যুদণ্ড বা যাবজ্জীবন কারাদণ্ড এবং জরিমানা) এবং ধারা ৩০৪ খুনের পর্যায়ে না পড়া নরহত্যার শাস্তি।"
    ),
    McqQuestion(
        id = "pc_12", actId = "penal_1860",
        topicEn = "Offences Against Human Body", topicBn = "মানবদেহ বিরোধী অপরাধ",
        questionEn = "Causing death by any rash or negligent act not amounting to culpable homicide is punishable under:",
        questionBn = "বেপরোয়া বা অবহেলাজনিত কাজের মাধ্যমে মৃত্যু ঘটানো (যা নরহত্যা নয়) কোন ধারায় শাস্তিযোগ্য?",
        optionsEn = listOf("Section 304", "Section 304A", "Section 304B", "Section 306"),
        optionsBn = listOf("ধারা ৩০৪", "ধারা ৩০৪ক", "ধারা ৩০৪খ", "ধারা ৩০৬"),
        correctIndex = 1, reference = "Section 304A, Penal Code 1860",
        explanationEn = "Section 304A punishes causing death by rash or negligent act with imprisonment up to 5 years (in Bangladesh amendment), fine, or both. Section 304B deals with reckless driving causing death (up to 3 years).",
        explanationBn = "ধারা ৩০৪ক বেপরোয়া বা অবহেলাজনিত মৃত্যু ঘটানোর শাস্তি (সর্বোচ্চ ৫ বছর কারাদণ্ড ও জরিমানা)। ধারা ৩০৬ আত্মহত্যায় প্ররোচনার শাস্তি।"
    ),
    McqQuestion(
        id = "pc_13", actId = "penal_1860",
        topicEn = "Offences Against Human Body", topicBn = "মানবদেহ বিরোধী অপরাধ",
        questionEn = "Under Section 320 of the Penal Code, which of the following injuries is classified as 'Grievous Hurt'?",
        questionBn = "দণ্ডবিধির ৩২০ ধারা অনুযায়ী নিচের কোনটি 'গুরুতর আঘাত' (Grievous Hurt)?",
        optionsEn = listOf("Simple bruise on shoulder", "Any hurt endangering life or causing sufferer to be in severe bodily pain for 20 days", "Light slap without bleeding", "Temporary headache"),
        optionsBn = listOf("কাঁধে সাধারণ কালশিটে", "জীবন বিপন্নকারী আঘাত বা ২০ দিন তীব্র শারীরিক যন্ত্রণা/কাজকর্মে অক্ষমতা", "রক্তপাতবিহীন হালকা চড়", "সাময়িক মাথাব্যথা"),
        correctIndex = 1, reference = "Section 320, Penal Code 1860",
        explanationEn = "Section 320 lists 8 kinds of grievous hurt, including emasculation, permanent privation of sight/hearing/joint, destruction of face/head, fracture/dislocation of bone or tooth, and any hurt endangering life or causing 20 days of severe bodily pain/inability to follow ordinary pursuits.",
        explanationBn = "ধারা ৩২০ অনুযায়ী মোট ৮ ধরনের আঘাত গুরুতর আঘাত, যার মধ্যে হাড় বা দাঁত ভাঙা, স্থায়ী অঙ্গহানি, এবং জীবন বিপন্নকারী বা ২০ দিন তীব্র যন্ত্রণাদায়ক আঘাত অন্তর্ভুক্ত।"
    ),
    McqQuestion(
        id = "pc_14", actId = "penal_1860",
        topicEn = "Offences Against Human Body", topicBn = "মানবদেহ বিরোধী অপরাধ",
        questionEn = "Voluntarily obstructing a person from proceeding in ANY direction is Wrongful Restraint (s.339), while preventing movement beyond certain circumscribing limits is:",
        questionBn = "কোনো ব্যক্তিকে নির্দিষ্ট সীমার বাইরে যেতে বাধা দেওয়াকে কী বলা হয়?",
        optionsEn = listOf("Criminal Force (s.350)", "Wrongful Confinement (s.340)", "Abduction (s.362)", "Kidnapping (s.359)"),
        optionsBn = listOf("অপরাধমূলক বলপ্রয়োগ (ধারা ৩৫০)", "অবৈধ আটক বা অবরোধ (ধারা ৩৪০)", "অপহরণ/বলাৎকার (ধারা ৩৬২)", "মনুষ্যহরণ (ধারা ৩৫৯)"),
        correctIndex = 1, reference = "Section 340, Penal Code 1860",
        explanationEn = "Wrongful restraint (s.339) blocks passage in a particular direction while leaving other routes open; wrongful confinement (s.340) restricts movement completely within circumscribing limits (e.g., locking in a room).",
        explanationBn = "একটি বিশেষ দিকে যেতে বাধা দেওয়া হলো অবৈধ বাধা (ধারা ৩৩৯)। আর চতুর্দিকে নির্দিষ্ট সীমার মধ্যে বন্দী রাখা হলো অবৈধ অবরোধ বা আটক (ধারা ৩৪০)।"
    ),
    McqQuestion(
        id = "pc_15", actId = "penal_1860",
        topicEn = "Offences Against Human Body", topicBn = "মানবদেহ বিরোধী অপরাধ",
        questionEn = "Under Section 361 (Kidnapping from lawful guardianship), what is the age threshold for a male and female minor respectively?",
        questionBn = "ধারা ৩৬১ অনুযায়ী বৈধ অভিভাবকত্ব থেকে অপহরণের ক্ষেত্রে ছেলে ও মেয়ের বয়সসীমা যথাক্রমে কত?",
        optionsEn = listOf("Under 14 (male) and under 16 (female)", "Under 16 (male) and under 18 (female)", "Under 18 for both", "Under 12 for both"),
        optionsBn = listOf("১৪ বছরের নিচে (ছেলে) ও ১৬ বছরের নিচে (মেয়ে)", "১৬ বছরের নিচে (ছেলে) ও ১৮ বছরের নিচে (মেয়ে)", "উভয়ের ক্ষেত্রে ১৮ বছরের নিচে", "উভয়ের ক্ষেত্রে ১২ বছরের নিচে"),
        correctIndex = 0, reference = "Section 361, Penal Code 1860 (Bangladesh)",
        explanationEn = "In Bangladesh's Penal Code Section 361, taking or enticing a minor out of lawful guardianship applies to a male under 14 years of age or a female under 16 years of age (or any person of unsound mind).",
        explanationBn = "বাংলাদেশের দণ্ডবিধির ধারা ৩৬১ অনুযায়ী বৈধ অভিভাবকত্ব থেকে অপহরণের ক্ষেত্রে ছেলের বয়স ১৪ বছরের নিচে এবং মেয়ের বয়স ১৬ বছরের নিচে (বা অপ্রকৃতিস্থ ব্যক্তি) হতে হবে।"
    ),
    McqQuestion(
        id = "pc_16", actId = "penal_1860",
        topicEn = "Offences Against Human Body", topicBn = "মানবদেহ বিরোধী অপরাধ",
        questionEn = "Abduction under Section 362 is defined as compelling by force or inducing by deceitful means any person to:",
        questionBn = "ধারা ৩৬২ অনুযায়ী 'অপহরণ' (Abduction) কোন ধরনের কাজ?",
        optionsEn = listOf("Hand over property", "Go from any place", "Sign a contract", "Make a false statement"),
        optionsBn = listOf("সম্পত্তি হস্তান্তর করা", "কোনো স্থান থেকে চলে যেতে বাধ্য বা প্ররোচিত করা", "চুক্তিতে স্বাক্ষর করা", "মিথ্যা বিবৃতি দেওয়া"),
        correctIndex = 1, reference = "Section 362, Penal Code 1860",
        explanationEn = "Abduction is an auxiliary act (not punishable by itself unless paired with an aggravating intent like s.364/365/366), applying to persons of ANY age compelled by force or deceitful means to go from any place.",
        explanationBn = "ধারা ৩৬২ অনুযায়ী বলপ্রয়োগ বা প্রতারণামূলক উপায়ে যেকোনো বয়সের ব্যক্তিকে এক স্থান থেকে অন্য স্থানে যেতে বাধ্য করাই হলো Abduction (অপহরণ)।"
    ),
    McqQuestion(
        id = "pc_17", actId = "penal_1860",
        topicEn = "Offences Against Human Body", topicBn = "মানবদেহ বিরোধী অপরাধ",
        questionEn = "Under Section 375, what is the statutory age of consent for rape (sexual intercourse with or without consent)?",
        questionBn = "দণ্ডবিধির ৩৭৫ ধারা অনুযায়ী সম্মতি থাকলেও কত বছরের কম বয়সী মেয়ের সঙ্গে যৌন সম্পর্ক ধর্ষণ হিসেবে গণ্য হয়?",
        optionsEn = listOf("12 years", "14 years", "16 years", "18 years"),
        optionsBn = listOf("১২ বছর", "১৪ বছর", "১৬ বছর", "১৮ বছর"),
        correctIndex = 1, reference = "Section 375, Fifth clause, Penal Code 1860",
        explanationEn = "Under the fifth clause of Section 375 of the Penal Code in Bangladesh, sexual intercourse with a woman under 14 years of age constitutes rape with or without her consent (exception exists for wife not under 13 years).",
        explanationBn = "বাংলাদেশের দণ্ডবিধির ৩৭৫ ধারার পঞ্চম দফা অনুযায়ী ১৪ বছরের কম বয়সী নারীর সাথে সম্মতি বা অসম্মতিতে যৌন সঙ্গম ধর্ষণ হিসেবে গণ্য হয়।"
    ),
    McqQuestion(
        id = "pc_18", actId = "penal_1860",
        topicEn = "Property Offences", topicBn = "সম্পত্তি সংক্রান্ত অপরাধ",
        questionEn = "Which of the following is an essential ingredient of 'Theft' under Section 378?",
        questionBn = "দণ্ডবিধির ৩৭৮ ধারা অনুযায়ী 'চুরি' (Theft)-এর আবশ্যকীয় উপাদান কোনটি?",
        optionsEn = listOf("Immovable property", "Dishonest intention to take movable property out of possession without consent", "Use of instant threat of death", "Minimum 5 offenders"),
        optionsBn = listOf("স্থাবর সম্পত্তি", "অসৎ উদ্দেশ্যে সম্মতি ছাড়া কারও দখল থেকে অস্থাবর সম্পত্তি সরানো", "তাৎক্ষণিক মৃত্যুর ভয় দেখানো", "ন্যূনতম ৫ জন অপরাধী"),
        correctIndex = 1, reference = "Section 378, Penal Code 1860",
        explanationEn = "Theft applies strictly to MOVABLE property, taken dishonestly out of another's possession without consent, and moved in order to such taking. Immovable property cannot be stolen (though severed trees/fixtures become movable).",
        explanationBn = "চুরি কেবল অস্থাবর সম্পত্তির ক্ষেত্রেই হতে পারে। অসৎ উদ্দেশ্যে সম্মতি ব্যতীত অন্যের দখল থেকে অস্থাবর সম্পত্তি সরানোই হলো চুরি।"
    ),
    McqQuestion(
        id = "pc_19", actId = "penal_1860",
        topicEn = "Property Offences", topicBn = "সম্পত্তি সংক্রান্ত অপরাধ",
        questionEn = "When does Theft or Extortion become 'Robbery' under Section 390?",
        questionBn = "দণ্ডবিধির ৩৯০ ধারা অনুযায়ী চুরি বা বলপূর্বক আদায় কখন 'দস্যুতা' (Robbery) হয়?",
        optionsEn = listOf("Only at night", "When 5 or more persons act together", "When there is instant death, hurt, wrongful restraint, or fear thereof", "When property exceeds Tk. 10,000"),
        optionsBn = listOf("কেবল রাতের বেলায়", "৫ বা ততোধিক ব্যক্তি একসাথে কাজ করলে", "তাৎক্ষণিক মৃত্যু, আঘাত, অবৈধ বাধা বা তার ভয় প্রদর্শন করলে", "সম্পত্তির মূল্য ১০,০০০ টাকার বেশি হলে"),
        correctIndex = 2, reference = "Section 390, Penal Code 1860",
        explanationEn = "In all robbery there is either theft or extortion aggravated by causing or attempting to cause death, hurt, wrongful restraint, or fear of instant death/hurt/restraint. When 5 or more persons commit robbery conjointly, it becomes Dacoity (s.391).",
        explanationBn = "চুরি বা বলপূর্বক আদায়ের সময় তাৎক্ষণিক মৃত্যু, আঘাত বা অবৈধ বাধার ভয় সৃষ্টি করলে তা দস্যুতা (Robbery) হয়। ৫ বা ততোধিক ব্যক্তি মিলে দস্যুতা করলে তা ডাকাতি (ধারা ৩৯১) হয়।"
    ),
    McqQuestion(
        id = "pc_20", actId = "penal_1860",
        topicEn = "Property Offences", topicBn = "সম্পত্তি সংক্রান্ত অপরাধ",
        questionEn = "How many minimum persons are required to commit 'Dacoity' under Section 391?",
        questionBn = "ধারা ৩৯১ অনুযায়ী 'ডাকাতি' (Dacoity) গঠনের জন্য ন্যূনতম কতজন ব্যক্তি প্রয়োজন?",
        optionsEn = listOf("Three", "Four", "Five", "Seven"),
        optionsBn = listOf("৩ জন", "৪ জন", "৫ জন", "৭ জন"),
        correctIndex = 2, reference = "Section 391, Penal Code 1860",
        explanationEn = "Section 391 defines Dacoity as robbery committed or attempted conjointly by five or more persons (punishable under Section 395). Note that even mere preparation to commit dacoity (s.399) and assembling for dacoity (s.402) are punishable!",
        explanationBn = "ধারা ৩৯১ অনুযায়ী ৫ বা ততোধিক ব্যক্তি একত্রে দস্যুতা করলে বা চেষ্টা করলে তা ডাকাতি হয়। ডাকাতির প্রস্তুতিও (ধারা ৩৯৯) শাস্তিযোগ্য।"
    ),
    McqQuestion(
        id = "pc_21", actId = "penal_1860",
        topicEn = "Property Offences", topicBn = "সম্পত্তি সংক্রান্ত অপরাধ",
        questionEn = "What distinguishes Criminal Breach of Trust (s.405) from Criminal Misappropriation (s.403)?",
        questionBn = "অপরাধমূলক বিশ্বাসভঙ্গ (ধারা ৪০৫) এবং অপরাধমূলক আত্মসাৎ (ধারা ৪০৩)-এর মধ্যে মূল পার্থক্য কী?",
        optionsEn = listOf("Amount of money", "Prior entrustment of property or dominion over property", "Only public servants commit s.405", "Only immovable property is covered"),
        optionsBn = listOf("অর্থের পরিমাণ", "সম্পত্তির পূর্ববর্তী ন্যস্ততা (Entrustment) বা কর্তৃত্ব", "কেবল সরকারি কর্মচারীরা ধারা ৪০৫ করেন", "কেবল স্থাবর সম্পত্তি অন্তর্ভুক্ত"),
        correctIndex = 1, reference = "Section 405, Penal Code 1860",
        explanationEn = "In Criminal Breach of Trust (s.405), the property is specifically ENTRUSTED to the offender with a legal/contractual direction. In Criminal Misappropriation (s.403), property often comes into possession casually or by finding without formal entrustment.",
        explanationBn = "অপরাধমূলক বিশ্বাসভঙ্গে সম্পত্তি বৈধভাবে ও আস্থার ভিত্তিতে ন্যস্ত (Entrusted) থাকে। আর অপরাধমূলক আত্মসাতে সম্পত্তি সাধারণত আকস্মিকভাবে বা কুড়িয়ে পেয়ে দখলে আসে।"
    ),
    McqQuestion(
        id = "pc_22", actId = "penal_1860",
        topicEn = "Property Offences", topicBn = "সম্পত্তি সংক্রান্ত অপরাধ",
        questionEn = "Cheating and dishonestly inducing delivery of property is punishable under which famous section?",
        questionBn = "প্রতারণা করে অসৎভাবে সম্পত্তি হস্তান্তরে প্ররোচিত করার শাস্তি কোন ধারায়?",
        optionsEn = listOf("Section 415", "Section 417", "Section 419", "Section 420"),
        optionsBn = listOf("ধারা ৪১৫", "ধারা ৪১৭", "ধারা ৪১৯", "ধারা ৪২০"),
        correctIndex = 3, reference = "Section 420, Penal Code 1860",
        explanationEn = "Section 415 defines cheating, Section 417 punishes simple cheating (1 year), Section 419 punishes cheating by personation (3 years), and Section 420 punishes aggravated cheating inducing delivery of property/valuable security (up to 7 years + fine).",
        explanationBn = "ধারা ৪১৫ প্রতারণার সংজ্ঞা দেয়, ৪১৭ সাধারণ প্রতারণার শাস্তি, ৪১৯ ছদ্মবেশে প্রতারণা এবং ৪২০ প্রতারণার মাধ্যমে সম্পত্তি/মূল্যবান জামানত হস্তান্তরের শাস্তি (সর্বোচ্চ ৭ বছর + জরিমানা)।"
    ),
    McqQuestion(
        id = "pc_23", actId = "penal_1860",
        topicEn = "Property Offences", topicBn = "সম্পত্তি সংক্রান্ত অপরাধ",
        questionEn = "Intentionally causing wrongful loss or damage to the public or any person by destroying or diminishing value of property is:",
        questionBn = "অবৈধ ক্ষতি বা সম্পত্তির মূল্য হ্রাস ঘটানোকে দণ্ডবিধিতে কী বলা হয়?",
        optionsEn = listOf("Trespass (s.441)", "Mischief (s.425)", "Forgery (s.463)", "Extortion (s.383)"),
        optionsBn = listOf("অনধিকার প্রবেশ (ধারা ৪৪১)", "অনিষ্টসাধন/ক্ষতিসাধন (ধারা ৪২৫)", "জালিয়াতি (ধারা ৪৬৩)", "বলপূর্বক আদায় (ধারা ৩৮৩)"),
        correctIndex = 1, reference = "Section 425, Penal Code 1860",
        explanationEn = "Section 425 defines Mischief as causing destruction of any property or change in its value/utility with intent to cause wrongful loss or damage. Punishable under Section 426.",
        explanationBn = "ধারা ৪২৫ অনুযায়ী কারও সম্পত্তি ধ্বংস করা বা তার মূল্য/উপযোগিতা হ্রাস করে অন্যায় ক্ষতিসাধন করাই হলো অনিষ্টসাধন (Mischief)।"
    ),
    McqQuestion(
        id = "pc_24", actId = "penal_1860",
        topicEn = "Property Offences", topicBn = "সম্পত্তি সংক্রান্ত অপরাধ",
        questionEn = "Criminal Trespass committed by entering a building/tent/vessel used as a human dwelling is called:",
        questionBn = "মানুষের বসবাসের জন্য ব্যবহৃত ঘরে অপরাধমূলক অনধিকার প্রবেশকে কী বলে?",
        optionsEn = listOf("House-trespass (s.442)", "Lurking trespass", "Mischief", "Extortion"),
        optionsBn = listOf("গৃহ-অনধিকার প্রবেশ (ধারা ৪৪২)", "গোপন প্রবেশ", "অনিষ্ট", "বলপূর্বক আদায়"),
        correctIndex = 0, reference = "Section 442, Penal Code 1860",
        explanationEn = "Section 442 defines House-trespass as criminal trespass into a building, tent, or vessel used as human dwelling, place of worship, or custody of property. Committing it in concealed manner becomes lurking house-trespass (s.443).",
        explanationBn = "মানুষের বসবাস, উপাসনা বা সম্পত্তি সংরক্ষণের স্থানে অপরাধমূলক প্রবেশ হলো গৃহ-অনধিকার প্রবেশ (ধারা ৪৪২)।"
    ),
    McqQuestion(
        id = "pc_25", actId = "penal_1860",
        topicEn = "Documents, Reputation & Attempt", topicBn = "দলিল, মানহানি ও উদ্যোগ",
        questionEn = "Making any false document or part of a document with intent to cause damage or fraud is defined as:",
        questionBn = "ক্ষতি বা প্রতারণার উদ্দেশ্যে জাল দলিল তৈরি করাকে কোন ধারায় 'জালিয়াতি' (Forgery) বলা হয়েছে?",
        optionsEn = listOf("Section 463", "Section 468", "Section 471", "Section 499"),
        optionsBn = listOf("ধারা ৪৬৩", "ধারা ৪৬৮", "ধারা ৪৭১", "ধারা ৪৯৯"),
        correctIndex = 0, reference = "Section 463, Penal Code 1860",
        explanationEn = "Section 463 defines Forgery (using Section 464 'making a false document'). Section 468 punishes forgery for purpose of cheating, and Section 471 punishes using a forged document as genuine.",
        explanationBn = "ধারা ৪৬৩ জালিয়াতির সংজ্ঞা দেয়। প্রতারণার উদ্দেশ্যে জালিয়াতির শাস্তি ধারা ৪৬৮ এবং জাল দলিলকে খাঁটি হিসেবে ব্যবহারের শাস্তি ধারা ৪৭১।"
    ),
    McqQuestion(
        id = "pc_26", actId = "penal_1860",
        topicEn = "Documents, Reputation & Attempt", topicBn = "দলিল, মানহানি ও উদ্যোগ",
        questionEn = "How many exceptions are listed under Section 499 (Defamation) of the Penal Code?",
        questionBn = "দণ্ডবিধির ৪৯৯ ধারায় (মানহানি) মোট কয়টি ব্যতিক্রম রয়েছে?",
        optionsEn = listOf("Five exceptions", "Eight exceptions", "Ten exceptions", "Twelve exceptions"),
        optionsBn = listOf("৫টি ব্যতিক্রম", "৮টি ব্যতিক্রম", "১০টি ব্যতিক্রম", "১২টি ব্যতিক্রম"),
        correctIndex = 2, reference = "Section 499, Penal Code 1860",
        explanationEn = "Section 499 provides 10 exceptions to defamation (such as truth for public good, fair comment on public conduct, judicial reports, and caution in good faith). Defamation is punishable under Section 500 with simple imprisonment up to 2 years, fine, or both.",
        explanationBn = "ধারা ৪৯৯-এ মানহানির ১০টি ব্যতিক্রম দেওয়া আছে (যেমন জনস্বার্থে সত্য প্রকাশ, সৎ উদ্দেশ্যে সমালোচনা)। মানহানির শাস্তি ধারা ৫০০ অনুযায়ী সর্বোচ্চ ২ বছরের বিনাশ্রম কারাদণ্ড বা অর্থদণ্ড।"
    ),
    McqQuestion(
        id = "pc_27", actId = "penal_1860",
        topicEn = "Documents, Reputation & Attempt", topicBn = "দলিল, মানহানি ও উদ্যোগ",
        questionEn = "Under Section 511, where no express provision exists, attempting to commit an offence punishable with imprisonment carries a maximum sentence of:",
        questionBn = "ধারা ৫১১ অনুযায়ী পৃথক শাস্তির বিধান না থাকলে অপরাধের উদ্যোগের (Attempt) সর্বোচ্চ শাস্তি কত?",
        optionsEn = listOf("One-fourth of longest term", "One-half of longest term (or transportation/life equivalent)", "Full term", "Fine only"),
        optionsBn = listOf("সর্বোচ্চ দণ্ডের এক-চতুর্থাংশ", "সর্বোচ্চ দণ্ডের অর্ধেক", "পূর্ণ দণ্ড", "কেবল জরিমানা"),
        correctIndex = 1, reference = "Section 511, Penal Code 1860",
        explanationEn = "Section 511 punishes attempts (where no express section applies, unlike s.307 attempt to murder or s.309 attempt to suicide) with imprisonment up to ONE-HALF of the longest term provided for the completed offence, or fine, or both.",
        explanationBn = "যেখানে অপরাধের উদ্যোগের জন্য পৃথক ধারা নেই সেখানে ধারা ৫১১ অনুযায়ী মূল অপরাধের সর্বোচ্চ কারাদণ্ডের অর্ধেক পর্যন্ত সাজা দেওয়া যায়।"
    ),
    McqQuestion(
        id = "pc_28", actId = "penal_1860",
        topicEn = "Offences Against Public Justice", topicBn = "ন্যায়বিচার বিরোধী অপরাধ",
        questionEn = "Giving false evidence intentionally in a judicial proceeding (perjury) is defined in Section 191 and punishable under:",
        questionBn = "বিচারিক কার্যধারায় ইচ্ছাকৃতভাবে মিথ্যা সাক্ষ্য দেওয়া (ধারা ১৯১) কোন ধারায় শাস্তিযোগ্য?",
        optionsEn = listOf("Section 192", "Section 193", "Section 201", "Section 211"),
        optionsBn = listOf("ধারা ১৯২", "ধারা ১৯৩", "ধারা ২০১", "ধারা ২১১"),
        correctIndex = 1, reference = "Section 193, Penal Code 1860",
        explanationEn = "Section 191 defines giving false evidence; Section 192 defines fabricating false evidence; Section 193 punishes both (up to 7 years in judicial proceedings). Section 201 covers causing disappearance of evidence.",
        explanationBn = "ধারা ১৯১ মিথ্যা সাক্ষ্য দেওয়া ও ১৯২ মিথ্যা সাক্ষ্য সৃষ্টি সংজ্ঞায়িত করে এবং উভয়ের শাস্তি ধারা ১৯৩-এ (সর্বোচ্চ ৭ বছর)। ধারা ২০১ সাক্ষ্য গোপন/বিলোপ সম্পর্কিত।"
    ),
    McqQuestion(
        id = "pc_29", actId = "penal_1860",
        topicEn = "General Principles & Liability", topicBn = "সাধারণ নীতি ও দায়বদ্ধতা",
        questionEn = "In calculating fractions of terms of punishment under Section 57, imprisonment for life is reckoned as equivalent to:",
        questionBn = "দণ্ডের ভগ্নাংশ হিসাব করার ক্ষেত্রে ধারা ৫৭ অনুযায়ী যাবজ্জীবন কারাদণ্ড কত বছরের সমতুল্য?",
        optionsEn = listOf("14 years", "20 years", "25 years", "30 years"),
        optionsBn = listOf("১৪ বছর", "২০ বছর", "২৫ বছর", "৩০ বছর"),
        correctIndex = 3, reference = "Section 57, Penal Code 1860 (Bangladesh)",
        explanationEn = "In Bangladesh, Section 57 of the Penal Code was amended (Ordinance XLI of 1985) so that in calculating fractions of punishment, imprisonment for life is reckoned as equivalent to imprisonment for 30 years.",
        explanationBn = "বাংলাদেশে ১৯৮৫ সালের সংশোধনীর পর ধারা ৫৭ অনুযায়ী দণ্ডের ভগ্নাংশ নির্ণয়ে যাবজ্জীবন কারাদণ্ডকে ৩০ বছরের কারাদণ্ডের সমতুল্য ধরা হয়।"
    ),
    McqQuestion(
        id = "pc_30", actId = "penal_1860",
        topicEn = "Documents, Reputation & Attempt", topicBn = "দলিল, মানহানি ও উদ্যোগ",
        questionEn = "Under Section 307, what is the punishment for Attempt to Murder if hurt is caused to any person by such act?",
        questionBn = "ধারা ৩০৭ অনুযায়ী খুন করার চেষ্টায় (Attempt to Murder) কোনো ব্যক্তি আঘাতপ্রাপ্ত হলে সর্বোচ্চ শাস্তি কী?",
        optionsEn = listOf("5 years", "7 years", "10 years", "Imprisonment for life or up to 10 years + fine"),
        optionsBn = listOf("৫ বছর", "৭ বছর", "১০ বছর", "যাবজ্জীবন কারাদণ্ড অথবা ১০ বছর পর্যন্ত কারাদণ্ড ও জরিমানা"),
        correctIndex = 3, reference = "Section 307, Penal Code 1860",
        explanationEn = "Under Section 307, attempt to murder without hurt carries up to 10 years + fine. If hurt is caused, the offender is liable to imprisonment for life or up to 10 years + fine (and death if offender is already under life sentence).",
        explanationBn = "খুনের চেষ্টায় আঘাত না লাগলে সর্বোচ্চ ১০ বছর ও জরিমানা; তবে আঘাত লাগলে যাবজ্জীবন কারাদণ্ড অথবা ১০ বছর পর্যন্ত কারাদণ্ড ও জরিমানা হতে পারে।"
    )
)
