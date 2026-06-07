import com.jenrise.billtrader.client.config.Config
import com.jenrise.billtrader.client.config.Settings
import com.jenrise.billtrader.client.model.InprotechCreateInvoice
import com.jenrise.billtrader.client.utils.JsonUtils
import org.assertj.core.api.Assertions
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import java.util.*

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ParseTests {
    val conf: Config = Config()

    var settings = Settings(
        domain = "fbrice.com.au",
        system = "Inprotech",
        vendorNameFind = conf.settings.vendorNameFind,
        vendorNameReplace = conf.settings.vendorNameReplace,
        currencyFind = arrayListOf("EUR", "WST"),
        currencyReplace = arrayListOf("EP", "WST"),
        runEverySeconds = conf.settings.runEverySeconds,
        maxCurrencyChars = 2
    )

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
        publishHomExchgRate = true,
        publishNonHomExchgRate = true,
        whenExchRateNotFoundUse = 0,
        config = conf
    )

    val jsonString =
        """[{"billTraderId":"3107","billerName":"AMICA LAW LLC","debugFlag":0,"vendorId":"557456","invoiceNo":"69002A599","invoiceDate":"2019-02-11","disbursements":0.0000,"invoiceAmount":2280.0000,"currency":"SGD","exchangeRate":1.146010745614,"matterNumber":"175990EP","taxTreatment":0,"taxCode":null,"entityCode":null,"profitCentreCode":null,"expenseAccount":0,"paymentTermCode":0,"servWipCode":null,"disbWipCode":null,"marginCode":0,"status":false,"errorMessage":"","service":2280.0000}]"""

    @Test
    fun `parse check`() {
        //conf.inprotechConfig.createInvoiceMaster.config.settings = settings
        val transformedItems: Optional<List<InprotechCreateInvoice>> = JsonUtils<InprotechCreateInvoice>().jsonToObjects(jsonString, InprotechCreateInvoice::class.java);
        if (!transformedItems.isPresent){
            Assertions.assertThat(true == false);
        }
        transformedItems.get().first().config.settings = settings

        val transformedItem = transformedItems.get().first().applyMaster(mockedMasterCreateInvoice)

        transformedItem.validate()
        Assertions.assertThat(transformedItem.debugFlag).isEqualTo(0)
        Assertions.assertThat(transformedItem.billTraderId).isEqualTo("3107")
        Assertions.assertThat(transformedItem.billerName).isEqualTo("AMICA LAW LLC")
        Assertions.assertThat(transformedItem.currency).isEqualTo("SG")
        Assertions.assertThat(transformedItem.disbursements).isEqualByComparingTo("0.0000")
        Assertions.assertThat(transformedItem.errorMessage).isEqualTo("")
        Assertions.assertThat(transformedItem.invoiceDate).hasYear(2019)
        Assertions.assertThat(transformedItem.invoiceDate).hasMonth(2)
        Assertions.assertThat(transformedItem.invoiceDate).hasDayOfMonth(11)
        Assertions.assertThat(transformedItem.invoiceAmount).isEqualByComparingTo("2280.0000")
        Assertions.assertThat(transformedItem.invoiceNo).isEqualTo("69002A599")
        Assertions.assertThat(transformedItem.matterNumber).isEqualTo("175990EP")
        Assertions.assertThat(transformedItem.vendorId).isEqualTo("557456")
        Assertions.assertThat(transformedItem.status).isEqualTo(false)
        Assertions.assertThat(transformedItem.exchangeRate).isEqualByComparingTo("1.146010745614")
        Assertions.assertThat(transformedItem.taxTreatment).isEqualTo(8003)
        Assertions.assertThat(transformedItem.taxCode).isEqualTo("0")
        Assertions.assertThat(transformedItem.entityCode).isEqualTo("FBRS")
        Assertions.assertThat(transformedItem.profitCentreCode).isEqualTo("AC")
        Assertions.assertThat(transformedItem.expenseAccount).isEqualTo(15)
        Assertions.assertThat(transformedItem.paymentTermCode).isEqualTo(12)
        Assertions.assertThat(transformedItem.servWipCode).isEqualTo("0190")
        Assertions.assertThat(transformedItem.disbWipCode).isEqualTo("0192")
        Assertions.assertThat(transformedItem.marginCode).isEqualTo(0)
        Assertions.assertThat(transformedItem.publishHomExchgRate).isEqualTo(true)
        Assertions.assertThat(transformedItem.publishNonHomExchgRate).isEqualTo(true)
        Assertions.assertThat(transformedItem.whenExchRateNotFoundUse).isEqualTo(0)
    }
}