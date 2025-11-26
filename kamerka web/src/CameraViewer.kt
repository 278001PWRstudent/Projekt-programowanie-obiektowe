import javax.swing.*
import java.awt.*
import java.awt.image.BufferedImage
import java.io.BufferedInputStream
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import javax.imageio.ImageIO
import kotlin.concurrent.thread

class MjpegPanel(private val streamUrl: String) : JPanel() {
    @Volatile private var currentImage: BufferedImage? = null

    init {
        thread {
            try {
                val client = HttpClient.newBuilder().build()
                val request = HttpRequest.newBuilder()
                    .uri(URI.create(streamUrl))
                    .build()

                val response = client.send(request, HttpResponse.BodyHandlers.ofInputStream())
                val input = BufferedInputStream(response.body())
                val buffer = ByteArray(1024 * 64)
                val baos = ByteArrayOutputStream()

                while (true) {
                    val bytesRead = input.read(buffer)
                    if (bytesRead <= 0) break
                    baos.write(buffer, 0, bytesRead)
                    val imageBuffer = baos.toByteArray()

                    val start = imageBuffer.indexOfJPEGStart()
                    val end = imageBuffer.indexOfJPEGEnd()

                    if (start in 0..<end) {
                        val frameData = imageBuffer.copyOfRange(start, end + 1)
                        baos.reset()
                        if (end + 1 < imageBuffer.size) {
                            baos.write(imageBuffer, end + 1, imageBuffer.size - (end + 1))
                        }

                        val image = ImageIO.read(ByteArrayInputStream(frameData))
                        if (image != null) {
                            currentImage = image
                            repaint()
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun paintComponent(g: Graphics) {
        super.paintComponent(g)
        currentImage?.let {
            g.drawImage(it, 0, 0, width, height, null)
        } ?: run {
            g.drawString("Ładowanie obrazu...", 10, 20)
        }
    }

    private fun ByteArray.indexOfJPEGStart(): Int {
        for (i in 0 until size - 1) {
            if (this[i] == 0xFF.toByte() && this[i + 1] == 0xD8.toByte()) return i
        }
        return -1
    }

    private fun ByteArray.indexOfJPEGEnd(): Int {
        for (i in 0 until size - 1) {
            if (this[i] == 0xFF.toByte() && this[i + 1] == 0xD9.toByte()) return i + 1
        }
        return -1
    }
}

object CameraViewer {
    fun start() {
        val frame = JFrame("Podgląd z kamery MJPEG")
        val panel = MjpegPanel("http://kamera.mikulov.cz:8888/mjpg/video.mjpg")

        frame.add(panel)
        frame.setSize(1200, 900)
        frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
        frame.isVisible = true
    }
}

fun main() {
    CameraViewer.start()
}
