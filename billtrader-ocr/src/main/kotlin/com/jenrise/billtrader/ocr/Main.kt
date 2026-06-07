package com.jenrise.billtrader.ocr

import com.jenrise.billtrader.ocr.pdf2text.Pdf2Text
import com.jenrise.billtrader.ocr.pdf2text.SmartText
import com.jenrise.billtrader.ocr.sse.SseEvent
import com.typesafe.config.Config
import com.typesafe.config.ConfigFactory
import io.ktor.application.*
import io.ktor.config.HoconApplicationConfig
import io.ktor.features.CORS
import io.ktor.features.Compression
import io.ktor.features.ContentNegotiation
import io.ktor.http.*
import io.ktor.http.content.*
import io.ktor.jackson.jackson
import io.ktor.request.receiveParameters
import io.ktor.response.*
import io.ktor.routing.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import java.time.Duration
import kotlinx.coroutines.channels.*
import kotlinx.coroutines.delay
import org.slf4j.LoggerFactory
import java.io.File
import javax.print.attribute.IntegerSyntax

data class Config(val baseName:String="ocr"){
    private val config:HoconApplicationConfig = HoconApplicationConfig(ConfigFactory.load(baseName))
    val port: Int = config.propertyOrNull("ocr.server.port")?.getString()?.toInt() ?: 8080
    val tessData: String = config.property("ocr.tesseract.data").getString()
    val tessTmpPath: String = config.property("ocr.tesseract.tmpPath").getString()

}

private val slf4jLogger = LoggerFactory.getLogger("MainClass")

@ExperimentalCoroutinesApi
fun main(args: Array<String>) {
    val configName:String = args[0] ?: "ocr"
    slf4jLogger.info("Running in ${configName}")
    val channels: HashMap<String, BroadcastChannel<SseEvent>> = HashMap()
    val server = embeddedServer(Netty, Config(configName).port) {
    install(Compression)
    install(ContentNegotiation) {
        jackson {
        // Configure Jackson's ObjectMapper here
        }
    }
        install(CORS) {
            method(HttpMethod.Options)
            method(HttpMethod.Get)
            method(HttpMethod.Post)
            method(HttpMethod.Put)
            method(HttpMethod.Delete)
            method(HttpMethod.Patch)
            header(HttpHeaders.AccessControlAllowHeaders)
            header(HttpHeaders.ContentType)
            header(HttpHeaders.AccessControlAllowOrigin)
            allowCredentials = true
            anyHost()
            maxAge = Duration.ofDays(1)
        }
        routing {
            static {
                resource("/", "index.html")
                resource("*", "index.html")
                static("static") {
                    resources("static")
                }
            }
            get("/load"){
                val requestId: String? = call.request.queryParameters["id"]
                val pdf2Text = Pdf2Text()
                File("/Users/johnselvaraj/Jenrise/02_Clients/Billtrader/projects/Poruthal/RB_Pdf_Source/${requestId}.pdf")?.let {
                        val pdfHocrText = pdf2Text.pdf2Text(it)
                        val smartText: SmartText? = pdf2Text.extract(pdfHocrText)
                        smartText?.categorize()
                        call.respond(smartText ?: "FAILED")
                }
                call.respondText("FAILED")
            }

            get("/status") {
                val requestId: String? = call.request.queryParameters["id"]
                val channel = channels[requestId]
                val events = channel?.openSubscription()
                events?.let {
                    try {
                        call.respondSse(events)
                    } finally {
                        events.cancel()
                    }
                }
            }

            get("/ocr") {
                val requestId: String? = call.request.queryParameters["id"]
                requestId?.let {
                    val channel = BroadcastChannel<SseEvent>(100)
                    channels[requestId] = channel
                    call.respond(Status("Channel created for $requestId", true))
                }
                call.respond(Status("Channel creation failed for $requestId", false))
            }

            post("/ocr") {
                val post = call.receiveParameters()
                val inputString = post["pdfString"]
                val fileName = post["fileName"]
                val id = post["id"]

                val pdf2Text = Pdf2Text(configName)
                inputString?.let {
                    val pdfString = it
                    fileName?.let {
                        val channel = channels[id]
                        channel?.send(SseEvent(data = "Saving invoice..."))
                        pdf2Text.save(pdfString, fileName)?.let {
                            channel?.send(SseEvent(data = "Extracting text..."))
                            val pdfHocrText = pdf2Text.pdf2Text(it)
                            channel?.send(SseEvent(data = "Normalising text..."))
                            val smartText: SmartText? = pdf2Text.extract(pdfHocrText)
                            channel?.send(SseEvent(data = "Categorizing text..."))
                            smartText?.categorize()
                            call.respond(smartText ?: "FAILED")
                        }
                    }
                } ?: call.respondText("FAILED")
            }
        }
    }
    server.start(wait = true)
}

/**
 * Method that responds an [ApplicationCall] by reading all the [SseEvent]s from the specified [events] [ReceiveChannel]
 * and serializing them in a way that is compatible with the Server-Sent Events specification.
 *
 * You can read more about it here: https://www.html5rocks.com/en/tutorials/eventsource/basics/
 */
suspend fun ApplicationCall.respondSse(events: ReceiveChannel<SseEvent>) {
    response.cacheControl(CacheControl.NoCache(null))
    respondTextWriter(contentType = ContentType.Text.EventStream) {
        for (event in events) {
            if (event.id != null) {
                write("id: ${event.id}\n")
            }
            if (event.event != null) {
                write("event: ${event.event}\n")
            }
            for (dataLine in event.data.lines()) {
                write("data: $dataLine\n")
            }
            write("\n")
            flush()
        }
    }
}

data class Status(val message: String = "", val asBool: Boolean = false)
