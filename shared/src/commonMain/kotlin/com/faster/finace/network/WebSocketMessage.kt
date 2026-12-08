package com.faster.finace.network

sealed interface WebSocketMessage {
    data class Text(val content: String) : WebSocketMessage
    data class Binary(val data: ByteArray) : WebSocketMessage {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Binary) return false
            return data.contentEquals(other.data)
        }

        override fun hashCode(): Int {
            return data.contentHashCode()
        }
    }
    data class Close(val code: Short = 1000, val reason: String = "Normal closure") : WebSocketMessage
}
