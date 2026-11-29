package de.ccc.events.postixkiosk.print.printer

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothSocket
import android.content.res.Resources
import android.util.Log
import androidx.annotation.RequiresPermission
import de.ccc.events.postixkiosk.R
import de.ccc.events.postixkiosk.utils.lockManager
import java.io.IOException
import java.util.UUID
import java.util.concurrent.TimeoutException

class iMinBluetoothPrinter {
    companion object {
        private val TAG = iMinBluetoothPrinter::class.java.simpleName
        private const val PRINTER_ADDRESS = "00:11:22:33:44:55"
        private const val PRINTER_UUID = "00001101-0000-1000-8000-00805F9B34FB"
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_SCAN)
    fun print(printData: ByteArray) {
        val adapter = BluetoothAdapter.getDefaultAdapter()
        val device = adapter.getRemoteDevice(PRINTER_ADDRESS)

        try {
            lockManager.withLock("$TAG:$PRINTER_ADDRESS") {
                // Hardcoded UUID for virtual bluetooth interface of built-in printer in iMin Falcon 1
                val socket = device.createInsecureRfcommSocketToServiceRecord(UUID.fromString(PRINTER_UUID))

                val clazz = socket.remoteDevice.javaClass
                val paramTypes = arrayOf<Class<*>>(Integer.TYPE)
                val m = clazz.getMethod("createRfcommSocket", *paramTypes)
                val fallbackSocket = m.invoke(socket.remoteDevice, Integer.valueOf(1)) as BluetoothSocket
                var connFailure: Exception? = null
                // sometimes a closed socket from the previous print is not fully gone yet
                // therefore we have to try multiple times to get a working one
                for (i in 0..5) {
                    try {
                        connFailure = null
                        Log.i(TAG, "Start connection to $PRINTER_ADDRESS, try $i")
                        adapter.cancelDiscovery()
                        fallbackSocket.connect()
                        break
                    } catch (e: Exception) {
                        connFailure = e
                        Thread.sleep(100L)
                    }
                }
                if (connFailure != null) {
                    connFailure.printStackTrace()
                    val err = if (connFailure is IOException) R.string.err_job_io else R.string.err_generic
                    throw PrintException(Resources.getSystem().getString(err, connFailure.message))
                }

                val ostream = fallbackSocket.outputStream
                val istream = fallbackSocket.inputStream

                try {
                    Log.i(TAG, "Start proto.send()")
                    // Taken from pretixPRINT
                    val init = byteArrayOf(ESCPOS.ESC, '@'.toByte())
                    val cancelKanjiCharacterMode = byteArrayOf(ESCPOS.FS, '.'.toByte())
                    // While pretixPRINT uses WPC1252, postix uses CP437. And pretixPRINT seems to miss-spell it as PC437...
                    //val characterCodeTable = byteArrayOf(ESCPOS.ESC, 't'.toByte(), ESCPOS.Companion.CharacterCodeTable.WPC1252.codeTable.toByte())
                    val characterCodeTable = byteArrayOf(
                        ESCPOS.ESC,
                        't'.toByte(),
                        ESCPOS.Companion.CharacterCodeTable.PC437.codeTable.toByte()
                    )

                    ostream.write(cancelKanjiCharacterMode + characterCodeTable + printData)
                    ostream.flush()
                    Log.i(TAG, "Finished proto.send()")
                } finally {
                    socket.close()
                }
            }
        } catch (e: TimeoutException) {
            e.printStackTrace()
            throw PrintException("Rendering timeout, thread may have crashed")
        } catch (e: PrintException) {
            e.printStackTrace()
            throw e // doesn't need to be wrapped again
        } catch (e: IOException) {
            e.printStackTrace()
            throw PrintException(Resources.getSystem().getString(R.string.err_job_io, e.message))
        } catch (e: Exception) {
            e.printStackTrace()
            throw PrintException(Resources.getSystem().getString(R.string.err_generic, e.message))
        }
    }
}

class PrintException(override var message: String) : Exception(message)