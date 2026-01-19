package app.example

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.bytedeco.javacpp.Loader
import org.bytedeco.opencv.opencv_java
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.opencv.core.Core
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.MatOfByte
import org.opencv.core.Scalar
import org.opencv.imgcodecs.Imgcodecs

class JavaCVFormatsTest {

  companion object {
    @JvmStatic
    @BeforeAll
    fun loadLibrary() {
      println("Loading OpenCV via JavaCV (Bytedeco)...")
      // Магия JavaCV: находит нужную нативку для твоего M2 и загружает её
      Loader.load(opencv_java::class.java)
      println("Loaded Version: ${Core.VERSION}")
    }
  }

  // Тестовое изображение: Зеленый квадрат 64x64
  private val testImage = Mat(64, 64, CvType.CV_8UC3, Scalar(0.0, 255.0, 0.0))

  @Test
  fun `WebP MUST be supported`() {
    val buffer = MatOfByte()
    val success = Imgcodecs.imencode(".webp", testImage, buffer)

    assertWithMessage("WebP encoding failed!")
      .that(success).isTrue()
    assertThat(buffer.toArray()).isNotEmpty()
    println("✅ WebP -> OK (${buffer.toArray().size} bytes)")
  }

  @ParameterizedTest(name = "Check support for {0}")
  @ValueSource(strings = [".avif", ".heic", ".heif"])
  fun `Check modern formats support`(extension: String) {
    val buffer = MatOfByte()

    val success = try {
      Imgcodecs.imencode(extension, testImage, buffer)
    } catch (e: Exception) {
      println("❌ $extension -> Exception: ${e.message}")
      false
    }

    if (success && !buffer.empty()) {
      val size = buffer.toArray().size
      println("✅ $extension -> SUPPORTED (Size: $size bytes)")
      assertThat(size).isGreaterThan(0)
    } else {
      println("❌ $extension -> NOT SUPPORTED by JavaCV build")
      assertWithMessage("Support for $extension").that(success).isFalse()
    }
  }
}