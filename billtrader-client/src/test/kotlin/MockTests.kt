import com.jenrise.billtrader.client.config.Settings
import com.jenrise.billtrader.client.model.InprotechCreateInvoice
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.util.*

class MockTests {
    val inprotechCreateInvoice:InprotechCreateInvoice by lazy {
        val inprotechCreateInvoice = InprotechCreateInvoice()
        var settings = Settings(
            domain = "fbrice.com.au",
            system= inprotechCreateInvoice.config.settings.system,
            vendorNameFind= inprotechCreateInvoice.config.settings.vendorNameFind,
            vendorNameReplace= inprotechCreateInvoice.config.settings.vendorNameReplace,
            currencyFind= inprotechCreateInvoice.config.settings.currencyFind,
            currencyReplace= inprotechCreateInvoice.config.settings.currencyReplace,
            runEverySeconds= inprotechCreateInvoice.config.settings.runEverySeconds,
            maxCurrencyChars= inprotechCreateInvoice.config.settings.maxCurrencyChars
        )
        inprotechCreateInvoice.config.settings = settings
        inprotechCreateInvoice
    }

    val mockedCreateInvoice = inprotechCreateInvoice.also{
        with(it) {
            billTraderId = "1"
            billerName = "AMICA LAW LLC"
            currency = "SGD"
            disbursements = BigDecimal("0.0000")
            errorMessage = ""
            invoiceDate = Date()
            invoiceAmount = BigDecimal("4580.0000")
            invoiceNo = "69002A5B"
            matterNumber = "23456"
            vendorId = "12345"
        }
    }

    val mockedMasterCreateInvoice = InprotechCreateInvoice.master(
            taxTreatment = 8003,
            taxCode = "0",
            entityCode = "FBRS",
            profitCentreCode = "AC",
            expenseAccount = 15,
            paymentTermCode = 12,
            servWipCode = "0190#0191", // # should be used as a separator
            disbWipCode = "0192",
            marginCode = 0,
            publishHomExchgRate = false,
            publishNonHomExchgRate = false,
            whenExchRateNotFoundUse = 0,
            config=inprotechCreateInvoice.config
        )


    @Test
    fun `verify service wip code when disbursement is absent`() {
        val cloned = mockedCreateInvoice.applyMaster(mockedMasterCreateInvoice)
        assertThat(cloned.servWipCode).isEqualTo("0190")
    }

    @Test
    fun `verify service wip code when disbursement is present`() {
        mockedCreateInvoice.disbursements = BigDecimal("1000.00")
        val cloned = mockedCreateInvoice.applyMaster(mockedMasterCreateInvoice)
        assertThat(cloned.servWipCode).isEqualTo("0191")

    }
}