package com.example.data.bank

import com.example.model.McqQuestion

/**
 * Aggregator for the complete offline starter bank of 156 authentic Bangladesh Bank & Combined Bank MCQs
 * across all 6 core subjects (26 per subject).
 */
object BankQuestionBank {
    val builtInQuestions: List<McqQuestion> =
        BankBanglaQuestions.questions +
            BankEnglishQuestions.questions +
            BankMathQuestions.questions +
            BankGkBankingQuestions.questions +
            BankIctQuestions.questions +
            BankAnalyticalQuestions.questions
}
