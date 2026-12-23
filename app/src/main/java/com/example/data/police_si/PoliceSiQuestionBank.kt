package com.example.data.police_si

import com.example.model.McqQuestion

object PoliceSiQuestionBank {
    val starterQuestions: List<McqQuestion> by lazy {
        buildList {
            addAll(policeSiBanglaQuestions)
            addAll(policeSiEnglishQuestions)
            addAll(policeSiGkMathQuestions)
            addAll(policeSiPsychologyQuestions)
            addAll(policeSiLawQuestions)
        }
    }
}
