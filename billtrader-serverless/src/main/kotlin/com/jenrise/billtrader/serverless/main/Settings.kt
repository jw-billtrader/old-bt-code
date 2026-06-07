package com.jenrise.billtrader.serverless.main
import com.typesafe.config.Config
import com.typesafe.config.ConfigFactory
import java.io.File
object Settings {
    private val conf: Config = ConfigFactory.parseFile(File("application.conf")).withFallback(ConfigFactory.load())
    val db_url = conf.getString("com.jenrise.bt.database.url")
    val db_readonly = conf.getBoolean("com.jenrise.bt.database.readonly")
    val db_user = conf.getString("com.jenrise.bt.database.user")
    val db_password = conf.getString("com.jenrise.bt.database.password")
}

