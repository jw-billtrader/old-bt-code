package com.jenrise.billtrader.client.config

import com.jenrise.billtrader.client.jobs.InprotechCreateInvoiceChkJob
import com.jenrise.billtrader.client.model.InprotechCreateInvoice
import com.jenrise.billtrader.client.model.InprotechPayInvoice
import com.jenrise.billtrader.client.utils.Perform
import com.jenrise.billtrader.client.utils.empty
import com.typesafe.config.Config
import com.typesafe.config.ConfigFactory
import org.slf4j.LoggerFactory
import java.io.File
import java.lang.invoke.MethodHandles

data class Settings(
    val domain: String,
    val system: String,
    val vendorNameFind: List<String>,
    val vendorNameReplace: List<String>,
    val currencyFind: List<String>,
    val currencyReplace: List<String>,
    val runEverySeconds: Int,
    val maxCurrencyChars: Int
) {
    val vendorNameSubstitute by lazy { (vendorNameFind zip vendorNameReplace).toMap() }
    val currencySubstitute by lazy { (currencyFind zip currencyReplace).toMap() }
}


data class InprotechConfig(
    val login: String,
    val homeCurrency: String,
    val createInvoiceMaster: InprotechCreateInvoice,
    val payInvoiceMaster: InprotechPayInvoice,
    val payCurrencies: List<String>,
    val payBankDetails: List<String>,
    val maxCurrencyChars: Int
) {
    val payBanks by lazy { (payCurrencies.map{it.substring(0, maxCurrencyChars)} zip payBankDetails).toMap() }
}

class Config(val conf: Config = ConfigFactory.parseFile(File("application.conf")).withFallback(ConfigFactory.load())) {

    //val  slf4jLogger = LoggerFactory.getLogger(InprotechCreateInvoiceChkJob::class.java)

    // ----------------------------- BT SERVER -----------------------
    private fun loadBtServerConfig(): BtServer {
        slf4jLogger.info("BtServer config load")
        val btServerConfPrefix = "com.jenrise.bt.btserver"
        return BtServer(
            id = conf.getString("$btServerConfPrefix.id"),
            host = conf.getString("$btServerConfPrefix.host"),
            port = conf.getInt("$btServerConfPrefix.port"),
            protocol = conf.getString("$btServerConfPrefix.protocol"),
            user = conf.getString("$btServerConfPrefix.user"),
            password = conf.getString("$btServerConfPrefix.password")
        )
    }

    // ----------------------------- SQL SERVER -----------------------
    private fun loadSqlServerConfig(): SqlServer {
        slf4jLogger.info("SqlServer config load")
        val sqlServerConfPrefix = "com.jenrise.bt.sqlserver"
        return SqlServer(
            ip = conf.getString("${sqlServerConfPrefix}.ip"),
            database = conf.getString("${sqlServerConfPrefix}.database"),
            user = conf.getString("${sqlServerConfPrefix}.user"),
            password = conf.getString("${sqlServerConfPrefix}.password"),
            demo = conf.getBoolean("${sqlServerConfPrefix}.demo")
        )
    }

    // ----------------------------- BT CREATE INVOICE URLS -----------------------
    private fun loadBtCreateInvoiceUrlConfig(baseUri: String, system: String, domain: String): BtCreateInvoiceUrls {
        slf4jLogger.info("BtCreateInvoiceUrl config load")
        val btCreateInvoiceUrlPrefix = "com.jenrise.bt.remoteurls.createInvoice"
        return BtCreateInvoiceUrls(
            chkUnpublisheBills = baseUri + "/" + conf.getString("$btCreateInvoiceUrlPrefix.chkUnpublisheBills") + system + "/" + domain + "/",
            markChkAsSuccess = baseUri + "/" + conf.getString("$btCreateInvoiceUrlPrefix.markChkAsSuccess") + system,
            markChkAsError = baseUri + "/" + conf.getString("$btCreateInvoiceUrlPrefix.markChkAsError") + system,

            getVendorCheckBills = baseUri + "/" + conf.getString("$btCreateInvoiceUrlPrefix.getVendorCheckBills") + system + "/" + domain + "/",
            storeVendorCheck = baseUri + "/" + conf.getString("$btCreateInvoiceUrlPrefix.storeVendorCheck") + system,

            getUnpublishedBills = baseUri + "/" + conf.getString("$btCreateInvoiceUrlPrefix.getUnpublishedBills") + system + "/" + domain + "/",
            markBillAsPublished = baseUri + "/" + conf.getString("$btCreateInvoiceUrlPrefix.markBillAsPublished") + system,
            markErrorWhilePublishing = baseUri + "/" + conf.getString("$btCreateInvoiceUrlPrefix.markErrorWhilePublishing") + system
        )
    }

    // ----------------------------- BT PAY INVOICE URLS -----------------------
    private fun loadBtPayInvoiceUrlConfig(baseUri: String, system: String, domain: String): BtPayInvoiceUrls {
        slf4jLogger.info("BtPayInvoiceUrl config load")
        val btPayInvoiceUrlPrefix = "com.jenrise.bt.remoteurls.payInvoice"
        return BtPayInvoiceUrls(
            getUnpublishedBills = baseUri + "/" + conf.getString("$btPayInvoiceUrlPrefix.getUnpublishedBills") + system + "/" + domain + "/",
            markBillAsPublished = baseUri + "/" + conf.getString("$btPayInvoiceUrlPrefix.markBillAsPublished") + system,
            markErrorWhilePublishing = baseUri + "/" + conf.getString("$btPayInvoiceUrlPrefix.markErrorWhilePublishing") + system
        )
    }

    // ----------------------------- BT CLIENT SETTINGS -----------------------
    private fun loadSettingsConfig(): Settings {
        slf4jLogger.info("Settings config load")
        val settingsConfigPrefix = "com.jenrise.bt.settings"
        return Settings(
            domain = conf.getString("$settingsConfigPrefix.domain"),
            system = conf.getString("$settingsConfigPrefix.system"),
            vendorNameFind = conf.getStringList("$settingsConfigPrefix.vendorCheck.substitutes.find"),
            vendorNameReplace = conf.getStringList("$settingsConfigPrefix.vendorCheck.substitutes.replace"),
            runEverySeconds = conf.getInt("$settingsConfigPrefix.runEverySeconds"),
            maxCurrencyChars = conf.getInt("$settingsConfigPrefix.currency.code.maxChars"),
            currencyFind = conf.getStringList("$settingsConfigPrefix.currency.code.substitutes.find"),
            currencyReplace = conf.getStringList("$settingsConfigPrefix.currency.code.substitutes.replace")
        )
    }

    // ----------------------------- BT CASE OWNER INVOICE URLS -----------------------
    private fun loadBtCaseOwnerUrl(baseUri: String, system: String, domain:String): BtDisbSepUrls {
        slf4jLogger.info("CaseOwnerUrl config load")
        val btCaseOwnerPrefix = "com.jenrise.bt.remoteurls.caseOwner"
        return if (!conf.getString("$btCaseOwnerPrefix.fetch").empty() && !conf.getString("$btCaseOwnerPrefix.callback").empty()) {
                BtDisbSepUrls(
                    fetch = baseUri + "/" + conf.getString("$btCaseOwnerPrefix.fetch") + system+ "/" + domain + "/",
                    callback = baseUri + "/" + conf.getString("$btCaseOwnerPrefix.callback")
                )
            } else {
            BtDisbSepUrls(
                    fetch = "",
                    callback = ""
                )
            }
    }

    // ----------------------------- BT CASE OWNER INVOICE URLS -----------------------
    private fun loadBtDisbSepUrl(baseUri: String, system: String, domain:String): BtDisbSepUrls {
        slf4jLogger.info("DisbSep config load")
        val btDispSepCheck = "com.jenrise.bt.remoteurls.disSepCheck"
        return if (!conf.getString("$btDispSepCheck.fetch").empty() && !conf.getString("$btDispSepCheck.callback").empty()) {
            BtDisbSepUrls(
                    fetch = baseUri + "/" + conf.getString("$btDispSepCheck.fetch") + system+ "/" + domain + "/",
                    callback = baseUri + "/" + conf.getString("$btDispSepCheck.callback")
            )
        } else {
            BtDisbSepUrls(
                    fetch = "",
                    callback = ""
            )
        }
    }

    // ----------------------------- INPROTECH CREATE MASTER -----------------------
    private fun loadInprotechCreateInvoiceMaster(): InprotechCreateInvoice {
        slf4jLogger.info("Inprotech create invoice master load")
        val inprotechConfigPrefix = "com.jenrise.bt.settings.inprotech.createInvoice"
        return InprotechCreateInvoice.master(
            taxTreatment = conf.getInt("$inprotechConfigPrefix.taxTreatment"),
            taxCode = conf.getString("$inprotechConfigPrefix.taxCode"),
            entityCode = conf.getString("$inprotechConfigPrefix.entityCode"),
            profitCentreCode = conf.getString("$inprotechConfigPrefix.profitCentreCode"),
            expenseAccount = conf.getInt("$inprotechConfigPrefix.expenseAccount"),
            paymentTermCode = conf.getInt("$inprotechConfigPrefix.paymentTermCode"),
            servWipCode = conf.getString("$inprotechConfigPrefix.servWipCode"),
            disbWipCode = conf.getString("$inprotechConfigPrefix.disbWipCode"),
            marginCode = conf.getInt("$inprotechConfigPrefix.marginCode"),
            publishHomExchgRate = conf.getBoolean("$inprotechConfigPrefix.exchangeRate.publish.homeCurrRate"),
            publishNonHomExchgRate = conf.getBoolean("$inprotechConfigPrefix.exchangeRate.publish.nonHomeCurrRate"),
            whenExchRateNotFoundUse = when (conf.getString("$inprotechConfigPrefix.exchangeRate.notFoundUse")) {
                "BUYRATE" -> 0
                "BANKRATE" -> 1
                else -> 0
            },
            config = this
        )
    }

    // ----------------------------- INPROTECH PAY MASTER -----------------------
    private fun loadInprotechPayInvoiceMaster(): InprotechPayInvoice {
        slf4jLogger.info("Inprotech pay invoice master load")
        val inprotechConfigPrefix = "com.jenrise.bt.settings.inprotech.payInvoice"
        return InprotechPayInvoice.master(
            bankNameNo = conf.getString("$inprotechConfigPrefix.bankNameNo"),
            bankAccountId = conf.getString("$inprotechConfigPrefix.bankAccountId"),
            entityCode = conf.getString("$inprotechConfigPrefix.entityCode"),
            publishHomExchgRate = conf.getBoolean("$inprotechConfigPrefix.exchangeRate.publish.homeCurrRate"),
            publishNonHomExchgRate = conf.getBoolean("$inprotechConfigPrefix.exchangeRate.publish.nonHomeCurrRate"),
            whenExchRateNotFoundUse = when (conf.getString("$inprotechConfigPrefix.exchangeRate.notFoundUse")) {
                "BUYRATE" -> 0
                "BANKRATE" -> 1
                else -> 0
            },
            config = this
        )
    }

    val project = conf.getString("com.jenrise.bt.project.name")
    val version = conf.getString("com.jenrise.bt.project.revision")
    val btServer = loadBtServerConfig()
    val sqlServer = loadSqlServerConfig()
    var settings = loadSettingsConfig()
    val btCreateInvoiceInvoiceUrls = loadBtCreateInvoiceUrlConfig(btServer.baseuri, settings.system, settings.domain)
    val btPayInvoiceUrls = loadBtPayInvoiceUrlConfig(btServer.baseuri, settings.system,settings.domain)
    val btCaseOwnerUrls = loadBtCaseOwnerUrl(btServer.baseuri, settings.system,settings.domain)
    val btDisbSepUrls = loadBtDisbSepUrl(btServer.baseuri, settings.system,settings.domain)
    private val inprotechConfigPrefix = "com.jenrise.bt.settings.inprotech"
    val inprotechConfig = InprotechConfig(
        login = conf.getString("$inprotechConfigPrefix.login"),
        homeCurrency = conf.getString("$inprotechConfigPrefix.homeCurrency"),
        payCurrencies = conf.getStringList("$inprotechConfigPrefix.payInvoice.currencies"),
        payBankDetails = conf.getStringList("$inprotechConfigPrefix.payInvoice.bankDetails"),
        createInvoiceMaster = loadInprotechCreateInvoiceMaster(),
        payInvoiceMaster = loadInprotechPayInvoiceMaster(),
        maxCurrencyChars = settings.maxCurrencyChars
    )



    fun validate() {
        slf4jLogger.info("Validations performed")
        Perform `empty check on` project `on failure show` "Project name cannot be empty"
        Perform `empty check on` version `on failure show` "Version cannot be empty"

        Perform `empty check on` btServer.id `on failure show` "BtServer Id cannot be empty"
        Perform `empty check on` btServer.host `on failure show` "BtServer id cannot be empty"
        Perform `empty check on` btServer.port `on failure show` "BtServer host cannot be empty"
        Perform `empty check on` btServer.protocol `on failure show` "BtServer protocol cannot be empty"
        Perform `empty check on` btServer.user `on failure show` "BtServer user cannot be empty"
        Perform `empty check on` btServer.password `on failure show` "BtServer password cannot be empty"

        Perform `empty check on` sqlServer.ip `on failure show` "SqlServer ip cannot be empty"
        Perform `empty check on` sqlServer.database `on failure show` "SqlServer database cannot be empty"
        Perform `empty check on` sqlServer.user `on failure show` "SqlServer user cannot be empty"
        Perform `empty check on` sqlServer.password `on failure show` "SqlServer password cannot be empty"
        Perform `empty check on` sqlServer.demo `on failure show` "SqlServer demo cannot be empty"

        Perform `empty check on` settings.domain `on failure show` "Domain cannot be empty"
        Perform `empty check on` settings.system `on failure show` "System cannot be empty"
        Perform `empty check on` settings.vendorNameFind `on failure show` "Vendor Name(Find) database cannot be empty"
        Perform `empty check on` settings.vendorNameReplace `on failure show` "Vendor Name(Replace) database cannot be empty"
        Perform `empty check on` settings.runEverySeconds `on failure show` "Run every second cannot be empty"
        Perform `empty check on` settings.maxCurrencyChars `on failure show` "Max currency character cannot be empty"
        Perform `empty check on` settings.currencyFind `on failure show` "Currency find cannot be empty"
        Perform `empty check on` settings.currencyReplace `on failure show` "Currency replace cannot be empty"

        Perform `empty check on` btCreateInvoiceInvoiceUrls.chkUnpublisheBills `on failure show` "Create invoice check upublished urls cannot be empty"
        Perform `empty check on` btCreateInvoiceInvoiceUrls.markChkAsSuccess `on failure show` "Create invoice mark check as success cannot be empty"
        Perform `empty check on` btCreateInvoiceInvoiceUrls.markChkAsError `on failure show` "Create invoice mark check as error cannot be empty"
        Perform `empty check on` btCreateInvoiceInvoiceUrls.getVendorCheckBills `on failure show` "Create invoice get vendor check cannot be empty"
        Perform `empty check on` btCreateInvoiceInvoiceUrls.storeVendorCheck `on failure show` "Create invoice store vendor check cannot be empty"
        Perform `empty check on` btCreateInvoiceInvoiceUrls.getUnpublishedBills `on failure show` "Create invoice get unpublished urls cannot be empty"
        Perform `empty check on` btCreateInvoiceInvoiceUrls.markBillAsPublished `on failure show` "Create invoice mark unpublished urls as success cannot be empty"
        Perform `empty check on` btCreateInvoiceInvoiceUrls.markErrorWhilePublishing `on failure show` "Create invoice mark unpublished urls as erro cannot be empty"

        Perform `empty check on` btPayInvoiceUrls.getUnpublishedBills `on failure show` "Pay invoice get unpublished urls cannot be empty"
        Perform `empty check on` btPayInvoiceUrls.markBillAsPublished `on failure show` "Pay invoice mark bills as published cannot be empty"
        Perform `empty check on` btPayInvoiceUrls.markErrorWhilePublishing `on failure show` "Pay invoice mark error while publishing cannot be empty"

        //Perform `empty check on` btCaseOwnerUrls.fetch `on failure show` "Case owner fetch urls cannot be empty"
        //Perform `empty check on` btCaseOwnerUrls.callback `on failure show` "Case owner callback url cannot be empty"

        Perform `empty check on` inprotechConfig.login `on failure show` "Inprotech login cannot be empty"
        Perform `empty check on` inprotechConfig.homeCurrency `on failure show` "Inprotech home currency cannot be empty"
        Perform `empty check on` inprotechConfig.payCurrencies `on failure show` "Inprotech pay currencies cannot be empty"
        Perform `empty check on` inprotechConfig.payBankDetails `on failure show` "Inprotech pay  bank details cannot be empty"

        Perform `empty check on` inprotechConfig.createInvoiceMaster.taxTreatment `on failure show`             "Create invoice master: tax_treatment cannot be empty"
        Perform `empty check on` inprotechConfig.createInvoiceMaster.taxCode `on failure show`                  "Create invoice master: tax_code cannot be empty"
        Perform `empty check on` inprotechConfig.createInvoiceMaster.entityCode `on failure show`               "Create invoice master: entity_code cannot be empty"
        Perform `empty check on` inprotechConfig.createInvoiceMaster.profitCentreCode `on failure show`         "Create invoice master: profit_centre_code cannot be empty"
        Perform `empty check on` inprotechConfig.createInvoiceMaster.expenseAccount `on failure show`           "Create invoice master: expense_account cannot be empty"
        Perform `empty check on` inprotechConfig.createInvoiceMaster.paymentTermCode `on failure show`          "Create invoice master: payment_term_code cannot be empty"
        Perform `empty check on` inprotechConfig.createInvoiceMaster.servWipCode `on failure show`              "Create invoice master: service_wip_code cannot be empty"
        Perform `empty check on` inprotechConfig.createInvoiceMaster.disbWipCode `on failure show`              "Create invoice master: disbursement_wip_code cannot be empty"
        Perform `empty check on` inprotechConfig.createInvoiceMaster.marginCode `on failure show`               "Create invoice margin: code cannot be empty"
        Perform `empty check on` inprotechConfig.createInvoiceMaster.publishHomExchgRate `on failure show`      "Create invoice master: publish_home_exchange_rate cannot be empty"
        Perform `empty check on` inprotechConfig.createInvoiceMaster.publishNonHomExchgRate `on failure show`   "Create invoice master: publish_non_home_exchange_rate cannot be empty"
        Perform `empty check on` inprotechConfig.createInvoiceMaster.whenExchRateNotFoundUse `on failure show`  "Create invoice master: when_exchange_rate_not_found cannot be empty"

        Perform `empty check on` inprotechConfig.payInvoiceMaster.bankNameNo `on failure show`              "Pay invoice master: bank_name_number cannot be empty"
        Perform `empty check on` inprotechConfig.payInvoiceMaster.bankAccountId `on failure show`           "Pay invoice master: bank_account_id cannot be empty"
        Perform `empty check on` inprotechConfig.payInvoiceMaster.entityCode `on failure show`              "Pay invoice master: entity_code cannot be empty"
        Perform `empty check on` inprotechConfig.payInvoiceMaster.publishHomExchgRate `on failure show`     "Pay invoice master: publish_home_exchange_rate cannot be empty"
        Perform `empty check on` inprotechConfig.payInvoiceMaster.publishNonHomExchgRate `on failure show`  "Pay invoice master: publish_non_home_exchange_rate cannot be empty"
        Perform `empty check on` inprotechConfig.payInvoiceMaster.whenExchRateNotFoundUse `on failure show` "Pay invoice master: when_exchange_rate_not_found_use cannot be empty"

    }

    companion object {
        private val slf4jLogger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass())
    }
}


