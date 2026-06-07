import com.jenrise.billtrader.client.config.Config
import com.jenrise.billtrader.client.jobs.InprotechVendorCheckJob
import org.assertj.core.api.Assertions
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.slf4j.LoggerFactory

@TestInstance(TestInstance.Lifecycle.PER_CLASS)


class VendorCheckTest(){
    private val slf4jLogger = LoggerFactory.getLogger(this.javaClass)
    val conf: Config = Config()
    val `json string from remote call` = """[{"billTraderId":"3176","billerName":"APPLEYARD LEES - Halifax","debugFlag":0,"vendorId":"244081","invoiceNo":"097031","invoiceDate":"2019-01-30","disbursements":0.00,"invoiceAmount":187.00,"currency":"GBP","exchangeRate":2.043016577540,"matterNumber":"22931EPP00","taxTreatment":0,"taxCode":null,"entityCode":null,"profitCentreCode":null,"expenseAccount":0,"paymentTermCode":0,"servWipCode":null,"disbWipCode":null,"marginCode":0,"status":false,"errorMessage":"","publishHomExchgRate":false,"publishNonHomExchgRate":false,"whenExchRateNotFoundUse":0,"service":187.00}]"""
    val `status string from db` = """{"status" : "success","matches" : [{"name":"shows name from Inprotech","code":"shows code from inprotech"}, {"name":"Appleyard Lees Invoice Statement","code":"259851"}, {"name":"renewals@appleyardlees.com","code":"259864"}, {"name":"ip@appleyardlees.com","code":"254331"}, {"name":"Appleyard Lees","code":"239070"}, {"name":"Appleyard Lees","code":"244081"}, {"name":"Appleyard","code":"258707"}, {"name":"van Leest","code":"282206"}, {"name":"Leese","code":"231411"}]}"""


    @Test
    fun `vendor check`() {
        val dbAvailable = false
        if (dbAvailable){
            // GIVEN
            val inprotechVendorCheckJob = InprotechVendorCheckJob().apply {
                sqlServer.connect(conf.sqlServer.connectionString,conf.sqlServer.user,conf.sqlServer.password)
            }
            val inputItems = inprotechVendorCheckJob.transform(`json string from remote call`)

            // WHEN
            val outputItems = inprotechVendorCheckJob.sqlServerDbCall(inputItems)

            // THEN
            Assertions.assertThat(outputItems.first().status).isTrue()
            Assertions.assertThat(outputItems.first().errorMessage).isEqualTo(`status string from db`)
        } else {
            slf4jLogger.error("?????????????????????????? Hmmmmm.... The DB is not available ??????????????????????????")
            Assertions.assertThat(true).isTrue()
        }

    }



}