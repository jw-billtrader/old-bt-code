package com.jenrise.billtrader.client

import org.apache.http.HttpHost
import org.apache.http.auth.AuthScope
import org.apache.http.auth.UsernamePasswordCredentials
import org.apache.http.client.methods.CloseableHttpResponse
import org.apache.http.client.methods.HttpGet
import org.apache.http.client.methods.HttpPost
import org.apache.http.entity.StringEntity
import org.apache.http.impl.client.DefaultHttpClient
import org.apache.http.util.EntityUtils
import org.slf4j.LoggerFactory

class RestConnector(
    private val httpClient: DefaultHttpClient = DefaultHttpClient(),
    private val host: String,
    private val port: Int,
    private val protocol: String,
    private val userName: String,
    private val password: String
) {
    private val slf4jLogger = LoggerFactory.getLogger(this.javaClass)
    private val remoteHost: HttpHost by lazy {
        val httpHost = HttpHost(host, port, protocol)
        httpClient.credentialsProvider.setCredentials(
            AuthScope(httpHost.hostName, httpHost.port),
            UsernamePasswordCredentials(userName, password)
        )
        httpHost
    }

    private fun CloseableHttpResponse.process(): String {
        for (header in this.allHeaders) {
            slf4jLogger.debug(header.toString())
        }
        return when (this.entity) {
            null -> ""
            else -> EntityUtils.toString(this.entity)
        }
    }

    private fun DefaultHttpClient.get(uri: String): String = execute(remoteHost, HttpGet(uri)).process()

    private fun DefaultHttpClient.post(uri: String, json: String): String {
        val httpPost = HttpPost(uri).also {
            it.entity = StringEntity(json)
            it.setHeader("Accept", "application/json")
            it.setHeader("Content-type", "application/json")
        }
        return execute(remoteHost, httpPost).toString()
    }



    fun get(uri: String): String = httpClient.get(uri)
    fun post(uri: String, json: String): String = httpClient.post(uri, json)

}