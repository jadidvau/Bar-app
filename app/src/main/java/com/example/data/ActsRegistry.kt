package com.example.data

import com.example.model.LawAct

object ActsRegistry {
    val allActs: List<LawAct> = listOf(
        LawAct(
            id = "cpc_1908",
            shortCode = "CPC",
            nameEn = "The Code of Civil Procedure, 1908",
            nameBn = "দেওয়ানি কার্যবিধি, ১৯০৮",
            year = 1908,
            marksWeight = 20
        ),
        LawAct(
            id = "crpc_1898",
            shortCode = "CrPC",
            nameEn = "The Code of Criminal Procedure, 1898",
            nameBn = "ফৌজদারি কার্যবিধি, ১৮৯৮",
            year = 1898,
            marksWeight = 20
        ),
        LawAct(
            id = "penal_1860",
            shortCode = "PC",
            nameEn = "The Penal Code, 1860",
            nameBn = "দণ্ডবিধি, ১৮৬০",
            year = 1860,
            marksWeight = 20
        ),
        LawAct(
            id = "evidence_1872",
            shortCode = "EA",
            nameEn = "The Evidence Act, 1872",
            nameBn = "সাক্ষ্য আইন, ১৮৭২",
            year = 1872,
            marksWeight = 15
        ),
        LawAct(
            id = "sra_1877",
            shortCode = "SRA",
            nameEn = "The Specific Relief Act, 1877",
            nameBn = "সুনির্দিষ্ট প্রতিকার আইন, ১৮৭৭",
            year = 1877,
            marksWeight = 10
        ),
        LawAct(
            id = "limitation_1908",
            shortCode = "LA",
            nameEn = "The Limitation Act, 1908",
            nameBn = "তামাদি আইন, ১৯০৮",
            year = 1908,
            marksWeight = 10
        ),
        LawAct(
            id = "bar_1972",
            shortCode = "BCR",
            nameEn = "Bar Council Order & Rules, 1972",
            nameBn = "বার কাউন্সিল অর্ডার ও রুলস, ১৯৭২",
            year = 1972,
            marksWeight = 5
        )
    )

    fun findById(id: String): LawAct? = allActs.firstOrNull { it.id == id }
}
