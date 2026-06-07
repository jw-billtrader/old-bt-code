package com.jenrise.billtrader.client.jobs


import com.jenrise.billtrader.client.model.InprotechCreateInvoice
import com.jenrise.billtrader.client.model.ValidationException
import com.jenrise.billtrader.client.utils.encode
import com.jenrise.billtrader.client.utils.noSlash
import org.slf4j.LoggerFactory


class AseanFlagJob : BtJob<InprotechCreateInvoice>(InprotechCreateInvoice::class.java) {

    override val  slf4jLogger = LoggerFactory.getLogger(InprotechCreateInvoiceChkJob::class.java)

    override fun remoteCall(): String {
        slf4jLogger.info("Calling ${config.btDisbSepUrls.fetch}")
        return restConnector.get(config.btDisbSepUrls.fetch)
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
                val createInvoice = item
                        .applyMaster(config.inprotechConfig.createInvoiceMaster)
                        .also { setExchangeRate(it) }

                slf4jLogger.info("Invoice details {}",createInvoice)
                val returnCode = sqlServer.callAseanFlagCheckStoredProc(createInvoice)
                slf4jLogger.info("Inprotech connector returned ${returnCode}")
                item.status = returnCode != "E"
                item.errorMessage = "$returnCode" // This is status Y/N/E

            } catch (ex: Exception) {
                ex.printStackTrace()
                item.status = false
                if (ex is ValidationException){
                    item.errorMessage = ex.message!!
                } else {
                    item.errorMessage = "E"
                }
            }
        }
        return items
    }

    override fun remoteCallback(item: InprotechCreateInvoice): String {
        val url = config.btDisbSepUrls.callback + "/<id>/<invNo>/<status>/"
        val callback = url
                                .replace("<id>", item.billTraderId)
                                .replace("<invNo>", item.invoiceNo.noSlash().encode())
                                .replace("<status>", item.errorMessage.encode())
        var result = ""
        try {
            slf4jLogger.info("Callback ${callback}")
            result = restConnector.get(callback)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return result
    }

} // Called by Quartz scheduler




