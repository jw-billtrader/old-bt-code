-- noinspection SqlResolveForFile

SET QUOTED_IDENTIFIER OFF
GO
SET ANSI_NULLS ON
GO
-- ==================================================================
-- Author:		ADIL DASTUR
-- Create date: JUNE 24, 2017
-- Description:	API to post AP invoice payments to Inprotech from Bill Trader
-- Modifications:
-- Date			Who	Version	Description
-- ===========  ===	=======	===========
-- 24 Jun 2017	AED	1		Procedure created
-- 06 Jul 2017	AED	2		Added logic for posting to ControlTotal/LedgerJournalLine tables
--							as per discussion with Stephen
-- 10 Jul 2017	AED 3		Fix various test issues
-- 21 Feb 2018	DJP 4		Correct LEDGERJOURNALLINE Line3 (Bank) to use @dLOCALAMOUNT instead of @dINVOICELOCALBAL
-- 22 Mar 2018	DJP 5		Various corrections:
--					a) prevent payment currency different to bank account currency with new validation error=12
--					b) add new PAY, INV & BANK currrency variables to apply correct currency codes to Creditor, Bank & Cash tables
--					c) add new InvoiceForeignBal & DisectAmount variables to apply correct values to Creditor, Bank & Cash tables
-- 04 Apr 2018	DJP 6		Acceptance test correcitons for Cash Dissection foreign amount for AU$ payments and journal status
-- 11 Apr 2018	DJP 7		Various changes & corrections from acceptance testing:
--					a) derive the LOCALVALUE on CREDITORHISTORY from original invoice instead of using local payment amount
--					b) add new parameter for LOGINID
--					c) change Payment Date validation to allow dates within current period
-- 06 Jun 2018 JW Added new parameter pbEXCHRTFLAG to determine Buyrate/Bankrate for empty exchange rate.
-- 06 20200406 JW Changed Default Bank Account based on incoming currency.
-- ==================================================================
CREATE proc [dbo].[_RR_AP_PAYMENT_API](@pbDEBUGFLAG TINYINT = 0,
                                       @psVENDORCODE NVARCHAR(20), -- Creditor/Supplier name code
                                       @psINVOICENO NVARCHAR(20), -- Invoice number that is open for payment
                                       @pdAMOUNT DECIMAL(11, 2), -- Amount to be paid against the Invoice
                                       @psCURRENCY NVARCHAR(3), -- Payment Currency
                                       @pdEXCHRATE DECIMAL(14, 12), -- Exchange Rate
                                       @pbEXCHRTFLAG TINYINT = 0, -- Exchange Rate flag, 0 - BuyRate; 1 - BankRate
                                       @pdtPaymentDate DATETIME, -- Payment Date
                                       @psPaymentReference NVARCHAR(100), -- Payment Reference free text
                                       @psPayFrom NVARCHAR(6), -- Bank Name No from which Payment is to be made
                                       @psBankAcctNo NVARCHAR(40), -- Bank Account No from which Payment is to be made
                                       @psEntityCode NVARCHAR(20), -- Entity Name Code. Internal Key to the applicable record.
                                       @sLOGINID NVARCHAR(50) -- Login used to access the Inprotech system to post transactions.
)
AS
    SET NOCOUNT ON
    SET CONCAT_NULL_YIELDS_NULL OFF

DECLARE
    @nERRORCODE           INT,
    @nCOUNTCHECK          INT,
    @nTRANSNO             INT,
    @sSQLSTRING           NVARCHAR(4000),
    @nENTITYNO            INT,
    @nEMPLOYEENO          INT,
    @nPERIODID            INT,
    @dtPERIODSTARTDATE    DATETIME,
    @nVENDORNAMENO        INT,
    @sVENDORNAME          NVARCHAR(200),
    @nBANKSEQUENCENO      INT,
    @nITEMTRANSNO         INT,
    @nITEMSTATUS          INT,
    @sPAYCURRENCY         NVARCHAR(3),
    @sHOMECURRENCY        NVARCHAR(3),
    @sINVCURRENCY         NVARCHAR(3),
    @sBANKCURRENCY        NVARCHAR(3),
    @sUSERID              NVARCHAR(50),
    @nIDENTITYID          INT,
    @dLOCALAMOUNT         DECIMAL(11, 2),
    @nTRANSTYPE           INT,
    @nCRHISTLINENO        INT,
    @nCRHISTMCLASS        INT,
    @nCRHISTCOMMANDID     INT,
    @nBANKHISTLINENO      INT,
    @sBANKREFERENCE       NVARCHAR(100),
    @nCASHHISTLINENO      INT,
    @nLEDJOURNALLINENO    INT,
    @dINVOICELOCALBAL     DECIMAL(11, 2),
    @dINVOICELOCALVALUE   DECIMAL(11, 2),
    @dINVOICEFOREIGNBAL   DECIMAL(11, 2),
    @dINVOICEEXCHRATE     DECIMAL(8, 4),
    @dEXCHRATE            DECIMAL(8, 4),
    @dDISECTFOREIGNAMOUNT DECIMAL(11, 2),
    @dEXCHVARIANCE        DECIMAL(11, 2),
    @sJOURNALREF          NVARCHAR(100),
    @nDEFAULTAPACCOUNT    INT,
    @sAPPROFITCENTRE      NVARCHAR(8),
    @nDEFAULTBKACCOUNT    INT,
    @sBKPROFITCENTRE      NVARCHAR(8),
    @nDEFAULTEXACCOUNT    INT,
    @sEXPROFITCENTRE      NVARCHAR(8),
    @nPaymentRefNo        INT,
    @sPrefix              NVARCHAR(10),
    @ctreturnvalue        INT
    IF @pdEXCHRATE is null AND @pbEXCHRTFLAG = 0
        BEGIN
            set @pdEXCHRATE = (SELECT BUYRATE FROM CURRENCY WHERE CURRENCY = @psCURRENCY)
        END
    IF @pdEXCHRATE is null AND @pbEXCHRTFLAG = 1
        BEGIN
            set @pdEXCHRATE = (SELECT BANKRATE FROM CURRENCY WHERE CURRENCY = @psCURRENCY)
        END

-- INITIALISE VARIABLES
    SET @nERRORCODE = 0
    SET @nCOUNTCHECK = 0
    SET @nENTITYNO = (SELECT N.NAMENO
                      FROM NAME N
                               JOIN SPECIALNAME S ON S.NAMENO = N.NAMENO AND S.ENTITYFLAG = 1
                      WHERE N.NAMECODE = @psENTITYCODE)
    SET @sUSERID = SYSTEM_USER
    SET @nIDENTITYID = (SELECT IDENTITYID
                        FROM USERIDENTITY
                        WHERE LOGINID = @sLOGINID)
    SET @nEMPLOYEENO = (SELECT NAMENO
                        FROM USERIDENTITY
                        WHERE LOGINID = @sLOGINID)
    SET @nPERIODID = (SELECT [dbo].[fn_GetPostPeriod](CURRENT_TIMESTAMP, 8))
    SET @dtPERIODSTARTDATE = (SELECT STARTDATE
                              FROM (SELECT TOP 1 PERIODID, STARTDATE, ENDDATE, CLOSEDFOR
                                    FROM PERIOD
                                    WHERE POSTINGCOMMENCED IS NOT NULL
                                    ORDER BY POSTINGCOMMENCED DESC) AS OP) -- Currently open period
    SET @nVENDORNAMENO = (SELECT NAMENO
                          FROM NAME
                          WHERE NAMECODE = @psVENDORCODE
                            AND SUPPLIERFLAG = 1)
    SET @sVENDORNAME = (SELECT NAME
                        FROM NAME
                        WHERE NAMECODE = @psVENDORCODE
                          AND SUPPLIERFLAG = 1)
    SET @sHOMECURRENCY = (SELECT COLCHARACTER
                          FROM SITECONTROL
                          WHERE CONTROLID = 'CURRENCY')
    SET @dEXCHRATE = CASE WHEN LTRIM(RTRIM(@psCURRENCY)) = LTRIM(RTRIM(@sHOMECURRENCY)) THEN NULL ELSE @pdEXCHRATE END
    SET @sPAYCURRENCY = CASE
                            WHEN LTRIM(RTRIM(@psCURRENCY)) = LTRIM(RTRIM(@sHOMECURRENCY)) THEN NULL
                            ELSE LTRIM(RTRIM(@psCURRENCY)) END
    SET @sINVCURRENCY = (SELECT CURRENCY
                         from CREDITORITEM
                         where ACCTENTITYNO = @nENTITYNO
                           and ACCTCREDITORNO = @nVENDORNAMENO
                           and DOCUMENTREF = @psINVOICENO)
    SET @sBANKCURRENCY = (SELECT CURRENCY
                          FROM BANKACCOUNT
                          WHERE ACCOUNTOWNER = @nENTITYNO
                            and BANKNAMENO = @psPayFrom
                            and ACCOUNTNO = @psBankAcctNo
                            and CURRENCY <> LTRIM(RTRIM(@sHOMECURRENCY)))
    SET @dLOCALAMOUNT = CASE
                            WHEN LTRIM(RTRIM(@psCURRENCY)) = LTRIM(RTRIM(@sHOMECURRENCY)) THEN (@pdAMOUNT)
                            ELSE (@pdAMOUNT) / isnull(@pdEXCHRATE, 1) END
    SET @dDISECTFOREIGNAMOUNT =
            CASE WHEN LTRIM(RTRIM(@psCURRENCY)) = LTRIM(RTRIM(@sHOMECURRENCY)) THEN NULL ELSE @pdAMOUNT END
    SET @nITEMTRANSNO = (SELECT ITEMTRANSNO
                         from CREDITORITEM
                         where ACCTENTITYNO = @nENTITYNO
                           and ACCTCREDITORNO = @nVENDORNAMENO
                           and DOCUMENTREF = @psINVOICENO)
    SET @nITEMSTATUS = (SELECT 1
                        from CREDITORITEM
                        where ACCTENTITYNO = @nENTITYNO
                          and ACCTCREDITORNO = @nVENDORNAMENO
                          and DOCUMENTREF = @psINVOICENO
                          and LOCALBALANCE > { fn CONVERT(0.00, SQL_DECIMAL) })
    SET @dINVOICELOCALBAL = (SELECT LOCALBALANCE
                             from CREDITORITEM
                             where ACCTENTITYNO = @nENTITYNO
                               and ACCTCREDITORNO = @nVENDORNAMENO
                               and DOCUMENTREF = @psINVOICENO)
    SET @dINVOICELOCALVALUE = (SELECT LOCALVALUE
                               from CREDITORITEM
                               where ACCTENTITYNO = @nENTITYNO
                                 and ACCTCREDITORNO = @nVENDORNAMENO
                                 and DOCUMENTREF = @psINVOICENO)
    SET @dINVOICEFOREIGNBAL = (SELECT FOREIGNBALANCE
                               from CREDITORITEM
                               where ACCTENTITYNO = @nENTITYNO
                                 and ACCTCREDITORNO = @nVENDORNAMENO
                                 and DOCUMENTREF = @psINVOICENO)
    SET @dINVOICEEXCHRATE = (SELECT EXCHRATE
                             from CREDITORITEM
                             where ACCTENTITYNO = @nENTITYNO
                               and ACCTCREDITORNO = @nVENDORNAMENO
                               and DOCUMENTREF = @psINVOICENO)
    SET @dEXCHVARIANCE = @dINVOICELOCALBAL - @dLOCALAMOUNT
    SET @nBANKSEQUENCENO = (SELECT SEQUENCENO
                            FROM BANKACCOUNT
                            WHERE ACCOUNTOWNER = @nENTITYNO
                              and BANKNAMENO = @psPayFrom
                              and ACCOUNTNO = @psBankAcctNo)
    --SET @dBANKFOREIGNAMOUNT = CASE WHEN LTRIM(RTRIM(@sPAYCURRENCY)) = LTRIM(RTRIM(@sBANKCURRENCY)) THEN NULL ELSE @pdAMOUNT END
--SET @dBANKEXCHRATE = CASE WHEN LTRIM(RTRIM(@sPAYCURRENCY)) = LTRIM(RTRIM(@sBANKCURRENCY)) THEN NULL ELSE (@pdAMOUNT) /  END
    SET @nDEFAULTAPACCOUNT = (SELECT TOP 1 ACCOUNTID
                              FROM DEFAULTACCOUNT
                              WHERE ENTITYNO = @nENTITYNO /*AND PROFITCENTRECODE = @psPROFITCENTRECODE*/
                                AND CONTROLACCTYPEID = 8702)
    SET @sAPPROFITCENTRE = (SELECT TOP 1 PROFITCENTRECODE
                            FROM DEFAULTACCOUNT
                            WHERE ENTITYNO = @nENTITYNO /*AND PROFITCENTRECODE = @psPROFITCENTRECODE*/
                              AND CONTROLACCTYPEID = 8702)
    SET @nDEFAULTBKACCOUNT = (SELECT TOP 1 ACCOUNTID
                              FROM DEFAULTACCOUNT
                              WHERE ENTITYNO = @nENTITYNO /*AND PROFITCENTRECODE = @psPROFITCENTRECODE*/
                                AND CONTROLACCTYPEID = 8701)
    SET @sBKPROFITCENTRE = (SELECT TOP 1 PROFITCENTRECODE
                            FROM DEFAULTACCOUNT
                            WHERE ENTITYNO = @nENTITYNO /*AND PROFITCENTRECODE = @psPROFITCENTRECODE*/
                              AND CONTROLACCTYPEID = 8701)
    SET @nDEFAULTEXACCOUNT = (SELECT TOP 1 ACCOUNTID
                              FROM DEFAULTACCOUNT
                              WHERE ENTITYNO = @nENTITYNO /*AND PROFITCENTRECODE = @psPROFITCENTRECODE*/
                                AND CONTROLACCTYPEID = 8704)
    SET @sEXPROFITCENTRE = (SELECT TOP 1 PROFITCENTRECODE
                            FROM DEFAULTACCOUNT
                            WHERE ENTITYNO = @nENTITYNO /*AND PROFITCENTRECODE = @psPROFITCENTRECODE*/
                              AND CONTROLACCTYPEID = 8704)
    SET @nTRANSTYPE = 702
    SET @nCRHISTLINENO = 2
    SET @nCRHISTMCLASS = 2
    SET @nCRHISTCOMMANDID = 3

-- Set nDEFAULTBKACCOUNT based on currency

    IF @psCURRENCY = 'US'
        BEGIN
            SET @nDEFAULTBKACCOUNT = 478
        END
    IF @psCURRENCY = 'GB'
        BEGIN
            SET @nDEFAULTBKACCOUNT = 479
        END

-- Validation
    IF @nVENDORNAMENO IS NULL
        BEGIN
            SET @nERRORCODE = 1
        END
    IF @nITEMTRANSNO IS NULL
        BEGIN
            SET @nERRORCODE = 2
        END
    IF @nITEMSTATUS IS NULL
        BEGIN
            SET @nERRORCODE = 3
        END
    IF isdate(@pdtPaymentDate) = 0
        BEGIN
            SET @nERRORCODE = 4
        END
    IF @pdAMOUNT IS NULL
        BEGIN
            SET @nERRORCODE = 5
        END
    IF (SELECT CURRENCY
        FROM CURRENCY
        WHERE CURRENCY = @psCURRENCY) IS NULL
        BEGIN
            SET @nERRORCODE = 6
        END
    IF @pdEXCHRATE IS NULL
        BEGIN
            SET @nERRORCODE = 7
        END
    IF @nBANKSEQUENCENO IS NULL
        BEGIN
            SET @nERRORCODE = 8
        END
    IF @nENTITYNO IS NULL
        BEGIN
            SET @nERRORCODE = 9
        END
    IF @nEMPLOYEENO IS NULL
        BEGIN
            SET @nERRORCODE = 10
        END
    IF @sUSERID IS NULL
        BEGIN
            SET @nERRORCODE = 11
        END
    IF (SELECT CURRENCY
        FROM BANKACCOUNT
        WHERE ACCOUNTOWNER = @nENTITYNO
          and BANKNAMENO = @psPayFrom
          and ACCOUNTNO = @psBankAcctNo
          and CURRENCY = LTRIM(RTRIM(@psCURRENCY))) IS NULL
        BEGIN
            SET @nERRORCODE = 12
        END
    IF CAST(@pdtPaymentDate as Date) < @dtPERIODSTARTDATE or CAST(@pdtPaymentDate as Date) > CAST(getdate() as Date)
        BEGIN
            SET @nERRORCODE = 13
        END
    IF @nERRORCODE = 0
        BEGIN
            SET @sSQLSTRING = "UPDATE  LASTINTERNALCODE
            SET INTERNALSEQUENCE = INTERNALSEQUENCE + 1 WHERE TABLENAME = N'TRANSACTIONHEADER'"

            EXEC @nERRORCODE=SP_EXECUTESQL @sSQLSTRING

            IF @pbDEBUGFLAG = 1
                BEGIN
                    PRINT '*** LASTINTERNALCODE UPDATED ***'
                    PRINT @sSQLSTRING
                    SELECT @nERRORCODE AS ERRORCODE
                END
        END
    IF @nERRORCODE = 0
        BEGIN
            SET @sSQLSTRING = "SELECT @nTRANSNO = INTERNALSEQUENCE FROM LASTINTERNALCODE
			WHERE TABLENAME = N'TRANSACTIONHEADER'"

            EXEC @nERRORCODE=SP_EXECUTESQL @sSQLSTRING,
                             N'@nTRANSNO	INT	OUTPUT',
                             @nTRANSNO=@nTRANSNO OUTPUT
            IF @pbDEBUGFLAG = 1
                BEGIN
                    PRINT '*** GET THE TRANSNO FROM LASTINTERNALCODE TO BE USED ON THE TRANSACTIONHEADER ADDED ***'
                    PRINT @sSQLSTRING
                    SELECT @nTRANSNO AS TRANSNO, @nERRORCODE AS ERRORCODE
                END
        END
    IF @nERRORCODE = 0
        BEGIN
            exec @sBANKREFERENCE=ap_EFTPaymentRefNo NULL, NULL, NULL, NULL, NULL, NULL, @nENTITYNO, @psPayFrom,
                                 @nBANKSEQUENCENO

            SELECT @nPaymentRefNo = ISNULL(LASTPAYMENTREFNO, 0), @sPrefix = PAYMENTREFPREFIX
            FROM EFTDETAIL
            WHERE ACCOUNTOWNER = @nENTITYNO
              AND BANKNAMENO = @psPayFrom
              AND SEQUENCENO = @nBANKSEQUENCENO

            SET @sBANKREFERENCE = @sPrefix + CAST(
                    dbo.fn_GetPaddedString(CONVERT(nvarchar(18), @nPaymentRefNo), (16 - len(@sPrefix)), '0',
                                           1) AS NVARCHAR(18))

            SET @sJOURNALREF = 'Payment ' + @sBANKREFERENCE + ' ' + @sVENDORNAME + '{' + @psVENDORCODE + '} Invoice ' +
                               @psINVOICENO + ' ' + @psPaymentReference
        END

    BEGIN TRANSACTION
    IF @nERRORCODE = 0
        BEGIN
            IF @pbDEBUGFLAG = 1
                BEGIN
                    PRINT '*** ADD TRANSACTIONHEADER ***'
                END
            INSERT into TRANSACTIONHEADER (ENTITYNO, TRANSNO, BATCHNO, EMPLOYEENO, ENTRYDATE, GLSTATUS, IDENTITYID,
                                           [SOURCE], TRANPOSTDATE, TRANPOSTPERIOD, TRANSDATE,
                                           TRANSTATUS, TRANSTYPE, USERID)
            VALUES (@nENTITYNO, @nTRANSNO, NULL, @nEMPLOYEENO, @pdtPaymentDate, NULL, NULL, 8, GETDATE(), @nPERIODID,
                    @pdtPaymentDate, 1, @nTRANSTYPE, @sUSERID)

            SET @nERRORCODE = @@ERROR
        END
    IF @nERRORCODE = 0
        BEGIN
            IF @PBDEBUGFLAG = 1
                BEGIN
                    PRINT '*** ADD CREDITOR HISTORY ***'
                END
            INSERT into CREDITORHISTORY (ACCTCREDITORNO, ACCTENTITYNO, HISTORYLINENO, ITEMENTITYNO, ITEMTRANSNO,
                                         ASSOCLINENO, COMMANDID, CURRENCY, [DESCRIPTION], DOCUMENTREF,
                                         EXCHRATE, EXCHVARIANCE, FORCEDPAYOUT, FOREIGNBALANCE, FOREIGNTAXAMT,
                                         FOREIGNTRANVALUE, GLMOVEMENTNO, GLSTATUS, ITEMIMPACT, ITEMPRETAXVALUE,
                                         LOCALBALANCE, LOCALTAXAMT,
                                         LOCALVALUE, MOVEMENTCLASS, POSTDATE, POSTPERIOD, REFENTITYNO, REFTRANSNO,
                                         REMITTANCENAMENO, [STATUS], TRANSDATE, TRANSTYPE, LONGDESCRIPTION)
            VALUES (@nVENDORNAMENO, @nENTITYNO, @nCRHISTLINENO, @nENTITYNO, @nITEMTRANSNO, NULL, @nCRHISTCOMMANDID,
                    @sINVCURRENCY, @psPaymentReference, @psINVOICENO, @dINVOICEEXCHRATE, @dEXCHVARIANCE, 1, 0, 0,
                    @dINVOICEFOREIGNBAL * -1, NULL, NULL, NULL,
                    0, 0, 0, @dINVOICELOCALBAL * -1, @nCRHISTMCLASS, GETDATE(), @nPERIODID, @nENTITYNO, @nTRANSNO, NULL,
                    1, @pdtPaymentDate, @nTRANSTYPE, NULL)

            SET @nERRORCODE = @@ERROR
        END
    IF @nERRORCODE = 0
        BEGIN
            IF @PBDEBUGFLAG = 1
                BEGIN
                    PRINT '*** ADD BANK HISTORY ***'
                END

            SELECT @nBANKHISTLINENO = Max(HISTORYLINENO) + 1
            FROM BANKHISTORY
            WHERE SEQUENCENO = @nBANKSEQUENCENO
              AND ENTITYNO = @nENTITYNO
              AND BANKNAMENO = @psPayFrom
            SET @nERRORCODE = @@ERROR

            IF @nERRORCODE = 0
                BEGIN
                    INSERT into BANKHISTORY (SEQUENCENO, HISTORYLINENO, ENTITYNO, BANKNAMENO, ASSOCLINENO, BANKAMOUNT,
                                             BANKCATEGORY, BANKCHARGES, BANKEXCHANGERATE, BANKNET, COMMANDID,
                                             [DESCRIPTION], GLMOVEMENTNO, ISRECONCILED, LOCALAMOUNT, LOCALCHARGES,
                                             LOCALEXCHANGERATE, LOCALNET, MOVEMENTCLASS, PAYMENTAMOUNT, PAYMENTCURRENCY,
                                             PAYMENTMETHOD,
                                             POSTDATE, POSTPERIOD, REFENTITYNO, REFERENCE, REFTRANSNO, [STATUS],
                                             TRANSDATE, TRANSTYPE, WITHDRAWALCHEQUENO)
                    VALUES (@nBANKSEQUENCENO, @nBANKHISTLINENO, @nENTITYNO,
                            @psPayFrom, NULL, @pdAMOUNT * -1, NULL, 0, NULL, @pdAMOUNT * -1, @nCRHISTCOMMANDID,
                            @psPaymentReference, NULL, 0, @dLOCALAMOUNT * -1, 0, @dEXCHRATE, @dLOCALAMOUNT * -1,
                            @nCRHISTMCLASS,
                            NULL, NULL, -5, GETDATE(), @nPERIODID, @nENTITYNO, @sBANKREFERENCE, @nTRANSNO, 1,
                            @pdtPaymentDate, @nTRANSTYPE, NULL)

                    SET @nERRORCODE = @@ERROR
                END
        END
    IF @nERRORCODE = 0
        BEGIN
            IF @PBDEBUGFLAG = 1
                BEGIN
                    PRINT '*** ADD CASH ITEM ***'
                END


            INSERT into CASHITEM (BANKNAMENO, ENTITYNO, SEQUENCENO, TRANSENTITYNO, TRANSNO, ACCTENTITYNO, ACCTNAMENO,
                                  BANKAMOUNT, BANKCATEGORY, BANKCHARGES, BANKEDBYENTITYNO,
                                  BANKEDBYTRANSNO, BANKEXCHANGERATE, BANKNET, BANKOPERATIONCODE, CARDEXPIRYDATE,
                                  CLOSEPOSTDATE, CLOSEPOSTPERIOD, CREDITCARDTYPE, [DESCRIPTION], DETAILSOFCHARGES,
                                  DISSECTIONAMOUNT, DISSECTIONCURRENCY, DISSECTIONEXCHANGE, DISSECTIONUNALLOC,
                                  EFTFILEFORMAT, EFTPAYMENTFILE, FXDEALERREF, INSTRUCTIONCODE, ITEMBANKBRANCH,
                                  ITEMBANKBRANCHNO,
                                  ITEMBANKNAME, ITEMDATE, ITEMREFNO, ITEMTYPE, LOCALAMOUNT, LOCALCHARGES,
                                  LOCALEXCHANGERATE, LOCALNET, LOCALUNALLOCATED, LOGAPPLICATION, LOGDATETIMESTAMP,
                                  LOGIDENTITYID,
                                  LOGOFFICEID, LOGTRANSACTIONNO, LOGUSERID, PAYMENTAMOUNT, PAYMENTCURRENCY, POSTDATE,
                                  POSTPERIOD, [STATUS], TRADER, TRANSFERENTITYNO, TRANSFERTRANSNO)
            VALUES (@psPayFrom, @nENTITYNO, @nBANKSEQUENCENO, @nENTITYNO, @nTRANSNO, @nENTITYNO, @nVENDORNAMENO,
                    @pdAMOUNT * -1, NULL, 0, @nENTITYNO, @nTRANSNO, NULL, @pdAMOUNT * -1, NULL, NULL,
                    GETDATE(), @nPERIODID, NULL, @psPaymentReference, NULL, @dDISECTFOREIGNAMOUNT * -1, @sPAYCURRENCY,
                    @dEXCHRATE, @dDISECTFOREIGNAMOUNT * -1, NULL, NULL, NULL, NULL, NULL, NULL, NULL, @pdtPaymentDate,
                    @sBANKREFERENCE, -5, @dLOCALAMOUNT * -1, 0, @dEXCHRATE, @dLOCALAMOUNT * -1, 0, NULL, NULL,
                    @nIDENTITYID, NULL, NULL, NULL, NULL, NULL, GETDATE(), @nPERIODID, 1, @sVENDORNAME, NULL, NULL)

            SET @nERRORCODE = @@ERROR
        END
    IF @nERRORCODE = 0
        BEGIN
            IF @PBDEBUGFLAG = 1
                BEGIN
                    PRINT '*** ADD CASH HISTORY LINE1***'
                END

            SELECT @nCASHHISTLINENO = isnull(Max(HISTORYLINENO), 0) + 1
            FROM CASHHISTORY
            WHERE TRANSNO = @nTRANSNO
              AND TRANSENTITYNO = @nENTITYNO
              AND SEQUENCENO = @nBANKSEQUENCENO
              AND ENTITYNO = @nENTITYNO
              AND BANKNAMENO = @psPayFrom
            SET @nERRORCODE = @@ERROR

            IF @nERRORCODE = 0
                BEGIN
                    INSERT into CASHHISTORY (TRANSNO, TRANSENTITYNO, SEQUENCENO, HISTORYLINENO, ENTITYNO, BANKNAMENO,
                                             ACCTENTITYNO, ACCTNAMENO, ASSOCIATEDLINENO, COMMANDID, [DESCRIPTION],
                                             DISSECTIONCURRENCY, DISSECTIONEXCHANGE, FOREIGNAMOUNT, GLACCOUNTCODE,
                                             GLMOVEMENTNO, ITEMIMPACT, ITEMREFNO, LOCALAMOUNT, MOVEMENTCLASS, POSTDATE,
                                             POSTPERIOD,
                                             REFENTITYNO, REFTRANSNO, [STATUS], TRANSDATE, TRANSTYPE)
                    VALUES (@nTRANSNO, @nENTITYNO, @nBANKSEQUENCENO, @nCASHHISTLINENO, @nENTITYNO, @psPayFrom,
                            @nENTITYNO,
                            @nVENDORNAMENO, NULL, 1, @psPaymentReference, @sPAYCURRENCY, @dEXCHRATE,
                            @dDISECTFOREIGNAMOUNT * -1, NULL, NULL, 1, @sBANKREFERENCE, @dLOCALAMOUNT * -1, 1,
                            GETDATE(), @nPERIODID, @nENTITYNO, @nTRANSNO,
                            1, @pdtPaymentDate, @nTRANSTYPE)

                    SET @nERRORCODE = @@ERROR
                END
        END
    IF @nERRORCODE = 0
        BEGIN
            IF @PBDEBUGFLAG = 1
                BEGIN
                    PRINT '*** ADD CASH HISTORY LINE2***'
                END

            SELECT @nCASHHISTLINENO = isnull(Max(HISTORYLINENO), 0) + 1
            FROM CASHHISTORY
            WHERE TRANSNO = @nTRANSNO
              AND TRANSENTITYNO = @nENTITYNO
              AND SEQUENCENO = @nBANKSEQUENCENO
              AND ENTITYNO = @nENTITYNO
              AND BANKNAMENO = @psPayFrom
            SET @nERRORCODE = @@ERROR

            IF @nERRORCODE = 0
                BEGIN
                    INSERT into CASHHISTORY (TRANSNO, TRANSENTITYNO, SEQUENCENO, HISTORYLINENO, ENTITYNO, BANKNAMENO,
                                             ACCTENTITYNO, ACCTNAMENO, ASSOCIATEDLINENO, COMMANDID, [DESCRIPTION],
                                             DISSECTIONCURRENCY, DISSECTIONEXCHANGE, FOREIGNAMOUNT, GLACCOUNTCODE,
                                             GLMOVEMENTNO, ITEMIMPACT, ITEMREFNO, LOCALAMOUNT, MOVEMENTCLASS, POSTDATE,
                                             POSTPERIOD,
                                             REFENTITYNO, REFTRANSNO, [STATUS], TRANSDATE, TRANSTYPE)
                    VALUES (@nTRANSNO, @nENTITYNO, @nBANKSEQUENCENO, @nCASHHISTLINENO, @nENTITYNO, @psPayFrom,
                            @nENTITYNO,
                            @nVENDORNAMENO, NULL, @nCRHISTCOMMANDID, NULL, @sPAYCURRENCY, @dEXCHRATE,
                            @dDISECTFOREIGNAMOUNT, NULL, NULL, NULL, @sBANKREFERENCE, @dLOCALAMOUNT, @nCRHISTMCLASS,
                            GETDATE(), @nPERIODID, @nENTITYNO,
                            @nTRANSNO, 1, @pdtPaymentDate, @nTRANSTYPE)

                    SET @nERRORCODE = @@ERROR
                END
        END
    IF @nERRORCODE = 0
        BEGIN
            IF @PBDEBUGFLAG = 1
                BEGIN
                    PRINT '*** ADD LEDGER JOURNAL***'
                END

            INSERT into LEDGERJOURNAL (ENTITYNO, TRANSNO, [DESCRIPTION], IDENTITYID, REFENTITYNO, REFERENCE, REFTRANSNO,
                                       [STATUS], USERID)
            VALUES (@nENTITYNO, @nTRANSNO, @psPaymentReference, NULL, NULL, @sBANKREFERENCE, NULL, 1, @sUSERID)
            SET @nERRORCODE = @@ERROR
        END
    IF @nERRORCODE = 0
        BEGIN
            IF @PBDEBUGFLAG = 1
                BEGIN
                    PRINT '*** ADD LEDGER JOURNAL LINE1 (Accounts Payable)***'
                END
            SELECT @nLEDJOURNALLINENO = isnull(Max(SEQNO), 0) + 1
            FROM LEDGERJOURNALLINE
            WHERE TRANSNO = @nTRANSNO
              AND ENTITYNO = @nENTITYNO
            SET @nERRORCODE = @@ERROR

            IF @nERRORCODE = 0
                BEGIN
                    INSERT into LEDGERJOURNALLINE (TRANSNO, SEQNO, ENTITYNO, ACCOUNTID, ACCTENTITYNO, CURRENCY,
                                                   EXCHRATE, FOREIGNAMOUNT, LOCALAMOUNT, NOTES, PROFITCENTRECODE)
                    VALUES (@nTRANSNO, @nLEDJOURNALLINENO, @nENTITYNO, @nDEFAULTAPACCOUNT, @nENTITYNO, @sPAYCURRENCY,
                            @dEXCHRATE, @dDISECTFOREIGNAMOUNT, @dINVOICELOCALBAL, @sJOURNALREF, @sAPPROFITCENTRE)
                    SET @nERRORCODE = @@ERROR
                END
        END
    IF @nERRORCODE = 0 and @dEXCHVARIANCE != 0
        BEGIN
            IF @PBDEBUGFLAG = 1
                BEGIN
                    PRINT '*** ADD LEDGER JOURNAL LINE2 (Exchange Gain/Loss)***'
                END
            SELECT @nLEDJOURNALLINENO = isnull(Max(SEQNO), 0) + 1
            FROM LEDGERJOURNALLINE
            WHERE TRANSNO = @nTRANSNO
              AND ENTITYNO = @nENTITYNO
            SET @nERRORCODE = @@ERROR

            IF @nERRORCODE = 0
                BEGIN
                    INSERT into LEDGERJOURNALLINE (TRANSNO, SEQNO, ENTITYNO, ACCOUNTID, ACCTENTITYNO, CURRENCY,
                                                   EXCHRATE, FOREIGNAMOUNT, LOCALAMOUNT, NOTES, PROFITCENTRECODE)
                    VALUES (@nTRANSNO, @nLEDJOURNALLINENO, @nENTITYNO, @nDEFAULTEXACCOUNT, @nENTITYNO, NULL, NULL, NULL,
                            @dEXCHVARIANCE * -1, @sJOURNALREF, @sEXPROFITCENTRE)
                    SET @nERRORCODE = @@ERROR
                END
        END
    IF @nERRORCODE = 0
        BEGIN
            IF @PBDEBUGFLAG = 1
                BEGIN
                    PRINT '*** ADD LEDGER JOURNAL LINE3 (Bank)***'
                END
            SELECT @nLEDJOURNALLINENO = isnull(Max(SEQNO), 0) + 1
            FROM LEDGERJOURNALLINE
            WHERE TRANSNO = @nTRANSNO
              AND ENTITYNO = @nENTITYNO
            SET @nERRORCODE = @@ERROR

            IF @nERRORCODE = 0
                BEGIN
                    INSERT into LEDGERJOURNALLINE (TRANSNO, SEQNO, ENTITYNO, ACCOUNTID, ACCTENTITYNO, CURRENCY,
                                                   EXCHRATE, FOREIGNAMOUNT, LOCALAMOUNT, NOTES, PROFITCENTRECODE)
                    VALUES (@nTRANSNO, @nLEDJOURNALLINENO, @nENTITYNO, @nDEFAULTBKACCOUNT, @nENTITYNO, @sPAYCURRENCY,
                            @dEXCHRATE, @dDISECTFOREIGNAMOUNT * -1, @dLOCALAMOUNT * -1, @sJOURNALREF,
                            @sBKPROFITCENTRE) --DJP v4
                    SET @nERRORCODE = @@ERROR
                END
        END
    IF @nERRORCODE = 0
        BEGIN
            IF @PBDEBUGFLAG = 1
                BEGIN
                    PRINT '*** ADD CONTROL TOTAL LINE1***'
                END

            exec @ctreturnvalue=_rr_update_controltotal @nENTITYNO, @dLOCALAMOUNT, @nPERIODID, 4, 1, @nTRANSTYPE

            SET @nERRORCODE = @ctreturnvalue
        END
    IF @nERRORCODE = 0
        BEGIN
            IF @PBDEBUGFLAG = 1
                BEGIN
                    PRINT '*** ADD CONTROL TOTAL LINE2***'
                END

            exec @ctreturnvalue=_rr_update_controltotal @nENTITYNO, @dLOCALAMOUNT, @nPERIODID, 4, 2, @nTRANSTYPE

            SET @nERRORCODE = @ctreturnvalue
        END
    IF @nERRORCODE = 0
        BEGIN
            IF @PBDEBUGFLAG = 1
                BEGIN
                    PRINT '*** ADD CONTROL TOTAL LINE3***'
                END

            exec @ctreturnvalue=_rr_update_controltotal @nENTITYNO, @dLOCALAMOUNT, @nPERIODID, 5, 2, @nTRANSTYPE

            SET @nERRORCODE = @ctreturnvalue
        END
    IF @nERRORCODE = 0
        BEGIN
            IF @PBDEBUGFLAG = 1
                BEGIN
                    PRINT '*** ADD CONTROL TOTAL LINE3***'
                END

            exec @ctreturnvalue=_rr_update_controltotal @nENTITYNO, @dINVOICELOCALBAL, @nPERIODID, 6, 2, @nTRANSTYPE

            SET @nERRORCODE = @ctreturnvalue
        END
    IF @nERRORCODE = 0 and @dEXCHVARIANCE != 0
        BEGIN
            IF @PBDEBUGFLAG = 1
                BEGIN
                    PRINT '*** ADD CONTROL TOTAL LINE3***'
                END

            exec @ctreturnvalue=_rr_update_controltotal @nENTITYNO, @dEXCHVARIANCE, @nPERIODID, 6, 9, @nTRANSTYPE

            SET @nERRORCODE = @ctreturnvalue
        END
    IF @nERRORCODE = 0
        BEGIN
            IF @PBDEBUGFLAG = 1
                BEGIN
                    PRINT '*** UPDATE CREDITOR ITEM ORIGINAL INVOICE LINE***'
                END
            UPDATE CREDITORITEM
            SET CLOSEPOSTDATE=GETDATE(),
                CLOSEPOSTPERIOD=@nPERIODID,
                FOREIGNBALANCE=0,
                LOCALBALANCE=0
            WHERE ACCTENTITYNO = @nENTITYNO
              and ACCTCREDITORNO = @nVENDORNAMENO
              and ITEMENTITYNO = @nENTITYNO
              and ITEMTRANSNO = @nITEMTRANSNO
            SET @nERRORCODE = @@ERROR
        END
    IF @nERRORCODE = 0
        BEGIN
            IF @pbDEBUGFLAG = 1
                BEGIN
                    PRINT '*** MAINTAIN LEDGER JOURNAL BALANCES ***'
                END

            SET @sSQLSTRING = "exec gl_MaintLJLBalance " + cast(@nIDENTITYID as nvarchar(20)) + ", NULL, 1, 0, " +
                              cast(@nENTITYNO as nvarchar(20)) + ", " + cast(@nTRANSNO as nvarchar(20))

            EXEC @nERRORCODE=SP_EXECUTESQL @sSQLSTRING

        END
    IF @nERRORCODE = 0
        BEGIN
            COMMIT TRANSACTION

            IF @PBDEBUGFLAG = 1
                BEGIN
                    PRINT '*** TRANSACTION COMMITTED ***'
                END
        END
    ELSE
        BEGIN
            ROLLBACK TRANSACTION

            IF @PBDEBUGFLAG = 1
                BEGIN
                    PRINT ' *** PAYMENT TRANSACTION ROLLED BACK *** ' + cast(@nERRORCODE as nvarchar(5))
                END
        END

    RETURN @nERRORCODE
GO