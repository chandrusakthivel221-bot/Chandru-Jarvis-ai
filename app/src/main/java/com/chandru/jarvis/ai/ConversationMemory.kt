package com.chandru.jarvis.ai

class ConversationMemory(
    private val maxTurns: Int = 16
) {
    private val turns = ArrayDeque<ChatTurn>()

    @Synchronized
    fun addUserMessage(text: String) {
        append(ChatTurn(role = "user", text = text))
    }

    @Synchronized
    fun addAssistantMessage(text: String) {
        append(ChatTurn(role = "model", text = text))
    }

    @Synchronized
    fun snapshot(): List<ChatTurn> = turns.toList()

    @Synchronized
    fun clear() {
        turns.clear()
    }

    private fun append(turn: ChatTurn) {
        if (turns.size >= maxTurns) {
            turns.removeFirst()
        }
        turns.addLast(turn)
    }
}
