package com.khudi.chat

import android.content.Context

class SimpleTokenizer(context: Context) {

    private val vocab: Map<String, Int>

    init {
        val vocabMap = mutableMapOf<String, Int>()
        context.assets.open("vocab.txt").bufferedReader()
            .readLines().forEachIndexed { index, line ->
                vocabMap[line.trim()] = index
            }
        vocab = vocabMap
    }

    fun tokenize(text: String, maxLen: Int = 64): TokenizerOutput {
        val words = text.lowercase().split(" ")
        val tokens = mutableListOf<Long>()

        tokens.add(vocab["[CLS]"]?.toLong() ?: 101L)
        for (word in words) {
            val id = vocab[word]?.toLong() ?: vocab["[UNK]"]?.toLong() ?: 100L
            tokens.add(id)
            if (tokens.size >= maxLen - 1) break
        }
        tokens.add(vocab["[SEP]"]?.toLong() ?: 102L)

        val inputIds = LongArray(maxLen) { if (it < tokens.size) tokens[it] else 0L }
        val attentionMask = LongArray(maxLen) { if (it < tokens.size) 1L else 0L }

        return TokenizerOutput(inputIds, attentionMask)
    }
}

data class TokenizerOutput(
    val inputIds: LongArray,
    val attentionMask: LongArray
)