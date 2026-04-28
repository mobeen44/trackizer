package pk.pitb.gov.cnn_hrm.utils.callback_listeners

import androidx.appcompat.app.AlertDialog

interface AlertDialogCallback {
    fun clickOnClose(messageBoxInstance: AlertDialog)
    fun clickOnBtnBack(messageBoxInstance: AlertDialog)
}