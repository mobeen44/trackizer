package pk.pitb.gov.cnn_hrm.utils.imagepicker

import android.os.Build
import android.os.Environment
import com.example.trackizer.view.MyApplication
import java.io.File

/**
 * Created by Saad on 12/1/2021.
 */
object AppFolders {
    val THUMBS = "thumbs"
    val FILE_PATH_BASE = "/Android/data/pk.pitb.gov.cnn/.files/"
    val IMAGE_FILE_PATH = FILE_PATH_BASE + ".images/"
    private val TEMP_IMAGE_FOLDER = "/.temp_image/"
    val VIDEO_DIRECTORY = "/pic_video_attachment"

    const val MIME_TYPE_DOCUMENT = "application/*"
    const val MIME_TYPE_IMAGE = "image/*"
    const val MIME_TYPE_TEXT = "text/*"
    const val MIME_TYPE_AUDIO = "audio/*"
    const val MIME_TYPE_PDF = "application/pdf"
    const val MIME_TYPE_XLS = "application/vnd.ms-excel"
    const val MIME_TYPE_DOC = "application/msword"
    const val MIME_TYPE_DOCX = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"

    fun getRootPath(): String {
        var path: File? =
            MyApplication.getInstance()!!.applicationContext.getExternalFilesDir(null)
        if (path == null) {
            path = MyApplication.getInstance()!!.applicationContext.filesDir
        }
        return path.toString()
    }

    fun getImageFilePath(): File? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
                    .toString()
                        + IMAGE_FILE_PATH
            )
        } else {
            return null
        }
    }

    fun getRandomImageFilePath(): String? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            (Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
                .toString()
                    + IMAGE_FILE_PATH
                    + (System.currentTimeMillis() / 1000) + ".jpg")
        } else {
            return null
        }
    }

    fun getImagePath(): String? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            (Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
                .toString()
                    + IMAGE_FILE_PATH)
        } else {
            return null
        }
    }

    fun getUserThumbnailPath(): String? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            (Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
                .toString() + FILE_PATH_BASE + THUMBS)
        } else {
            return null
        }
    }

    fun getVideoFilePath(): File? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            File(
                (Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
                    .toString()
                        + VIDEO_DIRECTORY)
            )
        } else {
            return null
        }
    }

    fun getRandomVideoFilePath(): String? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            (Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
                .toString()
                    + VIDEO_DIRECTORY
                    + (System.currentTimeMillis() / 1000) + ".mp4")
        } else {
            return null
        }
    }
}