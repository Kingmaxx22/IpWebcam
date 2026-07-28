package com.maxx.ipwebcam

import java.io.BufferedOutputStream
import java.net.Socket


class MjpegStreamer(
    private val socket: Socket
) {


    fun start() {

        val output =
            BufferedOutputStream(
                socket.getOutputStream()
            )


        val header =
            """
            HTTP/1.1 200 OK
            Connection: close
            Cache-Control: no-cache
            Pragma: no-cache
            Content-Type: multipart/x-mixed-replace; boundary=${Settings.MJPEG_BOUNDARY}
            
            
            """.trimIndent()


        output.write(
            header.toByteArray()
        )

        output.flush()



        while (
            !socket.isClosed
        ) {


            val jpeg =
                FrameStore.latestJpeg


            if (jpeg != null) {


                val frameHeader =
                    """
                    --${Settings.MJPEG_BOUNDARY}
                    Content-Type: image/jpeg
                    Content-Length: ${jpeg.size}
                    
                    
                    """.trimIndent()


                output.write(
                    frameHeader.toByteArray()
                )


                output.write(jpeg)


                output.write(
                    "\r\n".toByteArray()
                )


                output.flush()

            }


            // Prevent a runaway loop if the camera
            // has not produced a new frame yet.
            Thread.sleep(10)
        }
    }
}