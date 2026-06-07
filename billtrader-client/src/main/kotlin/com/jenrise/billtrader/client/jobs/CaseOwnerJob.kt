package com.jenrise.billtrader.client.jobs


import com.jenrise.billtrader.client.model.Workflow
import org.slf4j.LoggerFactory

class CaseOwnerJob : BtJob<Workflow>(Workflow::class.java) {

    override val  slf4jLogger = LoggerFactory.getLogger(CaseOwnerJob::class.java)

    override fun remoteCall(): String {
        slf4jLogger.info("Calling ${config.btCaseOwnerUrls.fetch}")
        return restConnector.get(config.btCaseOwnerUrls.fetch)
    }

    override fun sqlServerDbCall(items: List<Workflow>): List<Workflow> {
        for (item in items) {
            try {
                slf4jLogger.info("Processing reference ${item.lookupRef}")
                val output = sqlServer.callCasedetail(item)
                slf4jLogger.info("SqlServer returned {}", output)
                item.set(output)
            } catch (ex: Exception) {
                ex.printStackTrace()
            }

        }
        return items
    }

    override fun remoteCallback(item: Workflow): String {
        var result = "-99"
        try {
            val jsonString = transform(item)
            val uri = config.btCaseOwnerUrls.callback
            slf4jLogger.info("Callback $uri")
            result = restConnector.post(uri, jsonString)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return result
    }

} // Called by Quartz scheduler




