package com.jenrise.billtrader.client.model


interface InprotechInvoice<T> {

    fun applyMaster(masterCreateInvoice: T): T


}