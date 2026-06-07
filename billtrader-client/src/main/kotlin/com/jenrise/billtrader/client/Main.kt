package com.jenrise.billtrader.client

import com.jenrise.billtrader.client.config.Config
import com.jenrise.billtrader.client.jobs.*
import com.jenrise.billtrader.client.utils.SqlServerUtils
import com.jenrise.billtrader.client.utils.empty
import org.quartz.Job
import org.quartz.impl.JobDetailImpl
import org.quartz.impl.StdSchedulerFactory
import org.quartz.impl.triggers.CronTriggerImpl
import org.slf4j.LoggerFactory

class Main() {
    private val slf4jLogger = LoggerFactory.getLogger(this.javaClass)
    val config: Config = Config()
    val restConnector = RestConnector(
        host = Config().btServer.host,
        port = Config().btServer.port,
        protocol = Config().btServer.protocol,
        userName = Config().btServer.user,
        password = Config().btServer.password
    )
    val scheduler = StdSchedulerFactory().getScheduler()

    fun pingBtServer(): Boolean {
        var status = false
        slf4jLogger.info("BT Server connectivity check...")
        try {
            slf4jLogger.info("Pinging ${config.btServer.baseuri}/ping/")
            val result = restConnector.get("${config.btServer.baseuri}/ping/")
            slf4jLogger.info("result: $result")
            status = !result.isEmpty()
        } catch (ex: Exception) {
            slf4jLogger.error(ex.localizedMessage)
        }
        return status
    }

    fun pingSqlServer(): Boolean {
        var status: Boolean
        val sqlServer = SqlServerUtils()
        if (!config.sqlServer.demo) {
            sqlServer.connect(config.sqlServer.connectionString, config.sqlServer.user, config.sqlServer.password)
            status = !sqlServer.exception
        } else {
            status = true
        }
        return status
    }

    fun createTrigger(triggerName: String): CronTriggerImpl {
        val trigger = CronTriggerImpl()
        trigger.setName(triggerName)
        trigger.setCronExpression("0/45 * * * * ?")
        return trigger
    }

    fun scheduleJob(jobName: String, jobClass: Class<out Job>, sleepSeconds:Long = 15000) {
        slf4jLogger.info("Scheduling $jobName ...")
        val clientJob = JobDetailImpl()
        clientJob.setName(jobName)
        clientJob.setJobClass(jobClass)
        val clientTrigger = createTrigger("${jobName}Trigger")
        scheduler.scheduleJob(clientJob, clientTrigger)
        scheduler.start()
        Thread.sleep(sleepSeconds)
    }

}

fun main(args: Array<String>) {
    val main: Main = Main()
    main.config.validate()
    val slf4jLogger = LoggerFactory.getLogger("MainKt")
    slf4jLogger.info("Starting " + main.config.project + "...")
    slf4jLogger.info("Version: " + main.config.version)
    var status = main.pingBtServer()

    if (!status) {
        slf4jLogger.info("BT Server not reachable....")
    } else {
        slf4jLogger.info("BT Server is reachable....")
        slf4jLogger.info("SqlServer connectivity check...")
        status = main.pingSqlServer()
        if (!status) {
            slf4jLogger.info("SqlServer not reachable....")
        } else {
            main.scheduleJob("CreateInvocieChkJob", InprotechCreateInvoiceChkJob::class.java)
            main.scheduleJob("CreateInvoiceJob", InprotechCreateInvoiceJob::class.java)

            main.scheduleJob("VendorCheckJob", InprotechVendorCheckJob::class.java)
            if ( !main.config.btCaseOwnerUrls.fetch.empty() && !main.config.btCaseOwnerUrls.callback.empty() ) {
                main.scheduleJob("CaseDetailsViewJob", CaseOwnerJob::class.java)
            }

            if ( !main.config.btDisbSepUrls.fetch.empty() && !main.config.btDisbSepUrls.callback.empty() ) {
                main.scheduleJob("DisbSepJob", AseanFlagJob::class.java)
            }

            main.scheduleJob("PayInvoiceJob", InprotechPayInvoiceJob::class.java)
        }
    }

}


