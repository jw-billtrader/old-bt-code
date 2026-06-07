package com.jenrise.billtrader.client.jobs

import com.jenrise.billtrader.client.config.Config
import com.jenrise.billtrader.client.model.InprotechPayInvoice
import com.jenrise.billtrader.client.model.InvoiceQueue
import com.jenrise.billtrader.client.model.ValidationException
import com.jenrise.billtrader.client.utils.encode
import com.jenrise.billtrader.client.utils.noSlash
import org.slf4j.LoggerFactory
import java.lang.invoke.MethodHandles

class InprotechPayInvoiceJob : BtJob<InprotechPayInvoice>(InprotechPayInvoice::class.java) {

    override val slf4jLogger = LoggerFactory.getLogger(InprotechPayInvoiceJob::class.java)

    val ID_INV_NO = "/<id>/<invNo>/"
    val ID_INV_NO_MESSAGE = "/<id>/<invNo>/<message>/"
    val PAY_INVOICE_MARK_CHK_AS_SUCCESS_URL = config.btPayInvoiceUrls.markBillAsPublished + ID_INV_NO
    val PAY_INVOICE_MARK_CHK_AS_ERROR_URL = config.btPayInvoiceUrls.markErrorWhilePublishing + ID_INV_NO_MESSAGE

    override fun remoteCall(): String {
        slf4jLogger.info("Calling {}", Config().btPayInvoiceUrls.getUnpublishedBills)
        return restConnector.get(Config().btPayInvoiceUrls.getUnpublishedBills)
    }

    private fun setExchangeRate(payInvoice: InprotechPayInvoice){
        val homeCurrency = config.inprotechConfig.homeCurrency.substring(0, config.settings.maxCurrencyChars)
        val isPaymentInNonHomeCurrency = payInvoice.currency.equals(homeCurrency,true)
        val isPaymentInHomeCurrency = !isPaymentInNonHomeCurrency
        if (isPaymentInHomeCurrency && !payInvoice.publishHomExchgRate!!) { // DO NOT PUBLISH HOMECURRENCY EXCHANGERATE
            payInvoice.exchangeRate=null
        } else if (isPaymentInNonHomeCurrency && !payInvoice.publishNonHomExchgRate!!) { // DO NOT PUBLISH NONHOMECURRENCY EXCHANGERATE
            payInvoice.exchangeRate=null
        }
    }

    override fun sqlServerDbCall(items: List<InprotechPayInvoice>): List<InprotechPayInvoice> {
        if (InvoiceQueue.payInoviceInProgress){
            return emptyList()
        }
        InvoiceQueue.payInoviceInProgress = true
        for (item in items) {
           // if (!InvoiceQueue.payInvoiceitems.contains(item.invoiceNo)) {
                //InvoiceQueue.payInvoiceitems.add(item.invoiceNo);
                try {
                    slf4jLogger.info("Processing invoice number ${item.invoiceNo}")
                    val payInvoice = item
                            .applyMaster(config.inprotechConfig.payInvoiceMaster)
                            .also { setExchangeRate(it) }

                    slf4jLogger.info("Invoice details {}", payInvoice)
                    val returnCode = sqlServer.callInprotechPaymentInvoiceStoredProc(payInvoice)
                    slf4jLogger.info("Inprotech connector returned ${returnCode}")
                    item.status = returnCode == 0
                    item.errorMessage = "$returnCode"

                } catch (ex: Exception) {
                    ex.printStackTrace()
                    item.status = false
                    if (ex is ValidationException) {
                        item.errorMessage = ex.message!!
                    } else {
                        item.errorMessage = "-99"
                    }
                }
           // }
        }
        InvoiceQueue.payInoviceInProgress = false
        return items
    }

    override fun remoteCallback(item: InprotechPayInvoice): String {
        var result = ""
        try {
            val url = when (item.status){
                true -> PAY_INVOICE_MARK_CHK_AS_SUCCESS_URL.replace("<id>", item.billTraderId).replace("<invNo>", item.invoiceNo.noSlash().encode())
                else -> PAY_INVOICE_MARK_CHK_AS_ERROR_URL.replace("<id>", item.billTraderId).replace("<invNo>", item.invoiceNo.noSlash().encode()).replace("<message>", item.errorMessage.encode())
            }
            slf4jLogger.info("Callback $url")
            result = restConnector.get(url)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return result
    }

} // Called by Quartz scheduler




