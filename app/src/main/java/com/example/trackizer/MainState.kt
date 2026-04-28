package com.example.trackizer

import com.example.trackizer.backup.DriveFileInfo

data class MainState(
    val email:String? = null,
    val restoreFiles:List<DriveFileInfo> = emptyList()
)

/*
{
    "price": 20.0,
    "currency": "USD",
    "name": "Netflic",
    "Description": "akjrgkjerg jlaeh rgj jeh rgjlh g",
    "billing_type": "Monthly",
    "billing_period": 2,
    "payment_date": "02-10-2020",
    "note": "Blah blah blah"
}*/
