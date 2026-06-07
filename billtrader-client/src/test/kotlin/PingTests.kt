import com.jenrise.billtrader.client.RestConnector
import com.jenrise.billtrader.client.config.Config
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance


@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PingTests {
    private var restConnector = RestConnector(
        host = Config().btServer.host,
        port = Config().btServer.port,
        protocol = Config().btServer.protocol,
        userName = Config().btServer.user,
        password = Config().btServer.password
    )

    private val STATUS_404 = """
                                    "status":404
                            """.trimIndent()
    private val INVALID_PING_URL = "/btapi/ping"
    private val VALID_PING_URL = "/btapi/ping/"

    @Test
    fun `valid client ping`() {
        val result = restConnector.get(VALID_PING_URL)
        assertThat(result).doesNotContain(STATUS_404)
    }

    @Test
    fun `invalid client ping`() {
        val result = restConnector.get(INVALID_PING_URL)
        assertThat(result).contains(STATUS_404)
    }


}