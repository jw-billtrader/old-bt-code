import com.jenrise.billtrader.client.config.Config
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ConfigTests {

    val config = Config()

    @Test
    fun `validation test`(){
        config.validate()
    }

    @Test
    fun `billtrader server config check`() {
        with(config.btServer) {
            assertThat(id).isEqualTo("Local host server")
            assertThat(host).isEqualTo("localhost")
            assertThat(port).isEqualTo(7676)
            assertThat(protocol).isEqualTo("http")
            assertThat(user).isEqualTo("jenrise")
            assertThat(password).isEqualTo("m@nif3st")
        }
    }

    @Test
    fun `sql server check`() {
        with(config) {
            with(sqlServer) {
                assertThat(ip).isEqualTo("inprotech.ch8qm6kya5qf.ap-southeast-2.rds.amazonaws.com")
                assertThat(database).isEqualTo("INPROTST")
                assertThat(user).isEqualTo("admin")
                assertThat(password).isEqualTo("9TOtFPi7PNnc")
                assertThat(demo).isEqualTo(false)
            }
        }
    }

    @Test
    fun `vendor check substitute check`() {
        with(config.settings) {
            assertThat(
                vendorNameFind.filter { !vendorNameReplace.contains(vendorNameSubstitute[it]) }
            ).isEmpty()
        }
    }

    @Test
    fun `currency substitution check`() {
        with(config.settings) {
            assertThat(
                currencyFind.filter { !currencyReplace.contains(currencySubstitute[it]) }
            ).isEmpty()
            assertThat(maxCurrencyChars).isEqualTo(3)
        }
    }

    @Test
    fun `settings check`() {
        with(config.settings) {
            assertThat(domain).isEqualTo("jenrise.com")
            assertThat(system).isEqualTo("Inprotech")
            assertThat(runEverySeconds).isEqualTo(30)
        }
    }

    @Test
    fun `remote urls check`() {
        with(config) {
            with(btCreateInvoiceInvoiceUrls) {
                assertThat(getUnpublishedBills).isEqualTo("http://localhost:7676/btapi/getReady2PublishBills/Inbox_Inprotech/jenrise.com/")
                assertThat(markBillAsPublished).isEqualTo("http://localhost:7676/btapi/markBillsAsPublished/Inbox_Inprotech")
                assertThat(markErrorWhilePublishing).isEqualTo("http://localhost:7676/btapi/markBillsAsError/Inbox_Inprotech")

                assertThat(chkUnpublisheBills).isEqualTo("http://localhost:7676/btapi/chkUnpublisheBills/Inbox_Inprotech/jenrise.com/")
                assertThat(markChkAsSuccess).isEqualTo("http://localhost:7676/btapi/markChkAsSuccess/Inbox_Inprotech")
                assertThat(markChkAsError).isEqualTo("http://localhost:7676/btapi/markChkAsError/Inbox_Inprotech")

                assertThat(getVendorCheckBills).isEqualTo("http://localhost:7676/btapi/getVendorCheckBills/Inbox_Inprotech/jenrise.com/")
                assertThat(storeVendorCheck).isEqualTo("http://localhost:7676/btapi/storeVendorCheck/Inbox_Inprotech")
            }
            with(btPayInvoiceUrls) {
                assertThat(getUnpublishedBills).isEqualTo("http://localhost:7676/btapi/getReady2PublishBills/Paid_Inprotech/jenrise.com/")
                assertThat(markBillAsPublished).isEqualTo("http://localhost:7676/btapi/markBillsAsPublished/Paid_Inprotech")
                assertThat(markErrorWhilePublishing).isEqualTo("http://localhost:7676/btapi/markBillsAsError/Paid_Inprotech")
            }
            with(btCaseOwnerUrls) {
                assertThat(callback).isEqualTo("")
                assertThat(fetch).isEqualTo("")
            }
        }
    }

    @Test
    fun `remote inprotech create invoice config check`() {
        with(config.inprotechConfig) {
            assertThat(login).isEqualTo("hazel")
            assertThat(homeCurrency).isEqualTo("AUD")
            with(createInvoiceMaster) {
                assertThat(taxTreatment).isEqualTo(8003)
                assertThat(taxCode).isEqualTo("0")
                assertThat(entityCode).isEqualTo("000001")
                assertThat(profitCentreCode).isEqualTo("00")
                assertThat(expenseAccount).isEqualTo(134)
                assertThat(paymentTermCode).isEqualTo(10)
                assertThat(servWipCode).isEqualTo("FOR")
                assertThat(disbWipCode).isEqualTo("FOR")
                assertThat(marginCode).isEqualTo(501)
                assertThat(whenExchRateNotFoundUse).isEqualTo(0)
                assertThat(publishHomExchgRate).isFalse()
                assertThat(publishNonHomExchgRate).isFalse()
            }
        }
    }

    @Test
    fun `remote inprotech pay invoice config check`() {
        with(config.inprotechConfig.payInvoiceMaster) {
            assertThat(bankNameNo).isEqualTo("4230")
            assertThat(bankAccountId).isEqualTo("2845-58012")
            assertThat(entityCode).isEqualTo("000001")
            assertThat(whenExchRateNotFoundUse).isEqualTo(0)
            assertThat(publishHomExchgRate).isTrue()
            assertThat(publishNonHomExchgRate).isTrue()
        }

    }
}