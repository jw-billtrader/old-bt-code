package com.jenrise.billtrader.client.jobs



import com.jenrise.billtrader.client.RestConnector
import com.jenrise.billtrader.client.config.Config
import com.jenrise.billtrader.client.utils.JsonUtils
import com.jenrise.billtrader.client.utils.SqlServerUtils

import org.quartz.Job
import org.quartz.JobExecutionContext
import org.quartz.JobExecutionException
import org.slf4j.LoggerFactory
import java.util.*

abstract class BtJob<T: Any> (val clazz: Class<T>, val config: Config = Config()) : Job {

    protected open val slf4jLogger = LoggerFactory.getLogger(BtJob::class.java)

    val restConnector = RestConnector(
        host = config.btServer.host,
        port = config.btServer.port,
        protocol = config.btServer.protocol,
        userName = config.btServer.user,
        password = config.btServer.password
    )

    abstract fun remoteCall(): String

    @Throws(Exception::class)
    abstract fun sqlServerDbCall(items: List<T>): List<T>

    abstract fun remoteCallback(item: T): String
    var sqlServer: SqlServerUtils = SqlServerUtils(config = config)


    fun transform(jsonString: String): List<T> {
        slf4jLogger.info("Tranforming {} {}", jsonString, this.clazz)
        return JsonUtils<T>().jsonToObjects(jsonString, clazz).orElse(arrayListOf())
    }

    fun transform(obj: T): String {
        slf4jLogger.info("Tranforming {} {}", obj, "JSON String")
        return JsonUtils<T>().objectToJson(obj).orElse("")
    }


    @Throws(JobExecutionException::class)
    override fun execute(jobExecutionContext: JobExecutionContext) {
        slf4jLogger.info("Begin: Scheduled job {}", jobExecutionContext.jobDetail.jobClass)
        execute()
        slf4jLogger.info("End: Scheduled job")
    }

    fun execute(){
        try {
            val jsonString = remoteCall()
            val transformedItems = transform(jsonString)
            if (transformedItems.isEmpty()) {
                slf4jLogger.info("Nothing to process")
            } else {
                with(config.sqlServer) {
                    sqlServer.connect(connectionString, user, password)
                }
                val dbItems = sqlServerDbCall(transformedItems)
                dbItems.forEach { dbItem ->
                    val jsonResult = remoteCallback(dbItem)
                    slf4jLogger.debug("Server call back returned - {} ", jsonResult)
                }
                sqlServer.close() ?: throw Exception("DB issues please checks")
            }
        } catch (ex: Exception) {
            slf4jLogger.error("Error $ex")
        }
    }


}
