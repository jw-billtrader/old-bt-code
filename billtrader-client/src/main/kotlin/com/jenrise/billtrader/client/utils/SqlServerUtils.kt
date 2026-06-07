package com.jenrise.billtrader.client.utils

import com.jenrise.billtrader.client.config.Config
import com.jenrise.billtrader.client.model.InprotechCreateInvoice
import com.jenrise.billtrader.client.model.InprotechPayInvoice
import com.jenrise.billtrader.client.model.Workflow
import org.slf4j.LoggerFactory
import java.math.RoundingMode
import java.sql.*
import java.sql.Date
import java.time.ZoneId
import java.util.*


data class SqlServerUtils(val demo: Boolean = false, val config: Config = Config()) {

    private var conn: Connection? = null
    var sql: String = ""
    var exception = false

    private val slf4jLogger = LoggerFactory.getLogger(SqlServerUtils::class.java)

    fun connect(connectionString: String, username: String, password: String): SqlServerUtils {
        try {
            slf4jLogger.debug("Establishing connections to sql server ")
            slf4jLogger.debug(username)
            slf4jLogger.debug(password)
            if (!demo) {
                Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver")
                conn = DriverManager.getConnection(connectionString, username, password)
            } else {
                slf4jLogger.info("Running in DEMO MODE: Connected to $connectionString")
            }
            slf4jLogger.info("Connected to $connectionString")
            exception = false
        } catch (ex: Exception) {
            logException(ex)
            exception = true
        }
        return this
    }

    /*
       @pbDEBUGFLAG	 		TINYINT = 0,
       @psVENDORCODE			NVARCHAR(20),	-- Creditor/Supplier name code
       @psINVOICENO			NVARCHAR(20),	-- Document Ref/Invoice number
       @pdtINVOICEDATE			DATETIME,		-- Item date
       @pdSERVAMOUNT			DECIMAL(11,2),	-- Invoice Service Charge Amount
       @pdDISBAMOUNT			DECIMAL(11,2),	-- Invoice Disbursement Amount
       @psCURRENCY				NVARCHAR(3),	-- Invoice Currency
       @pdEXCHRATE				DECIMAL(14,12),	-- Exchange Rate
       @pbEXCHRTFLAG           TINYINT = 0,    -- Exchange Rate flag, 0 - BuyRate; 1 - BankRate
       @psMATTERNO				NVARCHAR(30),	-- IRN/Case No
       @pnTAXTREATMENT			INT,			-- Tax Treatment Code
       @psTAXCODE				NVARCHAR(3),	-- Tax Code
       @psENTITYCODE			NVARCHAR(20),	-- Entity name code
       @psPROFITCENTRECODE		NVARCHAR(8),	-- Profit Centre code
       @pnEXPENSEACCOUNT		NVARCHAR(60),	-- Expense Account Code
       @psPAYMENTTERMCODE		INT,			-- The Payment Term associate with the item
       @psSERVWIPCODE			NVARCHAR(6),	-- Service Charge WIP code
       @psDISBWIPCODE			NVARCHAR(6),	-- Disbursement Costs WIP code
       @psMarginCode			INT,			-- Margin Code, Internal Key to the Margin record
       @sLOGINID				NVARCHAR(50)	-- Login used to access the Inprotech system to post transactions.
    */
    fun callInProtechCreateInvoiceStoredProc(item: InprotechCreateInvoice): Int {
        var output = -99
        if (exception) {
            return output
        }
        try {
            slf4jLogger.info("Sending {}", item.toString())
            storedProc("_rr_AP_INVOICE_API", 20, true)
            slf4jLogger.info("Calling {}", sql)
            item.invoiceDate?.let {
                slf4jLogger.info(it.toString())
            } ?: throw Exception("Required field is missing")

            if (demo) {
                slf4jLogger.info("Running in DEMO MODE: Returned 0 from fake sql call")
                return 0
            }

            val stmt = statement(sql)
            with(stmt) {
                setString(1, null)
                setInt(2, item.debugFlag)
                setString(3, item.vendorId)
                setString(4, item.invoiceNo)
                setDate(5, getSqlDate(item.invoiceDate!!))
                setBigDecimal(6, item.service)
                setBigDecimal(7, item.disbursements)
                setString(8, item.currency)
                setBigDecimal(9, item.exchangeRate)
                setInt(10, item.whenExchRateNotFoundUse!!)
                setString(11, item.matterNumber)
                setInt(12, item.taxTreatment!!)
                setString(13, item.taxCode)
                setString(14, item.entityCode)
                setString(15, item.profitCentreCode)
                setInt(16, item.expenseAccount!!)
                setInt(17, item.paymentTermCode!!)
                setString(18, item.servWipCode)
                setString(19, item.disbWipCode)
                setInt(20, item.marginCode!!)
                setString(21, config.inprotechConfig.login)
            }
            stmt.registerOutParameter(1, Types.INTEGER)
            stmt.execute()
            output = stmt.getInt(1)
        } catch (ex: Exception) {
            ex.printStackTrace()
        }

        return output
    }

    fun callInProtechCreateInvoiceChkStoredProc(item: InprotechCreateInvoice): Int {
        var output = -99
        if (exception) {
            return output
        }

        slf4jLogger.info("Sending {}", item.toString())
        storedProc("_rr_AP_INVOICE_CHK_API", 20, true)
        slf4jLogger.info("Calling $sql")

        if (demo) {
            slf4jLogger.info("Running in DEMO MODE: Returned 0 from fake sql call")
            return 0
        }
        try {
            val stmt = statement(sql)
            with(stmt) {
                setString(1, null)
                setInt(2, item.debugFlag)
                setString(3, item.vendorId)
                setString(4, item.invoiceNo)
                setDate(5, getSqlDate(item.invoiceDate!!))
                setBigDecimal(6, item.service)
                setBigDecimal(7, item.disbursements)
                setString(8, item.currency)
                setBigDecimal(9, item.exchangeRate)
                setInt(10, item.whenExchRateNotFoundUse!!)
                setString(11, item.matterNumber)
                setInt(12, item.taxTreatment!!)
                setString(13, item.taxCode)
                setString(14, item.entityCode)
                setString(15, item.profitCentreCode)
                setInt(16, item.expenseAccount!!)
                setInt(17, item.paymentTermCode!!)
                setString(18, item.servWipCode)
                setString(19, item.disbWipCode)
                setInt(20, item.marginCode!!)
                setString(21, config.inprotechConfig.login)
            }
            stmt.registerOutParameter(1, Types.INTEGER)

            slf4jLogger.info(
                    "@pbDEBUGFLAG = "+item.debugFlag.toString()+",\n" +
                    "@psVENDORCODE = '"+item.vendorId+"',\n" +
                    "@psINVOICENO = '"+item.invoiceNo+"',\n" +
                    "@pdtINVOICEDATE = '"+item.invoiceDate!!+"',\n" +
                    "@pdSERVAMOUNT = "+item.service+",\n" +
                    "@pdDISBAMOUNT = "+item.disbursements+",\n" +
                    "@psCURRENCY = '"+item.currency+"',\n" +
                    "@pdEXCHRATE = "+item.exchangeRate+",\n" +
                    "@pbEXCHRTFLAG = "+item.whenExchRateNotFoundUse!!+",\n" +
                    "@psMATTERNO = '"+item.matterNumber+"',\n" +
                    "@pnTAXTREATMENT = "+item.taxTreatment!!+",\n" +
                    "@psTAXCODE = "+item.taxCode+",\n" +
                    "@psENTITYCODE = '"+item.entityCode+"',\n" +
                    "@psPROFITCENTRECODE = '"+item.profitCentreCode+"',\n" +
                    "@pnEXPENSEACCOUNT = "+item.expenseAccount!!+",\n" +
                    "@psPAYMENTTERMCODE = "+item.paymentTermCode!!+",\n" +
                    "@psSERVWIPCODE = '"+item.servWipCode +"',\n" +
                    "@psDISBWIPCODE = '"+ item.disbWipCode +"',\n" +
                    "@psMarginCode = "+item.marginCode!!+",\n" +
                    "@sLOGINID = '"+config.inprotechConfig.login+"'"
            )

            stmt.execute()
            output = stmt.getInt(1)
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
        return output
    }


    fun callInProtechVendorChkStoredProc(item: InprotechCreateInvoice): String {
        var output = "ERROR"
        if (!exception) {
            try {
                storedProc("_rr_AP_VENDOR_CHK_API", 2, true)
                slf4jLogger.info("Sending {}", item.toString())
                slf4jLogger.info("Calling {}", sql)

                if (demo) {
                    slf4jLogger.info("Running in DEMO MODE: Returned 0 from fake sql call")
                    return "{\"searchedFor\" : \"Ernest Gutmann Yves Plasseraud SAS\",\"matches\" : [{\"name\":\"Ernest Gutmann Yves Plasseraud S.A.S.\",\"code\":\"221161\"}]}"
                }

                val stmt = statement(sql)
                with(stmt) {
                    registerOutParameter(1, Types.INTEGER)
                    setString(1, null)
                    setString(2, normalize(item.billerName))
                    setString(3, item.vendorId)
                }
                stmt.registerOutParameter(3, Types.VARCHAR)
                stmt.execute()
                output = stmt.getString(3)
            } catch (ex: Exception) {
                ex.printStackTrace()
            }

        }
        return output
    }

    /**
     *
     * @pbDEBUGFLAG            TINYINT = 0,
     * @psVENDORCODE            NVARCHAR(20),	-- Creditor/Supplier name code
     * @psINVOICENO            NVARCHAR(20),	-- Invoice number that is open for payment
     * @pdAMOUNT                DECIMAL(11,2),	-- Amount to be paid against the Invoice
     * @psCURRENCY                NVARCHAR(3),	-- Payment Currency
     * @pdEXCHRATE                DECIMAL(14,12),	-- Exchange Rate
     * @pbEXCHRTFLAG     TINYINT = 0,  -- Exchange Rate flag, 0 - BuyRate; 1 - BankRate
     * @pdtPaymentDate            DATETIME,		-- Payment Date
     * @psPaymentReference        NVARCHAR(100),	-- Payment Reference free text
     * @psPayFrom                NVARCHAR(6),	-- Bank Name No from which Payment is to be made
     * @psBankAcctNo            NVARCHAR(40),	-- Bank Account No from which Payment is to be made
     * @psEntityCode            NVARCHAR(20),	-- Entity Name Code. Internal Key to the applicable record.
     * @sLOGINID                NVARCHAR(50)	-- Login used to access the Inprotech system to post transactions.
     */

    fun callInprotechPaymentInvoiceStoredProc(item: InprotechPayInvoice): Int {
        var output = -99
        if (exception) {
            return output
        }
        try {
            slf4jLogger.info("Sending {}", item.toString())
            slf4jLogger.info("DebugFlag: {}",item.debugFlag)
            slf4jLogger.info("VendorId: {}",item.vendorId)
            slf4jLogger.info("InvoiceNo: {}",item.invoiceNo)
            slf4jLogger.info("PayerAmount: {}",item.payerAmount.setScale(2, RoundingMode.CEILING))
            slf4jLogger.info("Currency: {}",item.currency)
            slf4jLogger.info("ExchangeRate: {}",item.exchangeRate)
            slf4jLogger.info("WhenExchRateNotFoundUse!!: {}",item.whenExchRateNotFoundUse!!)
            slf4jLogger.info("PaymentDate: {}",getSqlDate(item.paymentDate!!))
            slf4jLogger.info("PaymentReference: {}", item.paymentReference)
            slf4jLogger.info("BankNameNo: {}", item.bankNameNo)
            slf4jLogger.info("BankAccountId: {}", item.bankAccountId)
            slf4jLogger.info("EntityCode: {}", item.entityCode)
            slf4jLogger.info("Login: {}", config.inprotechConfig.login)
            storedProc("_RR_AP_PAYMENT_API", 13, true)
            slf4jLogger.info("Calling {}", sql)

            if (demo) {
                slf4jLogger.info("Running in DEMO MODE: Returned 0 from fake sql call")
                return 0
            }

            val stmt = statement(sql)
            with(stmt) {
                setString(1, null)
                setInt(2, item.debugFlag)
                setString(3, item.vendorId)
                setString(4, item.invoiceNo)
                setBigDecimal(5, item.payerAmount)
                setString(6, item.currency)
                setBigDecimal(7, item.exchangeRate)
                setInt(8, item.whenExchRateNotFoundUse!!)
                setDate(9, getSqlDate(item.paymentDate!!))
                setString(10, item.paymentReference)
                setString(11, item.bankNameNo)
                setString(12, item.bankAccountId)
                setString(13, item.entityCode)
                setString(14, config.inprotechConfig.login)
            }
            stmt.registerOutParameter(1, Types.INTEGER)
            stmt.execute()
            output = stmt.getInt(1)
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
        return output
    }

    fun callAseanFlagCheckStoredProc(item: InprotechCreateInvoice): String {
        var output = "E" // Error
        if (exception) {
            return output
        }

        try {
            slf4jLogger.info("Sending {}", item.toString())
            storedProc("FBR_sp_billtrader_aseanflag", 2, false)
            slf4jLogger.info("Calling {}", sql)
            slf4jLogger.info("Looking up {}", item.matterNumber)

            if (demo) {
                slf4jLogger.info("Running in DEMO MODE: Returned 0 from fake sql call")
                return "N" // No Asean flag present
            }

            val stmt = conn!!.prepareCall(sql)
            with(stmt) {
                // REGISTER INPUT AND OUTPUT PARAMETER
                registerOutParameter(2, Types.VARCHAR)
                stmt.setString(1, item.matterNumber)
            }
            stmt.execute()
            output = stmt.getString(2)
        }catch (ex: Exception) {
            ex.printStackTrace()
        }
        return output
    }



    fun callCasedetail(item: Workflow): Workflow {
        val output = Workflow()
        val missing = "missing"
        if (exception) {
            return output
        }

        try {
            slf4jLogger.info("Sending {}", item.toString())
            storedProc("FBR_sp_billtrader_casedetail", 8, false)
            slf4jLogger.info("Calling {}", sql)
            slf4jLogger.info("Looking up {}", item.lookupRef)

            if (demo) {
                slf4jLogger.info("Running in DEMO MODE: Returned 0 from fake sql call")
                return Workflow()
            }

            val stmt = conn!!.prepareCall(sql)

            with(stmt) {
                // REGISTER INPUT AND OUTPUT PARAMETER
                registerOutParameter(2, Types.VARCHAR)
                registerOutParameter(3, Types.VARCHAR)
                registerOutParameter(4, Types.VARCHAR)
                registerOutParameter(5, Types.VARCHAR)
                registerOutParameter(6, Types.VARCHAR)
                registerOutParameter(7, Types.VARCHAR)
                registerOutParameter(8, Types.VARCHAR)
                stmt.setString(1, item.lookupRef)
            }
            stmt.execute()

            with(output) {
                // GET OUTPUT
                approverName = (stmt.getString(2))
                approverCode = (stmt.getString(3))
                approverEmail = (stmt.getString(4))
                contactName = (stmt.getString(5))
                contactCode = (stmt.getString(6))
                contactEmail = (stmt.getString(7))
                aseanFlag = (stmt.getString(8))

                val json = listOf(
                    """ "Approver name": "${approverName ?: missing}" """,
                    """ "Approver code": "${approverCode ?: missing}" """,
                    """ "Approver email": "${approverEmail ?: missing}" """,
                    """ "Contact name": "${contactName ?: missing}" """,
                    """ "Contact code": "${contactCode ?: missing}" """,
                    """ "Contact email": "${contactEmail ?: missing}" """,
                    """ "Asean flag": "${aseanFlag ?: missing}" """
                ).joinToString(",")
                integrationStatus = valid()
                integrationStatusMessage = json
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
            output.integrationStatusMessage = "Internal error - Check BT client"
            output.integrationStatus = false
        }
        return output

    }

    fun close(): SqlServerUtils {
        try {
            if (!demo) {
                conn?.close()
                slf4jLogger.info("Connection closed")
            } else {
                slf4jLogger.info("Running in DEMO Mode: Connection closed")
            }
        } catch (ex: Exception) {
            logException(ex)
        }
        return this
    }

    private fun statement(sql: String): CallableStatement =
        conn?.prepareCall(sql) ?: throw Exception("DB connection issues - contact client")

    private fun logException(ex: Exception) {
        exception = true
        slf4jLogger.error("Close error ${ex.message}")
    }

    fun storedProc(name: String, numberOfParams: Int, hasReturn: Boolean = false): SqlServerUtils {
        val params = List(numberOfParams, { "?" }).joinToString(",")
        val returns = if (hasReturn) " ? =" else ""
        sql = "{$returns call $name (${params}) }"
        return this
    }

    private fun normalize(input: String): String {
        val st = StringTokenizer(input, ", ()&+-`")
        var output = List<String>(st.countTokens()) {
            st.nextToken()
        }.take(3).joinToString(" ")

        with(config.settings.vendorNameSubstitute) {
            for (key in keys) {
                output = output.replace(key.toRegex(), get(key).toString())
            }
        }
        slf4jLogger.info("Normalized $input to $output.trim()")
        return output.trim()
    }

    private fun getSqlDate(date: java.util.Date): Date {
        val localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
        return Date.valueOf(localDate)
    }


}