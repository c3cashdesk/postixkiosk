package de.ccc.events.postixkiosk.print.tcp

import android.Manifest
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresPermission
import de.ccc.events.postixkiosk.print.printer.PrintException
import de.ccc.events.postixkiosk.print.printer.iMinBluetoothPrinter
import de.ccc.events.postixkiosk.utils.lockManager
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException

// Brazenly copy-pasted from https://perihanmirkelam.medium.com/socket-programming-on-android-tcp-server-example-e4552a957c08

class TcpClientHandler(private val dataInputStream: DataInputStream, private val dataOutputStream: DataOutputStream) : Thread() {
    companion object {
        private val TAG = TcpClientHandler::class.java.simpleName
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_SCAN)
    override fun run() {
        while (true) {
            try {
                lockManager.withLock("$TAG") {
                    if (dataInputStream.available() > 0){
                        val data = dataInputStream.readBytes()
                        Log.i(TAG, "Received: ${data.toHexString()}")
                        try {
                            iMinBluetoothPrinter().print(data)
                        } catch (e: PrintException) {
                            // Fixme
                            // We should probably toast the exception or something?
                            Log.e(TAG, e.message)
                        }
                        sleep(200L)
                    }
                }
            } catch (e: IOException) {
                e.printStackTrace()
                try {
                    dataInputStream.close()
                    dataOutputStream.close()
                } catch (ex: IOException) {
                    ex.printStackTrace()
                }
            } catch (e: InterruptedException) {
                e.printStackTrace()
                try {
                    dataInputStream.close()
                    dataOutputStream.close()
                } catch (ex: IOException) {
                    ex.printStackTrace()
                }
            }
        }
    }
}