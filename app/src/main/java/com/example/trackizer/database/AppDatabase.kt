package com.example.trackizer.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.trackizer.database.daos.ProductSubscriptionDao
import com.example.trackizer.database.tables.ProductSubscription
import com.example.trackizer.database.type_converters.TimestampConverter
import com.example.trackizer.utils.AppConstants.DATABASE_VERSION


@Database(
    entities = [ProductSubscription::class, /*UserDetailsUpdate::class, LeaveType::class, LeaveBalance::class, LetterTemplate::class, Religion::class,
        Version::class, ConfigResponse::class,*/],
//    autoMigrations = [
//        AutoMigration(
//            from = 1,
//            to = 2
//        ),
//    ],
    version = DATABASE_VERSION,
    exportSchema = true
)

@TypeConverters(
    TimestampConverter::class
    /*AgricultureInfoListConvertor::class,
    AlternateContactObjectConvertor::class,
    MapTypeConverter::class,
    ListStringTypeConverter::class,*/
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productSubscriptionDao(): ProductSubscriptionDao
    /*abstract fun leaveTypeDao(): LeaveTypeDao
    abstract fun leaveBalanceDao(): LeaveBalanceDao
    abstract fun configDao(): ConfigDao
    abstract fun letterTemplateDao(): LetterTemplateDao
    abstract fun religionDao(): ReligionDao
    abstract fun versionDao(): VersionDao*/
}