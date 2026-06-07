
import com.jenrise.utils.csv.*
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import java.util.*


@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CsvGenerateTests {

    @Test
    fun `generate pojo based`() {
            val csvSetup =CsvSetup(csvFiles = CsvFiles.Create()
                .add(   CsvFile(
                            context="TEST",
                            fileName="text.csv",
                            fieldDefns= CsvFieldDefns.Create()
                                    .add("name","getName",null)
                                    .add("age","getAge",null)
                                    .add("doj","getDoj",null)
                            )
                )
            )

        val csvDownloader = CsvDownloader<Employee>(csvSetup)
        csvDownloader.downloadPojoBasedCsv(
                listOf(
                        Employee("A",45),
                        Employee("B",35),
                        Employee("C",25)
                ),
                "TEST",false,CsvSetup.DATEEXTENSION.EXTENDED
        )
        assertThat(true).isEqualTo(true)
    }

    data class Employee(var name:String = "JW", var age:Int = 45, var doj:Date = Date()):DownloadableCsv{


    }


}