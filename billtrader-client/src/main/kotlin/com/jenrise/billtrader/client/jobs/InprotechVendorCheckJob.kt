package com.jenrise.billtrader.client.jobs

import com.jenrise.billtrader.client.config.Config
import com.jenrise.billtrader.client.model.InprotechCreateInvoice
import com.jenrise.billtrader.client.utils.encode
import org.slf4j.LoggerFactory
import java.net.URLEncoder

class InprotechVendorCheckJob : BtJob<InprotechCreateInvoice>(InprotechCreateInvoice::class.java) {

    override val slf4jLogger = LoggerFactory.getLogger(InprotechVendorCheckJob::class.java)

    override fun remoteCall(): String {
        slf4jLogger.info("Caling ${Config().btCreateInvoiceInvoiceUrls.getVendorCheckBills}")
        return restConnector.get(Config().btCreateInvoiceInvoiceUrls.getVendorCheckBills)
    }

    private fun setExchangeRate(createInvoice:InprotechCreateInvoice){
        val homeCurrency = config.inprotechConfig.homeCurrency.substring(0, config.settings.maxCurrencyChars)
        val isInvoiceInNonHomeCurrency = !createInvoice.currency.equals(homeCurrency, true)
        val isInvoiceInHomeCurrency = !isInvoiceInNonHomeCurrency
        if (isInvoiceInHomeCurrency && !createInvoice.publishHomExchgRate!!) { // DO NOT PUBLISH HOMECURRENCY EXCHANGERATE
            createInvoice.exchangeRate = null
        } else if (!isInvoiceInNonHomeCurrency && !createInvoice.publishNonHomExchgRate!!) { // DO NOT PUBLISH NONHOMECURRENCY EXCHANGERATE
            createInvoice.exchangeRate = null
        }
    }

    override fun sqlServerDbCall(items: List<InprotechCreateInvoice>): List<InprotechCreateInvoice> {
        for (item in items) {
            try {
                slf4jLogger.info("Processing invoice number ${item.invoiceNo}")

                val createInvoice = item.also { setExchangeRate(it) }

                slf4jLogger.info("Invoice details", createInvoice)
                val returnCode = sqlServer.callInProtechVendorChkStoredProc(createInvoice)
                item.status= returnCode != "ERROR"
                item.errorMessage = returnCode.replace("&","and").replace("[\n\r]".toRegex(), "")
                slf4jLogger.info("Inprotech connector returned {}", item.errorMessage)

            } catch (ex: Exception) {
                ex.printStackTrace()
                item.status = false
                ex.printStackTrace()
                item.errorMessage = "-99"
            }
        }
        return items
    }

    override fun remoteCallback(item: InprotechCreateInvoice): String {
        slf4jLogger.info("Inprotech remote callback {}", item.errorMessage)
        var result = ""
        try {
            val ID_INV_NO_MESSAGE = "/${item.billTraderId}/<invNo>/<message>/"

            val url = config.btCreateInvoiceInvoiceUrls.storeVendorCheck + ID_INV_NO_MESSAGE
                .replace("<invNo>", URLEncoder.encode(item.invoiceNo.replace("/", "~"), "UTF-8"))
                .replace("<message>", URLEncoder.encode(messageEncoder(item.errorMessage), "UTF-8"))
            slf4jLogger.info("Callback {}", url)
            result = restConnector.get(url)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return result
    }

    private fun messageEncoder(input: String): String {
        return input
            .replace("&".toRegex(), "")
            .replace("/".toRegex(), "")
                .replace(";".toRegex(), "")

    }

} // Called by Quartz scheduler




