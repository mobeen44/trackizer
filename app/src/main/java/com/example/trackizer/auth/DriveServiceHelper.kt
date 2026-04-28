package com.example.trackizer.auth

import android.content.Context
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.api.client.http.FileContent
import com.google.api.services.drive.Drive
import com.google.api.services.drive.model.File
import java.io.IOException
import java.util.concurrent.Executors

class DriveServiceHelper(private val mDriveService: Drive) {

    // Upload a file to Google Drive
    fun uploadFile(file: java.io.File, mimeType: String): Task<String> {
        return Tasks.call(Executors.newSingleThreadExecutor()) {
            val gFile = File()
            gFile.name = file.name

            val mediaContent = FileContent(mimeType, file)
            val createdFile = mDriveService.files().create(gFile, mediaContent).execute()

            if (createdFile == null) {
                throw IOException("Null result when requesting file creation.")
            }

            createdFile.id
        }
    }

    fun updateFile(fileId: String, file: java.io.File, mimeType: String): Task<String> {
        return Tasks.call(Executors.newSingleThreadExecutor()) {
            val gFile = File()
            gFile.name = file.name
            val requestBody = FileContent(mimeType, file)

            val request = mDriveService.files().update(fileId,gFile, requestBody)
            request.execute()
            request.fileId
        }

    }

    // Fetch a file from Google Drive
    fun fetchFile(fileId: String, context: Context): Task<java.io.File> {
        return Tasks.call(Executors.newSingleThreadExecutor()) {
            val outputStream = java.io.ByteArrayOutputStream()
            mDriveService.files().get(fileId).executeMediaAndDownloadTo(outputStream)

            // Write to file
            val file = java.io.File(context.cacheDir, "downloaded_file")
            val fos = java.io.FileOutputStream(file)
            fos.write(outputStream.toByteArray())
            fos.close()

            file
        }
    }

    // List files from Google Drive
    fun listFiles(): Task<List<File>> {
        return Tasks.call(Executors.newSingleThreadExecutor()) {
            val result = mDriveService.files().list()
                .setPageSize(10)
                .setFields("files(id, name)")
                .execute()

            result.files
        }
    }
}