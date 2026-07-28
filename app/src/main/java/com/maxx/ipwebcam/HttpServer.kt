package com.maxx.ipwebcam

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.atomic.AtomicBoolean


class HttpServer {

    private var serverSocket: ServerSocket? = null

    private val running = AtomicBoolean(false)

    private val scope =
        CoroutineScope(Dispatchers.IO)

    private var serverJob: Job? = null


    fun start(port: Int) {

        if (running.get()) return

        running.set(true)

        AppState.serverPort = port


        serverJob = scope.launch {

            try {

                serverSocket =
                    ServerSocket(port)


                while (running.get()) {

                    val client =
                        serverSocket?.accept()
                            ?: break


                    if (AppState.clients >= Settings.MAX_CLIENTS) {

                        client.close()
                        continue
                    }


                    handleClient(client)
                }


            } catch (e: Exception) {

                if (running.get()) {
                    e.printStackTrace()
                }
            }
        }
    }


    private fun handleClient(
        socket: Socket
    ) {

        AppState.clients++


        scope.launch {

            try {

                val streamer =
                    MjpegStreamer(socket)

                streamer.start()


            } catch (e: Exception) {

                e.printStackTrace()

            } finally {

                AppState.clients--

                try {
                    socket.close()
                } catch (_: Exception) {
                }
            }
        }
    }


    fun stop() {

        running.set(false)


        try {
            serverSocket?.close()
        } catch (_: Exception) {
        }


        serverSocket = null

        AppState.clients = 0
    }
}