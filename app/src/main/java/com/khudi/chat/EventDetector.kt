package com.khudi.chat

import android.content.Context
import ai.onnxruntime.*
import java.nio.LongBuffer

class EventDetector(context: Context) {

    private val env: OrtEnvironment = OrtEnvironment.getEnvironment()
    private val session: OrtSession
    private val tokenizer: SimpleTokenizer = SimpleTokenizer(context)

    init {
        val modelBytes = context.assets
            .open("mobilebert_event.onnx")
            .readBytes()
        session = env.createSession(modelBytes)
    }

    fun detect(text: String): EventResult {
        val tokens = tokenizer.tokenize(text, maxLen = 64)

        val inputIds = OnnxTensor.createTensor(
            env, LongBuffer.wrap(tokens.inputIds), longArrayOf(1, 64)
        )
        val attentionMask = OnnxTensor.createTensor(
            env, LongBuffer.wrap(tokens.attentionMask), longArrayOf(1, 64)
        )
        val tokenTypeIds = OnnxTensor.createTensor(
            env, LongBuffer.wrap(LongArray(64) { 0L }), longArrayOf(1, 64)
        )

        val inputs = mapOf(
            "input_ids"       to inputIds,
            "attention_mask"  to attentionMask,
            "token_type_ids"  to tokenTypeIds
        )

        val output = session.run(inputs)
        val logits = (output.get(0).value as Array<FloatArray>)[0]

        val expEvent   = Math.exp(logits[1].toDouble())
        val expNoEvent = Math.exp(logits[0].toDouble())
        val confidence = (expEvent / (expEvent + expNoEvent)).toFloat()

        inputIds.close()
        attentionMask.close()
        tokenTypeIds.close()
        output.close()

        return EventResult(logits[1] > logits[0], confidence)
    }

    fun close() {
        session.close()
        env.close()
    }
}

data class EventResult(
    val isEvent: Boolean,
    val confidence: Float
)