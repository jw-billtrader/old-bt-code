package com.jenrise.billtrader.client.config

data class BtCaseOwnerUrls(val fetch: String, val callback: String)

data class BtCreateInvoiceUrls(
    val getUnpublishedBills: String,
    val markBillAsPublished: String,
    val markErrorWhilePublishing: String,
    var chkUnpublisheBills: String,
    val markChkAsSuccess: String,
    val markChkAsError: String,
    val getVendorCheckBills: String,
    val storeVendorCheck: String
)

data class BtPayInvoiceUrls(
    val getUnpublishedBills: String,
    val markBillAsPublished: String,
    val markErrorWhilePublishing: String
)

data class BtDisbSepUrls(val fetch: String, val callback: String)
