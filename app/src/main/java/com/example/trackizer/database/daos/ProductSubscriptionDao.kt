package com.example.trackizer.database.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.trackizer.database.tables.MonthlySpending
import com.example.trackizer.database.tables.ProductSubscription

@Dao
interface ProductSubscriptionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(productSubscription: ProductSubscription)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<ProductSubscription>)

    @Query("delete from product_subscription")
    suspend fun deleteAll()

    @Query("select * from product_subscription")
    suspend fun getProductSubscriptionList(): List<ProductSubscription>
    @Query("select * from product_subscription where billingType= :billingType")
    suspend fun getProductSubscriptionListViaBillingType(billingType: String): List<ProductSubscription>
    @Query("SELECT SUM(price) FROM product_subscription WHERE strftime('%Y-%m', paymentDate / 1000, 'unixepoch') = strftime('%Y-%m', 'now')")
    suspend fun getCurrentMonthTotalPayment(): Double?
    @Query("SELECT SUM(CASE WHEN billingType = 'Monthly' THEN price WHEN billingType = 'Quarterly' THEN price / 3 WHEN billingType = 'Yearly' THEN price / 12 ELSE 0 END ) AS totalPrice FROM product_subscription")
    suspend fun getCurrentMonthTotalExpenses(): Double?
//    @Query("SELECT * FROM product_subscription WHERE (billingType = 'Monthly' AND strftime('%Y-%m', date(paymentDate, '+1 month')) = strftime('%Y-%m', 'now', '+1 month')) OR (billingType = 'Quarterly' AND strftime('%Y-%m', date(paymentDate, '+3 month')) = strftime('%Y-%m', 'now', '+1 month')) OR (billingType = 'Yearly' AND strftime('%Y-%m', date(paymentDate, '+12 month')) = strftime('%Y-%m', 'now', '+1 month'))")
//    @Query("""
//        SELECT *
//    FROM product_subscription
//    WHERE
//        (
//            billingType = 'Monthly'
//            AND strftime('%Y-%m', datetime(paymentDate / 1000, 'unixepoch')) <= strftime('%Y-%m', 'now', '+1 month')
//            AND strftime('%Y-%m', datetime(paymentDate / 1000, 'unixepoch', '+1 month', 'start of month', '1 day')) = strftime('%Y-%m', 'now')
//        )
//        OR
//        (
//            billingType = 'Quarterly'
//            AND strftime('%Y-%m', datetime(paymentDate / 1000, 'unixepoch')) <= strftime('%Y-%m', 'now', '+1 month')
//            AND strftime('%Y-%m', datetime(paymentDate / 1000, 'unixepoch', '+3 months')) = strftime('%Y-%m', 'now')
//        )
//        OR
//        (
//            billingType = 'Yearly'
//            AND strftime('%Y-%m', datetime(paymentDate / 1000, 'unixepoch')) <= strftime('%Y-%m', 'now', '+1 month')
//            AND strftime('%Y-%m', datetime(paymentDate / 1000, 'unixepoch', '+12 months')) = strftime('%Y-%m', 'now')
//        )
//
//    """)
//    @Query("""
//        SELECT *
//    FROM product_subscription
//    WHERE
//        (
//            billingType = 'Monthly'
//            AND datetime(paymentDate / 1000, 'unixepoch', '+1 month') >= datetime('now')
//            AND datetime(paymentDate / 1000, 'unixepoch', '+1 month', 'start of month') <= datetime('now', '+1 month', 'start of month', '+1 month', '1 day')
//        )
//        OR
//        (
//            billingType = 'Quarterly'
//            AND (
//                (datetime(paymentDate / 1000, 'unixepoch', 'start of month') >= datetime('now')
//                AND datetime(paymentDate / 1000, 'unixepoch', '+3 months') <= datetime('now', '+1 month', 'start of month', '1 day'))
//                OR
//                (datetime(paymentDate / 1000, 'unixepoch', 'start of month') < datetime('now')
//                AND datetime(paymentDate / 1000, 'unixepoch', '+3 months') >= datetime('now'))
//            )
//        )
//        OR
//        (
//            billingType = 'Yearly'
//            AND datetime(paymentDate / 1000, 'unixepoch', '+12 months') >= datetime('now')
//            AND datetime(paymentDate / 1000, 'unixepoch', '+12 months', 'start of month') <= datetime('now', '+1 month', 'start of month', '+1 month', '1 day')
//        )
//    """)
    @Query("""
         SELECT * 
    FROM product_subscription
    WHERE 
        (
            billingType = 'Monthly' 
            AND (
                datetime(paymentDate / 1000, 'unixepoch') >= datetime('now', '-1 month') OR
                datetime(paymentDate / 1000, 'unixepoch') <= datetime('now', '+1 month')
            )
        )
        OR
        (
            billingType = 'Quarterly'
            AND (
                (
                    datetime(paymentDate / 1000, 'unixepoch') < datetime('now')
                    AND datetime(paymentDate / 1000, 'unixepoch', '+3 months') BETWEEN datetime('now') AND datetime('now', '+1 month')
                )
                OR
                (
                    datetime(paymentDate / 1000, 'unixepoch', '+3 months') >= datetime('now')
                    AND datetime(paymentDate / 1000, 'unixepoch', '+3 months') <= datetime('now', '+1 month')
                )
            )
        )
        OR
        (
            billingType = 'Yearly'
            AND (
                (
                    datetime(paymentDate / 1000, 'unixepoch') < datetime('now')
                    AND datetime(paymentDate / 1000, 'unixepoch', '+12 months') BETWEEN datetime('now') AND datetime('now', '+1 month')
                )
                OR
                (
                    datetime(paymentDate / 1000, 'unixepoch', '+12 months') >= datetime('now')
                    AND datetime(paymentDate / 1000, 'unixepoch', '+12 months') <= datetime('now', '+1 month')
                )
            )
        )
    """)
    suspend fun getUpcomingPaymentList(): List<ProductSubscription>
//    @Query("""
//         SELECT
//            strftime('%Y-%m', datetime(paymentDate / 1000, 'unixepoch')) AS month,
//            SUM(price) AS totalMonthlySpendings
//            FROM
//                product_subscription
//            WHERE
//                billingType = 'Monthly'
//                AND (
//                    datetime(paymentDate / 1000, 'unixepoch') >= datetime('now', '-1 year')  -- Adjust this as needed for the range
//                    OR
//                    datetime(paymentDate / 1000, 'unixepoch') <= datetime('now', '+1 month')
//                )
//            GROUP BY
//                month
//            ORDER BY
//                month;
//    """)
    @Query("""
          WITH RECURSIVE month_range AS (
            SELECT strftime('%Y-%m', 'now', '-1 year') AS month
            UNION ALL
            SELECT strftime('%Y-%m', month || '-01', '+1 month')
            FROM month_range
            WHERE month < strftime('%Y-%m', 'now', '+1 month')
        )
        SELECT 
            month_range.month,
            SUM(CASE 
                WHEN month_range.month >= active_sub.start_month THEN active_sub.price 
                ELSE 0 
            END) AS totalSpendings
        FROM 
            month_range
        LEFT JOIN (
            SELECT 
                strftime('%Y-%m', datetime(paymentDate / 1000, 'unixepoch')) AS start_month,
                price
            FROM 
                product_subscription
            WHERE 
                billingType = 'Monthly'
        ) AS active_sub ON month_range.month >= active_sub.start_month
        GROUP BY 
            month_range.month
        ORDER BY 
            month_range.month;
    """)
    suspend fun getMonthlySpending(): List<MonthlySpending>
    @Query("""
          WITH RECURSIVE month_range AS (
    SELECT strftime('%Y-%m', 'now', '-1 year') AS month
    UNION ALL
    SELECT strftime('%Y-%m', month || '-01', '+1 month')
    FROM month_range
    WHERE month < strftime('%Y-%m', 'now', '+1 month')
)
SELECT 
    month_range.month,
    SUM(CASE 
        WHEN month_range.month >= active_sub.start_month THEN active_sub.price / 3.0 -- Divide by 3 for quarterly
        ELSE 0 
    END) AS totalSpendings
FROM 
    month_range
LEFT JOIN (
    SELECT 
        strftime('%Y-%m', datetime(paymentDate / 1000, 'unixepoch')) AS start_month,
        price
    FROM 
        product_subscription
    WHERE 
        billingType = 'Quarterly'
) AS active_sub ON month_range.month >= active_sub.start_month
GROUP BY 
    month_range.month
ORDER BY 
    month_range.month;
    """)
    suspend fun getQuarterlySpending(): List<MonthlySpending>?
    @Query("""
          WITH RECURSIVE month_range AS (
    SELECT strftime('%Y-%m', 'now', '-1 year') AS month
    UNION ALL
    SELECT strftime('%Y-%m', month || '-01', '+1 month')
    FROM month_range
    WHERE month < strftime('%Y-%m', 'now', '+1 month')
)
SELECT 
    month_range.month,
    SUM(CASE 
        WHEN month_range.month >= active_sub.start_month THEN active_sub.price / 12.0 -- Divide by 12 for yearly
        ELSE 0 
    END) AS totalSpendings
FROM 
    month_range
LEFT JOIN (
    SELECT 
        strftime('%Y-%m', datetime(paymentDate / 1000, 'unixepoch')) AS start_month,
        price
    FROM 
        product_subscription
    WHERE 
        billingType = 'Yearly'
) AS active_sub ON month_range.month >= active_sub.start_month
GROUP BY 
    month_range.month
ORDER BY 
    month_range.month;
    """)
    suspend fun getYearlySpending(): List<MonthlySpending>?
}

//AND datetime(paymentDate / 1000, 'unixepoch', '+1 month') >= datetime('now')
//            AND datetime(paymentDate / 1000, 'unixepoch', '+1 month') <= datetime('now', '+1 month')
