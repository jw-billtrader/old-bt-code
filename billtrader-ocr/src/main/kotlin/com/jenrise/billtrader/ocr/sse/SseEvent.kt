package com.jenrise.billtrader.ocr.sse

import kotlinx.coroutines.channels.*

data class SseEvent(var data: String, var event: String? = null, val id: String? = null){
    var channel :BroadcastChannel<SseEvent>? = null
}