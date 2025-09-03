package com.example.my_tv_module

import com.google.gson.annotations.SerializedName

data class Purchase(
    @SerializedName("Status")
    val status: String,
    @SerializedName("Message")
    val message: String,
    @SerializedName("BouquetDetails")
    val bouquetDetails: List<BouquetDetail>,
    @SerializedName("AlacarteDetails")
    val alacarteDetails: List<AlacarteDetail>,
)

data class BouquetDetail(
    @SerializedName("FLD_PRODUCT_NAME")
    val fldProductName: String,
    @SerializedName("FLD_PRICE")
    val fldPrice: String,
    @SerializedName("FLD_TYPE")
    val fldType: String,
    @SerializedName("FLD_PRODUCT_ID")
    val fldProductId: String?,
)

data class AlacarteDetail(
    @SerializedName("FLD_PRODUCT_NAME")
    val fldProductName: String,
    @SerializedName("FLD_PRICE")
    val fldPrice: String,
    @SerializedName("FLD_TYPE")
    val fldType: String,
    @SerializedName("FLD_PRODUCT_ID")
    val fldProductId: String?,
)

