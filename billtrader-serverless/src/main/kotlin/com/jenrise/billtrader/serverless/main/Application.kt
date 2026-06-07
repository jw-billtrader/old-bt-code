package com.jenrise.billtrader.serverless.main

import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import org.slf4j.LoggerFactory
import java.lang.invoke.MethodHandles

fun main(args: Array<String>) {
    updateInbox();
}

fun domainsWithCreateInvoicePublishEnabled(): List<Domain> = UserDomain.select{
    UserDomain.publishCreateInvoice.eq(true)
}.map {
    Domain(
        id = it[UserDomain.id],
        domain = it[UserDomain.domain],
        publishCreateInvoice = it[UserDomain.publishCreateInvoice],
        needsDisbSep = it[UserDomain.needsDisbSep]
    )
}

fun localValidAdminInboxRecords() = ReceiptBankLoad.select{
    ReceiptBankLoad.receiptBankLoadStatus.like("%LOCAL_VALID%")// or
    //(
        //        ReceiptBankLoad.receiptBankLoadStatus.like("%DISB_SEP_CHECK_SUCCESS%")  and ReceiptBankLoad.needsDisbSep.eq("N" )
        //)

}.filter {!it[ReceiptBankLoad.payerReference]?.isNullOrEmpty() }
.filter {!it[ReceiptBankLoad.payerReference]?.isNullOrBlank() }


fun updateInbox() {
    val log = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    log.info("Begin")

    val database = Database.connect(
        url=Settings.db_url,
        driver = "com.mysql.cj.jdbc.Driver",
        user = Settings.db_user,
        password = Settings.db_password
    )
    val readOnly = Settings.db_readonly

    transaction {

        val domainsWithPublishInvoice:List<Domain> = domainsWithCreateInvoicePublishEnabled()
        val validInboxRecords = localValidAdminInboxRecords()

        val domainsWithPublishInvoiceAndDisbSep = domainsWithPublishInvoice.filter {
            it.needsDisbSep != null && it.needsDisbSep == "Y"
        }.map {
            it.domain
        }

        val validInboxRecordsThatMayHaveDisbSep = validInboxRecords.filter {
            domainsWithPublishInvoiceAndDisbSep.contains(it[ReceiptBankLoad.invoiceOwner])
        }

        // There are three possibilities  for validInboxRecordsThatMayHaveDisbSep
        // Y => Already fetched from remote system and the record requires separation
        // N => Already fetched from remote system and the record requires no separation
        // E => Already fetched from remote system but has some error.
        // P => Not fetched yet

        val idsThatNeedsDisbSepToBeFetched = validInboxRecordsThatMayHaveDisbSep.filter{
            it[ReceiptBankLoad.needsDisbSep] != null &&  it[ReceiptBankLoad.needsDisbSep] == "P"
        } .map {
            it[ReceiptBankLoad.id]
        }

        //--------------------

        val domainsWithPublishInvoiceAndNoDisbSep = domainsWithPublishInvoice.filter {
            (it.needsDisbSep != null && it.needsDisbSep == "N") || it.needsDisbSep == null
        }.map {
            it.domain
        }

        val validInboxRecordsThatNeedsNoDisbSep = validInboxRecords.filter {
            domainsWithPublishInvoiceAndNoDisbSep.contains(it[ReceiptBankLoad.invoiceOwner])
        }
        //---------------------

        val idsThatNeedsRemoteAnalysis = validInboxRecordsThatMayHaveDisbSep.filter{
            (it[ReceiptBankLoad.needsDisbSep] == "Y" && it[ReceiptBankLoad.disbursements] > 0)
                    || it[ReceiptBankLoad.needsDisbSep] == "N"
        } .map {
            it[ReceiptBankLoad.id]
        } + validInboxRecordsThatNeedsNoDisbSep.map{ it[ReceiptBankLoad.id] }


        log.info(
            if (idsThatNeedsDisbSepToBeFetched.isEmpty())
                "No records for disbursed separation"
            else
                "Disbursement check required for ${idsThatNeedsDisbSepToBeFetched.joinToString(",")}"
        )

        log.info(
            if (idsThatNeedsRemoteAnalysis.isEmpty())
                "No records for remote analysis"
            else
                "Remote analysis required for ${idsThatNeedsRemoteAnalysis.joinToString(",")}"
        )

        if (!readOnly){
            if (!idsThatNeedsDisbSepToBeFetched.isEmpty()) {
                ReceiptBankLoad.update({ ReceiptBankLoad.id inList idsThatNeedsDisbSepToBeFetched }) {
                    it[receiptBankLoadStatus] = "PENDING_REMOTE"
                    it[integrationStatus] = "READY_FOR_DISB_SEP_CHECK"
                    it[integrationText] = "\"Disbursement separation check\" request submitted. Refresh this page to check status."
                }
            }
            if (!idsThatNeedsRemoteAnalysis.isEmpty()) {
                ReceiptBankLoad.update({ ReceiptBankLoad.id inList idsThatNeedsRemoteAnalysis }) {
                    it[receiptBankLoadStatus] = "PENDING_REMOTE"
                    it[integrationStatus] = "READY_FOR_ANALYSIS"
                    it[integrationText] = "\"Remote validation check\" request submitted. Refresh this page go check status."
                }
            }
        } else {
            log.info("No records to update as readonly flag is set to true")
        }
    }

    log.info("End")

}

object ReceiptBankLoad : Table("receiptbankload"){
    val id: Column<Int> = integer("id").autoIncrement().primaryKey()
    val payerReference:Column<String> = varchar("payerReference", 1024)
    val invoiceNumber:Column<String> = varchar("invoiceNumber", 64)
    val receiptBankId:Column<String> = varchar("receiptBankId", 256)
    val invoiceOwner:Column<String> = varchar("invoiceOwner", 256)
    val receiptBankLoadStatus:Column<String> = varchar("receiptBankLoadStatus", 256)
    val integrationText:Column<String> = varchar("integrationText", 4096)
    val integrationStatus:Column<String> = varchar("integrationStatus", 32)
    val needsDisbSep:Column<String> = varchar("needsDisbSep", 1)
    val disbursements:Column<Double> = double("disbursements")
}

object UserDomain:Table("userdomain"){
    val id: Column<Int> = integer("id").autoIncrement().primaryKey()
    val domain:Column<String> = varchar("domain", 256)
    val publishCreateInvoice:Column<Boolean> = bool("publishCreateInvoice")
    val needsDisbSep:Column<String> = varchar("needsDisbSep", 1)
}

data class Domain(
    val id:Int,
    val domain:String,
    val publishCreateInvoice:Boolean,
    val needsDisbSep:String?
)