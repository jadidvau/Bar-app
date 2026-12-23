package com.example.data

import com.example.data.questions.barRules1972Questions
import com.example.data.questions.cpc1908Questions
import com.example.data.questions.crpc1898Questions
import com.example.data.questions.evidenceAct1872Questions
import com.example.data.questions.limitationAct1908Questions
import com.example.data.questions.penalCode1860Questions
import com.example.data.questions.specificRelief1877Questions
import com.example.model.McqQuestion

object QuestionBank {
    val builtInQuestions: List<McqQuestion> by lazy {
        cpc1908Questions +
            crpc1898Questions +
            penalCode1860Questions +
            evidenceAct1872Questions +
            specificRelief1877Questions +
            limitationAct1908Questions +
            barRules1972Questions
    }
}
