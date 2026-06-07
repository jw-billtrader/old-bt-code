package com.jenrise.billtrader.client.jobs

import com.jenrise.billtrader.client.config.Config
import com.jenrise.billtrader.client.model.InprotechCreateInvoice
import com.jenrise.billtrader.client.model.InvoiceQueue
import com.jenrise.billtrader.client.utils.encode
import com.jenrise.billtrader.client.utils.noSlash
import org.slf4j.LoggerFactory


class InprotechCreateInvoiceJob : BtJob<InprotechCreateInvoice>(InprotechCreateInvoice::class.java) {

    override val  slf4jLogger = LoggerFactory.getLogger(InprotechCreateInvoiceJob::class.java)

    val ID_INV_NO = "/<id>/<invNo>/"
    val ID_INV_NO_MESSAGE = "/<id>/<invNo>/<message>/"
    val CREATE_INVOICE_MARK_BILL_AS_PUBLISHED_URL = config.btCreateInvoiceInvoiceUrls.markBillAsPublished + ID_INV_NO
    val CREATE_INVOICE_MARK_ERROR_WHILE_PUBLISHING_URL = config.btCreateInvoiceInvoiceUrls.markErrorWhilePublishing + ID_INV_NO_MESSAGE

    override fun remoteCall(): String {
        slf4jLogger.info("Caling ${Config().btCreateInvoiceInvoiceUrls.getUnpublishedBills}")
        return restConnector.get(Config().btCreateInvoiceInvoiceUrls.getUnpublishedBills)
    }

    private fun setExchangeRate(createInvoice: InprotechCreateInvoice) {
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
        if (InvoiceQueue.createInvoiceInProgress){
            return emptyList()
        }
        InvoiceQueue.createInvoiceInProgress = true
        for (item in items) {
            //if (!InvoiceQueue.createInvoiceItems.contains(item.invoiceNo)){
                //InvoiceQueue.createInvoiceItems.add(item.invoiceNo);
                try {
                    slf4jLogger.info("Processing invoice number ${item.invoiceNo}")
                    val createInvoice = item
                            .applyMaster(config.inprotechConfig.createInvoiceMaster)
                            .also { setExchangeRate(it) }
                    slf4jLogger.info("Invoice details {}",createInvoice)
                    val returnCode = sqlServer.callInProtechCreateInvoiceStoredProc(createInvoice)
                    slf4jLogger.info("Inprotech connector returned ${returnCode}")
                    item.status = returnCode == 0
                    item.errorMessage = "$returnCode"

                } catch (ex: Exception) {
                    ex.printStackTrace()
                    item.status = false
                    ex.printStackTrace()
                    item.errorMessage = "-99"
                }
           // }
        }
        InvoiceQueue.createInvoiceInProgress = false
        return items
    }

    override fun remoteCallback(item: InprotechCreateInvoice): String {
        var result = ""
        try {
            val url = when (item.status){
                true -> CREATE_INVOICE_MARK_BILL_AS_PUBLISHED_URL.replace("<id>", item.billTraderId).replace("<invNo>", item.invoiceNo.noSlash().encode())
                else -> CREATE_INVOICE_MARK_ERROR_WHILE_PUBLISHING_URL.replace("<id>", item.billTraderId).replace("<invNo>", item.invoiceNo.noSlash().encode()).replace("<message>", item.errorMessage.encode())
            }
            slf4jLogger.info("Callback $url")
            result = restConnector.get(url)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return result
    }

} // Called by Quartz scheduler




