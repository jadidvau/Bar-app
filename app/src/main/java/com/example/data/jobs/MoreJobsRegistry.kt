package com.example.data.jobs

import com.example.model.CustomJobTrack
import com.example.model.LawAct

object MoreJobsRegistry {
    val templateTracks: List<CustomJobTrack> = listOf(
        CustomJobTrack(
            id = "bjs_judge",
            nameEn = "BJS (Assistant Judge)",
            nameBn = "বিজেএস (সহকারী জজ)",
            shortEn = "BJS Judge",
            shortBn = "সহকারী জজ",
            descriptionEn = "Bangladesh Judicial Service Preliminary • Law & General Subjects",
            descriptionBn = "বাংলাদেশ জুডিশিয়াল সার্ভিস প্রিলিমিনারি • আইন ও সাধারণ বিষয়",
            subjects = listOf(
                LawAct("bjs_law_civil", "Civil", "Civil Laws (CPC, Contract, SRA, Transfer)", "দেওয়ানি আইনসমূহ", 0, 25),
                LawAct("bjs_law_criminal", "Criminal", "Criminal Laws (Penal, CrPC, Evidence)", "ফৌজদারি আইনসমূহ", 0, 25),
                LawAct("bjs_const", "Const", "Constitution & Jurisprudence", "সংবিধান ও জুরিসপ্রুডেন্স", 0, 15),
                LawAct("bjs_bangla_eng", "BN / EN", "Bangla & English", "বাংলা ও ইংরেজি", 0, 20),
                LawAct("bjs_gk_math", "GK / Math", "GK, Math & Science", "সাধারণ জ্ঞান, গণিত ও বিজ্ঞান", 0, 15)
            ),
            defaultQuestions = 100,
            defaultTimerMins = 60,
            negativePenalty = 0.25,
            isTemplate = true
        ),
        CustomJobTrack(
            id = "primary_teacher",
            nameEn = "Primary Assistant Teacher",
            nameBn = "প্রাথমিক সহকারী শিক্ষক",
            shortEn = "Primary",
            shortBn = "প্রাথমিক",
            descriptionEn = "DPE Primary Assistant Teacher • 80-Mark / 60-Min Preset",
            descriptionBn = "প্রাথমিক শিক্ষা অধিদপ্তর নিয়োগ • ৮০ নম্বর / ৬০ মিনিট",
            subjects = listOf(
                LawAct("pat_bangla", "Bangla", "Bangla Language & Literature", "বাংলা ভাষা ও সাহিত্য", 0, 20),
                LawAct("pat_english", "English", "English Grammar & Vocabulary", "ইংরেজি ব্যাকরণ ও ভোকাবুলারি", 0, 20),
                LawAct("pat_math", "Math", "Mathematics & Mental Ability", "গণিত ও মানসিক দক্ষতা", 0, 20),
                LawAct("pat_gk", "GK / Sci", "General Knowledge & Science", "সাধারণ জ্ঞান ও বিজ্ঞান", 0, 20)
            ),
            defaultQuestions = 80,
            defaultTimerMins = 60,
            negativePenalty = 0.25,
            isTemplate = true
        ),
        CustomJobTrack(
            id = "ntrca_teacher",
            nameEn = "NTRCA (Teacher Reg.)",
            nameBn = "এনটিআরসিএ (শিক্ষক নিবন্ধন)",
            shortEn = "NTRCA",
            shortBn = "এনটিআরসিএ",
            descriptionEn = "School & College Preliminary Registration • 100-Mark Preset",
            descriptionBn = "বেসরকারি শিক্ষক নিবন্ধন প্রিলিমিনারি • ১০০ নম্বর",
            subjects = listOf(
                LawAct("ntrca_bangla", "Bangla", "Bangla", "বাংলা", 0, 25),
                LawAct("ntrca_english", "English", "English", "ইংরেজি", 0, 25),
                LawAct("ntrca_math", "Math", "General Mathematics", "সাধারণ গণিত", 0, 25),
                LawAct("ntrca_gk", "GK", "General Knowledge & ICT", "সাধারণ জ্ঞান ও তথ্যপ্রযুক্তি", 0, 25)
            ),
            defaultQuestions = 100,
            defaultTimerMins = 60,
            negativePenalty = 0.50,
            isTemplate = true
        ),
        CustomJobTrack(
            id = "nsi_officer",
            nameEn = "NSI (Field Officer / AD)",
            nameBn = "এনএসআই (ফিল্ড অফিসার / এডি)",
            shortEn = "NSI",
            shortBn = "এনএসআই",
            descriptionEn = "National Security Intelligence Preliminary • 100-Mark Preset",
            descriptionBn = "জাতীয় নিরাপত্তা গোয়েন্দা প্রিলিমিনারি • ১০০ নম্বর",
            subjects = listOf(
                LawAct("nsi_bangla", "Bangla", "Bangla", "বাংলা", 0, 20),
                LawAct("nsi_english", "English", "English", "ইংরেজি", 0, 20),
                LawAct("nsi_math_iq", "Math/IQ", "Math, Analytical & IQ", "গণিত ও বুদ্ধিমত্তা", 0, 20),
                LawAct("nsi_gk", "GK", "Bangladesh, International & Security Affairs", "বাংলাদেশ, আন্তর্জাতিক ও নিরাপত্তা", 0, 25),
                LawAct("nsi_ict", "ICT / Sci", "ICT & General Science", "কম্পিউটার, আইসিটি ও বিজ্ঞান", 0, 15)
            ),
            defaultQuestions = 100,
            defaultTimerMins = 60,
            negativePenalty = 0.25,
            isTemplate = true
        ),
        CustomJobTrack(
            id = "ministry_non_cadre",
            nameEn = "Ministry / Non-Cadre Jobs",
            nameBn = "মন্ত্রণালয় ও নন-ক্যাডার",
            shortEn = "Non-Cadre",
            shortBn = "নন-ক্যাডার",
            descriptionEn = "BPSC Non-Cadre & Ministry Grade 9–16 Exams",
            descriptionBn = "পিএসসি নন-ক্যাডার ও বিভিন্ন মন্ত্রণালয়ের নিয়োগ পরীক্ষা",
            subjects = listOf(
                LawAct("min_bangla", "Bangla", "Bangla", "বাংলা", 0, 25),
                LawAct("min_english", "English", "English", "ইংরেজি", 0, 25),
                LawAct("min_math", "Math", "Mathematics", "গণিত", 0, 25),
                LawAct("min_gk", "GK / ICT", "General Knowledge & ICT", "সাধারণ জ্ঞান ও আইসিটি", 0, 25)
            ),
            defaultQuestions = 100,
            defaultTimerMins = 60,
            negativePenalty = 0.25,
            isTemplate = true
        )
    )

    fun allTracks(userCreated: List<CustomJobTrack>): List<CustomJobTrack> =
        templateTracks + userCreated

    fun findById(id: String, userCreated: List<CustomJobTrack>): CustomJobTrack? =
        allTracks(userCreated).firstOrNull { it.id == id }

    fun findSubjectAnywhere(subjectId: String, userCreated: List<CustomJobTrack>): LawAct? {
        allTracks(userCreated).forEach { track ->
            track.subjects.firstOrNull { it.id == subjectId }?.let { return it }
        }
        return null
    }
}
