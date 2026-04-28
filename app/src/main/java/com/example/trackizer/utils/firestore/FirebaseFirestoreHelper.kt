package com.example.trackizer.utils.firestore

import android.util.Log
import com.example.trackizer.database.tables.ProductSubscription
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Objects


class FirebaseFirestoreHelper{

    val db = FirebaseFirestore.getInstance()

    fun storeData(/*collectionName:String,*/ data:HashMap<String, Any>, successListener:OnSuccessListener<Objects>) {
        db.collection("Users").document("1").collection("Subscriptions")
            .add(data)
            .addOnSuccessListener {
                Log.d("TAG", "storeData: ${it.id}")
                successListener.onSuccess()
            }
            .addOnFailureListener {
                Log.d("TAG", "storeData: ${it.message}")
                successListener.onFailed(it)
            }
    }

    fun storeFileId(/*collectionName:String,*/userId:String, data:HashMap<String, Any>, successListener:OnSuccessListener<Objects>) {
        db.collection("Users").document(userId)
            .set(data)
            .addOnSuccessListener {
                Log.d("TAG", "storeData: ${it}")
                successListener.onSuccess()
            }
            .addOnFailureListener {
                Log.d("TAG", "storeData: ${it.message}")
                successListener.onFailed(it)
            }
    }

    fun fetchFile(userId:String, completeListener: OnCompleteListener<Objects>){
        db.collection("Users").document(userId)
            .get()
            .addOnCompleteListener { task ->
                completeListener.onComplete(task)
                if (task.isSuccessful) {
                        Log.d("TAG", "Result" + " => " + task.result.data)

                } else {
                    Log.w("TAG", "Error getting documents.", task.exception)
                }
            }.addOnFailureListener {
                completeListener.onFailed(it)
            }
    }

    fun fetchData(collectionName:String, completeListener: OnCompleteListener<Objects>){
//        db.collection("Users").document("1").collection("Subscriptions")
//            .get()
//            .addOnCompleteListener { task ->
//                completeListener.onComplete(task)
//                if (task.isSuccessful) {
//                    for (document in task.result) {
//                        var productionSubscription: ProductSubscription = document.toObject(ProductSubscription::class.java)
//                        Log.d("TAG", document.id + " => " + document.data)
//                    }
//                } else {
//                    Log.w("TAG", "Error getting documents.", task.exception)
//                }
//            }.addOnFailureListener {
//                completeListener.onFailed(it)
//            }
    }
}