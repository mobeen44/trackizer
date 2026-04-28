package com.example.trackizer.database.tables

import android.os.Parcel
import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.trackizer.database.type_converters.TimestampConverter
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.util.Date

@Entity(tableName = "product_subscription")
data class ProductSubscription(

  @ColumnInfo(name = "id")
  @PrimaryKey(autoGenerate = true)
  @Expose
  @SerializedName("id") var id: Int? = null,

  @ColumnInfo(name = "price")
  @Expose
  @SerializedName("price") var price: Double? = null,

  @ColumnInfo(name = "currency")
  @Expose
  @SerializedName("currency") var currency: String? = null,

  @ColumnInfo(name = "name")
  @Expose
  @SerializedName("name") var name: String? = null,

  @ColumnInfo(name = "description")
  @Expose
  @SerializedName("description") var description: String? = null,

  @ColumnInfo(name = "billingType")
  @Expose
  @SerializedName("billingType") var billingType: String? = null,

  @ColumnInfo(name = "paymentDate")
  @Expose
  @TypeConverters(TimestampConverter::class)
  @SerializedName("paymentDate") var paymentDate: Date? = null,
//
//  @ColumnInfo(name = "payment_date")
//  @Expose
//  @SerializedName("paymentDate") var paymentDate: String? = null,

  @ColumnInfo(name = "note")
  @Expose
  @SerializedName("note") var note: String? = null,

  @ColumnInfo(name = "picture")
  @Expose
  @SerializedName("picture") var picture: String? = null



):Parcelable {
  constructor(parcel: Parcel) : this(
    parcel.readValue(Int::class.java.classLoader) as? Int,
    parcel.readValue(Double::class.java.classLoader) as? Double,
    parcel.readString(),
    parcel.readString(),
    parcel.readString(),
    parcel.readString(),
    parcel.readLong().let { if (it != -1L) Date(it) else null },
    parcel.readString(),
    parcel.readString()
  ) {
  }

  override fun writeToParcel(parcel: Parcel, flags: Int) {
    parcel.writeValue(id)
    parcel.writeValue(price)
    parcel.writeString(currency)
    parcel.writeString(name)
    parcel.writeString(description)
    parcel.writeString(billingType)
    parcel.writeLong(paymentDate?.time ?: -1L)
    parcel.writeString(note)
    parcel.writeString(picture)
  }

  override fun describeContents(): Int {
    return 0
  }

  companion object CREATOR : Parcelable.Creator<ProductSubscription> {
    override fun createFromParcel(parcel: Parcel): ProductSubscription {
      return ProductSubscription(parcel)
    }

    override fun newArray(size: Int): Array<ProductSubscription?> {
      return arrayOfNulls(size)
    }
  }
}