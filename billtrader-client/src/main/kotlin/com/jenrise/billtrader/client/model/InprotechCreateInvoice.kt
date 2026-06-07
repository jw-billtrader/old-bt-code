package com.jenrise.billtrader.client.model

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.jenrise.billtrader.client.config.Config
import com.jenrise.billtrader.client.utils.Perform
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.*

@JsonIgnoreProperties(ignoreUnknown = true)
data class InprotechCreateInvoice(val debugFlag: Int = 0, @JsonIgnore var config: Config = Config()):InprotechInvoice<InprotechCreateInvoice> {
    // TRANSACTION FIELDS
    var billTraderId: String = ""
    var billerName: String = ""
    var currency: String = ""
    var disbursements: BigDecimal = BigDecimal.ZERO
    var errorMessage: String = ""
    var invoiceDate: Date? = null
    var invoiceAmount: BigDecimal = BigDecimal.ZERO
    var invoiceNo: String = ""
    var matterNumber: String = ""
    var vendorId: String = ""
    var status: Boolean = false
    var exchangeRate: BigDecimal? = null

    @JsonIgnore
    var billerRef: String = ""
    @JsonIgnore
    var payerName: String = ""
    @JsonIgnore
    var payerRef: String = ""
    @JsonIgnore
    var receiptBankId:String=""

    @JsonIgnore
    var tradedCurrency: String = ""
    @JsonIgnore
    var tradedAmount: BigDecimal = BigDecimal.ZERO


    // MASTER FIELDS
    var taxTreatment: Int? = null
    var taxCode: String? = null
    var entityCode: String? = null
    var profitCentreCode: String? = null
    var expenseAccount: Int? = null
    var paymentTermCode: Int? = null
    var servWipCode: String? = null
    var disbWipCode: String? = null
    var marginCode: Int? = null
    var publishHomExchgRate: Boolean? = null
    var publishNonHomExchgRate: Boolean? = null
    var whenExchRateNotFoundUse: Int? = null  // BUYRATE / BANKRATE
    val service
        get(): BigDecimal {
            return invoiceAmount.subtract(disbursements).setScale(2, RoundingMode.HALF_UP)
        }


    fun validate() {
        Perform `empty check on` billTraderId `on failure show` "Id cannot be empty"
        Perform `empty check on` currency `on failure show` "Currency cannot be empty"
        Perform `empty check on` vendorId `on failure show` "Vendor Id cannot be empty"
        Perform `empty check on` matterNumber `on failure show` "Matter number cannot be empty"
        Perform `empty check on` invoiceNo `on failure show` "Invoice number cannot be empty"
        Perform `empty check on` invoiceDate `on failure show` "Invoice Date cannot be empty"
        Perform `zero check on` service and disbursements `on failure show` "Both service and disbursement amount cannot be zero"
        Perform `empty check on` taxTreatment `on failure show` "Tax treatment cannot be empty"
        Perform `empty check on` taxCode `on failure show` "Tax code cannot be empty"
        Perform `empty check on` entityCode `on failure show` "Entity code cannot be empty"
        Perform `empty check on` profitCentreCode `on failure show` "Profit ceentre cannot be empty"
        Perform `empty check on` expenseAccount `on failure show` "Expense cannot be empty"
        Perform `empty check on` paymentTermCode `on failure show` "Payment term code cannot be empty"
        Perform `empty check on` servWipCode `on failure show` "Service WIP cannot be empty"
        Perform `empty check on` disbWipCode `on failure show` "Disbursement WIP cannot be empty"
        Perform `empty check on` marginCode `on failure show` "Margin code cannot be empty"
        Perform `empty check on` whenExchRateNotFoundUse `on failure show` "Buy rate/Bank rate code cannot be empty"
        Perform `empty check on` publishHomExchgRate `on failure show` "Home Exchange Rate cannot be empty"
        Perform `empty check on` publishNonHomExchgRate `on failure show` "Non Home Exchange Rate cannot be empty"
    }


    companion object {
        fun master(
            debugFlag: Int = 0,
            taxTreatment: Int? = null,
            taxCode: String? = null,
            entityCode: String? = null,
            profitCentreCode: String? = null,
            expenseAccount: Int? = null,
            paymentTermCode: Int? = null,
            servWipCode: String? = null,
            disbWipCode: String? = null,
            marginCode: Int? = null,
            publishHomExchgRate: Boolean? = null,
            publishNonHomExchgRate: Boolean? = null,
            whenExchRateNotFoundUse: Int? = null,
            config: Config = Config()
        ): InprotechCreateInvoice {
            val newInstance = InprotechCreateInvoice(debugFlag = debugFlag, config = config)
            with(newInstance) {
                this.taxTreatment = taxTreatment
                this.taxCode = taxCode
                this.entityCode = entityCode
                this.profitCentreCode = profitCentreCode
                this.expenseAccount = expenseAccount
                this.paymentTermCode = paymentTermCode
                this.servWipCode = servWipCode
                this.disbWipCode = disbWipCode
                this.marginCode = marginCode
                this.whenExchRateNotFoundUse = whenExchRateNotFoundUse
                this.publishHomExchgRate = publishHomExchgRate
                this.publishNonHomExchgRate = publishNonHomExchgRate
            }
            return newInstance
        }
    }

    private fun `load additional changes`() {
        this.`reset exchange rate`().also {
            // RESET exchange rates
            it.`fix currency substitution and length`() // AND THEN FIX CURRENCY SUBSTITUTION
        }
        this.`optional FBRice fix for service wip code`()
        this.validate()
    }


    private fun `load master fields`(
        debugFlag: Int = 0,
        taxTreatment: Int? = this.taxTreatment,
        taxCode: String? = this.taxCode,
        entityCode: String? = this.entityCode,
        profitCentreCode: String? = this.profitCentreCode,
        expenseAccount: Int? = this.expenseAccount,
        paymentTermCode: Int? = this.paymentTermCode,
        servWipCode: String? = this.servWipCode,
        disbWipCode: String? = this.disbWipCode,
        marginCode: Int? = this.marginCode,
        publishHomExchgRate: Boolean? = this.publishHomExchgRate,
        publishNonHomExchgRate: Boolean? = this.publishNonHomExchgRate,
        whenExchRateNotFoundUse: Int? = this.whenExchRateNotFoundUse
    ): InprotechCreateInvoice {
        val clonedInprotechCreateInvoice = InprotechCreateInvoice.master(
            debugFlag = debugFlag,
            taxTreatment = taxTreatment,
            taxCode = taxCode,
            entityCode = entityCode,
            profitCentreCode = profitCentreCode,
            expenseAccount = expenseAccount,
            paymentTermCode = paymentTermCode,
            servWipCode = servWipCode,
            disbWipCode = disbWipCode,
            marginCode = marginCode,
            whenExchRateNotFoundUse = whenExchRateNotFoundUse,
            publishHomExchgRate = publishHomExchgRate,
            publishNonHomExchgRate = publishNonHomExchgRate,
            config = this.config
        ).also {
            // SET TRANSACTION FIELDS
            it.billTraderId = this.billTraderId
            it.billerName = this.billerName
            it.currency = this.currency
            it.disbursements = this.disbursements
            it.errorMessage = this.errorMessage
            it.invoiceDate = this.invoiceDate
            it.invoiceAmount = this.invoiceAmount
            it.invoiceNo = this.invoiceNo
            it.matterNumber = this.matterNumber
            it.vendorId = this.vendorId
            it.exchangeRate = this.exchangeRate
            it.status = this.status
            it.`load additional changes`()
        }
        return clonedInprotechCreateInvoice
    }


    fun `fix currency substitution and length`() {
        this.currency =
            config.settings.currencySubstitute.get(this.currency)?.let { if (it.isBlank()) this.currency else it }
                ?: this.currency
        this.currency = this.currency.substring(0, config.settings.maxCurrencyChars)
    }

    fun `reset exchange rate`(): InprotechCreateInvoice {
        val isInvoiceInHomeCurrency = !this.currency.equals(config.inprotechConfig.homeCurrency, true)
        if (isInvoiceInHomeCurrency && !this.publishHomExchgRate!!) {
            this.exchangeRate = null
        } else if (!isInvoiceInHomeCurrency && !this.publishNonHomExchgRate!!) {
            this.exchangeRate = null
        }
        return this
    }

    fun `optional FBRice fix for service wip code`() {

        this.servWipCode = if (config.settings.domain.equals(
                "fbrice.com.au",
                true
            ) && this.servWipCode?.contains("#") ?: throw ValidationException("Missing Service WIP code")
        ) { // SPECIFIC TO FBRICE
            val nonAseanWipCode = this.servWipCode!!.split("#")[0]
            val aseanWipCode = this.servWipCode!!.split("#")[1]
            when ((this.disbursements ?: BigDecimal.ZERO).compareTo(BigDecimal.ZERO)) {
                0 -> nonAseanWipCode
                else -> aseanWipCode
            }
        } else { // NO CHANGE
            this.servWipCode
        }

        if ((this.disbursements ?: BigDecimal.ZERO).compareTo(BigDecimal(-1)) == 0){
            this.disbursements = BigDecimal.ZERO
        }
    }


    override fun applyMaster(masterCreateInvoice: InprotechCreateInvoice): InprotechCreateInvoice {
        return this.`load master fields`(
            debugFlag = masterCreateInvoice.debugFlag,
            taxTreatment = masterCreateInvoice.taxTreatment,
            taxCode = masterCreateInvoice.taxCode,
            entityCode = masterCreateInvoice.entityCode,
            profitCentreCode = masterCreateInvoice.profitCentreCode,
            expenseAccount = masterCreateInvoice.expenseAccount,
            paymentTermCode = masterCreateInvoice.paymentTermCode,
            servWipCode = masterCreateInvoice.servWipCode,
            disbWipCode = masterCreateInvoice.disbWipCode,
            marginCode = masterCreateInvoice.marginCode,
            publishHomExchgRate = masterCreateInvoice.publishHomExchgRate,
            publishNonHomExchgRate = masterCreateInvoice.publishNonHomExchgRate,
            whenExchRateNotFoundUse = masterCreateInvoice.whenExchRateNotFoundUse
        )
    }


}