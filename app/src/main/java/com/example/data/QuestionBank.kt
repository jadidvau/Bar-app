package com.example.data

import com.example.data.questions.barRules1972Part2Questions
import com.example.data.questions.barRules1972Questions
import com.example.data.questions.cpc1908Part2Questions
import com.example.data.questions.cpc1908Part3Questions
import com.example.data.questions.cpc1908Questions
import com.example.data.questions.crpc1898Part2Questions
import com.example.data.questions.crpc1898Part3Questions
import com.example.data.questions.crpc1898Questions
import com.example.data.questions.evidenceAct1872Part2Questions
import com.example.data.questions.evidenceAct1872Part3Questions
import com.example.data.questions.evidenceAct1872Questions
import com.example.data.questions.limitationAct1908Part2Questions
import com.example.data.questions.limitationAct1908Part3Questions
import com.example.data.questions.limitationAct1908Questions
import com.example.data.questions.penalCode1860Part2Questions
import com.example.data.questions.penalCode1860Part3Questions
import com.example.data.questions.penalCode1860Questions
import com.example.data.questions.specificRelief1877Part2Questions
import com.example.data.questions.specificRelief1877Part3Questions
import com.example.data.questions.specificRelief1877Questions
import com.example.model.McqQuestion

object QuestionBank {
    val builtInQuestions: List<McqQuestion> by lazy {
        cpc1908Questions +
            cpc1908Part2Questions +
            cpc1908Part3Questions +
            crpc1898Questions +
            crpc1898Part2Questions +
            crpc1898Part3Questions +
            penalCode1860Questions +
            penalCode1860Part2Questions +
            penalCode1860Part3Questions +
            evidenceAct1872Questions +
            evidenceAct1872Part2Questions +
            evidenceAct1872Part3Questions +
            specificRelief1877Questions +
            specificRelief1877Part2Questions +
            specificRelief1877Part3Questions +
            limitationAct1908Questions +
            limitationAct1908Part2Questions +
            limitationAct1908Part3Questions +
            barRules1972Questions +
            barRules1972Part2Questions
    }
}
