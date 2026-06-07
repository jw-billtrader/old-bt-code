package com.jenrise.billtrader.client.model

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.jenrise.billtrader.client.config.Config
import com.jenrise.billtrader.client.utils.Perform
import java.math.BigDecimal
import java.util.*


@JsonIgnoreProperties(ignoreUnknown = true)
data class InprotechPayInvoice(val debugFlag: Int = 0,@JsonIgnore var config: Config = Config()):InprotechInvoice<InprotechPayInvoice> {
    // Transaction fields
    var billTraderId: String = ""
    var vendorId: String = ""
    var invoiceNo: String = ""
    var payerAmount: BigDecimal = BigDecimal.ZERO
    var invoiceAmount: BigDecimal = BigDecimal.ZERO
    var currency: String = ""
    var exchangeRate: BigDecimal? = null
    var paymentDate: Date? = null
    var paymentReference: String? = ""
    var userId: String? = ""
    var errorMessage: String = ""
    var status: Boolean = false

    @JsonIgnore
    var billerName: String = ""
    @JsonIgnore
    var billerRef: String = ""
    @JsonIgnore
    var payerName: String = ""
    @JsonIgnore
    var payerRef: String = ""
    @JsonIgnore
    var invoiceDate: Date? = null
    @JsonIgnore
    var receiptBankId:String=""

    @JsonIgnore
    var tradedCurrency: String = ""
    @JsonIgnore
    var tradedAmount: BigDecimal = BigDecimal.ZERO

    // Master fields
    var bankAccountId: String? = null
    var bankNameNo: String? = null
    var entityCode: String? = null
    var publishHomExchgRate: Boolean? = null
    var publishNonHomExchgRate: Boolean? = null
    var whenExchRateNotFoundUse: Int? = null

    fun validate() {
        Perform `empty check on` billTraderId `on failure show` "Id cannot be empty"
        Perform `empty check on` vendorId `on failure show` "Vendor Id cannot be empty"
        Perform `empty check on` invoiceNo `on failure show` "Invoice number cannot be empty"
        Perform `zero check on` payerAmount `on failure show` "Payer amount cannot be empty"
        //Perform `zero check on` invoiceAmount `on failure show` "Invoice amount cannot be empty"
        Perform `empty check on` currency `on failure show` "Currency cannot be empty"
        Perform `empty check on` bankAccountId `on failure show` "Bank account id cannot be empty"
        Perform `empty check on` bankNameNo `on failure show` "Bank name no cannot be empty"
        Perform `empty check on` entityCode `on failure show` "Entity code cannot be empty"
        Perform `empty check on` whenExchRateNotFoundUse `on failure show` "Buy rate/Bank rate code cannot be empty"
        //Perform `empty check on` publishHomExchgRate `on failure show` "Home Exchange Rate cannot be empty"
        //Perform `empty check on` publishNonHomExchgRate `on failure show` "Non Home Exchange Rate cannot be empty"
    }

    companion object {
        fun master(
            debugFlag: Int = 0,
            bankAccountId: String? = null,
            bankNameNo: String? = null,
            entityCode: String? = null,
            publishHomExchgRate: Boolean? = null,
            publishNonHomExchgRate: Boolean? = null,
            whenExchRateNotFoundUse: Int? = null,
            config: Config = Config()
        ): InprotechPayInvoice {
            val newInstance: InprotechPayInvoice = InprotechPayInvoice(
                debugFlag = debugFlag,
                config = config
            )
            with(newInstance) {
                // SET ALL MASTER FIELDS
                this.bankAccountId = bankAccountId
                this.bankNameNo = bankNameNo
                this.entityCode = entityCode
                this.publishHomExchgRate = publishHomExchgRate
                this.publishNonHomExchgRate = publishNonHomExchgRate
                this.whenExchRateNotFoundUse = whenExchRateNotFoundUse
            }
            return newInstance
        }
    }

    fun `load master fields`(
        debugFlag: Int = 0,
        bankAccountId: String? = null,
        bankNameNo: String? = null,
        entityCode: String? = null,
        publishHomExchgRate: Boolean? = null,
        publishNonHomExchgRate: Boolean? = null,
        whenExchRateNotFoundUse: Int? = null,
        config: Config = Config()
    ): InprotechPayInvoice {
        val newInstance: InprotechPayInvoice = master(
            debugFlag = debugFlag,
            bankAccountId = bankAccountId,
            bankNameNo = bankNameNo,
            entityCode = entityCode,
            publishHomExchgRate = publishHomExchgRate,
            publishNonHomExchgRate = publishNonHomExchgRate,
            whenExchRateNotFoundUse = whenExchRateNotFoundUse,
            config = config
        ).also {
            // SET ALL TRANSACTION FIELDS
            it.billTraderId = this.billTraderId
            it.vendorId = this.vendorId
            it.invoiceNo = this.invoiceNo
            it.payerAmount = this.payerAmount
            it.invoiceAmount = this.invoiceAmount
            it.currency = this.currency
            it.exchangeRate = this.exchangeRate
            it.paymentDate = this.paymentDate
            it.paymentReference = this.paymentReference
            it.userId = this.userId
            it.errorMessage = this.errorMessage
            it.status = this.status
            it.`fix currency substitution and length`()
            it.`fix bank details`()
            it.validate()
        }
        return newInstance
    }

    fun `fix currency substitution and length`() {
        this.currency =
            config.settings.currencySubstitute.get(this.currency)?.let { if (it.isBlank() || it.isEmpty()) this.currency else it }
                ?: this.currency
        this.currency = this.currency.substring(0, config.settings.maxCurrencyChars)
    }

    fun `fix bank details`() {
        if (config.inprotechConfig.payBanks.contains(this.currency)) {
            val bankDetails =
                config.inprotechConfig.payBanks.get(this.currency) ?: "${this.bankNameNo};${this.bankAccountId}"
            if (bankDetails.contains(";")) {
                this.bankNameNo = bankDetails.split(";")[0]
                this.bankAccountId = bankDetails.split(";")[1]
            }
        }
    }

    override fun applyMaster(masterPayInvoice: InprotechPayInvoice): InprotechPayInvoice {
        return this.`load master fields`(
            debugFlag = masterPayInvoice.debugFlag,
            bankAccountId = masterPayInvoice.bankAccountId,
            bankNameNo = masterPayInvoice.bankNameNo,
            entityCode = masterPayInvoice.entityCode,
            publishHomExchgRate = masterPayInvoice.publishHomExchgRate,
            publishNonHomExchgRate = masterPayInvoice.publishNonHomExchgRate,
            whenExchRateNotFoundUse = masterPayInvoice.whenExchRateNotFoundUse,
            config = masterPayInvoice.config
        )

    }
}

