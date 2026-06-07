package com.jenrise.billtrader.client.config

data class BtServer(
    val id: String,
    val host: String,
    val port: Int,
    val protocol: String,
    val user: String,
    val password: String
) {
    val baseuri: String get() = "$protocol://$host:$port/btapi"
}

data class SqlServer(val ip: String, val database: String, val user: String, val password: String, val demo: Boolean) {
    val connectionString get() = "jdbc:sqlserver://" + ip + ";databaseName=" + database
}