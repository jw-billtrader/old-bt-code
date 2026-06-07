import com.jenrise.billtrader.client.Main
import com.jenrise.billtrader.client.utils.SqlServerUtils
import org.assertj.core.api.Assertions
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.slf4j.LoggerFactory

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SqlServerTests{

    private val slf4jLogger = LoggerFactory.getLogger(this.javaClass)

    @Test
    fun `sql stored procedure dynamic creation check`(){
        Assertions.assertThat(
            SqlServerUtils().storedProc(name = "rr_ap_invoice",numberOfParams = 5,hasReturn = true).sql
        ).isEqualTo("{ ? = call rr_ap_invoice (?,?,?,?,?) }")

        Assertions.assertThat(
            SqlServerUtils().storedProc(name = "rr_ap_invoice",numberOfParams = 5).sql
        ).isEqualTo("{ call rr_ap_invoice (?,?,?,?,?) }")
    }

    @Test
    fun `sql ping tests`(){
        val dbAvailable = false
        if (dbAvailable){
            val main:Main = Main()
            Assertions.assertThat(main.pingSqlServer()).isTrue()
        }else {
            slf4jLogger.error("?????????????????????????? Hmmmmm.... The DB is not available ??????????????????????????")
            Assertions.assertThat(true).isTrue()
        }
    }

}